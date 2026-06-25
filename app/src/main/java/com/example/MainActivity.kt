package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AuthState
import com.example.ui.BankViewModel
import com.example.ui.components.AddTransactionDialog
import com.example.ui.components.SleekNotificationBanner
import com.example.ui.components.WidgetCustomizerDialog
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF8F9FF)
                ) {
                    MainAppLayout()
                }
            }
        }
    }
}

@Composable
fun MainAppLayout() {
    val viewModel: BankViewModel = viewModel()
    val authState by viewModel.authState.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val activeNotification by viewModel.activeNotification.collectAsState()
    val showWidgetCustomizer by viewModel.showWidgetCustomizer.collectAsState()

    var showAddTxDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Base Content Layer
        when (authState) {
            is AuthState.Unlocked -> {
                Scaffold(
                    bottomBar = {
                        SleekBottomNavigationBar(
                            selectedTab = selectedTab,
                            onTabSelected = { viewModel.selectTab(it) },
                            onAddClick = { showAddTxDialog = true }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (selectedTab) {
                            "Home" -> HomeScreen(viewModel = viewModel)
                            "Cards" -> CardsScreen(viewModel = viewModel)
                            "Stats" -> StatsScreen(viewModel = viewModel)
                            "Settings" -> SettingsScreen(viewModel = viewModel)
                        }
                    }
                }
            }
            else -> {
                LoginScreen(viewModel = viewModel)
            }
        }

        // Overlay Notification Banner (always on top, slides down beautifully)
        SleekNotificationBanner(
            notification = activeNotification,
            onDismiss = { viewModel.dismissNotification() }
        )

        // Overlay Widget Customizer Dialog
        if (showWidgetCustomizer) {
            WidgetCustomizerDialog(
                viewModel = viewModel,
                onDismiss = { viewModel.toggleWidgetCustomizer(false) }
            )
        }

        // Overlay Add Transaction Dialog
        if (showAddTxDialog) {
            AddTransactionDialog(
                onDismiss = { showAddTxDialog = false },
                onSave = { title, amount, category, type ->
                    viewModel.addTransaction(title, amount, category, type)
                    showAddTxDialog = false
                }
            )
        }
    }
}

@Composable
fun SleekBottomNavigationBar(
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    onAddClick: () -> Unit
) {
    // Custom responsive overlapping bottom bar matching Sleek Interface design
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .navigationBarsPadding()
            .height(72.dp)
            .testTag("sleek_bottom_nav"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tab Home
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onTabSelected("Home") }
                    .testTag("nav_tab_Home"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Home",
                        tint = if (selectedTab == "Home") Color(0xFF4F46E5) else Color(0xFF94A3B8),
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Home",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedTab == "Home") Color(0xFF4F46E5) else Color(0xFF94A3B8)
                    )
                }
            }

            // Tab Cards
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onTabSelected("Cards") }
                    .testTag("nav_tab_Cards"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.CreditCard,
                        contentDescription = "Cards",
                        tint = if (selectedTab == "Cards") Color(0xFF4F46E5) else Color(0xFF94A3B8),
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Cards",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedTab == "Cards") Color(0xFF4F46E5) else Color(0xFF94A3B8)
                    )
                }
            }

            // Central Overlapping Floating Add Button slot (creates negative space spacer)
            Spacer(modifier = Modifier.weight(1f))

            // Tab Stats
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onTabSelected("Stats") }
                    .testTag("nav_tab_Stats"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = "Stats",
                        tint = if (selectedTab == "Stats") Color(0xFF4F46E5) else Color(0xFF94A3B8),
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Stats",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedTab == "Stats") Color(0xFF4F46E5) else Color(0xFF94A3B8)
                    )
                }
            }

            // Tab Settings
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onTabSelected("Settings") }
                    .testTag("nav_tab_Settings"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = if (selectedTab == "Settings") Color(0xFF4F46E5) else Color(0xFF94A3B8),
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Settings",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedTab == "Settings") Color(0xFF4F46E5) else Color(0xFF94A3B8)
                    )
                }
            }
        }

        // Floating Overlapping Action Button centered exactly
        Box(
            modifier = Modifier
                .offset(y = (-20).dp)
                .size(56.dp)
                .clip(CircleShape)
                .background(Color(0xFF4F46E5))
                .clickable { onAddClick() }
                .testTag("nav_add_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Transaction",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
