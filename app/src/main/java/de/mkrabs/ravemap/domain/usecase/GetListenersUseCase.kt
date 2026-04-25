package de.mkrabs.ravemap.domain.usecase

import de.mkrabs.ravemap.domain.model.ListenerConfig
import de.mkrabs.ravemap.domain.repository.ListenerRepository
import kotlinx.coroutines.flow.Flow

class GetListenersUseCase(private val repository: ListenerRepository) {
    operator fun invoke(): Flow<List<ListenerConfig>> = repository.getListeners()
}
