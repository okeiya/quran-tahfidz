package com.example.data.cloud

import android.content.Context
import com.example.R
import com.example.data.local.BookmarkDao
import com.example.data.local.BookmarkEntity
import com.example.data.local.EvaluationDao
import com.example.data.local.HafalanDao
import com.example.data.local.HafalanTargetEntity
import com.example.data.local.RecitationEvaluationEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

data class CloudSyncSummary(
    val uploadedCount: Int,
    val downloadedCount: Int,
    val syncedAtMillis: Long
)

class CloudSyncRepository(
    private val db: FirebaseFirestore,
    private val bookmarkDao: BookmarkDao,
    private val hafalanDao: HafalanDao,
    private val evaluationDao: EvaluationDao
) {
    constructor(
        context: Context,
        bookmarkDao: BookmarkDao,
        hafalanDao: HafalanDao,
        evaluationDao: EvaluationDao
    ) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        bookmarkDao = bookmarkDao,
        hafalanDao = hafalanDao,
        evaluationDao = evaluationDao
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Silakan tautkan Akun Google terlebih dahulu.")
    }

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifEmpty { "item_1" }

    suspend fun syncAll(): Result<CloudSyncSummary> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Akun Google belum ditautkan."))
        var currentPath = "users/$uid"
        return try {
            var uploaded = 0
            var downloaded = 0

            // 1. Sync bookmarks
            currentPath = "users/$uid/bookmarks"
            val bookmarkCol = db.collection("users").document(uid).collection("bookmarks")
            val remoteBookmarkSnap = bookmarkCol.get().await()
            val remoteBookmarks = remoteBookmarkSnap.documents.associate { doc ->
                doc.id to doc.toObject(
                    BookmarkCloudDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            val localBookmarks = bookmarkDao.getAllBookmarks().associateBy { sanitizeDocId(it.id) }

            for ((docId, local) in localBookmarks) {
                val remote = remoteBookmarks[docId]
                if (remote == null || local.updatedAtMillis > remote.clientUpdatedAt) {
                    val docRef = bookmarkCol.document(docId)
                    currentPath = docRef.path
                    if (remote == null) {
                        docRef.set(
                            mapOf(
                                "userId" to uid,
                                "surahNumber" to local.surahNumber.toLong(),
                                "surahName" to local.surahName.take(80),
                                "ayahNumber" to local.ayahNumber.toLong(),
                                "label" to local.label.take(200),
                                "lastRead" to local.isLastRead,
                                "clientUpdatedAt" to local.updatedAtMillis,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    } else {
                        docRef.update(
                            mapOf(
                                "surahNumber" to local.surahNumber.toLong(),
                                "surahName" to local.surahName.take(80),
                                "ayahNumber" to local.ayahNumber.toLong(),
                                "label" to local.label.take(200),
                                "lastRead" to local.isLastRead,
                                "clientUpdatedAt" to local.updatedAtMillis,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                    uploaded++
                }
            }
            for ((docId, remote) in remoteBookmarks) {
                if (remote == null) continue
                val local = localBookmarks[docId]
                if (local == null || remote.clientUpdatedAt > local.updatedAtMillis) {
                    bookmarkDao.upsertBookmark(
                        BookmarkEntity(
                            id = docId,
                            surahNumber = remote.surahNumber.toInt().coerceIn(1, 114),
                            surahName = remote.surahName,
                            ayahNumber = remote.ayahNumber.toInt().coerceAtLeast(1),
                            label = remote.label,
                            isLastRead = remote.lastRead,
                            createdAtMillis = remote.createdAt?.toDate()?.time ?: remote.clientUpdatedAt,
                            updatedAtMillis = remote.clientUpdatedAt
                        )
                    )
                    downloaded++
                }
            }

            // 2. Sync hafalan targets
            currentPath = "users/$uid/targets"
            val targetCol = db.collection("users").document(uid).collection("targets")
            val remoteTargetSnap = targetCol.get().await()
            val remoteTargets = remoteTargetSnap.documents.associate { doc ->
                doc.id to doc.toObject(
                    HafalanTargetCloudDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            val localTargets = hafalanDao.getAllTargets().associateBy { sanitizeDocId(it.id) }

            for ((docId, local) in localTargets) {
                val remote = remoteTargets[docId]
                if (remote == null || local.updatedAtMillis > remote.clientUpdatedAt) {
                    val docRef = targetCol.document(docId)
                    currentPath = docRef.path
                    val endSafe = local.endAyah.coerceAtLeast(local.startAyah).coerceIn(1, 286)
                    val startSafe = local.startAyah.coerceIn(1, endSafe)
                    val dueSafe = local.dueDateMillis.coerceAtLeast(local.startDateMillis)
                    if (remote == null) {
                        docRef.set(
                            mapOf(
                                "userId" to uid,
                                "surahNumber" to local.surahNumber.toLong().coerceIn(1L, 114L),
                                "surahName" to local.surahName.take(80),
                                "startAyah" to startSafe.toLong(),
                                "endAyah" to endSafe.toLong(),
                                "durationDays" to local.durationDays.toLong().coerceIn(1L, 3650L),
                                "startDateMillis" to local.startDateMillis.coerceAtLeast(0L),
                                "dueDateMillis" to dueSafe,
                                "reminderHour" to local.reminderHour.toLong().coerceIn(0L, 23L),
                                "reminderMinute" to local.reminderMinute.toLong().coerceIn(0L, 59L),
                                "reminderEnabled" to local.reminderEnabled,
                                "passedAyahsCsv" to local.passedAyahsCsv.take(2000),
                                "completed" to local.completed,
                                "clientUpdatedAt" to local.updatedAtMillis,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    } else {
                        docRef.update(
                            mapOf(
                                "surahNumber" to local.surahNumber.toLong().coerceIn(1L, 114L),
                                "surahName" to local.surahName.take(80),
                                "startAyah" to startSafe.toLong(),
                                "endAyah" to endSafe.toLong(),
                                "durationDays" to local.durationDays.toLong().coerceIn(1L, 3650L),
                                "startDateMillis" to local.startDateMillis.coerceAtLeast(0L),
                                "dueDateMillis" to dueSafe,
                                "reminderHour" to local.reminderHour.toLong().coerceIn(0L, 23L),
                                "reminderMinute" to local.reminderMinute.toLong().coerceIn(0L, 59L),
                                "reminderEnabled" to local.reminderEnabled,
                                "passedAyahsCsv" to local.passedAyahsCsv.take(2000),
                                "completed" to local.completed,
                                "clientUpdatedAt" to local.updatedAtMillis,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                    uploaded++
                }
            }
            for ((docId, remote) in remoteTargets) {
                if (remote == null) continue
                val local = localTargets[docId]
                if (local == null || remote.clientUpdatedAt > local.updatedAtMillis) {
                    hafalanDao.upsertTarget(
                        HafalanTargetEntity(
                            id = docId,
                            surahNumber = remote.surahNumber.toInt().coerceIn(1, 114),
                            surahName = remote.surahName,
                            startAyah = remote.startAyah.toInt().coerceAtLeast(1),
                            endAyah = remote.endAyah.toInt().coerceAtLeast(remote.startAyah.toInt()),
                            durationDays = remote.durationDays.toInt().coerceAtLeast(1),
                            startDateMillis = remote.startDateMillis,
                            dueDateMillis = remote.dueDateMillis,
                            reminderHour = remote.reminderHour.toInt().coerceIn(0, 23),
                            reminderMinute = remote.reminderMinute.toInt().coerceIn(0, 59),
                            reminderEnabled = remote.reminderEnabled,
                            passedAyahsCsv = remote.passedAyahsCsv,
                            completed = remote.completed,
                            createdAtMillis = remote.createdAt?.toDate()?.time ?: remote.clientUpdatedAt,
                            updatedAtMillis = remote.clientUpdatedAt
                        )
                    )
                    downloaded++
                }
            }

            // 3. Sync recitation self-evaluation metadata (audio remains private/local on device)
            currentPath = "users/$uid/evaluations"
            val evalCol = db.collection("users").document(uid).collection("evaluations")
            val remoteEvalSnap = evalCol.get().await()
            val remoteEvals = remoteEvalSnap.documents.associate { doc ->
                doc.id to doc.toObject(
                    EvaluationCloudDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            val localEvals = evaluationDao.getAllEvaluations().associateBy { sanitizeDocId(it.id) }

            for ((docId, local) in localEvals) {
                val remote = remoteEvals[docId]
                if (remote == null || local.updatedAtMillis > remote.clientUpdatedAt) {
                    val docRef = evalCol.document(docId)
                    currentPath = docRef.path
                    val safeStatus = when (local.status) {
                        "LULUS", "MUROJAAH", "ULANGI" -> local.status
                        else -> "ULANGI"
                    }
                    if (remote == null) {
                        docRef.set(
                            mapOf(
                                "userId" to uid,
                                "targetId" to local.targetId.take(128),
                                "surahNumber" to local.surahNumber.toLong().coerceIn(1L, 114L),
                                "surahName" to local.surahName.take(80),
                                "ayahNumber" to local.ayahNumber.toLong().coerceIn(1L, 286L),
                                "reciterId" to local.reciterId.take(80).ifEmpty { "ar.alafasy" },
                                "accuracyLetters" to local.accuracyLetters,
                                "accuracyMad" to local.accuracyMad,
                                "accuracyFluency" to local.accuracyFluency,
                                "status" to safeStatus,
                                "note" to local.note.take(500),
                                "durationMs" to local.durationMs.coerceIn(0L, 3_600_000L),
                                "clientUpdatedAt" to local.updatedAtMillis,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    } else {
                        docRef.update(
                            mapOf(
                                "targetId" to local.targetId.take(128),
                                "surahNumber" to local.surahNumber.toLong().coerceIn(1L, 114L),
                                "surahName" to local.surahName.take(80),
                                "ayahNumber" to local.ayahNumber.toLong().coerceIn(1L, 286L),
                                "reciterId" to local.reciterId.take(80).ifEmpty { "ar.alafasy" },
                                "accuracyLetters" to local.accuracyLetters,
                                "accuracyMad" to local.accuracyMad,
                                "accuracyFluency" to local.accuracyFluency,
                                "status" to safeStatus,
                                "note" to local.note.take(500),
                                "durationMs" to local.durationMs.coerceIn(0L, 3_600_000L),
                                "clientUpdatedAt" to local.updatedAtMillis,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                    uploaded++
                }
            }
            for ((docId, remote) in remoteEvals) {
                if (remote == null) continue
                val local = localEvals[docId]
                if (local == null || remote.clientUpdatedAt > local.updatedAtMillis) {
                    evaluationDao.upsertEvaluation(
                        RecitationEvaluationEntity(
                            id = docId,
                            targetId = remote.targetId,
                            surahNumber = remote.surahNumber.toInt().coerceIn(1, 114),
                            surahName = remote.surahName,
                            ayahNumber = remote.ayahNumber.toInt().coerceAtLeast(1),
                            reciterId = remote.reciterId,
                            recordingPath = local?.recordingPath ?: "",
                            accuracyLetters = remote.accuracyLetters,
                            accuracyMad = remote.accuracyMad,
                            accuracyFluency = remote.accuracyFluency,
                            status = remote.status,
                            note = remote.note,
                            durationMs = remote.durationMs,
                            createdAtMillis = remote.createdAt?.toDate()?.time ?: remote.clientUpdatedAt,
                            updatedAtMillis = remote.clientUpdatedAt
                        )
                    )
                    downloaded++
                }
            }

            Result.success(
                CloudSyncSummary(
                    uploadedCount = uploaded,
                    downloadedCount = downloaded,
                    syncedAtMillis = System.currentTimeMillis()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBookmarkRemote(bookmarkId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        val docId = sanitizeDocId(bookmarkId)
        val path = "users/$uid/bookmarks/$docId"
        return try {
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTargetRemote(targetId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        val docId = sanitizeDocId(targetId)
        val path = "users/$uid/targets/$docId"
        return try {
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
