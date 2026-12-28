package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ayahs", primaryKeys = ["surahNumber", "ayahNumber"])
data class AyahEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val globalAyahNumber: Int,
    val textUthmani: String,
    val translationId: String,
    val textTajweed: String = "",
    val juz: Int = 1,
    val page: Int = 1
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val label: String,
    val isLastRead: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "hafalan_targets")
data class HafalanTargetEntity(
    @PrimaryKey val id: String,
    val surahNumber: Int,
    val surahName: String,
    val startAyah: Int,
    val endAyah: Int,
    val durationDays: Int,
    val startDateMillis: Long,
    val dueDateMillis: Long,
    val reminderHour: Int = 5,
    val reminderMinute: Int = 30,
    val reminderEnabled: Boolean = true,
    val passedAyahsCsv: String = "",
    val completed: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val totalAyahs: Int
        get() = (endAyah - startAyah + 1).coerceAtLeast(1)

    val passedAyahSet: Set<Int>
        get() = passedAyahsCsv
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in startAyah..endAyah }
            .toSet()

    val passedCount: Int
        get() = passedAyahSet.size

    val progressFraction: Float
        get() = (passedCount.toFloat() / totalAyahs.toFloat()).coerceIn(0f, 1f)

    val dailyPace: Int
        get() = kotlin.math.ceil(totalAyahs.toDouble() / durationDays.coerceAtLeast(1).toDouble()).toInt()
}

@Entity(tableName = "recitation_evaluations")
data class RecitationEvaluationEntity(
    @PrimaryKey val id: String,
    val targetId: String,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val reciterId: String,
    val recordingPath: String,
    val accuracyLetters: Boolean,
    val accuracyMad: Boolean,
    val accuracyFluency: Boolean,
    val status: String, // "LULUS", "MUROJAAH", "ULANGI"
    val note: String,
    val durationMs: Long,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloaded_surahs", primaryKeys = ["reciterId", "surahNumber"])
data class DownloadedSurahEntity(
    val reciterId: String,
    val surahNumber: Int,
    val ayahCount: Int,
    val totalBytes: Long,
    val downloadedAtMillis: Long = System.currentTimeMillis()
)
