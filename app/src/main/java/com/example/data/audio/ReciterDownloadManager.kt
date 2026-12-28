package com.example.data.audio

import android.content.Context
import com.example.data.local.DownloadDao
import com.example.data.local.DownloadedSurahEntity
import com.example.data.model.QuranCatalog
import com.example.data.remote.AlQuranApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.io.IOException

data class DownloadProgress(
    val reciterId: String,
    val surahNumber: Int,
    val currentAyah: Int,
    val totalAyahs: Int,
    val isFailed: Boolean = false,
    val errorMessage: String? = null
) {
    val fraction: Float
        get() = (currentAyah.toFloat() / totalAyahs.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
}

class ReciterDownloadManager(
    context: Context,
    private val downloadDao: DownloadDao
) {
    private val appContext = context.applicationContext
    private val client = AlQuranApiClient.okHttpClient

    private val _activeDownloads = MutableStateFlow<Map<String, DownloadProgress>>(emptyMap())
    val activeDownloads: StateFlow<Map<String, DownloadProgress>> = _activeDownloads.asStateFlow()

    fun keyFor(reciterId: String, surahNumber: Int): String = "${reciterId}_$surahNumber"

    fun audioDirFor(reciterId: String, surahNumber: Int): File =
        File(appContext.filesDir, "audio/$reciterId/$surahNumber")

    fun localAyahFile(reciterId: String, surahNumber: Int, ayahNumber: Int): File =
        File(audioDirFor(reciterId, surahNumber), "$ayahNumber.mp3")

    fun resolveAudioSource(reciterId: String, surahNumber: Int, ayahNumber: Int): String {
        val local = localAyahFile(reciterId, surahNumber, ayahNumber)
        return if (local.exists() && local.length() > 1024L) {
            local.absolutePath
        } else {
            val globalAyah = QuranCatalog.globalAyahNumber(surahNumber, ayahNumber)
            QuranCatalog.audioUrlForAyah(reciterId, globalAyah)
        }
    }

    fun isAyahDownloaded(reciterId: String, surahNumber: Int, ayahNumber: Int): Boolean {
        val local = localAyahFile(reciterId, surahNumber, ayahNumber)
        return local.exists() && local.length() > 1024L
    }

    suspend fun downloadSurahAudio(reciterId: String, surahNumber: Int): Result<Unit> =
        withContext(Dispatchers.IO) {
            val key = keyFor(reciterId, surahNumber)
            val surah = QuranCatalog.surahByNumber(surahNumber)
            val dir = audioDirFor(reciterId, surahNumber)
            if (!dir.exists()) dir.mkdirs()

            _activeDownloads.update {
                it + (key to DownloadProgress(reciterId, surahNumber, 0, surah.ayahCount))
            }

            try {
                var totalBytes = 0L
                for (ayahInSurah in 1..surah.ayahCount) {
                    val outFile = localAyahFile(reciterId, surahNumber, ayahInSurah)
                    if (!outFile.exists() || outFile.length() <= 1024L) {
                        val globalNumber = QuranCatalog.globalAyahNumber(surahNumber, ayahInSurah)
                        val url = QuranCatalog.audioUrlForAyah(reciterId, globalNumber)
                        downloadFile(url, outFile)
                    }
                    totalBytes += outFile.length()
                    _activeDownloads.update {
                        it + (key to DownloadProgress(reciterId, surahNumber, ayahInSurah, surah.ayahCount))
                    }
                }

                downloadDao.upsertDownload(
                    DownloadedSurahEntity(
                        reciterId = reciterId,
                        surahNumber = surahNumber,
                        ayahCount = surah.ayahCount,
                        totalBytes = totalBytes
                    )
                )
                _activeDownloads.update { it - key }
                Result.success(Unit)
            } catch (e: Exception) {
                _activeDownloads.update {
                    it + (
                        key to DownloadProgress(
                            reciterId = reciterId,
                            surahNumber = surahNumber,
                            currentAyah = 0,
                            totalAyahs = surah.ayahCount,
                            isFailed = true,
                            errorMessage = e.localizedMessage ?: "Gagal mengunduh audio"
                        )
                    )
                }
                Result.failure(e)
            }
        }

    fun dismissFailedDownload(reciterId: String, surahNumber: Int) {
        _activeDownloads.update { it - keyFor(reciterId, surahNumber) }
    }

    suspend fun deleteSurahAudio(reciterId: String, surahNumber: Int) = withContext(Dispatchers.IO) {
        val dir = audioDirFor(reciterId, surahNumber)
        if (dir.exists()) {
            dir.deleteRecursively()
        }
        downloadDao.deleteDownload(reciterId, surahNumber)
    }

    suspend fun deleteAllAudio() = withContext(Dispatchers.IO) {
        val rootDir = File(appContext.filesDir, "audio")
        if (rootDir.exists()) {
            rootDir.deleteRecursively()
        }
        downloadDao.deleteAllDownloads()
    }

    private fun downloadFile(url: String, destination: File) {
        val tempFile = File(destination.parentFile, "${destination.name}.part")
        val request = Request.Builder().url(url).build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Gagal mengunduh (${response.code})")
            }
            val body = response.body ?: throw IOException("Respons kosong")
            tempFile.outputStream().use { out ->
                body.byteStream().copyTo(out)
            }
            if (tempFile.length() <= 1024L) {
                tempFile.delete()
                throw IOException("File audio tidak lengkap")
            }
            if (destination.exists()) destination.delete()
            if (!tempFile.renameTo(destination)) {
                tempFile.copyTo(destination, overwrite = true)
                tempFile.delete()
            }
        }
    }
}
