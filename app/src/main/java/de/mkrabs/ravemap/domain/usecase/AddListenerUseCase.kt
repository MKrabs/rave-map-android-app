package de.mkrabs.ravemap.domain.usecase

import de.mkrabs.ravemap.domain.model.ListenerConfig
import de.mkrabs.ravemap.domain.repository.ListenerRepository

class AddListenerUseCase(private val repository: ListenerRepository) {

    suspend operator fun invoke(config: ListenerConfig): Long {
        require(config.packageName.isNotBlank()) { "Package name must not be blank" }
        require(config.appName.isNotBlank()) { "App name must not be blank" }
        return repository.addListener(config)
    }
}
