package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.Localization
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AiScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.ConsentScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EmergencyScreen
import com.example.ui.screens.TrackingScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.FamilyViewModel
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainLayout()
            }
        }
    }
}

@Composable
fun MainLayout() {
    val viewModel: FamilyViewModel = viewModel()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val sosAlerts by viewModel.sosAlertsState.collectAsState(initial = emptyList())
    val currentLang by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val activeSosCount = sosAlerts.count { it.status == "ACTIVE" }

    val context = LocalContext.current

    // Bind real-time system event notifications (Toasts)
    LaunchedEffect(Unit) {
        viewModel.systemNotifications.collectLatest { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .navigationBarsPadding() // Respect safe areas at screen bottom
                    .testTag("main_navigation_bar")
                    .height(80.dp),
                containerColor = Color(0xFF1E293B), // Custom deep slate color matching theme
                tonalElevation = 8.dp
            ) {
                // 1. Dashboard
                NavigationBarItem(
                    selected = currentScreen == "dashboard",
                    onClick = { viewModel.setScreen("dashboard") },
                    modifier = Modifier.testTag("nav_tab_dashboard"),
                    icon = { Icon(Icons.Filled.Home, contentDescription = "Dashboard") },
                    label = { Text(Localization.getString("tab_dashboard", currentLang), fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        unselectedIconColor = Color.Gray,
                        selectedTextColor = Color.White,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = Color(0xFF0EA5E9)
                    )
                )

                // 2. Tracking Map
                NavigationBarItem(
                    selected = currentScreen == "tracking",
                    onClick = { viewModel.setScreen("tracking") },
                    modifier = Modifier.testTag("nav_tab_tracking"),
                    icon = { Icon(Icons.Filled.LocationOn, contentDescription = "Tracker") },
                    label = { Text(Localization.getString("tab_tracking", currentLang), fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        unselectedIconColor = Color.Gray,
                        selectedTextColor = Color.White,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = Color(0xFF0EA5E9)
                    )
                )

                // 3. SOS Panic
                NavigationBarItem(
                    selected = currentScreen == "emergency",
                    onClick = { viewModel.setScreen("emergency") },
                    modifier = Modifier.testTag("nav_tab_emergency"),
                    icon = {
                        if (activeSosCount > 0) {
                            BadgedBox(badge = { Badge { Text(activeSosCount.toString()) } }) {
                                Icon(Icons.Filled.Warning, contentDescription = "SOS", tint = Color.Red)
                            }
                        } else {
                            Icon(Icons.Filled.Warning, contentDescription = "SOS")
                        }
                    },
                    label = { Text(Localization.getString("tab_emergency", currentLang), fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        unselectedIconColor = Color.Gray,
                        selectedTextColor = Color.White,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = if (activeSosCount > 0) Color.Red else Color(0xFF0EA5E9)
                    )
                )

                // 4. Chat
                NavigationBarItem(
                    selected = currentScreen == "chat",
                    onClick = { viewModel.setScreen("chat") },
                    modifier = Modifier.testTag("nav_tab_chat"),
                    icon = { Icon(Icons.Filled.Email, contentDescription = "Chat") },
                    label = { Text(Localization.getString("tab_chat", currentLang), fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        unselectedIconColor = Color.Gray,
                        selectedTextColor = Color.White,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = Color(0xFF0EA5E9)
                    )
                )

                // 5. Consent Privacy
                NavigationBarItem(
                    selected = currentScreen == "consent",
                    onClick = { viewModel.setScreen("consent") },
                    modifier = Modifier.testTag("nav_tab_consent"),
                    icon = { Icon(Icons.Filled.Lock, contentDescription = "Consent") },
                    label = { Text(Localization.getString("tab_consent", currentLang), fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        unselectedIconColor = Color.Gray,
                        selectedTextColor = Color.White,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = Color(0xFF0EA5E9)
                    )
                )

                // 6. AI Advisor
                NavigationBarItem(
                    selected = currentScreen == "ai",
                    onClick = { viewModel.setScreen("ai") },
                    modifier = Modifier.testTag("nav_tab_ai"),
                    icon = { Icon(Icons.Filled.Info, contentDescription = "AI") },
                    label = { Text("AI", fontSize = 10.sp) }, // Kept short to prevent label wrapping
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        unselectedIconColor = Color.Gray,
                        selectedTextColor = Color.White,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = Color(0xFF0EA5E9)
                    )
                )

                // 7. System Admin Settings
                NavigationBarItem(
                    selected = currentScreen == "admin",
                    onClick = { viewModel.setScreen("admin") },
                    modifier = Modifier.testTag("nav_tab_admin"),
                    icon = { Icon(Icons.Filled.Build, contentDescription = "Admin") },
                    label = { Text("Admin", fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        unselectedIconColor = Color.Gray,
                        selectedTextColor = Color.White,
                        unselectedTextColor = Color.Gray,
                        indicatorColor = Color(0xFF0EA5E9)
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                "dashboard" -> DashboardScreen(viewModel = viewModel)
                "tracking" -> TrackingScreen(viewModel = viewModel)
                "emergency" -> EmergencyScreen(viewModel = viewModel)
                "chat" -> ChatScreen(viewModel = viewModel)
                "consent" -> ConsentScreen(viewModel = viewModel)
                "ai" -> AiScreen(viewModel = viewModel)
                "admin" -> AdminScreen(viewModel = viewModel)
                else -> DashboardScreen(viewModel = viewModel)
            }
        }
    }
}
