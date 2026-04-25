package de.mkrabs.ravemap.domain.repository

import de.mkrabs.ravemap.data.remote.AddEventsResponse
import de.mkrabs.ravemap.domain.model.CapturedNotification

interface BackendApi {
    suspend fun sendNotification(notification: CapturedNotification): Result<Unit>
    suspend fun addEvents(text: String): Result<AddEventsResponse>
}
