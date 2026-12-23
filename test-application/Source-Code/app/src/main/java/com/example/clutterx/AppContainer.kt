package com.example.clutterx

import android.content.Context
import com.example.clutterx.data.MediaStoreRepository
import com.example.clutterx.data.SharedPreferencesRepository
import com.example.clutterx.data.SharedPrefsCleanupHistoryRepository
import com.example.clutterx.domain.repository.CleanupHistoryRepository
import com.example.clutterx.domain.repository.MediaRepository
import com.example.clutterx.domain.repository.PreferencesRepository
import com.example.clutterx.domain.usecase.DeleteMediaUseCase
import com.example.clutterx.domain.usecase.ScanMediaUseCase
import com.example.clutterx.media.AndroidBlurCandidateDetector
import com.example.clutterx.media.AndroidMediaDeleter
import com.example.clutterx.media.MediaStoreScanner
import com.example.clutterx.media.SafFolderScanner
import com.example.clutterx.media.createAndroidDuplicateGrouper
import com.example.clutterx.util.DefaultDispatcherProvider
import com.example.clutterx.util.DispatcherProvider

/**
 * Simple manual service locator scoped to the application process.
 * Keeps construction explicit and testable without adding DI frameworks.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val dispatchers: DispatcherProvider = DefaultDispatcherProvider()

    val preferencesRepository: PreferencesRepository = SharedPreferencesRepository(appContext)
    val cleanupHistoryRepository: CleanupHistoryRepository =
        SharedPrefsCleanupHistoryRepository(appContext)

    private val scanner = MediaStoreScanner(appContext.contentResolver)
    private val safFolderScanner = SafFolderScanner(appContext.contentResolver)
    private val duplicateGrouper = createAndroidDuplicateGrouper(appContext.contentResolver)
    private val blurAnalyzer = AndroidBlurCandidateDetector(appContext.contentResolver)

    val mediaStoreRepository: MediaStoreRepository = MediaStoreRepository(
        scanner = scanner,
        safFolderScanner = safFolderScanner,
        duplicateGrouper = duplicateGrouper,
        blurAnalyzer = blurAnalyzer,
        preferencesRepository = preferencesRepository,
        dispatchers = dispatchers
    )
    val mediaRepository: MediaRepository = mediaStoreRepository

    val scanMediaUseCase: ScanMediaUseCase = ScanMediaUseCase(
        mediaRepository = mediaRepository,
        dispatchers = dispatchers
    )

    val mediaDeleter = AndroidMediaDeleter(
        contentResolver = appContext.contentResolver,
        dispatchers = dispatchers
    )
    val deleteMediaUseCase = DeleteMediaUseCase(gateway = mediaDeleter)
}

class ClutterXApplication : android.app.Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
