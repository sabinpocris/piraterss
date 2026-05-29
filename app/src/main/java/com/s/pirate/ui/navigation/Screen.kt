package com.s.pirate.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Saved : Screen("saved")
    data object Settings : Screen("settings")
    data object Detail : Screen("detail")
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector,
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Home, "Home", Icons.Filled.Home),
    BottomNavItem(Screen.Saved, "Saved", Icons.Filled.Bookmarks),
    BottomNavItem(Screen.Settings, "Settings", Icons.Filled.Settings),
)
