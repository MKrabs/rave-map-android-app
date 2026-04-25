package de.mkrabs.ravemap.ui.listeners

import de.mkrabs.ravemap.domain.model.CapturedNotification
import de.mkrabs.ravemap.domain.model.ListenerConfig
import de.mkrabs.ravemap.domain.usecase.DeleteListenerUseCase
import de.mkrabs.ravemap.domain.usecase.GetListenersUseCase
import de.mkrabs.ravemap.domain.usecase.GetNotificationsUseCase
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ListenersViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var getListenersUseCase: GetListenersUseCase
    private lateinit var getNotificationsUseCase: GetNotificationsUseCase
    private lateinit var deleteListenerUseCase: DeleteListenerUseCase

    private val listenersFlow = MutableStateFlow<List<ListenerConfig>>(emptyList())
    private val notificationsFlow = MutableStateFlow<List<CapturedNotification>>(emptyList())

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getListenersUseCase = mockk()
        getNotificationsUseCase = mockk()
        deleteListenerUseCase = mockk(relaxed = true)
        every { getListenersUseCase() } returns listenersFlow
        every { getNotificationsUseCase() } returns notificationsFlow
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = ListenersViewModel(
        getListenersUseCase = getListenersUseCase,
        getNotificationsUseCase = getNotificationsUseCase,
        deleteListenerUseCase = deleteListenerUseCase,
    )

    @Test
    fun `initial state is loading`() = runTest {
        val vm = createViewModel()
        val state = vm.uiState.value
        assertTrue(state.isLoading)
        assertEquals(emptyList<ListenerConfig>(), state.listeners)
    }

    @Test
    fun `when listeners and notifications load, state updates with stats`() = runTest {
        val vm = createViewModel()

        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        val listener = ListenerConfig(id = 1, packageName = "com.test", appName = "Test")
        val notification = CapturedNotification(id = 1, listenerConfigId = 1, packageName = "com.test", notificationKey = "k1")

        listenersFlow.value = listOf(listener)
        notificationsFlow.value = listOf(notification)
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(false, state.isLoading)
        assertEquals(1, state.listeners.size)
        assertEquals(1, state.listenerStats.size)
        assertEquals(1, state.listenerStats[0].totalNotifications)
        assertEquals(1, state.uniqueApps.size)

        collectJob.cancel()
    }

    @Test
    fun `duplicate apps are deduplicated in uniqueApps`() = runTest {
        val vm = createViewModel()

        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        val listener1 = ListenerConfig(id = 1, packageName = "com.test", appName = "Test")
        val listener2 = ListenerConfig(id = 2, packageName = "com.test", appName = "Test")

        listenersFlow.value = listOf(listener1, listener2)
        notificationsFlow.value = emptyList()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals(2, state.listeners.size)
        assertEquals(1, state.uniqueApps.size)

        collectJob.cancel()
    }

    @Test
    fun `delete listener calls use case`() = runTest {
        val vm = createViewModel()
        val config = ListenerConfig(id = 1, packageName = "com.test", appName = "Test")

        vm.deleteListener(config)
        advanceUntilIdle()

        coVerify { deleteListenerUseCase(config) }
    }
}
