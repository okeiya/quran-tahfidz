package com.example

import android.app.Application
import com.example.audio.AudioPlaybackController
import com.example.audio.VoiceRecorderController
import com.example.data.QuranRepository
import com.example.data.audio.ReciterDownloadManager
import com.example.data.cloud.CloudSyncRepository
import com.example.data.local.MurattalDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.AlQuranApiClient
import com.example.reminder.DailyReminderScheduler

class AppContainer(application: Application) {
    val database: MurattalDatabase by lazy { MurattalDatabase.getInstance(application) }
    val preferences: UserPreferencesRepository by lazy { UserPreferencesRepository(application) }
    val quranRepository: QuranRepository by lazy {
        QuranRepository(
            api = AlQuranApiClient.service,
            ayahDao = database.ayahDao(),
            bookmarkDao = database.bookmarkDao(),
            hafalanDao = database.hafalanDao(),
            evaluationDao = database.evaluationDao(),
            downloadDao = database.downloadDao()
        )
    }
    val downloadManager: ReciterDownloadManager by lazy {
        ReciterDownloadManager(application, database.downloadDao())
    }
    val audioPlayer: AudioPlaybackController by lazy { AudioPlaybackController() }
    val voiceRecorder: VoiceRecorderController by lazy { VoiceRecorderController(application) }
    val cloudSyncRepository: CloudSyncRepository by lazy {
        CloudSyncRepository(
            context = application,
            bookmarkDao = database.bookmarkDao(),
            hafalanDao = database.hafalanDao(),
            evaluationDao = database.evaluationDao()
        )
    }
}

class MurattalApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        DailyReminderScheduler.ensureChannel(this)
    }
}
