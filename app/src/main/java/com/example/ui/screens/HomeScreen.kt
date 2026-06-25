package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Transaction
import com.example.ui.BankViewModel
import com.example.ui.components.CategoryColors
import com.example.ui.components.SleekCard
import com.example.ui.components.SleekPieChart

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: BankViewModel,
    modifier: Modifier = Modifier
) {
    val transactions by viewModel.transactions.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val rawWidgetsOrder = viewModel.getPreferenceValue("widgets_order", "overview,charts,recent,actions")
    val widgetsOrder = remember(rawWidgetsOrder) { rawWidgetsOrder.split(",") }

    // Dialog state for fast actions
    var activeActionDialog by remember { mutableStateOf<String?>(null) }
    var selectedContactForSend by remember { mutableStateOf<String?>(null) }
    var sendAmount by remember { mutableStateOf("") }
    var receiveAmount by remember { mutableStateOf("") }
    var showDeleteConfirm by remember { mutableStateOf<Transaction?>(null) }

    // Calculated balance states
    val totalBalance = remember(transactions) {
        val base = 40000.00
        val income = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
        val expense = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
        base + income - expense
    }

    val categoryExpenses = remember(transactions) {
        val map = mutableMapOf<String, Double>()
        transactions.filter { it.type == "EXPENSE" }.forEach { tx ->
            map[tx.category] = (map[tx.category] ?: 0.0) + tx.amount
        }
        map
    }

    val filteredTransactions = remember(transactions, searchQuery) {
        if (searchQuery.isBlank()) {
            transactions
        } else {
            transactions.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                        it.category.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FF))
    ) {
        // App Custom Top Bar (Alex Rivers & Actions)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEEF2FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "User Avatar",
                        tint = Color(0xFF4F46E5),
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column {
                    Text(
                        text = "Welcome back",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B),
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "Alex Rivers",
                        fontSize = 16.sp,
                        color = Color(0xFF1A1C1E),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Quick Top Bar Search & Alert Toggles
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = { viewModel.toggleWidgetCustomizer(true) },
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White, CircleShape)
                        .testTag("dashboard_reorder_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Dashboard,
                        contentDescription = "Reorder Dashboard",
                        tint = Color(0xFF4F46E5),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box {
                    IconButton(
                        onClick = {
                            viewModel.triggerNotification(
                                "Security Center Status",
                                "All real-time banking secure links are online. MFA is configured.",
                                "SUCCESS"
                            )
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.White, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = Color(0xFF475569),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    // Real red badge
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color.Red)
                            .align(Alignment.TopEnd)
                            .offset(x = (-4).dp, y = 4.dp)
                    )
                }
            }
        }

        // Dashboard List (incorporates widget order)
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            widgetsOrder.forEach { widgetKey ->
                when (widgetKey.trim()) {
                    "overview" -> {
                        item {
                            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
                                SleekCard(totalBalance = totalBalance)
                            }
                        }
                    }

                    "actions" -> {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                FastActionButton(
                                    label = "Send",
                                    icon = Icons.Default.Send,
                                    onClick = { activeActionDialog = "SEND" }
                                )
                                FastActionButton(
                                    label = "Receive",
                                    icon = Icons.Default.Download,
                                    onClick = { activeActionDialog = "RECEIVE" }
                                )
                                FastActionButton(
                                    label = "Scan",
                                    icon = Icons.Default.QrCodeScanner,
                                    onClick = { activeActionDialog = "SCAN" }
                                )
                                FastActionButton(
                                    label = "More",
                                    icon = Icons.Default.GridView,
                                    onClick = { viewModel.selectTab("Stats") }
                                )
                            }
                        }
                    }

                    "charts" -> {
                        item {
                            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
                                Text(
                                    text = "Monthly Spend Breakdown",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A1C1E),
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                SleekPieChart(categorySpent = categoryExpenses, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }

                    "recent" -> {
                        item {
                            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Recent Activity",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1A1C1E)
                                    )
                                    TextButton(onClick = { viewModel.selectTab("Stats") }) {
                                        Text(
                                            text = "See All",
                                            color = Color(0xFF4F46E5),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }

                                // Interactive Search within Home
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { viewModel.setSearchQuery(it) },
                                    placeholder = { Text("Search transactions...") },
                                    leadingIcon = { Icon(Icons.Default.Search, "Search", tint = Color(0xFF94A3B8)) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                        .testTag("search_field")
                                )

                                if (filteredTransactions.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "No transactions found matching your filter.",
                                            color = Color(0xFF94A3B8),
                                            fontSize = 13.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        items(filteredTransactions.take(8)) { transaction ->
                            TransactionRow(
                                transaction = transaction,
                                onLongClick = { showDeleteConfirm = transaction },
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Interactive Fast Action Dialogs (Real-Time Sandbox Integration)
    when (activeActionDialog) {
        "SEND" -> {
            Dialog(onDismissRequest = {
                activeActionDialog = null
                selectedContactForSend = null
                sendAmount = ""
            }) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = "Send Secure Transfer",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFF1A1C1E)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        if (selectedContactForSend == null) {
                            Text(
                                text = "Choose Recipient:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF64748B)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            val contacts = listOf(
                                Pair("Sarah Jenkins", "S"),
                                Pair("John Doe", "J"),
                                Pair("David Miller", "D"),
                                Pair("Emma Watson", "E")
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                contacts.forEach { (name, initial) ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { selectedContactForSend = name }
                                            .background(Color(0xFFF8F9FF), RoundedCornerShape(12.dp))
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFEEF2FF)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                initial,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF4F46E5)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            name,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1A1C1E),
                                            fontSize = 14.sp
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "Transfer to ${selectedContactForSend!!}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF4F46E5)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = sendAmount,
                                onValueChange = { sendAmount = it },
                                label = { Text("Transfer Amount ($)") },
                                placeholder = { Text("0.00") },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedButton(
                                    onClick = { selectedContactForSend = null },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Back", color = Color(0xFF64748B))
                                }
                                Button(
                                    onClick = {
                                        val amt = sendAmount.toDoubleOrNull() ?: 0.0
                                        if (amt > 0.0) {
                                            viewModel.addTransaction(
                                                title = "Transfer to ${selectedContactForSend!!}",
                                                amount = amt,
                                                category = "Other",
                                                type = "EXPENSE"
                                            )
                                            activeActionDialog = null
                                            selectedContactForSend = null
                                            sendAmount = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Send", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        "RECEIVE" -> {
            Dialog(onDismissRequest = { activeActionDialog = null }) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Receive Instant Fund",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFF1A1C1E)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Deposit funds into your account securely.",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = receiveAmount,
                            onValueChange = { receiveAmount = it },
                            label = { Text("Deposit Amount ($)") },
                            placeholder = { Text("0.00") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(
                                onClick = { activeActionDialog = null },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel", color = Color(0xFF64748B))
                            }
                            Button(
                                onClick = {
                                    val amt = receiveAmount.toDoubleOrNull() ?: 0.0
                                    if (amt > 0.0) {
                                        viewModel.addTransaction(
                                            title = "Instant Deposit Fund",
                                            amount = amt,
                                            category = "Salary",
                                            type = "INCOME"
                                        )
                                        activeActionDialog = null
                                        receiveAmount = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Deposit", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        "SCAN" -> {
            Dialog(onDismissRequest = { activeActionDialog = null }) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Scan QR Pay",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFF1A1C1E)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        // Real QR scanning simulation box
                        Box(
                            modifier = Modifier
                                .size(180.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFEEF2FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "QR Scanner Target",
                                tint = Color(0xFF4F46E5),
                                modifier = Modifier.size(72.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Position a Sleek Bank QR inside the scanner to pay instantly.",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = {
                                // Simulate successful QR purchase of Starbucks Coffee
                                viewModel.addTransaction(
                                    title = "Sleek QR Starbucks",
                                    amount = 14.50,
                                    category = "Dining",
                                    type = "EXPENSE"
                                )
                                activeActionDialog = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Simulate QR Scan ($14.50)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Long-press transaction deletion dialogue
    if (showDeleteConfirm != null) {
        val tx = showDeleteConfirm!!
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = null },
            title = { Text("Delete Transaction") },
            text = { Text("Are you sure you want to permanently delete '${tx.title}' of $${String.format("%.2f", tx.amount)}?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteTransaction(tx)
                        showDeleteConfirm = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = null }) {
                    Text("Cancel", color = Color(0xFF64748B))
                }
            }
        )
    }
}

@Composable
fun FastActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
                .size(60.dp)
                .testTag("action_btn_$label")
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFF4F46E5),
                modifier = Modifier.size(24.dp)
            )
        }
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF475569)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TransactionRow(
    transaction: Transaction,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isExpense = transaction.type == "EXPENSE"
    val color = CategoryColors[transaction.category] ?: CategoryColors["Other"]!!
    val icon = when (transaction.category) {
        "Shopping" -> Icons.Default.ShoppingBag
        "Dining" -> Icons.Default.Restaurant
        "Entertainment" -> Icons.Default.ConfirmationNumber
        "Bills" -> Icons.Default.Receipt
        "Utilities" -> Icons.Default.Power
        "Salary" -> Icons.Default.TrendingUp
        else -> Icons.Default.ReceiptLong
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(onLongClick = onLongClick, onClick = {}) // long press support
            .background(Color.White, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = transaction.category,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaction.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1C1E)
            )
            Text(
                text = "${transaction.category} • ${getFormattedDay(transaction.timestamp)}",
                fontSize = 11.sp,
                color = Color(0xFF64748B)
            )
        }

        Text(
            text = if (isExpense) "-$${String.format("%.2f", transaction.amount)}" else "+$${String.format("%.2f", transaction.amount)}",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = if (isExpense) Color(0xFF1A1C1E) else Color(0xFF10B981)
        )
    }
}

fun getFormattedDay(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val oneDay = 24 * 60 * 60 * 1000L
    return when {
        diff < oneDay -> "Today"
        diff < 2 * oneDay -> "Yesterday"
        else -> java.text.SimpleDateFormat("MMM dd", java.util.Locale.getDefault()).format(java.util.Date(timestamp))
    }
}
