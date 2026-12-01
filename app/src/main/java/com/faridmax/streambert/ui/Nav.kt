package com.faridmax.streambert.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("home", "Accueil", Icons.Filled.Home),
    Tab("search", "Recherche", Icons.Filled.Search),
    Tab("library", "Bibliothèque", Icons.Filled.VideoLibrary),
    Tab("settings", "Paramètres", Icons.Filled.Settings),
)

private fun NavHostController.goTab(route: String) = navigate(route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

@Composable
fun StreambertNav() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val open: (String, Int) -> Unit = { type, id -> nav.navigate("$type/$id") }

    Scaffold(
        containerColor = SB.Bg,
        bottomBar = {
            if (tabs.any { it.route == route }) {
                NavigationBar(containerColor = SB.Surface) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = { nav.goTab(tab.route) },
                            icon = { Icon(tab.icon, null) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = SB.Text,
                                indicatorColor = SB.Red,
                                unselectedIconColor = SB.Text3,
                                unselectedTextColor = SB.Text3,
                            ),
                        )
                    }
                }
            }
        },
    ) { pad ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(bottom = pad.calculateBottomPadding())) {
            composable("home") {
                HomeScreen(onOpen = open, onGoSettings = { nav.goTab("settings") }, onGoSearch = { nav.goTab("search") })
            }
            composable("search") { SearchScreen(onOpen = open) }
            composable("library") { LibraryScreen(onOpen = open) }
            composable("settings") { SettingsScreen() }
            composable("movie/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) {
                MovieScreen(it.arguments!!.getInt("id"), onBack = { nav.popBackStack() })
            }
            composable("tv/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) {
                TvScreen(it.arguments!!.getInt("id"), onBack = { nav.popBackStack() })
            }
            composable("anime/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) {
                AnimeScreen(it.arguments!!.getInt("id"), onBack = { nav.popBackStack() })
            }
        }
    }
}
