package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Transaction

// Sleek Category Colors
val CategoryColors = mapOf(
    "Shopping" to Color(0xFF4F46E5), // Indigo
    "Dining" to Color(0xFF7C3AED),   // Purple
    "Entertainment" to Color(0xFFF59E0B), // Amber/Orange
    "Bills" to Color(0xFFEF4444),       // Red
    "Utilities" to Color(0xFF06B6D4),   // Cyan
    "Salary" to Color(0xFF10B981),      // Green (Income)
    "Other" to Color(0xFF64748B)        // Slate Gray
)

@Composable
fun SleekPieChart(
    categorySpent: Map<String, Double>,
    modifier: Modifier = Modifier
) {
    val totalSpent = categorySpent.values.sum()
    if (totalSpent == 0.0) {
        Box(
            modifier = modifier.background(Color.White, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No expenses recorded yet",
                color = Color(0xFF64748B),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
        return
    }

    var animationTriggered by remember { mutableStateOf(false) }
    LaunchedEffect(key1 = categorySpent) {
        animationTriggered = true
    }

    val animatedSweepMultiplier by animateFloatAsState(
        targetValue = if (animationTriggered) 1f else 0f,
        animationSpec = tween(durationMillis = 1000)
    )

    Row(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(130.dp)
                .weight(1.2f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(110.dp)) {
                var startAngle = -90f
                categorySpent.forEach { (category, amount) ->
                    val sweepAngle = ((amount / totalSpent) * 360f).toFloat() * animatedSweepMultiplier
                    val color = CategoryColors[category] ?: CategoryColors["Other"]!!
                    
                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        style = Stroke(width = 24.dp.toPx(), cap = StrokeCap.Round),
                        size = Size(size.width, size.height)
                    )
                    startAngle += sweepAngle
                }
            }
            
            // Total display inside donut hole
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Total Spent",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B),
                    fontWeight = FontWeight.Normal
                )
                Text(
                    text = String.format("$%.0f", totalSpent),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1C1E)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Legend list
        Column(
            modifier = Modifier.weight(1.3f),
            verticalArrangement = Arrangement.Center
        ) {
            categorySpent.entries.sortedByDescending { it.value }.take(4).forEach { (category, amount) ->
                val color = CategoryColors[category] ?: CategoryColors["Other"]!!
                val percent = (amount / totalSpent) * 100

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = category,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1C1E)
                        )
                        Text(
                            text = String.format("$%.0f (%.0f%%)", amount, percent),
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SleekBarGraph(
    transactions: List<Transaction>,
    modifier: Modifier = Modifier
) {
    // Generate spend per category for the graph
    val categories = listOf("Shopping", "Dining", "Entertainment", "Bills", "Utilities")
    val spendMap = categories.associateWith { cat ->
        transactions.filter { it.type == "EXPENSE" && it.category.equals(cat, ignoreCase = true) }.sumOf { it.amount }
    }

    val maxVal = (spendMap.values.maxOrNull() ?: 100.0).coerceAtLeast(100.0)

    var animationTriggered by remember { mutableStateOf(false) }
    LaunchedEffect(key1 = transactions) {
        animationTriggered = true
    }

    val animatedHeightMultiplier by animateFloatAsState(
        targetValue = if (animationTriggered) 1f else 0f,
        animationSpec = tween(durationMillis = 1000)
    )

    Column(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "Spending Breakdown (Category)",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1C1E),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            categories.forEach { category ->
                val amount = spendMap[category] ?: 0.0
                val heightPercent = (amount / maxVal).toFloat() * animatedHeightMultiplier
                val barColor = CategoryColors[category] ?: CategoryColors["Other"]!!

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    // Tooltip amount
                    if (amount > 0) {
                        Text(
                            text = String.format("$%.0f", amount),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = barColor
                        )
                    } else {
                        Text(text = "$0", fontSize = 10.sp, color = Color(0xFFCBD5E1))
                    }
                    
                    Spacer(modifier = Modifier.height(4.dp))

                    // Actual Bar
                    Box(
                        modifier = Modifier
                            .fillMaxHeight(0.75f)
                            .fillMaxWidth(0.5f)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        barColor,
                                        barColor.copy(alpha = 0.3f)
                                    )
                                )
                            )
                    ) {
                        // Filling background container
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .fillMaxHeight(heightPercent)
                                .align(Alignment.BottomCenter)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Category label truncated
                    Text(
                        text = category.take(4),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF64748B)
                    )
                }
            }
        }
    }
}
