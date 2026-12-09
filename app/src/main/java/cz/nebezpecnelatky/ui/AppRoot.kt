package cz.nebezpecnelatky.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cz.nebezpecnelatky.ui.screens.SearchScreen
import cz.nebezpecnelatky.ui.screens.SignDetailScreen
import cz.nebezpecnelatky.ui.screens.SignsScreen

private const val ROUTE_SIGNS = "signs"
private const val ROUTE_SIGN = "sign/{code}"
private const val ROUTE_SEARCH = "search"

@Composable
fun AppRoot() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val onSearchTab = route == ROUTE_SEARCH

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = !onSearchTab,
                    onClick = {
                        nav.navigate(ROUTE_SIGNS) {
                            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Filled.Warning, contentDescription = null) },
                    label = { Text("Značky") }
                )
                NavigationBarItem(
                    selected = onSearchTab,
                    onClick = {
                        nav.navigate(ROUTE_SEARCH) {
                            popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    label = { Text("Vyhledávání látek") }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = ROUTE_SIGNS,
            modifier = Modifier.padding(padding),
            enterTransition = { fadeIn(tween(200)) },
            exitTransition = { fadeOut(tween(200)) },
            popEnterTransition = { fadeIn(tween(200)) },
            popExitTransition = { fadeOut(tween(200)) }
        ) {
            composable(ROUTE_SIGNS) {
                SignsScreen(onOpen = { code -> nav.navigate("sign/$code") })
            }
            composable(
                ROUTE_SIGN,
                arguments = listOf(navArgument("code") { type = NavType.StringType }),
                enterTransition = { slideInHorizontally(tween(250)) { it / 4 } + fadeIn(tween(250)) },
                popExitTransition = { slideOutHorizontally(tween(250)) { it / 4 } + fadeOut(tween(250)) }
            ) { entry ->
                SignDetailScreen(
                    code = entry.arguments?.getString("code").orEmpty(),
                    onBack = { nav.popBackStack() }
                )
            }
            composable(ROUTE_SEARCH) { SearchScreen() }
        }
    }
}
