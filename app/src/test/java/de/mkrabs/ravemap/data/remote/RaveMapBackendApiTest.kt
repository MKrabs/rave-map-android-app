package de.mkrabs.ravemap.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RaveMapBackendApiTest {

    private fun createClient(
        responseBody: String,
        statusCode: HttpStatusCode = HttpStatusCode.OK,
    ): Pair<HttpClient, MutableList<String>> {
        val capturedUrls = mutableListOf<String>()
        val mockEngine = MockEngine { request ->
            capturedUrls.add(request.url.toString())
            respond(
                content = responseBody,
                status = statusCode,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = HttpClient(mockEngine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true; isLenient = true })
            }
        }
        return client to capturedUrls
    }

    @Test
    fun `addEvents sends to correct URL and parses success response`() = runTest {
        val responseJson = """
            {
                "success": true,
                "events": [
                    {
                        "name": "Klubnacht",
                        "date": "2026-05-01T23:00:00",
                        "venue": "Berghain",
                        "city": "Berlin",
                        "artists": ["Ben Klock"],
                        "latitude": 52.51,
                        "longitude": 13.44,
                        "saved": true,
                        "record_id": "abc123"
                    }
                ]
            }
        """.trimIndent()

        val (client, urls) = createClient(responseJson)
        val api = RaveMapBackendApi(client, "https://test.example.com")
        val result = api.addEvents("Berghain Klubnacht this Saturday")

        assertTrue(result.isSuccess)
        assertEquals("https://test.example.com/api/ravemap/add-events", urls[0])

        val response = result.getOrThrow()
        assertTrue(response.success)
        assertEquals(1, response.events.size)

        val event = response.events[0]
        assertEquals("Klubnacht", event.name)
        assertEquals("Berghain", event.venue)
        assertEquals("Berlin", event.city)
        assertEquals(listOf("Ben Klock"), event.artists)
        assertEquals(52.51, event.latitude!!, 0.01)
        assertTrue(event.saved)
        assertEquals("abc123", event.recordId)
    }

    @Test
    fun `addEvents handles error response body`() = runTest {
        val responseJson = """
            {
                "success": false,
                "events": [],
                "error": "LLM API timeout"
            }
        """.trimIndent()

        val (client, _) = createClient(responseJson)
        val api = RaveMapBackendApi(client, "https://test.example.com")
        val result = api.addEvents("some text")

        assertTrue(result.isSuccess)
        val response = result.getOrThrow()
        assertFalse(response.success)
        assertEquals("LLM API timeout", response.error)
    }

    @Test
    fun `addEvents handles partial success with duplicates`() = runTest {
        val responseJson = """
            {
                "success": true,
                "events": [
                    {
                        "name": "Klubnacht",
                        "date": "2026-05-01T23:00:00",
                        "saved": true,
                        "record_id": "abc123"
                    },
                    {
                        "name": "Klubnacht",
                        "date": "2026-05-01T23:00:00",
                        "duplicate": true,
                        "duplicate_id": "abc123",
                        "saved": false
                    }
                ]
            }
        """.trimIndent()

        val (client, _) = createClient(responseJson)
        val api = RaveMapBackendApi(client, "https://test.example.com")
        val result = api.addEvents("two events")

        assertTrue(result.isSuccess)
        val response = result.getOrThrow()
        assertEquals(2, response.events.size)
        assertTrue(response.events[0].saved)
        assertTrue(response.events[1].duplicate)
        assertFalse(response.events[1].saved)
    }

    @Test
    fun `addEvents handles event with error field`() = runTest {
        val responseJson = """
            {
                "success": true,
                "events": [
                    {
                        "name": "Unknown Event",
                        "saved": false,
                        "error": "Geocoding failed for venue"
                    }
                ]
            }
        """.trimIndent()

        val (client, _) = createClient(responseJson)
        val api = RaveMapBackendApi(client, "https://test.example.com")
        val result = api.addEvents("vague text")

        assertTrue(result.isSuccess)
        val event = result.getOrThrow().events[0]
        assertFalse(event.saved)
        assertEquals("Geocoding failed for venue", event.error)
        assertNull(event.latitude)
    }

    @Test
    fun `sendNotification sends to correct URL`() = runTest {
        val (client, urls) = createClient("""{}""")
        val api = RaveMapBackendApi(client, "https://test.example.com")

        val notification = de.mkrabs.ravemap.domain.model.CapturedNotification(
            id = 1,
            packageName = "com.test",
            notificationKey = "key1",
            title = "Test",
            content = "Content",
        )
        val result = api.sendNotification(notification)

        assertTrue(result.isSuccess)
        assertEquals(
            "https://test.example.com/api/collections/captured_notifications/records",
            urls[0],
        )
    }
}
