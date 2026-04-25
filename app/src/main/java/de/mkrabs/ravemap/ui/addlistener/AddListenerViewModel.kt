package de.mkrabs.ravemap.ui.addlistener

import android.content.Context
import android.content.pm.PackageManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import de.mkrabs.ravemap.AppContainer
import de.mkrabs.ravemap.domain.model.FilterMode
import de.mkrabs.ravemap.domain.model.ListenerConfig
import de.mkrabs.ravemap.domain.model.ListenerType
import de.mkrabs.ravemap.domain.usecase.AddListenerUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class InstalledApp(
    val packageName: String,
    val appName: String,
)

data class AddListenerUiState(
    val listenerType: ListenerType = ListenerType.NOTIFICATION,
    val selectedApp: InstalledApp? = null,
    val filterMode: FilterMode = FilterMode.BLACKLIST,
    val keywords: List<String> = emptyList(),
    val installedApps: List<InstalledApp> = emptyList(),
    val isLoadingApps: Boolean = true,
    val isSaving: Boolean = false,
)

class AddListenerViewModel(
    private val addListenerUseCase: AddListenerUseCase,
    private val applicationContext: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddListenerUiState())
    val uiState: StateFlow<AddListenerUiState> = _uiState.asStateFlow()

    private val _saveComplete = MutableSharedFlow<Boolean>()
    val saveComplete: SharedFlow<Boolean> = _saveComplete.asSharedFlow()

    init {
        loadInstalledApps()
    }

    private fun loadInstalledApps() {
        viewModelScope.launch {
            val apps = withContext(Dispatchers.IO) {
                val pm = applicationContext.packageManager
                val myPackage = applicationContext.packageName
                @Suppress("DEPRECATION")
                pm.getInstalledApplications(PackageManager.GET_META_DATA)
                    .filter { appInfo ->
                        // Include apps that have a launch intent (i.e. user-visible apps)
                        // Exclude our own app
                        appInfo.packageName != myPackage &&
                            pm.getLaunchIntentForPackage(appInfo.packageName) != null
                    }
                    .map { appInfo ->
                        InstalledApp(
                            packageName = appInfo.packageName,
                            appName = pm.getApplicationLabel(appInfo).toString(),
                        )
                    }
                    .sortedBy { it.appName.lowercase() }
            }
            _uiState.update { it.copy(installedApps = apps, isLoadingApps = false) }
        }
    }

    fun selectApp(packageName: String, appName: String) {
        _uiState.update { it.copy(selectedApp = InstalledApp(packageName, appName)) }
    }

    fun setFilterMode(mode: FilterMode) {
        _uiState.update { it.copy(filterMode = mode) }
    }

    fun addKeyword(word: String) {
        val trimmed = word.trim()
        if (trimmed.isNotEmpty()) {
            _uiState.update { it.copy(keywords = it.keywords + trimmed) }
        }
    }

    fun removeKeyword(word: String) {
        _uiState.update { it.copy(keywords = it.keywords - word) }
    }

    fun save() {
        val state = _uiState.value
        val app = state.selectedApp ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                addListenerUseCase(
                    ListenerConfig(
                        type = state.listenerType,
                        packageName = app.packageName,
                        appName = app.appName,
                        filterMode = state.filterMode,
                        keywords = state.keywords,
                    )
                )
                _saveComplete.emit(true)
            } catch (_: Exception) {
                _saveComplete.emit(false)
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    companion object {
        fun factory(appContainer: AppContainer, context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AddListenerViewModel(
                        addListenerUseCase = appContainer.addListenerUseCase,
                        applicationContext = context.applicationContext,
                    ) as T
                }
            }
    }
}
