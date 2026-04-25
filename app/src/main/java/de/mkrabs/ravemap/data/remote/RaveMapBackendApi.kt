package de.mkrabs.ravemap.data.remote

import de.mkrabs.ravemap.domain.model.CapturedNotification
import de.mkrabs.ravemap.domain.repository.BackendApi
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable

@Serializable
private data class SendNotificationRequest(
    val title: String,
    val content: String,
    val packageName: String,
    val notificationKey: String,
    val timestamp: Long,
)

class RaveMapBackendApi(
    private val httpClient: HttpClient,
    private val baseUrl: String,
) : BackendApi {

    override suspend fun sendNotification(notification: CapturedNotification): Result<Unit> {
        return runCatching {
            httpClient.post("$baseUrl/api/collections/captured_notifications/records") {
                contentType(ContentType.Application.Json)
                setBody(
                    SendNotificationRequest(
                        title = notification.title ?: "",
                        content = notification.content ?: "",
                        packageName = notification.packageName,
                        notificationKey = notification.notificationKey,
                        timestamp = notification.timestamp,
                    )
                )
            }
            Unit
        }
    }

    override suspend fun addEvents(text: String): Result<AddEventsResponse> {
        return runCatching {
            val response = httpClient.post("$baseUrl/api/ravemap/add-events") {
                contentType(ContentType.Application.Json)
                setBody(AddEventsRequest(text = text))
            }
            response.body<AddEventsResponse>()
        }
    }
}
