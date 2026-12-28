package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AyahDao {
    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    fun observeSurahAyahs(surahNumber: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    suspend fun getSurahAyahs(surahNumber: Int): List<AyahEntity>

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber LIMIT 1")
    suspend fun getAyah(surahNumber: Int, ayahNumber: Int): AyahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<AyahEntity>)
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks WHERE isLastRead = 0 ORDER BY updatedAtMillis DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE isLastRead = 1 LIMIT 1")
    fun observeLastRead(): Flow<BookmarkEntity?>

    @Query("SELECT * FROM bookmarks ORDER BY updatedAtMillis DESC")
    suspend fun getAllBookmarks(): List<BookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: String)

    @Query("DELETE FROM bookmarks WHERE isLastRead = 1")
    suspend fun clearLastRead()
}

@Dao
interface HafalanDao {
    @Query("SELECT * FROM hafalan_targets ORDER BY completed ASC, updatedAtMillis DESC")
    fun observeTargets(): Flow<List<HafalanTargetEntity>>

    @Query("SELECT * FROM hafalan_targets WHERE id = :id LIMIT 1")
    fun observeTargetById(id: String): Flow<HafalanTargetEntity?>

    @Query("SELECT * FROM hafalan_targets")
    suspend fun getAllTargets(): List<HafalanTargetEntity>

    @Query("SELECT * FROM hafalan_targets WHERE id = :id LIMIT 1")
    suspend fun getTargetById(id: String): HafalanTargetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTarget(target: HafalanTargetEntity)

    @Query("DELETE FROM hafalan_targets WHERE id = :id")
    suspend fun deleteTargetById(id: String)
}

@Dao
interface EvaluationDao {
    @Query("SELECT * FROM recitation_evaluations ORDER BY updatedAtMillis DESC")
    fun observeAllEvaluations(): Flow<List<RecitationEvaluationEntity>>

    @Query("SELECT * FROM recitation_evaluations WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber ORDER BY updatedAtMillis DESC")
    fun observeEvaluationsForAyah(surahNumber: Int, ayahNumber: Int): Flow<List<RecitationEvaluationEntity>>

    @Query("SELECT * FROM recitation_evaluations WHERE targetId = :targetId ORDER BY updatedAtMillis DESC")
    fun observeEvaluationsForTarget(targetId: String): Flow<List<RecitationEvaluationEntity>>

    @Query("SELECT * FROM recitation_evaluations")
    suspend fun getAllEvaluations(): List<RecitationEvaluationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEvaluation(evaluation: RecitationEvaluationEntity)

    @Query("DELETE FROM recitation_evaluations WHERE id = :id")
    suspend fun deleteEvaluationById(id: String)
}

@Dao
interface DownloadDao {
    @Query("SELECT * FROM downloaded_surahs ORDER BY downloadedAtMillis DESC")
    fun observeDownloads(): Flow<List<DownloadedSurahEntity>>

    @Query("SELECT * FROM downloaded_surahs WHERE reciterId = :reciterId AND surahNumber = :surahNumber LIMIT 1")
    suspend fun getDownload(reciterId: String, surahNumber: Int): DownloadedSurahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownload(download: DownloadedSurahEntity)

    @Query("DELETE FROM downloaded_surahs WHERE reciterId = :reciterId AND surahNumber = :surahNumber")
    suspend fun deleteDownload(reciterId: String, surahNumber: Int)

    @Query("DELETE FROM downloaded_surahs")
    suspend fun deleteAllDownloads()
}
