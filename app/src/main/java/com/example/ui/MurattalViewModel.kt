package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.MurattalApplication
import com.example.audio.PlaybackState
import com.example.audio.RecordingState
import com.example.data.audio.DownloadProgress
import com.example.data.local.AyahEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadedSurahEntity
import com.example.data.local.HafalanTargetEntity
import com.example.data.local.RecitationEvaluationEntity
import com.example.data.model.QuranCatalog
import com.example.data.preferences.UserSettings
import com.example.reminder.DailyReminderScheduler
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface SurahLoadState {
    data object Loading : SurahLoadState
    data class Success(val ayahs: List<AyahEntity>) : SurahLoadState
    data class Error(val message: String) : SurahLoadState
}

data class CloudAccountState(
    val user: FirebaseUser? = null,
    val isSyncing: Boolean = false,
    val errorMessage: String? = null
)

class MurattalViewModel(application: Application) : AndroidViewModel(application) {
    private val container = (application as MurattalApplication).container
    private val repository = container.quranRepository
    private val preferences = container.preferences
    private val downloadManager = container.downloadManager
    private val cloudSync = container.cloudSyncRepository
    val audioPlayer = container.audioPlayer
    val voiceRecorder = container.voiceRecorder

    private val auth: FirebaseAuth = Firebase.auth
    private val _cloudState = MutableStateFlow(CloudAccountState(user = auth.currentUser))
    val cloudState: StateFlow<CloudAccountState> = _cloudState.asStateFlow()

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        _cloudState.value = _cloudState.value.copy(user = firebaseAuth.currentUser)
    }

    init {
        auth.addAuthStateListener(authListener)
    }

    val settings: StateFlow<UserSettings> = preferences.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val targets: StateFlow<List<HafalanTargetEntity>> = repository.targets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allEvaluations: StateFlow<List<RecitationEvaluationEntity>> = repository.allEvaluations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloads: StateFlow<List<DownloadedSurahEntity>> = repository.downloads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeDownloads: StateFlow<Map<String, DownloadProgress>> = downloadManager.activeDownloads

    val playbackState: StateFlow<PlaybackState> = audioPlayer.state
    val recordingState: StateFlow<RecordingState> = voiceRecorder.state

    private val _surahLoadState = MutableStateFlow<Map<Int, SurahLoadState>>(emptyMap())
    val surahLoadState: StateFlow<Map<Int, SurahLoadState>> = _surahLoadState.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    fun emitMessage(message: String) {
        _events.tryEmit(message)
    }

    fun loadSurah(surahNumber: Int, forceRefresh: Boolean = false) {
        val current = _surahLoadState.value[surahNumber]
        if (!forceRefresh && current is SurahLoadState.Success && current.ayahs.isNotEmpty()) {
            return
        }
        viewModelScope.launch {
            _surahLoadState.value = _surahLoadState.value + (surahNumber to SurahLoadState.Loading)
            val result = repository.ensureSurahLoaded(surahNumber, forceRefresh)
            result.fold(
                onSuccess = { ayahs ->
                    _surahLoadState.value = _surahLoadState.value + (surahNumber to SurahLoadState.Success(ayahs))
                },
                onFailure = { error ->
                    _surahLoadState.value = _surahLoadState.value + (
                        surahNumber to SurahLoadState.Error(
                            error.localizedMessage ?: "Gagal memuat ayat. Pastikan koneksi internet tersedia."
                        )
                    )
                }
            )
        }
    }

    fun setShowTranslation(show: Boolean) {
        viewModelScope.launch { preferences.setShowTranslation(show) }
    }

    fun setArabicFontSize(sizeSp: Int) {
        viewModelScope.launch { preferences.setArabicFontSize(sizeSp) }
    }

    fun setActiveReciter(reciterId: String) {
        viewModelScope.launch {
            preferences.setActiveReciter(reciterId)
            val reciter = QuranCatalog.reciterById(reciterId)
            emitMessage("Qari aktif: ${reciter.name}")
        }
    }

    fun toggleBookmark(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            val added = repository.toggleBookmark(surahNumber, ayahNumber)
            val surah = QuranCatalog.surahByNumber(surahNumber)
            if (added) {
                emitMessage("Ditandai: QS. ${surah.nameLatin} ayat $ayahNumber")
            } else {
                emitMessage("Penanda dihapus")
                cloudSync.deleteBookmarkRemote("bm_${surahNumber}_${ayahNumber}")
            }
        }
    }

    fun deleteBookmark(id: String) {
        viewModelScope.launch {
            repository.deleteBookmark(id)
            cloudSync.deleteBookmarkRemote(id)
            emitMessage("Penanda dihapus")
        }
    }

    fun createHafalanTarget(
        surahNumber: Int,
        startAyah: Int,
        endAyah: Int,
        durationDays: Int,
        reminderHour: Int,
        reminderMinute: Int,
        reminderEnabled: Boolean,
        onCreated: ((String) -> Unit)? = null
    ) {
        val surah = QuranCatalog.surahByNumber(surahNumber)
        val safeStart = startAyah.coerceIn(1, surah.ayahCount)
        val safeEnd = endAyah.coerceIn(safeStart, surah.ayahCount)
        val safeDuration = durationDays.coerceIn(1, 3650)
        val now = System.currentTimeMillis()
        val due = now + safeDuration * 86_400_000L

        val target = HafalanTargetEntity(
            id = "tgt_${UUID.randomUUID().toString().replace("-", "").take(12)}",
            surahNumber = surahNumber,
            surahName = surah.nameLatin,
            startAyah = safeStart,
            endAyah = safeEnd,
            durationDays = safeDuration,
            startDateMillis = now,
            dueDateMillis = due,
            reminderHour = reminderHour.coerceIn(0, 23),
            reminderMinute = reminderMinute.coerceIn(0, 59),
            reminderEnabled = reminderEnabled,
            passedAyahsCsv = "",
            completed = false,
            createdAtMillis = now,
            updatedAtMillis = now
        )

        viewModelScope.launch {
            repository.saveTarget(target)
            if (reminderEnabled) {
                preferences.setGlobalReminder(true, reminderHour, reminderMinute)
                DailyReminderScheduler.scheduleDailyReminder(
                    context = getApplication(),
                    hour = reminderHour,
                    minute = reminderMinute,
                    title = "Waktunya Hafalan ${surah.nameLatin}",
                    body = "Target ayat $safeStart–$safeEnd (${target.dailyPace} ayat/hari)."
                )
            }
            emitMessage("Target hafalan ${surah.nameLatin} ($safeStart–$safeEnd) dibuat")
            loadSurah(surahNumber)
            onCreated?.invoke(target.id)
        }
    }

    fun updateTargetReminder(target: HafalanTargetEntity, enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.saveTarget(
                target.copy(
                    reminderEnabled = enabled,
                    reminderHour = hour,
                    reminderMinute = minute
                )
            )
            if (enabled) {
                preferences.setGlobalReminder(true, hour, minute)
                DailyReminderScheduler.scheduleDailyReminder(
                    context = getApplication(),
                    hour = hour,
                    minute = minute,
                    title = "Waktunya Hafalan ${target.surahName}",
                    body = "Lanjutkan ayat ${target.startAyah}–${target.endAyah}."
                )
                emitMessage("Pengingat harian diperbarui")
            } else {
                emitMessage("Pengingat target dinonaktifkan")
            }
        }
    }

    fun deleteTarget(targetId: String) {
        viewModelScope.launch {
            repository.deleteTarget(targetId)
            cloudSync.deleteTargetRemote(targetId)
            emitMessage("Target hafalan dihapus")
        }
    }

    fun toggleGlobalReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            preferences.setGlobalReminder(enabled, hour, minute)
            if (enabled) {
                DailyReminderScheduler.scheduleDailyReminder(getApplication(), hour, minute)
                emitMessage(
                    "Pengingat harian aktif pukul %02d:%02d".format(hour, minute)
                )
            } else {
                DailyReminderScheduler.cancelDailyReminder(getApplication())
                emitMessage("Pengingat harian dinonaktifkan")
            }
        }
    }

    fun sendTestReminder() {
        DailyReminderScheduler.triggerTestNotification(
            context = getApplication(),
            title = "Pengingat Murattal",
            body = "Notifikasi pengingat hafalan harian Anda siap digunakan."
        )
        emitMessage("Notifikasi uji coba dikirim")
    }

    fun playQariAyah(
        surahNumber: Int,
        ayahNumber: Int,
        autoAdvanceTo: Int? = null,
        endAyahLimit: Int? = null
    ) {
        val reciterId = settings.value.activeReciterId
        val source = downloadManager.resolveAudioSource(reciterId, surahNumber, ayahNumber)
        audioPlayer.playQari(source, surahNumber, ayahNumber) {
            if (autoAdvanceTo != null && !audioPlayer.state.value.loopEnabled) {
                val maxAyah = endAyahLimit ?: QuranCatalog.surahByNumber(surahNumber).ayahCount
                if (autoAdvanceTo <= maxAyah) {
                    playQariAyah(surahNumber, autoAdvanceTo, autoAdvanceTo + 1, endAyahLimit)
                }
            }
        }
    }

    fun playCompareAB(surahNumber: Int, ayahNumber: Int, recordingPath: String) {
        val reciterId = settings.value.activeReciterId
        val qariSource = downloadManager.resolveAudioSource(reciterId, surahNumber, ayahNumber)
        audioPlayer.playCompareAB(qariSource, recordingPath, surahNumber, ayahNumber)
    }

    fun isAyahDownloaded(reciterId: String, surahNumber: Int, ayahNumber: Int): Boolean =
        downloadManager.isAyahDownloaded(reciterId, surahNumber, ayahNumber)

    fun downloadSurahAudio(reciterId: String, surahNumber: Int) {
        viewModelScope.launch {
            val surah = QuranCatalog.surahByNumber(surahNumber)
            emitMessage("Mengunduh audio ${surah.nameLatin}…")
            val result = downloadManager.downloadSurahAudio(reciterId, surahNumber)
            result.fold(
                onSuccess = {
                    emitMessage("Audio ${surah.nameLatin} siap diputar luring")
                },
                onFailure = { error ->
                    emitMessage(error.localizedMessage ?: "Gagal mengunduh audio")
                }
            )
        }
    }

    fun deleteSurahAudio(reciterId: String, surahNumber: Int) {
        viewModelScope.launch {
            val surah = QuranCatalog.surahByNumber(surahNumber)
            downloadManager.deleteSurahAudio(reciterId, surahNumber)
            emitMessage("Audio ${surah.nameLatin} dihapus dari perangkat")
        }
    }

    fun deleteAllAudio() {
        viewModelScope.launch {
            downloadManager.deleteAllAudio()
            emitMessage("Semua audio murottal luring telah dihapus")
        }
    }

    fun dismissFailedDownload(reciterId: String, surahNumber: Int) {
        downloadManager.dismissFailedDownload(reciterId, surahNumber)
    }

    fun saveSelfEvaluation(
        targetId: String,
        surahNumber: Int,
        ayahNumber: Int,
        recordingPath: String,
        durationMs: Long,
        accuracyLetters: Boolean,
        accuracyMad: Boolean,
        accuracyFluency: Boolean,
        status: String,
        note: String,
        markWholeTarget: Boolean = false,
        onSaved: (() -> Unit)? = null
    ) {
        val surah = QuranCatalog.surahByNumber(surahNumber)
        val now = System.currentTimeMillis()
        val eval = RecitationEvaluationEntity(
            id = "eval_${UUID.randomUUID().toString().replace("-", "").take(12)}",
            targetId = targetId,
            surahNumber = surahNumber,
            surahName = surah.nameLatin,
            ayahNumber = ayahNumber,
            reciterId = settings.value.activeReciterId,
            recordingPath = recordingPath,
            accuracyLetters = accuracyLetters,
            accuracyMad = accuracyMad,
            accuracyFluency = accuracyFluency,
            status = status,
            note = note.trim().take(500),
            durationMs = durationMs.coerceAtLeast(0L),
            createdAtMillis = now,
            updatedAtMillis = now
        )
        viewModelScope.launch {
            repository.saveEvaluationAndUpdateTarget(eval, markWholeTarget = markWholeTarget)
            val statusLabel = when (status) {
                "LULUS" -> "Tepat / Lulus"
                "MUROJAAH" -> "Perlu Murojaah"
                else -> "Ulangi"
            }
            if (markWholeTarget) {
                emitMessage("Hasil cek hafalan ${surah.nameLatin} disimpan: $statusLabel")
            } else {
                emitMessage("Evaluasi ayat $ayahNumber disimpan: $statusLabel")
            }
            onSaved?.invoke()
        }
    }

    fun syncCloudNow() {
        if (_cloudState.value.user == null) {
            emitMessage("Tautkan Akun Google terlebih dahulu untuk sinkronisasi.")
            return
        }
        viewModelScope.launch {
            _cloudState.value = _cloudState.value.copy(isSyncing = true, errorMessage = null)
            val result = cloudSync.syncAll()
            result.fold(
                onSuccess = { summary ->
                    preferences.setLastSyncMillis(summary.syncedAtMillis)
                    _cloudState.value = _cloudState.value.copy(isSyncing = false, errorMessage = null)
                    emitMessage(
                        "Sinkron selesai (${summary.uploadedCount} diunggah, ${summary.downloadedCount} diunduh)"
                    )
                },
                onFailure = { err ->
                    val message = err.localizedMessage ?: "Sinkronisasi gagal"
                    _cloudState.value = _cloudState.value.copy(isSyncing = false, errorMessage = message)
                    emitMessage("Gagal sinkronisasi: $message")
                }
            )
        }
    }

    fun clearCloudError() {
        _cloudState.value = _cloudState.value.copy(errorMessage = null)
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authListener)
        audioPlayer.stop()
        voiceRecorder.release()
    }
}
