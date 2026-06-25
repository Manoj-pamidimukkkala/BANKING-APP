package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class BankRepository(private val bankDao: BankDao) {
    val allTransactions: Flow<List<Transaction>> = bankDao.getAllTransactions()
    val allBudgets: Flow<List<Budget>> = bankDao.getAllBudgets()
    val allPreferences: Flow<List<BankPreference>> = bankDao.getAllPreferences()

    suspend fun insertTransaction(transaction: Transaction) {
        bankDao.insertTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: Transaction) {
        bankDao.deleteTransaction(transaction)
    }

    suspend fun insertBudget(budget: Budget) {
        bankDao.insertBudget(budget)
    }

    suspend fun updatePreference(key: String, value: String) {
        bankDao.insertPreference(BankPreference(key, value))
    }

    suspend fun prepopulateIfEmpty() {
        val txs = allTransactions.first()
        if (txs.isEmpty()) {
            val now = System.currentTimeMillis()
            val dayMs = 24 * 60 * 60 * 1000L

            // Default transactions
            bankDao.insertTransaction(Transaction(title = "Apple Store", amount = 1299.00, category = "Shopping", type = "EXPENSE", timestamp = now))
            bankDao.insertTransaction(Transaction(title = "Salary Deposit", amount = 4500.00, category = "Salary", type = "INCOME", timestamp = now - dayMs))
            bankDao.insertTransaction(Transaction(title = "The Blue Crab", amount = 84.50, category = "Dining", type = "EXPENSE", timestamp = now - 2 * dayMs))
            bankDao.insertTransaction(Transaction(title = "Gym Membership", amount = 60.00, category = "Bills", type = "EXPENSE", timestamp = now - 3 * dayMs))
            bankDao.insertTransaction(Transaction(title = "Cinema tickets", amount = 28.00, category = "Entertainment", type = "EXPENSE", timestamp = now - 4 * dayMs))
        }

        val bdg = allBudgets.first()
        if (bdg.isEmpty()) {
            bankDao.insertBudgets(listOf(
                Budget("Shopping", 1500.00),
                Budget("Dining", 400.00),
                Budget("Entertainment", 300.00),
                Budget("Bills", 800.00),
                Budget("Utilities", 200.00)
            ))
        }

        val pref = allPreferences.first()
        if (pref.isEmpty()) {
            bankDao.insertPreference(BankPreference("mfa_enabled", "false"))
            bankDao.insertPreference(BankPreference("biometrics_enabled", "true"))
            bankDao.insertPreference(BankPreference("push_transactions", "true"))
            bankDao.insertPreference(BankPreference("push_logins", "true"))
            bankDao.insertPreference(BankPreference("push_budgets", "true"))
            bankDao.insertPreference(BankPreference("widgets_order", "overview,charts,recent,actions"))
        }
    }
}
