package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Budget
import com.example.ui.BankViewModel
import com.example.ui.components.CategoryColors
import com.example.ui.components.SleekBarGraph
import com.example.ui.components.SleekPieChart

@Composable
fun StatsScreen(
    viewModel: BankViewModel,
    modifier: Modifier = Modifier
) {
    val transactions by viewModel.transactions.collectAsState()
    val budgets by viewModel.budgets.collectAsState()

    val categories = listOf("Shopping", "Dining", "Entertainment", "Bills", "Utilities")

    // Active Category Budget Adjustment
    var activeAdjustBudgetCategory by remember { mutableStateOf<String?>(null) }
    var adjustAmountText by remember { mutableStateOf("") }

    // Aggregate category expenses
    val categoryExpenses = remember(transactions) {
        val map = mutableMapOf<String, Double>()
        transactions.filter { it.type == "EXPENSE" }.forEach { tx ->
            map[tx.category] = (map[tx.category] ?: 0.0) + tx.amount
        }
        map
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FF))
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Column(modifier = Modifier.padding(vertical = 12.dp)) {
            Text(
                text = "Analytics & Budgets",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1C1E)
            )
            Text(
                text = "Visual spending analyses, charts, and custom budget thresholds.",
                fontSize = 12.sp,
                color = Color(0xFF64748B)
            )
        }

        // 1. Pie Chart visualizer
        SleekPieChart(
            categorySpent = categoryExpenses,
            modifier = Modifier.fillMaxWidth()
        )

        // 2. Bar Chart visualizer
        SleekBarGraph(
            transactions = transactions,
            modifier = Modifier.fillMaxWidth()
        )

        // 3. Category Budgets Header
        Text(
            text = "Monthly Category Budgets",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1C1E),
            modifier = Modifier.padding(top = 8.dp)
        )

        // Category Budgets Progress rows
        categories.forEach { category ->
            val budget = budgets.find { it.category.equals(category, ignoreCase = true) }
            val limit = budget?.limitAmount ?: 0.0
            val spent = categoryExpenses[category] ?: 0.0
            
            val ratio = if (limit > 0.0) (spent / limit).toFloat() else 0.0f
            val progressColor = when {
                ratio >= 1.0f -> Color(0xFFEF4444) // Red alert
                ratio >= 0.8f -> Color(0xFFF59E0B) // Amber warning
                else -> Color(0xFF4F46E5)          // Indigo sleek
            }
            val progressBg = progressColor.copy(alpha = 0.12f)
            val categoryColor = CategoryColors[category] ?: Color(0xFF64748B)

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("budget_row_$category")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(categoryColor)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = category,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF1A1C1E)
                            )
                        }

                        // Edit Limit Button
                        IconButton(
                            onClick = {
                                activeAdjustBudgetCategory = category
                                adjustAmountText = if (limit > 0.0) String.format("%.0f", limit) else ""
                            },
                            modifier = Modifier.size(28.dp).testTag("edit_budget_$category")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Adjust Budget Limit",
                                tint = Color(0xFF4F46E5),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Progress indicators
                    LinearProgressIndicator(
                        progress = { ratio.coerceAtMost(1.0f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = progressColor,
                        trackColor = progressBg
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = String.format("Spent: $%.2f", spent),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF64748B)
                        )
                        Text(
                            text = if (limit > 0.0) String.format("Budget: $%.0f", limit) else "No budget set",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (ratio >= 1.0f) Color(0xFFEF4444) else Color(0xFF1A1C1E)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    // Adjust Budget Limit Modal
    if (activeAdjustBudgetCategory != null) {
        val cat = activeAdjustBudgetCategory!!
        Dialog(onDismissRequest = { activeAdjustBudgetCategory = null }) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "Adjust $cat Budget",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF1A1C1E)
                    )
                    Text(
                        text = "Set your desired monthly spending threshold. We'll alert you in real-time if you near or exceed it.",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    OutlinedTextField(
                        value = adjustAmountText,
                        onValueChange = { adjustAmountText = it },
                        label = { Text("Monthly Limit ($)") },
                        placeholder = { Text("e.g. 500") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                            .testTag("budget_limit_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { activeAdjustBudgetCategory = null },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel", color = Color(0xFF64748B))
                        }
                        Button(
                            onClick = {
                                val limit = adjustAmountText.toDoubleOrNull() ?: 0.0
                                if (limit >= 0.0) {
                                    viewModel.setBudget(cat, limit)
                                    activeAdjustBudgetCategory = null
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_budget_button")
                        ) {
                            Text("Save Limit", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
