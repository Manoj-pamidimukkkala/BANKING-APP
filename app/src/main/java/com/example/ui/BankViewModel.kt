package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed class AuthState {
    object Locked : AuthState()
    data class MfaRequired(val tempCode: String) : AuthState()
    object Unlocked : AuthState()
}

data class NotificationData(
    val title: String,
    val message: String,
    val type: String // INFO, SUCCESS, WARNING
)

class BankViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: BankRepository

    init {
        val database = BankDatabase.getDatabase(application)
        repository = BankRepository(database.bankDao())
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
    }

    // Auth State
    private val _authState = MutableStateFlow<AuthState>(AuthState.Locked)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    // Selected Tab
    private val _selectedTab = MutableStateFlow("Home")
    val selectedTab: StateFlow<String> = _selectedTab.asStateFlow()

    // Search Query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Transactions from Room
    val transactions: StateFlow<List<Transaction>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Budgets from Room
    val budgets: StateFlow<List<Budget>> = repository.allBudgets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Preferences from Room
    val preferences: StateFlow<List<BankPreference>> = repository.allPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Preference Helpers
    fun getPreferenceValue(key: String, default: String): String {
        return preferences.value.find { it.key == key }?.value ?: default
    }

    fun isPreferenceEnabled(key: String, default: Boolean): Boolean {
        val strVal = getPreferenceValue(key, default.toString())
        return strVal.toBoolean()
    }

    // Active real-time notification state
    private val _activeNotification = MutableStateFlow<NotificationData?>(null)
    val activeNotification: StateFlow<NotificationData?> = _activeNotification.asStateFlow()

    // UI Interactive States
    private val _isBiometricScanning = MutableStateFlow(false)
    val isBiometricScanning: StateFlow<Boolean> = _isBiometricScanning.asStateFlow()

    private val _showWidgetCustomizer = MutableStateFlow(false)
    val showWidgetCustomizer: StateFlow<Boolean> = _showWidgetCustomizer.asStateFlow()

    // Authenticate functions
    fun authenticateWithPin(pin: String): Boolean {
        if (pin == "1234") { // Demo Master PIN
            proceedAfterAuthCheck()
            return true
        }
        return false
    }

    fun authenticateWithBiometrics() {
        viewModelScope.launch {
            _isBiometricScanning.value = true
            delay(1200) // Beautiful scanning duration
            _isBiometricScanning.value = false
            proceedAfterAuthCheck()
        }
    }

    private fun proceedAfterAuthCheck() {
        val mfaEnabled = isPreferenceEnabled("mfa_enabled", false)
        if (mfaEnabled) {
            val code = (1000 + Random.nextInt(9000)).toString()
            _authState.value = AuthState.MfaRequired(code)
            
            // Send in-app "SMS" Notification with OTP Code
            triggerNotification(
                title = "MFA Secure Alert",
                message = "Your temporary verification code is $code. Please enter it to complete sign-in.",
                type = "INFO"
            )
        } else {
            _authState.value = AuthState.Unlocked
            triggerLoginNotification()
        }
    }

    fun verifyMfa(code: String, expected: String): Boolean {
        if (code == expected) {
            _authState.value = AuthState.Unlocked
            triggerLoginNotification()
            return true
        }
        return false
    }

    fun logout() {
        _authState.value = AuthState.Locked
        _selectedTab.value = "Home"
    }

    private fun triggerLoginNotification() {
        if (isPreferenceEnabled("push_logins", true)) {
            triggerNotification(
                title = "Successful Sign-In",
                message = "Secure login detected from your Android emulator at ${getCurrentTimeFormatted()}.",
                type = "SUCCESS"
            )
        }
    }

    // Add and Delete Transaction
    fun addTransaction(title: String, amount: Double, category: String, type: String) {
        viewModelScope.launch {
            val transaction = Transaction(
                title = title,
                amount = amount,
                category = category,
                type = type
            )
            repository.insertTransaction(transaction)

            // Real-time Push Notifications
            if (isPreferenceEnabled("push_transactions", true)) {
                val formattedAmount = String.format("$%.2f", amount)
                val msg = if (type == "INCOME") {
                    "Your account has been credited with $formattedAmount via $title."
                } else {
                    "Your account has been debited by $formattedAmount at $title."
                }
                triggerNotification(
                    title = if (type == "INCOME") "Credit Alert" else "Debit Alert",
                    message = msg,
                    type = if (type == "INCOME") "SUCCESS" else "INFO"
                )
            }

            // Budget Alerts
            if (type == "EXPENSE" && isPreferenceEnabled("push_budgets", true)) {
                checkBudgetLimits(category, amount)
            }
        }
    }

    private suspend fun checkBudgetLimits(category: String, addedAmount: Double) {
        val budget = budgets.value.find { it.category.equals(category, ignoreCase = true) }
        if (budget != null) {
            val transactionsList = transactions.value
            val currentSpent = transactionsList
                .filter { it.type == "EXPENSE" && it.category.equals(category, ignoreCase = true) }
                .sumOf { it.amount } + addedAmount

            val limit = budget.limitAmount
            if (currentSpent >= limit) {
                triggerNotification(
                    title = "Budget Exceeded!",
                    message = "You have spent $${String.format("%.2f", currentSpent)} in $category, exceeding your budget of $${String.format("%.2f", limit)}!",
                    type = "WARNING"
                )
            } else if (currentSpent >= limit * 0.8) {
                triggerNotification(
                    title = "Budget Alert (80%)",
                    message = "You have reached 80% of your $category budget. Remaining: $${String.format("%.2f", limit - currentSpent)}.",
                    type = "WARNING"
                )
            }
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    fun setBudget(category: String, limit: Double) {
        viewModelScope.launch {
            repository.insertBudget(Budget(category, limit))
            triggerNotification(
                title = "Budget Configured",
                message = "Monthly budget limit for $category is set to $${String.format("%.2f", limit)}.",
                type = "SUCCESS"
            )
        }
    }

    fun togglePreference(key: String, currentVal: Boolean) {
        viewModelScope.launch {
            repository.updatePreference(key, (!currentVal).toString())
        }
    }

    fun setPreferenceString(key: String, value: String) {
        viewModelScope.launch {
            repository.updatePreference(key, value)
        }
    }

    fun triggerNotification(title: String, message: String, type: String) {
        viewModelScope.launch {
            _activeNotification.value = NotificationData(title, message, type)
            // Auto-dismiss after 5 seconds
            delay(5000)
            if (_activeNotification.value?.title == title) {
                _activeNotification.value = null
            }
        }
    }

    fun dismissNotification() {
        _activeNotification.value = null
    }

    fun selectTab(tab: String) {
        _selectedTab.value = tab
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleWidgetCustomizer(show: Boolean) {
        _showWidgetCustomizer.value = show
    }

    // Helpers
    private fun getCurrentTimeFormatted(): String {
        val formatter = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
        return formatter.format(java.util.Date())
    }
}
