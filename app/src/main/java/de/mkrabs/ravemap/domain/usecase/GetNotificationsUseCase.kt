package de.mkrabs.ravemap.domain.usecase

import de.mkrabs.ravemap.domain.model.CapturedNotification
import de.mkrabs.ravemap.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow

class GetNotificationsUseCase(private val repository: NotificationRepository) {
    operator fun invoke(): Flow<List<CapturedNotification>> = repository.getNotifications()
}
