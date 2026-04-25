package de.mkrabs.ravemap.domain.usecase

import de.mkrabs.ravemap.domain.model.CapturedNotification
import de.mkrabs.ravemap.domain.model.FilterMode
import de.mkrabs.ravemap.domain.model.ListenerConfig
import de.mkrabs.ravemap.domain.repository.BackendApi
import de.mkrabs.ravemap.domain.repository.ListenerRepository
import de.mkrabs.ravemap.domain.repository.NotificationRepository

class ProcessNotificationUseCase(
    private val listenerRepository: ListenerRepository,
    private val notificationRepository: NotificationRepository,
    private val backendApi: BackendApi
) {

    suspend fun process(
        packageName: String,
        notificationKey: String,
        title: String?,
        content: String?
    ): Boolean {
        val listeners = listenerRepository.getEnabledListenersForPackage(packageName)
        var captured = false

        for (listener in listeners) {
            if (!passesFilter(listener, title, content)) continue

            val notification = CapturedNotification(
                listenerConfigId = listener.id,
                packageName = packageName,
                notificationKey = notificationKey,
                title = title,
                content = content
            )

            val id = notificationRepository.captureNotification(notification)
            if (id == -1L) continue // dedup: already exists

            captured = true

            val sendResult = backendApi.sendNotification(notification.copy(id = id))
            sendResult.fold(
                onSuccess = { notificationRepository.markSent(id) },
                onFailure = { notificationRepository.markFailed(id, it.message ?: "Unknown error") }
            )
        }

        return captured
    }

    private fun passesFilter(listener: ListenerConfig, title: String?, content: String?): Boolean {
        if (listener.keywords.isEmpty()) return true

        val searchText = buildString {
            title?.let { append(it).append(' ') }
            content?.let { append(it) }
        }.lowercase()

        return when (listener.filterMode) {
            FilterMode.WHITELIST -> listener.keywords.any { searchText.contains(it.lowercase()) }
            FilterMode.BLACKLIST -> listener.keywords.none { searchText.contains(it.lowercase()) }
        }
    }
}
