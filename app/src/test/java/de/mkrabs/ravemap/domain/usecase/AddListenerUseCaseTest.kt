package de.mkrabs.ravemap.domain.usecase

import de.mkrabs.ravemap.domain.model.ListenerConfig
import de.mkrabs.ravemap.domain.repository.ListenerRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class AddListenerUseCaseTest {

    private lateinit var repository: ListenerRepository
    private lateinit var useCase: AddListenerUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = AddListenerUseCase(repository)
    }

    @Test
    fun `valid listener config is added successfully`() = runTest {
        val config = ListenerConfig(packageName = "com.test.app", appName = "Test App")
        coEvery { repository.addListener(config) } returns 1L

        val result = useCase(config)

        assertEquals(1L, result)
        coVerify { repository.addListener(config) }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `empty packageName throws IllegalArgumentException`() = runTest {
        val config = ListenerConfig(packageName = "", appName = "Test App")
        useCase(config)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `empty appName throws IllegalArgumentException`() = runTest {
        val config = ListenerConfig(packageName = "com.test.app", appName = "")
        useCase(config)
    }
}
