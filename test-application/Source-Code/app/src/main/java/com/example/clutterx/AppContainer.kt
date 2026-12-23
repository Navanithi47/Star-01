package com.example.clutterx

import android.content.Context
import com.example.clutterx.data.MediaStoreRepository
import com.example.clutterx.domain.repository.MediaRepository
import com.example.clutterx.domain.usecase.ScanMediaUseCase
import com.example.clutterx.media.MediaStoreScanner
import com.example.clutterx.util.DefaultDispatcherProvider
import com.example.clutterx.util.DispatcherProvider

/**
 * Simple manual service locator scoped to the application process.
 * Keeps construction explicit and testable without adding DI frameworks.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val dispatchers: DispatcherProvider = DefaultDispatcherProvider()

    private val scanner: MediaStoreScanner = MediaStoreScanner(appContext.contentResolver)
    val mediaRepository: MediaRepository = MediaStoreRepository(
        scanner = scanner,
        dispatchers = dispatchers
    )
    val scanMediaUseCase: ScanMediaUseCase = ScanMediaUseCase(
        mediaRepository = mediaRepository,
        dispatchers = dispatchers
    )
}

class ClutterXApplication : android.app.Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
