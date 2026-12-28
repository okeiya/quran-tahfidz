package com.example.data

import com.example.data.local.AyahDao
import com.example.data.local.AyahEntity
import com.example.data.local.BookmarkDao
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadDao
import com.example.data.local.DownloadedSurahEntity
import com.example.data.local.EvaluationDao
import com.example.data.local.HafalanDao
import com.example.data.local.HafalanTargetEntity
import com.example.data.local.RecitationEvaluationEntity
import com.example.data.model.QuranCatalog
import com.example.data.remote.AlQuranApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class QuranRepository(
    private val api: AlQuranApiService,
    private val ayahDao: AyahDao,
    private val bookmarkDao: BookmarkDao,
    private val hafalanDao: HafalanDao,
    private val evaluationDao: EvaluationDao,
    private val downloadDao: DownloadDao
) {
    val bookmarks: Flow<List<BookmarkEntity>> = bookmarkDao.observeBookmarks()
    val targets: Flow<List<HafalanTargetEntity>> = hafalanDao.observeTargets()
    val allEvaluations: Flow<List<RecitationEvaluationEntity>> = evaluationDao.observeAllEvaluations()
    val downloads: Flow<List<DownloadedSurahEntity>> = downloadDao.observeDownloads()

    fun observeSurahAyahs(surahNumber: Int): Flow<List<AyahEntity>> =
        ayahDao.observeSurahAyahs(surahNumber)

    fun observeEvaluationsForAyah(surahNumber: Int, ayahNumber: Int): Flow<List<RecitationEvaluationEntity>> =
        evaluationDao.observeEvaluationsForAyah(surahNumber, ayahNumber)

    suspend fun ensureSurahLoaded(surahNumber: Int, forceRefresh: Boolean = false): Result<List<AyahEntity>> =
        withContext(Dispatchers.IO) {
            val cached = ayahDao.getSurahAyahs(surahNumber)
            val expectedCount = QuranCatalog.surahByNumber(surahNumber).ayahCount
            val hasTajweed = cached.isNotEmpty() && cached.all { it.textTajweed.isNotBlank() }
            if (!forceRefresh && cached.size >= expectedCount && hasTajweed) {
                return@withContext Result.success(
                    cached.map { sanitizeCachedAyah(it) }
                )
            }
            try {
                val response = api.getSurahWithIndonesian(surahNumber)
                val editions = response.data
                if (editions.size < 2) {
                    return@withContext if (cached.isNotEmpty()) {
                        Result.success(cached.map { sanitizeCachedAyah(it) })
                    } else {
                        Result.failure(IllegalStateException("Data ayat tidak lengkap dari server."))
                    }
                }
                val arabicEdition = editions.first()
                val indonesianEdition = editions[1]
                val tajweedEdition = editions.getOrNull(2)
                val entities = arabicEdition.ayahs.mapIndexed { idx, ayahDto ->
                    val translation = indonesianEdition.ayahs.getOrNull(idx)?.text.orEmpty()
                    val rawTajweed = tajweedEdition?.ayahs?.getOrNull(idx)?.text.orEmpty()
                    AyahEntity(
                        surahNumber = surahNumber,
                        ayahNumber = ayahDto.numberInSurah,
                        globalAyahNumber = ayahDto.number,
                        textUthmani = QuranCatalog.stripLeadingBismillahPlain(
                            surahNumber,
                            ayahDto.numberInSurah,
                            ayahDto.text
                        ),
                        translationId = translation.trim(),
                        textTajweed = QuranCatalog.stripLeadingBismillahTajweed(
                            surahNumber,
                            ayahDto.numberInSurah,
                            rawTajweed
                        ),
                        juz = ayahDto.juz,
                        page = ayahDto.page
                    )
                }
                ayahDao.insertAyahs(entities)
                Result.success(entities)
            } catch (e: Exception) {
                if (cached.isNotEmpty()) {
                    Result.success(cached.map { sanitizeCachedAyah(it) })
                } else {
                    Result.failure(e)
                }
            }
        }

    private fun sanitizeCachedAyah(entity: AyahEntity): AyahEntity {
        if (entity.surahNumber == 1 || entity.surahNumber == 9 || entity.ayahNumber != 1) {
            return entity
        }
        return entity.copy(
            textUthmani = QuranCatalog.stripLeadingBismillahPlain(
                entity.surahNumber,
                entity.ayahNumber,
                entity.textUthmani
            ),
            textTajweed = QuranCatalog.stripLeadingBismillahTajweed(
                entity.surahNumber,
                entity.ayahNumber,
                entity.textTajweed
            )
        )
    }

    suspend fun getAyah(surahNumber: Int, ayahNumber: Int): AyahEntity? =
        withContext(Dispatchers.IO) { ayahDao.getAyah(surahNumber, ayahNumber) }

    suspend fun toggleBookmark(surahNumber: Int, ayahNumber: Int, label: String = "Penanda ayat"): Boolean {
        val id = "bm_${surahNumber}_${ayahNumber}"
        val existing = bookmarkDao.getAllBookmarks().firstOrNull { it.id == id }
        return if (existing != null) {
            bookmarkDao.deleteBookmarkById(id)
            false
        } else {
            val surah = QuranCatalog.surahByNumber(surahNumber)
            val now = System.currentTimeMillis()
            bookmarkDao.upsertBookmark(
                BookmarkEntity(
                    id = id,
                    surahNumber = surahNumber,
                    surahName = surah.nameLatin,
                    ayahNumber = ayahNumber,
                    label = label.ifBlank { "QS. ${surah.nameLatin}: $ayahNumber" },
                    isLastRead = false,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
            true
        }
    }

    suspend fun deleteBookmark(id: String) {
        bookmarkDao.deleteBookmarkById(id)
    }

    suspend fun saveTarget(target: HafalanTargetEntity) {
        hafalanDao.upsertTarget(target.copy(updatedAtMillis = System.currentTimeMillis()))
    }

    suspend fun deleteTarget(id: String) {
        hafalanDao.deleteTargetById(id)
    }

    suspend fun saveEvaluationAndUpdateTarget(
        evaluation: RecitationEvaluationEntity,
        markWholeTarget: Boolean = false
    ) {
        evaluationDao.upsertEvaluation(evaluation)
        if (evaluation.targetId.isNotBlank()) {
            val target = hafalanDao.getTargetById(evaluation.targetId) ?: return
            if (markWholeTarget) {
                val passedCsv = if (evaluation.status == "LULUS") {
                    (target.startAyah..target.endAyah).joinToString(",")
                } else {
                    ""
                }
                val isComplete = evaluation.status == "LULUS"
                hafalanDao.upsertTarget(
                    target.copy(
                        passedAyahsCsv = passedCsv,
                        completed = isComplete,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
            } else if (evaluation.ayahNumber in target.startAyah..target.endAyah) {
                val updatedSet = target.passedAyahSet.toMutableSet()
                if (evaluation.status == "LULUS") {
                    updatedSet.add(evaluation.ayahNumber)
                } else {
                    updatedSet.remove(evaluation.ayahNumber)
                }
                val csv = updatedSet.sorted().joinToString(",")
                val isComplete = updatedSet.size >= target.totalAyahs
                hafalanDao.upsertTarget(
                    target.copy(
                        passedAyahsCsv = csv,
                        completed = isComplete,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
            }
        }
    }
}
