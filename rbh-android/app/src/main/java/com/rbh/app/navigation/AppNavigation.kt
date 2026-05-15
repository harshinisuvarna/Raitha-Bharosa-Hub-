package com.rbh.app.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rbh.app.screens.CalendarScreen
import com.rbh.app.screens.HistoryScreen
import com.rbh.app.screens.HomeScreen
import com.rbh.app.screens.InputCenterScreen
import com.rbh.app.screens.OnboardingScreen
import com.rbh.app.screens.SettingsScreen
import com.rbh.app.ui.theme.FieldGreen
import com.rbh.app.ui.theme.MutedForeground
import com.rbh.app.viewmodel.AppViewModel

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Main : Screen("main")
}

sealed class TabScreen(
    val route: String,
    val labelEn: String,
    val labelKn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Home : TabScreen("home", "Dashboard", "ಡ್ಯಾಶ್‌ಬೋರ್ಡ್", Icons.Filled.Home, Icons.Outlined.Home)
    object Input : TabScreen("input", "Input Center", "ಇನ್‌ಪುಟ್ ಕೇಂದ್ರ", Icons.Filled.Edit, Icons.Outlined.Edit)
    object Calendar : TabScreen("calendar", "Calendar", "ಕ್ಯಾಲೆಂಡರ್", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth)
    object History : TabScreen("history", "History", "ಇತಿಹಾಸ", Icons.Filled.History, Icons.Outlined.History)
    object Settings : TabScreen("settings", "Settings", "ಸೆಟ್ಟಿಂಗ್ಸ್", Icons.Filled.Settings, Icons.Outlined.Settings)
}

val tabs = listOf(
    TabScreen.Home,
    TabScreen.Input,
    TabScreen.Calendar,
    TabScreen.History,
    TabScreen.Settings
)

@Composable
fun AppNavigation(viewModel: AppViewModel) {
    val isOnboarded by viewModel.isOnboarded.collectAsState()
    val rootNavController = rememberNavController()

    NavHost(
        navController = rootNavController,
        startDestination = if (isOnboarded) Screen.Main.route else Screen.Onboarding.route
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(viewModel = viewModel) {
                rootNavController.navigate(Screen.Main.route) {
                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                }
            }
        }
        composable(Screen.Main.route) {
            MainScaffold(viewModel = viewModel) {
                rootNavController.navigate(Screen.Onboarding.route) {
                    popUpTo(Screen.Main.route) { inclusive = true }
                }
            }
        }
    }
}

@Composable
fun MainScaffold(viewModel: AppViewModel, onResetOnboarding: () -> Unit) {
    val tabNavController = rememberNavController()
    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val lang by viewModel.lang.collectAsState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        bottomBar = {
            NavigationBar(containerColor = androidx.compose.ui.graphics.Color.White) {
                tabs.forEach { tab ->
                    val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                    val label = if (lang == "kn") tab.labelKn else tab.labelEn
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            tabNavController.navigate(tab.route) {
                                popUpTo(tabNavController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = label
                            )
                        },
                        label = { Text(text = label, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = FieldGreen,
                            selectedTextColor = FieldGreen,
                            unselectedIconColor = MutedForeground,
                            unselectedTextColor = MutedForeground,
                            indicatorColor = androidx.compose.ui.graphics.Color(0xFFE8F5E9)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = tabNavController,
            startDestination = TabScreen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(TabScreen.Home.route) { HomeScreen(viewModel = viewModel) }
            composable(TabScreen.Input.route) { InputCenterScreen(viewModel = viewModel) }
            composable(TabScreen.Calendar.route) { CalendarScreen(viewModel = viewModel) }
            composable(TabScreen.History.route) { HistoryScreen(viewModel = viewModel) }
            composable(TabScreen.Settings.route) { SettingsScreen(viewModel = viewModel, onReset = onResetOnboarding) }
        }
    }
}
