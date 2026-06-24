package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.AppDatabase
import com.example.data.db.DatabaseSeeder
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.Screen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Get Room Database instance
        val db = AppDatabase.getDatabase(applicationContext)
        
        // Seed database asynchronously on a background thread
        CoroutineScope(Dispatchers.IO).launch {
            DatabaseSeeder.seedIfNeeded(db)
        }

        setContent {
            MyApplicationTheme {
                // Initialize the central state machine ViewModel
                val viewModel = remember { MainViewModel(application) }
                val currentScreen = viewModel.currentScreen

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = BgMain,
                    bottomBar = {
                        // Adaptive Bottom Navigation Shell
                        val isBottomBarVisible = when (currentScreen) {
                            Screen.Landing, Screen.Marketplace -> true
                            else -> false
                        }

                        if (isBottomBarVisible) {
                            NavigationBar(
                                containerColor = BgSurface,
                                tonalElevation = 8.dp,
                                modifier = Modifier.height(80.dp)
                            ) {
                                // 1. Beranda / Landing Tab
                                NavigationBarItem(
                                    selected = currentScreen == Screen.Landing,
                                    onClick = { viewModel.navigateTo(Screen.Landing) },
                                    label = { Text("Beranda", fontSize = 11.sp) },
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Beranda") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = TextPrimary,
                                        selectedTextColor = NeonPurple,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary,
                                        indicatorColor = NeonPurple
                                    )
                                )

                                // 2. Marketplace Tab
                                NavigationBarItem(
                                    selected = currentScreen == Screen.Marketplace,
                                    onClick = { viewModel.navigateTo(Screen.Marketplace) },
                                    label = { Text("Marketplace", fontSize = 11.sp) },
                                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Marketplace") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = TextPrimary,
                                        selectedTextColor = NeonPurple,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary,
                                        indicatorColor = NeonPurple
                                    ),
                                    modifier = Modifier.testTag("nav_marketplace_tab")
                                )

                                // 3. Smart Dashboard Tab (With Adaptive Session Verification)
                                NavigationBarItem(
                                    selected = false,
                                    onClick = {
                                        val cur = viewModel.currentUser
                                        if (cur == null) {
                                            viewModel.navigateTo(Screen.Login)
                                        } else {
                                            when (cur.role) {
                                                "admin" -> viewModel.navigateTo(Screen.AdminDashboard)
                                                "seller" -> viewModel.navigateTo(Screen.SellerDashboard)
                                                else -> viewModel.navigateTo(Screen.CustomerDashboard)
                                            }
                                        }
                                    },
                                    label = { Text("Dashboard", fontSize = 11.sp) },
                                    icon = { Icon(Icons.Default.List, contentDescription = "Dashboard") },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = TextPrimary,
                                        selectedTextColor = NeonPurple,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary,
                                        indicatorColor = NeonPurple
                                    ),
                                    modifier = Modifier.testTag("nav_dashboard_tab")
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
                        // Custom State Navigation Router
                        when (val screen = currentScreen) {
                            is Screen.Landing -> LandingScreen(viewModel = viewModel)
                            is Screen.Marketplace -> MarketplaceScreen(viewModel = viewModel)
                            is Screen.ServiceDetail -> ServiceDetailScreen(serviceId = screen.serviceId, viewModel = viewModel)
                            is Screen.Checkout -> CheckoutScreen(serviceId = screen.serviceId, packageType = screen.packageType, viewModel = viewModel)
                            is Screen.Login -> LoginScreen(viewModel = viewModel)
                            is Screen.Register -> RegisterScreen(viewModel = viewModel)
                            is Screen.CustomerDashboard -> CustomerDashboardScreen(viewModel = viewModel)
                            is Screen.SellerDashboard -> SellerDashboardScreen(viewModel = viewModel)
                            is Screen.AdminDashboard -> AdminDashboardScreen(viewModel = viewModel)
                            is Screen.Chat -> ChatScreen(partnerId = screen.partnerId, viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}
