package de.mkrabs.ravemap.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import de.mkrabs.ravemap.AppContainer
import de.mkrabs.ravemap.ui.addlistener.addListenerGraph
import de.mkrabs.ravemap.ui.listeners.ListenersScreen
import de.mkrabs.ravemap.ui.settings.SettingsScreen

sealed class Screen(val route: String) {
    data object Listeners : Screen("listeners")
    data object Settings : Screen("settings")
    data object AddListener : Screen("add_listener")
}

@Composable
fun RaveMapNavHost(
    navController: NavHostController,
    appContainer: AppContainer,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Listeners.route,
        modifier = modifier,
    ) {
        composable(Screen.Listeners.route) {
            ListenersScreen(
                appContainer = appContainer,
                onAddListener = { navController.navigate(Screen.AddListener.route) },
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen()
        }
        addListenerGraph(
            appContainer = appContainer,
            navController = navController,
        )
    }
}
