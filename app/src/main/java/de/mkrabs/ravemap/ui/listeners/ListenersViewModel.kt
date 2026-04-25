package de.mkrabs.ravemap.ui.listeners

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import de.mkrabs.ravemap.AppContainer
import de.mkrabs.ravemap.domain.model.CapturedNotification
import de.mkrabs.ravemap.domain.model.ListenerConfig
import de.mkrabs.ravemap.domain.usecase.DeleteListenerUseCase
import de.mkrabs.ravemap.domain.usecase.GetListenersUseCase
import de.mkrabs.ravemap.domain.usecase.GetNotificationsUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ListenerWithStats(
    val config: ListenerConfig,
    val totalNotifications: Int,
    val last24hNotifications: Int,
)

data class ListenersUiState(
    val listeners: List<ListenerConfig> = emptyList(),
    val notifications: List<CapturedNotification> = emptyList(),
    val listenerStats: List<ListenerWithStats> = emptyList(),
    /** Unique apps being listened to (deduplicated by packageName) */
    val uniqueApps: List<ListenerConfig> = emptyList(),
    val isLoading: Boolean = true,
)

class ListenersViewModel(
    getListenersUseCase: GetListenersUseCase,
    getNotificationsUseCase: GetNotificationsUseCase,
    private val deleteListenerUseCase: DeleteListenerUseCase,
) : ViewModel() {

    val uiState: StateFlow<ListenersUiState> = combine(
        getListenersUseCase(),
        getNotificationsUseCase(),
    ) { listeners, notifications ->
        val now = System.currentTimeMillis()
        val oneDayAgo = now - 24 * 60 * 60 * 1000L

        val stats = listeners.map { config ->
            val configNotifications = notifications.filter { it.listenerConfigId == config.id }
            ListenerWithStats(
                config = config,
                totalNotifications = configNotifications.size,
                last24hNotifications = configNotifications.count { it.timestamp >= oneDayAgo },
            )
        }

        val uniqueApps = listeners.distinctBy { it.packageName }

        ListenersUiState(
            listeners = listeners,
            notifications = notifications.sortedByDescending { it.timestamp },
            listenerStats = stats,
            uniqueApps = uniqueApps,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ListenersUiState(),
    )

    fun deleteListener(config: ListenerConfig) {
        viewModelScope.launch {
            deleteListenerUseCase(config)
        }
    }

    companion object {
        fun factory(appContainer: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ListenersViewModel(
                        getListenersUseCase = appContainer.getListenersUseCase,
                        getNotificationsUseCase = appContainer.getNotificationsUseCase,
                        deleteListenerUseCase = appContainer.deleteListenerUseCase,
                    ) as T
                }
            }
    }
}
