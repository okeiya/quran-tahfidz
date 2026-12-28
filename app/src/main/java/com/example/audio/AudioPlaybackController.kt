package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class PlaybackSourceType { NONE, QARI, RECORDING, COMPARE_QARI, COMPARE_USER }

data class PlaybackState(
    val sourceType: PlaybackSourceType = PlaybackSourceType.NONE,
    val isPlaying: Boolean = false,
    val isPreparing: Boolean = false,
    val currentSurah: Int = 0,
    val currentAyah: Int = 0,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val playbackSpeed: Float = 1.0f,
    val loopEnabled: Boolean = false,
    val errorMessage: String? = null
)

class AudioPlaybackController {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var isPrepared: Boolean = false
    private var hasCompleted: Boolean = false
    private var pendingSpeedApply: Boolean = false
    private var progressJob: Job? = null

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    fun setSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.75f, 1.5f)
        _state.update { it.copy(playbackSpeed = clamped) }
        val player = mediaPlayer ?: return
        if (!isPrepared || Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            pendingSpeedApply = true
            return
        }
        try {
            if (player.isPlaying) {
                player.playbackParams = PlaybackParams().setSpeed(clamped)
                pendingSpeedApply = false
            } else {
                // Avoid calling setPlaybackParams() while paused/prepared as it implicitly starts
                // the native player and triggers E/MediaPlayerNative: internal/external state mismatch
                pendingSpeedApply = true
            }
        } catch (_: Exception) {
            pendingSpeedApply = true
        }
    }

    fun toggleLoop() {
        val next = !_state.value.loopEnabled
        _state.update { it.copy(loopEnabled = next) }
        val player = mediaPlayer ?: return
        if (isPrepared) {
            try {
                player.isLooping = next
            } catch (_: Exception) {
            }
        }
    }

    fun playQari(
        source: String,
        surahNumber: Int,
        ayahNumber: Int,
        onCompleted: (() -> Unit)? = null
    ) {
        startPlayback(
            source = source,
            type = PlaybackSourceType.QARI,
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            onCompleted = onCompleted
        )
    }

    fun playRecording(
        filePath: String,
        surahNumber: Int,
        ayahNumber: Int,
        onCompleted: (() -> Unit)? = null
    ) {
        startPlayback(
            source = filePath,
            type = PlaybackSourceType.RECORDING,
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            onCompleted = onCompleted
        )
    }

    fun playCompareAB(
        qariSource: String,
        userRecordingPath: String,
        surahNumber: Int,
        ayahNumber: Int
    ) {
        startPlayback(
            source = qariSource,
            type = PlaybackSourceType.COMPARE_QARI,
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            loopOverride = false
        ) {
            startPlayback(
                source = userRecordingPath,
                type = PlaybackSourceType.COMPARE_USER,
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                loopOverride = false
            )
        }
    }

    fun togglePlayPause() {
        val player = mediaPlayer ?: return
        if (!isPrepared) return
        try {
            if (player.isPlaying) {
                player.pause()
                progressJob?.cancel()
                _state.update { it.copy(isPlaying = false) }
            } else {
                if (hasCompleted) {
                    player.seekTo(0)
                    hasCompleted = false
                }
                player.start()
                applyPendingSpeedIfNeeded(player)
                _state.update { it.copy(isPlaying = true) }
                startProgressTicker()
            }
        } catch (_: Exception) {
            stop()
        }
    }

    fun seekTo(positionMs: Int) {
        val player = mediaPlayer ?: return
        if (!isPrepared) return
        try {
            val target = positionMs.coerceAtLeast(0)
            player.seekTo(target)
            hasCompleted = false
            _state.update { it.copy(positionMs = target) }
        } catch (_: Exception) {
        }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun stop() {
        progressJob?.cancel()
        progressJob = null
        val oldPlayer = mediaPlayer
        val wasPrepared = isPrepared
        mediaPlayer = null
        isPrepared = false
        hasCompleted = false
        pendingSpeedApply = false

        if (oldPlayer != null) {
            releasePlayerSafely(oldPlayer, wasPrepared)
        }
        _state.update {
            PlaybackState(
                playbackSpeed = it.playbackSpeed,
                loopEnabled = it.loopEnabled
            )
        }
    }

    private fun releasePlayerSafely(player: MediaPlayer, wasPrepared: Boolean) {
        try {
            player.setOnPreparedListener(null)
            player.setOnCompletionListener(null)
            player.setOnErrorListener(null)
        } catch (_: Exception) {
        }
        if (wasPrepared) {
            try {
                if (player.isPlaying) {
                    player.stop()
                }
            } catch (_: Exception) {
            }
        }
        try {
            player.reset()
        } catch (_: Exception) {
        }
        try {
            player.release()
        } catch (_: Exception) {
        }
    }

    private fun applyPendingSpeedIfNeeded(player: MediaPlayer) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return
        val desired = _state.value.playbackSpeed
        if (pendingSpeedApply || desired != 1.0f) {
            try {
                if (player.isPlaying) {
                    player.playbackParams = PlaybackParams().setSpeed(desired)
                    pendingSpeedApply = false
                }
            } catch (_: Exception) {
                pendingSpeedApply = false
            }
        }
    }

    private fun startPlayback(
        source: String,
        type: PlaybackSourceType,
        surahNumber: Int,
        ayahNumber: Int,
        loopOverride: Boolean? = null,
        onCompleted: (() -> Unit)? = null
    ) {
        stop()
        val shouldLoop = (loopOverride ?: _state.value.loopEnabled) && onCompleted == null
        pendingSpeedApply = _state.value.playbackSpeed != 1.0f
        _state.update {
            it.copy(
                sourceType = type,
                isPreparing = true,
                isPlaying = false,
                currentSurah = surahNumber,
                currentAyah = ayahNumber,
                positionMs = 0,
                durationMs = 0,
                errorMessage = null
            )
        }

        val player = MediaPlayer()
        mediaPlayer = player

        player.setAudioAttributes(
            AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .build()
        )
        player.isLooping = shouldLoop

        player.setOnPreparedListener { mp ->
            if (mp !== mediaPlayer) return@setOnPreparedListener
            isPrepared = true
            hasCompleted = false
            val duration = try {
                mp.duration.coerceAtLeast(0)
            } catch (_: Exception) {
                0
            }
            try {
                // Always start() BEFORE applying PlaybackParams to prevent
                // MediaPlayerNative internal/external state mismatch errors
                mp.start()
                applyPendingSpeedIfNeeded(mp)
                _state.update {
                    it.copy(
                        isPreparing = false,
                        isPlaying = true,
                        durationMs = duration,
                        errorMessage = null
                    )
                }
                startProgressTicker()
            } catch (e: Exception) {
                stop()
                _state.update {
                    it.copy(errorMessage = e.localizedMessage ?: "Gagal memutar audio")
                }
            }
        }

        player.setOnCompletionListener { mp ->
            if (mp !== mediaPlayer) return@setOnCompletionListener
            if (onCompleted != null) {
                // Dispatch asynchronously so the native completion callback returns
                // cleanly before releasing/replacing the MediaPlayer instance
                scope.launch {
                    if (mp === mediaPlayer) {
                        onCompleted()
                    }
                }
            } else if (!shouldLoop) {
                hasCompleted = true
                progressJob?.cancel()
                _state.update {
                    it.copy(isPlaying = false, positionMs = it.durationMs)
                }
            }
        }

        player.setOnErrorListener { mp, _, _ ->
            if (mp !== mediaPlayer) return@setOnErrorListener true
            isPrepared = false
            progressJob?.cancel()
            _state.update {
                it.copy(
                    isPreparing = false,
                    isPlaying = false,
                    errorMessage = "Audio belum dapat diputar. Periksa koneksi atau unduh audio qari."
                )
            }
            true
        }

        try {
            player.setDataSource(source)
            player.prepareAsync()
        } catch (e: Exception) {
            stop()
            _state.update {
                it.copy(errorMessage = e.localizedMessage ?: "Gagal membuka audio")
            }
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val player = mediaPlayer ?: break
                if (!isPrepared) break
                try {
                    if (player.isPlaying) {
                        _state.update {
                            it.copy(
                                positionMs = player.currentPosition.coerceAtLeast(0),
                                durationMs = player.duration.coerceAtLeast(it.durationMs)
                            )
                        }
                    }
                } catch (_: Exception) {
                    break
                }
                delay(120L)
            }
        }
    }
}
