package de.mkrabs.ravemap.domain.usecase

import de.mkrabs.ravemap.domain.model.CapturedNotification
import de.mkrabs.ravemap.domain.model.FilterMode
import de.mkrabs.ravemap.domain.model.ListenerConfig
import de.mkrabs.ravemap.domain.repository.BackendApi
import de.mkrabs.ravemap.domain.repository.ListenerRepository
import de.mkrabs.ravemap.domain.repository.NotificationRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ProcessNotificationUseCaseTest {

    private lateinit var listenerRepository: ListenerRepository
    private lateinit var notificationRepository: NotificationRepository
    private lateinit var backendApi: BackendApi
    private lateinit var useCase: ProcessNotificationUseCase

    @Before
    fun setUp() {
        listenerRepository = mockk()
        notificationRepository = mockk(relaxed = true)
        backendApi = mockk()
        useCase = ProcessNotificationUseCase(listenerRepository, notificationRepository, backendApi)
    }

    private fun listener(
        id: Long = 1L,
        packageName: String = "com.test.app",
        filterMode: FilterMode = FilterMode.BLACKLIST,
        keywords: List<String> = emptyList(),
    ) = ListenerConfig(
        id = id,
        packageName = packageName,
        appName = "Test App",
        filterMode = filterMode,
        keywords = keywords,
    )

    @Test
    fun `notification from unregistered app is ignored`() = runTest {
        coEvery { listenerRepository.getEnabledListenersForPackage("com.unknown") } returns emptyList()

        val result = useCase.process("com.unknown", "key1", "Title", "Content")

        assertFalse(result)
        coVerify(exactly = 0) { notificationRepository.captureNotification(any()) }
    }

    @Test
    fun `WHITELIST mode - matching keyword captures notification`() = runTest {
        val l = listener(filterMode = FilterMode.WHITELIST, keywords = listOf("party"))
        coEvery { listenerRepository.getEnabledListenersForPackage("com.test.app") } returns listOf(l)
        coEvery { notificationRepository.captureNotification(any()) } returns 10L
        coEvery { backendApi.sendNotification(any()) } returns Result.success(Unit)

        val result = useCase.process("com.test.app", "key1", "Big Party Tonight", null)

        assertTrue(result)
        coVerify { notificationRepository.captureNotification(any()) }
    }

    @Test
    fun `WHITELIST mode - no matching keyword ignores notification`() = runTest {
        val l = listener(filterMode = FilterMode.WHITELIST, keywords = listOf("party"))
        coEvery { listenerRepository.getEnabledListenersForPackage("com.test.app") } returns listOf(l)

        val result = useCase.process("com.test.app", "key1", "Boring Meeting", "nothing here")

        assertFalse(result)
        coVerify(exactly = 0) { notificationRepository.captureNotification(any()) }
    }

    @Test
    fun `BLACKLIST mode - blacklisted keyword ignores notification`() = runTest {
        val l = listener(filterMode = FilterMode.BLACKLIST, keywords = listOf("spam"))
        coEvery { listenerRepository.getEnabledListenersForPackage("com.test.app") } returns listOf(l)

        val result = useCase.process("com.test.app", "key1", "Spam Alert", null)

        assertFalse(result)
        coVerify(exactly = 0) { notificationRepository.captureNotification(any()) }
    }

    @Test
    fun `BLACKLIST mode - no blacklisted keyword captures notification`() = runTest {
        val l = listener(filterMode = FilterMode.BLACKLIST, keywords = listOf("spam"))
        coEvery { listenerRepository.getEnabledListenersForPackage("com.test.app") } returns listOf(l)
        coEvery { notificationRepository.captureNotification(any()) } returns 10L
        coEvery { backendApi.sendNotification(any()) } returns Result.success(Unit)

        val result = useCase.process("com.test.app", "key1", "Important Update", null)

        assertTrue(result)
        coVerify { notificationRepository.captureNotification(any()) }
    }

    @Test
    fun `keywords are case-insensitive`() = runTest {
        val l = listener(filterMode = FilterMode.WHITELIST, keywords = listOf("PARTY"))
        coEvery { listenerRepository.getEnabledListenersForPackage("com.test.app") } returns listOf(l)
        coEvery { notificationRepository.captureNotification(any()) } returns 10L
        coEvery { backendApi.sendNotification(any()) } returns Result.success(Unit)

        val result = useCase.process("com.test.app", "key1", "party tonight", null)

        assertTrue(result)
    }

    @Test
    fun `backend success marks notification as sent`() = runTest {
        val l = listener(keywords = emptyList())
        coEvery { listenerRepository.getEnabledListenersForPackage("com.test.app") } returns listOf(l)
        coEvery { notificationRepository.captureNotification(any()) } returns 10L
        coEvery { backendApi.sendNotification(any()) } returns Result.success(Unit)

        useCase.process("com.test.app", "key1", "Title", "Content")

        coVerify { notificationRepository.markSent(10L) }
        coVerify(exactly = 0) { notificationRepository.markFailed(any(), any()) }
    }

    @Test
    fun `backend failure marks notification as failed with error message`() = runTest {
        val l = listener(keywords = emptyList())
        coEvery { listenerRepository.getEnabledListenersForPackage("com.test.app") } returns listOf(l)
        coEvery { notificationRepository.captureNotification(any()) } returns 10L
        coEvery { backendApi.sendNotification(any()) } returns Result.failure(RuntimeException("Network error"))

        useCase.process("com.test.app", "key1", "Title", "Content")

        coVerify { notificationRepository.markFailed(10L, "Network error") }
        coVerify(exactly = 0) { notificationRepository.markSent(any()) }
    }

    @Test
    fun `duplicate notification is not sent to backend`() = runTest {
        val l = listener(keywords = emptyList())
        coEvery { listenerRepository.getEnabledListenersForPackage("com.test.app") } returns listOf(l)
        coEvery { notificationRepository.captureNotification(any()) } returns -1L

        val result = useCase.process("com.test.app", "key1", "Title", "Content")

        assertFalse(result)
        coVerify(exactly = 0) { backendApi.sendNotification(any()) }
    }

    @Test
    fun `multiple matching listeners all capture the notification`() = runTest {
        val l1 = listener(id = 1L, keywords = emptyList())
        val l2 = listener(id = 2L, keywords = emptyList())
        coEvery { listenerRepository.getEnabledListenersForPackage("com.test.app") } returns listOf(l1, l2)
        coEvery { notificationRepository.captureNotification(any()) } returns 10L andThen 11L
        coEvery { backendApi.sendNotification(any()) } returns Result.success(Unit)

        val result = useCase.process("com.test.app", "key1", "Title", "Content")

        assertTrue(result)
        coVerify(exactly = 2) { notificationRepository.captureNotification(any()) }
        coVerify(exactly = 2) { backendApi.sendNotification(any()) }
    }
}
