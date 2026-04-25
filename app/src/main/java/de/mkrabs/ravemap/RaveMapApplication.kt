package de.mkrabs.ravemap

import android.app.Application
import androidx.room.Room
import de.mkrabs.ravemap.data.local.db.AppDatabase
import de.mkrabs.ravemap.data.local.db.CapturedNotificationDao
import de.mkrabs.ravemap.data.local.db.ListenerConfigDao
import de.mkrabs.ravemap.data.remote.AddEventsResponse
import de.mkrabs.ravemap.data.remote.RaveMapBackendApi
import de.mkrabs.ravemap.domain.model.CapturedNotification
import de.mkrabs.ravemap.domain.repository.BackendApi
import de.mkrabs.ravemap.domain.repository.ListenerRepository
import de.mkrabs.ravemap.domain.repository.NotificationRepository
import de.mkrabs.ravemap.domain.usecase.AddListenerUseCase
import de.mkrabs.ravemap.domain.usecase.DeleteListenerUseCase
import de.mkrabs.ravemap.domain.usecase.GetListenersUseCase
import de.mkrabs.ravemap.domain.usecase.GetNotificationsUseCase
import de.mkrabs.ravemap.domain.usecase.ProcessNotificationUseCase
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class RaveMapApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(application: Application) {

    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            application,
            AppDatabase::class.java,
            "ravemap.db"
        ).build()
    }

    private val listenerConfigDao: ListenerConfigDao by lazy { database.listenerConfigDao() }
    private val capturedNotificationDao: CapturedNotificationDao by lazy { database.capturedNotificationDao() }

    val listenerRepository: ListenerRepository by lazy {
        de.mkrabs.ravemap.data.repository.ListenerRepositoryImpl(listenerConfigDao)
    }

    val notificationRepository: NotificationRepository by lazy {
        de.mkrabs.ravemap.data.repository.NotificationRepositoryImpl(capturedNotificationDao)
    }

    private val httpClient: HttpClient by lazy {
        HttpClient(OkHttp) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
        }
    }

    // For physical device via ADB reverse: http://localhost:8090
    // For emulator: http://10.0.2.2:8090
    // TODO: Make configurable via BuildConfig field or settings
    private val backendBaseUrl: String = "http://localhost:8090"

    val backendApi: BackendApi by lazy {
        RaveMapBackendApi(httpClient, backendBaseUrl)
    }

    val getListenersUseCase: GetListenersUseCase by lazy { GetListenersUseCase(listenerRepository) }
    val addListenerUseCase: AddListenerUseCase by lazy { AddListenerUseCase(listenerRepository) }
    val deleteListenerUseCase: DeleteListenerUseCase by lazy { DeleteListenerUseCase(listenerRepository) }
    val getNotificationsUseCase: GetNotificationsUseCase by lazy { GetNotificationsUseCase(notificationRepository) }
    val processNotificationUseCase: ProcessNotificationUseCase by lazy {
        ProcessNotificationUseCase(listenerRepository, notificationRepository, backendApi)
    }
}
