package de.mkrabs.ravemap.data.repository

import de.mkrabs.ravemap.data.remote.AddEventsResponse
import de.mkrabs.ravemap.data.remote.AddEventsResultItem
import de.mkrabs.ravemap.domain.model.CapturedNotification
import de.mkrabs.ravemap.domain.repository.BackendApi
import kotlinx.coroutines.delay
import kotlin.random.Random

class FakeBackendApi : BackendApi {

    override suspend fun sendNotification(notification: CapturedNotification): Result<Unit> {
        delay(500)
        return if (Random.nextFloat() < 0.8f) {
            Result.success(Unit)
        } else {
            Result.failure(RuntimeException("Fake backend error: server unavailable"))
        }
    }

    override suspend fun addEvents(text: String): Result<AddEventsResponse> {
        delay(1000)
        return if (Random.nextFloat() < 0.8f) {
            Result.success(
                AddEventsResponse(
                    success = true,
                    events = listOf(
                        AddEventsResultItem(
                            name = "Fake Event from: ${text.take(30)}",
                            date = "2026-06-01T22:00:00",
                            venue = "Test Club",
                            city = "Berlin",
                            artists = listOf("DJ Test"),
                            latitude = 52.51,
                            longitude = 13.40,
                            saved = true,
                            recordId = "fake_${System.currentTimeMillis()}",
                        )
                    )
                )
            )
        } else {
            Result.failure(RuntimeException("Fake backend error: server unavailable"))
        }
    }
}
