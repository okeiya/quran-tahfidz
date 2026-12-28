package com.example.data.cloud

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class BookmarkCloudDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val surahNumber: Long = 1L,
    val surahName: String = "",
    val ayahNumber: Long = 1L,
    val label: String = "",
    val lastRead: Boolean = false,
    val clientUpdatedAt: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HafalanTargetCloudDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val surahNumber: Long = 1L,
    val surahName: String = "",
    val startAyah: Long = 1L,
    val endAyah: Long = 1L,
    val durationDays: Long = 7L,
    val startDateMillis: Long = 0L,
    val dueDateMillis: Long = 0L,
    val reminderHour: Long = 5L,
    val reminderMinute: Long = 30L,
    val reminderEnabled: Boolean = true,
    val passedAyahsCsv: String = "",
    val completed: Boolean = false,
    val clientUpdatedAt: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EvaluationCloudDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetId: String = "",
    val surahNumber: Long = 1L,
    val surahName: String = "",
    val ayahNumber: Long = 1L,
    val reciterId: String = "ar.alafasy",
    val accuracyLetters: Boolean = false,
    val accuracyMad: Boolean = false,
    val accuracyFluency: Boolean = false,
    val status: String = "ULANGI",
    val note: String = "",
    val durationMs: Long = 0L,
    val clientUpdatedAt: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
