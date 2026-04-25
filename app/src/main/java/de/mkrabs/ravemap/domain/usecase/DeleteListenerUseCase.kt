package de.mkrabs.ravemap.domain.usecase

import de.mkrabs.ravemap.domain.model.ListenerConfig
import de.mkrabs.ravemap.domain.repository.ListenerRepository

class DeleteListenerUseCase(private val repository: ListenerRepository) {
    suspend operator fun invoke(config: ListenerConfig) = repository.deleteListener(config)
}
