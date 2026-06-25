package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.BankViewModel

@Composable
fun CardsScreen(
    viewModel: BankViewModel,
    modifier: Modifier = Modifier
) {
    val preferences by viewModel.preferences.collectAsState()

    // Retrieve live configuration values from preferences
    val mfaEnabled = viewModel.isPreferenceEnabled("mfa_enabled", false)
    val biometricsEnabled = viewModel.isPreferenceEnabled("biometrics_enabled", true)
    val pushTransactions = viewModel.isPreferenceEnabled("push_transactions", true)
    val pushLogins = viewModel.isPreferenceEnabled("push_logins", true)
    val pushBudgets = viewModel.isPreferenceEnabled("push_budgets", true)

    // Virtual card visual states
    var cardLocked by remember { mutableStateOf(false) }
    var showCVV by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FF))
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Title
        Column(modifier = Modifier.padding(vertical = 12.dp)) {
            Text(
                text = "Cards & Security",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1C1E)
            )
            Text(
                text = "Manage your digital wallets and configure multi-factor security alerts.",
                fontSize = 12.sp,
                color = Color(0xFF64748B)
            )
        }

        // Card Cardboard
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Digital Card Graphic
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = if (cardLocked) {
                                    listOf(Color(0xFF94A3B8), Color(0xFF64748B))
                                } else {
                                    listOf(Color(0xFF10B981), Color(0xFF059669))
                                }
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Platinum Visa",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Icon(
                                imageVector = if (cardLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                contentDescription = "Lock Status",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Text(
                            text = if (cardLocked) "CARD DEACTIVATED" else "**** **** **** 5092",
                            color = Color.White,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            letterSpacing = 2.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    "VALID THRU",
                                    fontSize = 8.sp,
                                    color = Color.White.copy(alpha = 0.6f)
                                )
                                Text(
                                    "11/30",
                                    fontSize = 12.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "CVV",
                                    fontSize = 8.sp,
                                    color = Color.White.copy(alpha = 0.6f)
                                )
                                Text(
                                    if (showCVV) "389" else "***",
                                    fontSize = 12.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Quick Card Options
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = {
                            cardLocked = !cardLocked
                            viewModel.triggerNotification(
                                title = if (cardLocked) "Card Frozen" else "Card Unfrozen",
                                message = if (cardLocked) "Your Platinum Visa card is temporarily suspended." else "Your Platinum Visa card is ready for payments.",
                                type = if (cardLocked) "WARNING" else "SUCCESS"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (cardLocked) Color(0xFFFEF2F2) else Color(0xFFF1F5F9),
                            contentColor = if (cardLocked) Color(0xFFEF4444) else Color(0xFF475569)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (cardLocked) Icons.Default.LockOpen else Icons.Default.Lock,
                            contentDescription = "Freeze/Unfreeze",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (cardLocked) "Unfreeze" else "Freeze Card", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { showCVV = !showCVV },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF1F5F9),
                            contentColor = Color(0xFF475569)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (showCVV) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Show/Hide CVV",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (showCVV) "Hide CVV" else "Reveal CVV", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Global Security Controls
        Text(
            text = "Global Security Settings",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1C1E),
            modifier = Modifier.padding(top = 8.dp)
        )

        SecuritySwitchRow(
            title = "Multi-Factor Authentication (MFA)",
            description = "Require dynamic SMS/Email OTP code upon PIN verification.",
            icon = Icons.Default.Lock,
            iconColor = Color(0xFF4F46E5),
            checked = mfaEnabled,
            onCheckedChange = {
                viewModel.togglePreference("mfa_enabled", mfaEnabled)
                viewModel.triggerNotification(
                    "MFA Status Updated",
                    "Multi-Factor verification is now " + if (!mfaEnabled) "Active. Your account is extremely safe." else "Deactivated.",
                    "INFO"
                )
            },
            tag = "mfa_switch"
        )

        SecuritySwitchRow(
            title = "Biometric Sign-In (Face / Finger)",
            description = "Access the application instantly via secure biometric sensors.",
            icon = Icons.Default.Fingerprint,
            iconColor = Color(0xFF06B6D4),
            checked = biometricsEnabled,
            onCheckedChange = {
                viewModel.togglePreference("biometrics_enabled", biometricsEnabled)
                viewModel.triggerNotification(
                    "Biometric Settings Changed",
                    "Fingerprint / Face login is now " + if (!biometricsEnabled) "Enabled." else "Disabled.",
                    "INFO"
                )
            },
            tag = "biometric_switch"
        )

        // Real-Time Push Notification Alerts
        Text(
            text = "Real-Time Push Alerts",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1C1E),
            modifier = Modifier.padding(top = 8.dp)
        )

        SecuritySwitchRow(
            title = "Transaction Alerts",
            description = "Get real-time alerts for any credits, debits, or transfers.",
            icon = Icons.Default.Notifications,
            iconColor = Color(0xFF10B981),
            checked = pushTransactions,
            onCheckedChange = {
                viewModel.togglePreference("push_transactions", pushTransactions)
            },
            tag = "push_tx_switch"
        )

        SecuritySwitchRow(
            title = "Login Session Alerts",
            description = "Receive instant push notices on successful device connections.",
            icon = Icons.Default.Security,
            iconColor = Color(0xFFF59E0B),
            checked = pushLogins,
            onCheckedChange = {
                viewModel.togglePreference("push_logins", pushLogins)
            },
            tag = "push_login_switch"
        )

        SecuritySwitchRow(
            title = "Budget Threshold Warnings",
            description = "Receive real-time warnings when categories reach 80% and 100% of set limits.",
            icon = Icons.Default.Warning,
            iconColor = Color(0xFFEF4444),
            checked = pushBudgets,
            onCheckedChange = {
                viewModel.togglePreference("push_budgets", pushBudgets)
            },
            tag = "push_budget_switch"
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun SecuritySwitchRow(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1C1E)
            )
            Text(
                text = description,
                fontSize = 11.sp,
                color = Color(0xFF64748B),
                lineHeight = 14.sp
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF4F46E5)
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}
