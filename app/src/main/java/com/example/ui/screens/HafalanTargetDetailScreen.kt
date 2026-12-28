package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.local.HafalanTargetEntity
import com.example.data.local.RecitationEvaluationEntity
import com.example.data.model.QuranCatalog
import com.example.ui.components.HafalanStatusBadge
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorContainer
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HafalanTargetDetailScreen(
    target: HafalanTargetEntity?,
    evaluations: List<RecitationEvaluationEntity>,
    onBack: () -> Unit,
    onUpdateReminder: (HafalanTargetEntity, Boolean, Int, Int) -> Unit,
    onDeleteTarget: (String) -> Unit,
    onOpenStudio: (targetId: String, surahNumber: Int, ayahNumber: Int) -> Unit,
    onOpenSurah: (surahNumber: Int, ayahNumber: Int) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    if (target == null) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                        }
                    },
                    title = { Text("Detail Target") }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Target tidak ditemukan", style = MaterialTheme.typography.titleMedium)
                    Button(
                        onClick = onBack,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                    ) {
                        Text("Kembali ke Hafalan")
                    }
                }
            }
        }
        return
    }

    val surahMeta = remember(target.surahNumber) { QuranCatalog.surahByNumber(target.surahNumber) }
    val targetEvaluations = remember(evaluations, target.id) {
        evaluations
            .filter { it.targetId == target.id }
            .sortedByDescending { it.createdAtMillis }
    }
    val latestEval = targetEvaluations.firstOrNull()
    val daysRemaining = ceil(
        ((target.dueDateMillis - System.currentTimeMillis()).coerceAtLeast(0L)) / 86_400_000.0
    ).toInt()
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("target_detail_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                },
                title = {
                    Column {
                        Text(
                            text = target.surahName,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Ayat ${target.startAyah}–${target.endAyah}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.testTag("target_detail_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Hapus target",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Summary Card with single per-target check action
            item(key = "summary") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = surahMeta.nameArabic,
                                        fontFamily = AmiriArabic,
                                        fontSize = 26.sp,
                                        color = EmeraldPrimary
                                    )
                                    if (target.completed) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Target selesai",
                                            tint = EmeraldPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${target.totalAyahs} ayat · ${target.durationDays} hari · ~${target.dailyPace} ayat/hari",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (target.completed) EmeraldContainer else StatusWarningContainer
                            ) {
                                Text(
                                    text = if (target.completed) "Tuntas" else "$daysRemaining hari lagi",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (target.completed) EmeraldPrimary else StatusWarning,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { target.progressFraction },
                            color = EmeraldPrimary,
                            trackColor = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HafalanStatusBadge(
                                target = target,
                                latestEvaluation = latestEval,
                                testTag = "target_detail_status_badge"
                            )
                            Surface(
                                onClick = {
                                    if (!target.reminderEnabled) ensureNotificationPermission()
                                    onUpdateReminder(
                                        target,
                                        !target.reminderEnabled,
                                        target.reminderHour,
                                        target.reminderMinute
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White,
                                modifier = Modifier.testTag("target_detail_reminder_toggle")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (target.reminderEnabled) {
                                            Icons.Outlined.NotificationsActive
                                        } else {
                                            Icons.Outlined.NotificationsOff
                                        },
                                        contentDescription = "Pengingat harian",
                                        tint = if (target.reminderEnabled) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (target.reminderEnabled) {
                                            "%02d:%02d".format(target.reminderHour, target.reminderMinute)
                                        } else {
                                            "Mati"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (target.reminderEnabled) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onOpenStudio(target.id, target.surahNumber, target.startAyah) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("target_detail_check_hafalan")
                            ) {
                                Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (target.completed) "Ulangi Cek Hafalan" else "Cek Hafalan Target"
                                )
                            }
                            OutlinedButton(
                                onClick = { onOpenSurah(target.surahNumber, target.startAyah) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("target_detail_open_mushaf")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Mushaf")
                            }
                        }
                    }
                }
            }

            // Read-only scope info card
            item(key = "scope_info") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = EmeraldContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Cakupan Pengecekan: Ayat ${target.startAyah}–${target.endAyah}",
                            style = MaterialTheme.typography.titleSmall,
                            color = EmeraldPrimary
                        )
                        Text(
                            text = "Rekaman dan evaluasi dilakukan sekaligus untuk seluruh target ini agar Anda dapat menguji hafalan secara utuh.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item(key = "history_header") {
                Text(
                    text = "Riwayat Pengecekan Target (${targetEvaluations.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            if (targetEvaluations.isEmpty()) {
                item(key = "history_empty") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Belum ada riwayat pengecekan",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tekan \"Cek Hafalan Target\" untuk merekam seluruh rentang ayat ${target.startAyah}–${target.endAyah} dan membandingkannya dengan qari.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(targetEvaluations, key = { it.id }) { ev ->
                    val evStatusLabel = when (ev.status) {
                        "LULUS" -> "Tepat / Lulus"
                        "MUROJAAH" -> "Perlu Murojaah"
                        else -> "Ulangi"
                    }
                    val evBg = when (ev.status) {
                        "LULUS" -> EmeraldContainer
                        "MUROJAAH" -> StatusWarningContainer
                        else -> StatusErrorContainer
                    }
                    val evFg = when (ev.status) {
                        "LULUS" -> EmeraldPrimary
                        "MUROJAAH" -> StatusWarning
                        else -> StatusError
                    }
                    val passedCriteria = listOfNotNull(
                        "Huruf".takeIf { ev.accuracyLetters },
                        "Mad".takeIf { ev.accuracyMad },
                        "Lancar".takeIf { ev.accuracyFluency }
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("target_eval_history_${ev.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(shape = RoundedCornerShape(50), color = evBg) {
                                    Text(
                                        text = evStatusLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = evFg,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = "${ev.durationMs / 1000} dtk · ${dateFormatter.format(Date(ev.createdAtMillis))}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (passedCriteria.isNotEmpty()) {
                                Text(
                                    text = "Tepat: ${passedCriteria.joinToString(" · ")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldPrimary
                                )
                            }
                            if (ev.note.isNotBlank()) {
                                Text(
                                    text = ev.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Target Hafalan?") },
            text = { Text("Target ${target.surahName} ayat ${target.startAyah}–${target.endAyah} akan dihapus.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteTarget(target.id)
                        showDeleteDialog = false
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
