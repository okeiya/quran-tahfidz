package com.example.audio

import android.content.Context
import android.media.MediaRecorder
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
import java.io.File

data class RecordingState(
    val isRecording: Boolean = false,
    val elapsedMs: Long = 0L,
    val currentFilePath: String? = null,
    val amplitudes: List<Float> = List(28) { 0.12f },
    val errorMessage: String? = null
)

class VoiceRecorderController(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var recorder: MediaRecorder? = null
    private var tickerJob: Job? = null
    private var startMillis: Long = 0L

    private val _state = MutableStateFlow(RecordingState())
    val state: StateFlow<RecordingState> = _state.asStateFlow()

    fun recordingsDir(): File = File(appContext.filesDir, "recordings").apply {
        if (!exists()) mkdirs()
    }

    fun startRecording(surahNumber: Int, ayahNumber: Int): Boolean {
        stopRecording()
        val outputFile = File(
            recordingsDir(),
            "rec_${surahNumber}_${ayahNumber}_${System.currentTimeMillis()}.m4a"
        )

        val newRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(appContext)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

        return try {
            newRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(96_000)
                setAudioSamplingRate(44_100)
                setOutputFile(outputFile.absolutePath)
                prepare()
                start()
            }
            recorder = newRecorder
            startMillis = System.currentTimeMillis()
            _state.value = RecordingState(
                isRecording = true,
                elapsedMs = 0L,
                currentFilePath = outputFile.absolutePath,
                amplitudes = List(28) { 0.1f }
            )
            startTicker()
            true
        } catch (e: Exception) {
            try {
                newRecorder.release()
            } catch (_: Exception) {
            }
            if (outputFile.exists()) outputFile.delete()
            _state.update {
                it.copy(
                    isRecording = false,
                    errorMessage = "Tidak dapat memulai rekaman mikrofon: ${e.localizedMessage ?: "cek izin"}"
                )
            }
            false
        }
    }

    fun stopRecording(): Pair<String?, Long> {
        tickerJob?.cancel()
        tickerJob = null
        val path = _state.value.currentFilePath
        val duration = if (_state.value.isRecording) {
            (System.currentTimeMillis() - startMillis).coerceAtLeast(0L)
        } else {
            _state.value.elapsedMs
        }
        try {
            recorder?.stop()
        } catch (_: Exception) {
            // Very short recordings may throw on stop
        }
        try {
            recorder?.release()
        } catch (_: Exception) {
        }
        recorder = null

        val validPath = path?.takeIf { File(it).exists() && File(it).length() > 512L }
        _state.update {
            it.copy(
                isRecording = false,
                elapsedMs = duration,
                currentFilePath = validPath
            )
        }
        return validPath to duration
    }

    fun clearCurrentRecording() {
        stopRecording()
        _state.value = RecordingState()
    }

    fun setExistingRecording(path: String?, durationMs: Long) {
        _state.value = RecordingState(
            isRecording = false,
            elapsedMs = durationMs,
            currentFilePath = path
        )
    }

    fun release() {
        stopRecording()
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (isActive) {
                val amp = try {
                    recorder?.maxAmplitude ?: 0
                } catch (_: Exception) {
                    0
                }
                val normalized = (amp / 22000f).coerceIn(0.08f, 1.0f)
                val elapsed = (System.currentTimeMillis() - startMillis).coerceAtLeast(0L)
                _state.update { current ->
                    val nextBars = current.amplitudes.drop(1) + normalized
                    current.copy(elapsedMs = elapsed, amplitudes = nextBars)
                }
                delay(110L)
            }
        }
    }
}
