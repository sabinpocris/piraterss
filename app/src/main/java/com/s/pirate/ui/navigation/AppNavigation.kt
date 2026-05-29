package com.s.pirate.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.s.pirate.RssApplication
import com.s.pirate.ui.detail.DetailScreen
import com.s.pirate.ui.detail.DetailViewModel
import com.s.pirate.ui.home.HomeScreen
import com.s.pirate.ui.home.HomeViewModel
import com.s.pirate.ui.saved.SavedScreen
import com.s.pirate.ui.saved.SavedViewModel
import com.s.pirate.ui.settings.SettingsScreen
import com.s.pirate.ui.settings.SettingsViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val app = LocalContext.current.applicationContext as RssApplication

    val homeViewModel: HomeViewModel = viewModel(
        factory = viewModelFactory {
            initializer { HomeViewModel(app.repository) }
        },
    )
    val savedViewModel: SavedViewModel = viewModel(
        factory = viewModelFactory {
            initializer { SavedViewModel(app.repository) }
        },
    )
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = viewModelFactory {
            initializer { SettingsViewModel(app.userPreferences) }
        },
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = bottomNavItems.any { item ->
        currentDestination?.hierarchy?.any { it.route == item.screen.route } == true
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentDestination?.hierarchy?.any { it.route == item.screen.route } == true,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = homeViewModel,
                    onArticleClick = { article ->
                        app.currentArticle = article
                        navController.navigate(Screen.Detail.route)
                    },
                )
            }
            composable(Screen.Saved.route) {
                SavedScreen(
                    viewModel = savedViewModel,
                    onArticleClick = { article ->
                        app.currentArticle = article
                        navController.navigate(Screen.Detail.route)
                    },
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(viewModel = settingsViewModel)
            }
            composable(Screen.Detail.route) {
                val detailViewModel: DetailViewModel = viewModel(
                    key = app.currentArticle?.link,
                    factory = viewModelFactory {
                        initializer { DetailViewModel(app.repository, app.currentArticle) }
                    },
                )
                DetailScreen(
                    navController = navController,
                    viewModel = detailViewModel,
                )
            }
        }
    }
}
