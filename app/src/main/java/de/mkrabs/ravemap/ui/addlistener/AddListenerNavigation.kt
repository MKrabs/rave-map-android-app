package de.mkrabs.ravemap.ui.addlistener

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import de.mkrabs.ravemap.AppContainer
import de.mkrabs.ravemap.ui.addlistener.screens.AppPickerScreen
import de.mkrabs.ravemap.ui.addlistener.screens.FilterConfigScreen
import de.mkrabs.ravemap.ui.addlistener.screens.ListenerTypeScreen
import de.mkrabs.ravemap.ui.navigation.Screen

object AddListenerRoutes {
    const val ROOT = "add_listener"
    const val TYPE = "add_listener/type"
    const val APP_PICKER = "add_listener/app_picker"
    const val FILTER_CONFIG = "add_listener/filter_config"
}

fun NavGraphBuilder.addListenerGraph(
    appContainer: AppContainer,
    navController: NavController,
) {
    navigation(
        startDestination = AddListenerRoutes.TYPE,
        route = Screen.AddListener.route,
    ) {
        composable(AddListenerRoutes.TYPE) {
            ListenerTypeScreen(
                onTypeSelected = {
                    navController.navigate(AddListenerRoutes.APP_PICKER)
                },
                onBack = {
                    navController.popBackStack(Screen.AddListener.route, inclusive = true)
                },
            )
        }
        composable(AddListenerRoutes.APP_PICKER) {
            val parentEntry = navController.getBackStackEntry(Screen.AddListener.route)
            val context = LocalContext.current
            val viewModel: AddListenerViewModel = viewModel(
                viewModelStoreOwner = parentEntry,
                factory = AddListenerViewModel.factory(appContainer, context),
            )
            val uiState by viewModel.uiState.collectAsState()

            AppPickerScreen(
                apps = uiState.installedApps,
                isLoading = uiState.isLoadingApps,
                onAppSelected = { app ->
                    viewModel.selectApp(app.packageName, app.appName)
                    navController.navigate(AddListenerRoutes.FILTER_CONFIG)
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(AddListenerRoutes.FILTER_CONFIG) {
            val parentEntry = navController.getBackStackEntry(Screen.AddListener.route)
            val context = LocalContext.current
            val viewModel: AddListenerViewModel = viewModel(
                viewModelStoreOwner = parentEntry,
                factory = AddListenerViewModel.factory(appContainer, context),
            )
            val uiState by viewModel.uiState.collectAsState()

            FilterConfigScreen(
                uiState = uiState,
                onFilterModeChanged = viewModel::setFilterMode,
                onAddKeyword = viewModel::addKeyword,
                onRemoveKeyword = viewModel::removeKeyword,
                onSave = viewModel::save,
                saveComplete = viewModel.saveComplete,
                onBack = { navController.popBackStack() },
                onFinished = {
                    // Pop entire add_listener graph back to Listeners
                    navController.popBackStack(Screen.AddListener.route, inclusive = true)
                },
            )
        }
    }
}
