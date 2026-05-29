package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import com.example.ui.screens.*
import com.example.ui.theme.BorderNavyDark
import com.example.ui.theme.CardNavyDark
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.StudyIndigo
import com.example.ui.viewmodel.FocusFlowViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: FocusFlowViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                var currentTab by remember { mutableStateOf("dashboard") }
                val isFocusLocked by viewModel.isFocusLockEnabled.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        // Hide bottom navigation if Focus Lock Mode is enabled
                        if (!isFocusLocked) {
                            NavigationBar(
                                containerColor = CardNavyDark,
                                tonalElevation = NavigationBarDefaults.Elevation,
                                modifier = Modifier
                                    .testTag("app_bottom_nav")
                            ) {
                                NavigationBarItem(
                                    selected = currentTab == "dashboard",
                                    onClick = { currentTab = "dashboard" },
                                    label = { Text("Dashboard") },
                                    icon = { Icon(Icons.Default.GridView, contentDescription = "Dashboard") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = StudyIndigo,
                                        indicatorColor = StudyIndigo,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_dashboard_tab")
                                )

                                NavigationBarItem(
                                    selected = currentTab == "timer",
                                    onClick = { currentTab = "timer" },
                                    label = { Text("Deep Focus") },
                                    icon = { Icon(Icons.Default.Timer, contentDescription = "Timer") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = StudyIndigo,
                                        indicatorColor = StudyIndigo,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_timer_tab")
                                )

                                NavigationBarItem(
                                    selected = currentTab == "subjects",
                                    onClick = { currentTab = "subjects" },
                                    label = { Text("Organizer") },
                                    icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Organizer") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = StudyIndigo,
                                        indicatorColor = StudyIndigo,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_subjects_tab")
                                )

                                NavigationBarItem(
                                    selected = currentTab == "tasks",
                                    onClick = { currentTab = "tasks" },
                                    label = { Text("Checklist") },
                                    icon = { Icon(Icons.AutoMirrored.Filled.Assignment, contentDescription = "Checklist") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = StudyIndigo,
                                        indicatorColor = StudyIndigo,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_tasks_tab")
                                )

                                NavigationBarItem(
                                    selected = currentTab == "chat",
                                    onClick = { currentTab = "chat" },
                                    label = { Text("AI Advisor") },
                                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "AI Chat") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = StudyIndigo,
                                        indicatorColor = StudyIndigo,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_chat_tab")
                                )

                                NavigationBarItem(
                                    selected = currentTab == "analytics",
                                    onClick = { currentTab = "analytics" },
                                    label = { Text("Analytics") },
                                    icon = { Icon(Icons.Default.BarChart, contentDescription = "Analytics") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = StudyIndigo,
                                        indicatorColor = StudyIndigo,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_analytics_tab")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // Select correct screen content (preserving timer state across tab swaps centrally using ViewModel)
                        val screenModifier = Modifier.fillMaxSize()
                        // If focus lock is toggled, freeze UI on TimerScreen to guard focus discipline
                        if (isFocusLocked) {
                            TimerScreen(viewModel = viewModel, modifier = screenModifier)
                        } else {
                            when (currentTab) {
                                "dashboard" -> DashboardScreen(
                                    viewModel = viewModel,
                                    onNavigateToTimer = { currentTab = "timer" },
                                    modifier = screenModifier
                                )
                                "timer" -> TimerScreen(viewModel = viewModel, modifier = screenModifier)
                                "subjects" -> SubjectsScreen(viewModel = viewModel, modifier = screenModifier)
                                "tasks" -> TasksScreen(viewModel = viewModel, modifier = screenModifier)
                                "chat" -> AiChatScreen(viewModel = viewModel, modifier = screenModifier)
                                "analytics" -> AnalyticsScreen(viewModel = viewModel, modifier = screenModifier)
                            }
                        }
                    }
                }
            }
        }
    }
}
