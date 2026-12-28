package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.audio.PlaybackSourceType
import com.example.audio.PlaybackState
import com.example.audio.RecordingState
import com.example.data.local.HafalanTargetEntity
import com.example.data.local.RecitationEvaluationEntity
import com.example.data.model.QuranCatalog
import com.example.data.tajweed.TajweedParser
import com.example.ui.SurahLoadState
import com.example.ui.components.HafalanStatusBadge
import com.example.ui.components.buildAyahMarkerInlineContent
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorContainer
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecitationStudioScreen(
    targetId: String,
    target: HafalanTargetEntity? = null,
    surahNumber: Int,
    initialAyah: Int,
    loadState: SurahLoadState?,
    activeReciterId: String,
    isAyahDownloaded: (String, Int, Int) -> Boolean,
    evaluations: List<RecitationEvaluationEntity>,
    playbackState: PlaybackState,
    recordingState: RecordingState,
    showTranslationDefault: Boolean,
    onBack: () -> Unit,
    onRetryLoad: () -> Unit,
    onPlayQari: (Int) -> Unit,
    onPlayQariRange: (Int, Int) -> Unit = { start, _ -> onPlayQari(start) },
    onPlayRecording: (String, Int) -> Unit,
    onPlayCompareAB: (Int, String) -> Unit,
    onTogglePlayPause: () -> Unit,
    onToggleLoop: () -> Unit,
    onChangeSpeed: (Float) -> Unit,
    onStopAudio: () -> Unit,
    onStartRecording: (Int) -> Unit,
    onStopRecording: () -> Unit,
    onLoadExistingRecording: (String?, Long) -> Unit,
    onSaveEvaluation: (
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
        markWholeTarget: Boolean
    ) -> Unit
) {
    BackHandler {
        onStopAudio()
        if (recordingState.isRecording) onStopRecording()
        onBack()
    }

    val context = LocalContext.current
    val surah = remember(surahNumber) { QuranCatalog.surahByNumber(surahNumber) }
    val reciter = remember(activeReciterId) { QuranCatalog.reciterById(activeReciterId) }
    val isTargetMode = target != null

    var currentAyahNumber by remember(initialAyah, target?.id) {
        mutableStateOf((target?.startAyah ?: initialAyah).coerceIn(1, surah.ayahCount))
    }
    var hideArabicText by remember(target?.id) { mutableStateOf(isTargetMode) }
    var showTranslation by remember { mutableStateOf(showTranslationDefault) }
    var accuracyLetters by remember(currentAyahNumber, target?.id) { mutableStateOf(false) }
    var accuracyMad by remember(currentAyahNumber, target?.id) { mutableStateOf(false) }
    var accuracyFluency by remember(currentAyahNumber, target?.id) { mutableStateOf(false) }
    var evalStatus by remember(currentAyahNumber, target?.id) { mutableStateOf("MUROJAAH") }
    var evalNote by remember(currentAyahNumber, target?.id) { mutableStateOf("") }
    var micPermissionNotice by remember { mutableStateOf(false) }

    val relevantEvaluations = remember(evaluations, surahNumber, currentAyahNumber, target?.id) {
        if (target != null) {
            evaluations
                .filter { it.targetId == target.id }
                .sortedByDescending { it.createdAtMillis }
        } else {
            evaluations
                .filter { it.surahNumber == surahNumber && it.ayahNumber == currentAyahNumber }
                .sortedByDescending { it.createdAtMillis }
        }
    }

    LaunchedEffect(currentAyahNumber, target?.id, relevantEvaluations.firstOrNull()?.id) {
        val latest = relevantEvaluations.firstOrNull()
        val validFile = latest?.recordingPath?.takeIf { it.isNotBlank() && File(it).exists() }
        onLoadExistingRecording(validFile, latest?.durationMs ?: 0L)
        if (latest != null) {
            accuracyLetters = latest.accuracyLetters
            accuracyMad = latest.accuracyMad
            accuracyFluency = latest.accuracyFluency
            evalStatus = latest.status
            evalNote = latest.note
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            micPermissionNotice = false
            onStartRecording(currentAyahNumber)
        } else {
            micPermissionNotice = true
        }
    }

    fun requestOrStartRecording() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            micPermissionNotice = false
            onStopAudio()
            onStartRecording(currentAyahNumber)
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val displayedAyahs = remember(loadState, surahNumber, target, currentAyahNumber) {
        val all = (loadState as? SurahLoadState.Success)?.ayahs.orEmpty()
        val filtered = if (target != null) {
            all.filter { it.ayahNumber in target.startAyah..target.endAyah }
        } else {
            all.filter { it.ayahNumber == currentAyahNumber }
        }
        filtered.map { ayah ->
            if (surahNumber != 1 && surahNumber != 9 && ayah.ayahNumber == 1) {
                ayah.copy(
                    textUthmani = QuranCatalog.stripLeadingBismillahPlain(
                        surahNumber,
                        ayah.ayahNumber,
                        ayah.textUthmani
                    ),
                    textTajweed = QuranCatalog.stripLeadingBismillahTajweed(
                        surahNumber,
                        ayah.ayahNumber,
                        ayah.textTajweed
                    )
                )
            } else {
                ayah
            }
        }
    }
    val offlineReady = if (target != null) {
        (target.startAyah..target.endAyah).all { isAyahDownloaded(activeReciterId, surahNumber, it) }
    } else {
        isAyahDownloaded(activeReciterId, surahNumber, currentAyahNumber)
    }
    val defaultInkColor = MaterialTheme.colorScheme.onBackground

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                navigationIcon = {
                    IconButton(
                        onClick = {
                            onStopAudio()
                            if (recordingState.isRecording) onStopRecording()
                            onBack()
                        },
                        modifier = Modifier.testTag("studio_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                },
                title = {
                    Column {
                        Text(
                            text = if (isTargetMode) "Cek Hafalan Target" else "Studio Rekam & Banding",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (target != null) {
                                "${surah.nameLatin} · Ayat ${target.startAyah}–${target.endAyah}"
                            } else {
                                "${surah.nameLatin} · Ayat $currentAyahNumber/${surah.ayahCount}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { hideArabicText = !hideArabicText },
                        modifier = Modifier.testTag("studio_hide_text_toggle")
                    ) {
                        Icon(
                            imageVector = if (hideArabicText) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = "Tutup atau tampilkan teks hafalan",
                            tint = EmeraldPrimary
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Target progress & status banner (in per-target check mode) OR single-ayah stepper
            if (target != null) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("studio_target_progress_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${target.surahName} · Ayat ${target.startAyah}–${target.endAyah}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${target.totalAyahs} ayat · ${relevantEvaluations.size} sesi evaluasi",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            HafalanStatusBadge(
                                target = target,
                                latestEvaluation = relevantEvaluations.firstOrNull(),
                                testTag = "studio_target_status_badge"
                            )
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
                        Text(
                            text = if (hideArabicText) {
                                "Mode uji hafalan aktif — teks ayat disembunyikan"
                            } else {
                                "Teks target ditampilkan — ketuk ikon mata untuk menutup"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldPrimary
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                if (currentAyahNumber > 1) {
                                    onStopAudio()
                                    if (recordingState.isRecording) onStopRecording()
                                    currentAyahNumber--
                                }
                            },
                            enabled = currentAyahNumber > 1,
                            modifier = Modifier.testTag("studio_prev_ayah")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Ayat sebelumnya")
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${surah.nameLatin} · Ayat $currentAyahNumber",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (hideArabicText) "Mode uji hafalan (teks ditutup)" else "Teks ayat ditampilkan",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldPrimary
                            )
                        }
                        IconButton(
                            onClick = {
                                if (currentAyahNumber < surah.ayahCount) {
                                    onStopAudio()
                                    if (recordingState.isRecording) onStopRecording()
                                    currentAyahNumber++
                                }
                            },
                            enabled = currentAyahNumber < surah.ayahCount,
                            modifier = Modifier.testTag("studio_next_ayah")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Ayat berikutnya")
                        }
                    }
                }
            }

            // Hoist recorder state so target mode can surface the record button immediately below progress
            val hasRecording = !recordingState.currentFilePath.isNullOrBlank() &&
                File(recordingState.currentFilePath!!).exists()
            val isRecordingPlaying = (playbackState.sourceType == PlaybackSourceType.RECORDING ||
                playbackState.sourceType == PlaybackSourceType.COMPARE_USER) &&
                playbackState.isPlaying

            val ayahDisplayCard: @Composable () -> Unit = {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        when {
                            loadState is SurahLoadState.Loading || loadState == null -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(80.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = EmeraldPrimary, modifier = Modifier.size(28.dp))
                                }
                            }

                            loadState is SurahLoadState.Error -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Teks ayat belum tersedia offline",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    OutlinedButton(onClick = onRetryLoad) { Text("Muat Ulang") }
                                }
                            }

                            hideArabicText -> {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { hideArabicText = false }
                                        .padding(vertical = 12.dp, horizontal = 8.dp)
                                        .testTag("studio_reveal_text_button"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.VisibilityOff,
                                        contentDescription = null,
                                        tint = EmeraldPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Teks disembunyikan untuk uji hafalan",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = EmeraldPrimary
                                        )
                                        Text(
                                            text = "Ketuk di sini jika ingin membuka teks Arab",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            displayedAyahs.isNotEmpty() -> {
                                val inlineContent = remember(displayedAyahs) {
                                    displayedAyahs.associate { ayah ->
                                        "ayah_${ayah.ayahNumber}" to buildAyahMarkerInlineContent(
                                            ayahNumber = ayah.ayahNumber,
                                            arabicFontSizeSp = 26,
                                            isBookmarked = false,
                                            isPassed = target?.passedAyahSet?.contains(ayah.ayahNumber) == true
                                        )
                                    }
                                }
                                val activePlayingInRange = if (
                                    (playbackState.sourceType == PlaybackSourceType.QARI ||
                                        playbackState.sourceType == PlaybackSourceType.COMPARE_QARI) &&
                                    playbackState.currentSurah == surahNumber &&
                                    (playbackState.isPlaying || playbackState.isPreparing)
                                ) {
                                    playbackState.currentAyah
                                } else {
                                    -1
                                }
                                val combinedArabic = remember(displayedAyahs, activePlayingInRange, defaultInkColor) {
                                    buildAnnotatedString {
                                        displayedAyahs.forEachIndexed { idx, ayah ->
                                            val isPlayingThis = ayah.ayahNumber == activePlayingInRange
                                            if (isPlayingThis) pushStyle(SpanStyle(background = EmeraldContainer))
                                            val parsed = if (ayah.textTajweed.isNotBlank()) {
                                                TajweedParser.parseToAnnotatedString(
                                                    tajweedText = ayah.textTajweed,
                                                    fallbackUthmani = ayah.textUthmani,
                                                    defaultColor = defaultInkColor
                                                )
                                            } else {
                                                AnnotatedString(ayah.textUthmani)
                                            }
                                            append(parsed)
                                            append("\u00A0")
                                            appendInlineContent(
                                                id = "ayah_${ayah.ayahNumber}",
                                                alternateText = QuranCatalog.formatAyahMarker(ayah.ayahNumber)
                                            )
                                            if (isPlayingThis) pop()
                                            if (idx < displayedAyahs.lastIndex) append(" ")
                                        }
                                    }
                                }
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = combinedArabic,
                                        inlineContent = inlineContent,
                                        fontFamily = AmiriArabic,
                                        fontSize = 26.sp,
                                        lineHeight = 52.sp,
                                        textAlign = TextAlign.Justify,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                AnimatedVisibility(visible = showTranslation) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        displayedAyahs.forEach { ayah ->
                                            Text(
                                                text = if (isTargetMode) "${ayah.ayahNumber}. ${ayah.translationId}" else ayah.translationId,
                                                style = MaterialTheme.typography.bodySmall,
                                                lineHeight = 20.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Sembunyikan teks",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { hideArabicText = true }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                    Text(
                                        text = if (showTranslation) "Sembunyikan terjemahan" else "Tampilkan terjemahan",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldPrimary,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { showTranslation = !showTranslation }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val isQariPlaying = (playbackState.sourceType == PlaybackSourceType.QARI ||
                playbackState.sourceType == PlaybackSourceType.COMPARE_QARI) &&
                playbackState.currentSurah == surahNumber &&
                (if (target != null) {
                    playbackState.currentAyah in target.startAyah..target.endAyah
                } else {
                    playbackState.currentAyah == currentAyahNumber
                }) &&
                (playbackState.isPlaying || playbackState.isPreparing)

            val qariComparisonCard: @Composable () -> Unit = {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Bacaan Qari Pembanding",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = reciter.name,
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            if (offlineReady) {
                                Surface(shape = RoundedCornerShape(50), color = EmeraldContainer) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.OfflinePin,
                                            contentDescription = null,
                                            tint = EmeraldPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text("Luring", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    if (isQariPlaying) {
                                        onTogglePlayPause()
                                    } else if (target != null) {
                                        onPlayQariRange(target.startAyah, target.endAyah)
                                    } else {
                                        onPlayQari(currentAyahNumber)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("studio_play_qari_button")
                            ) {
                                Icon(
                                    imageVector = if (isQariPlaying && playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    when {
                                        isQariPlaying && playbackState.isPlaying -> "Jeda Qari"
                                        isTargetMode -> "Putar Target"
                                        else -> "Putar Qari"
                                    }
                                )
                            }
                            OutlinedButton(
                                onClick = onToggleLoop,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("studio_loop_button")
                            ) {
                                Icon(
                                    imageVector = if (playbackState.loopEnabled) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                    contentDescription = "Putar ulang",
                                    tint = if (playbackState.loopEnabled) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    val next = when (playbackState.playbackSpeed) {
                                        0.75f -> 1.0f
                                        1.0f -> 1.25f
                                        else -> 0.75f
                                    }
                                    onChangeSpeed(next)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("${playbackState.playbackSpeed}x", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            if (!isTargetMode) {
                ayahDisplayCard()
                qariComparisonCard()
            }

            // Voice Recorder + A/B Comparison Card (surfaced first in target mode)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Rekaman Bacaan Anda",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    if (micPermissionNotice) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = StatusErrorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Izin mikrofon diperlukan untuk merekam suara bacaan Anda.",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusError,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // Waveform amplitude visualizer
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        recordingState.amplitudes.forEach { amp ->
                            val barColor = when {
                                recordingState.isRecording -> StatusError
                                isRecordingPlaying -> EmeraldPrimary
                                hasRecording -> EmeraldPrimary.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.outline
                            }
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height((8 + (amp * 38)).dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(barColor)
                            )
                        }
                    }

                    val elapsedSec = recordingState.elapsedMs / 1000
                    Text(
                        text = "%02d:%02d".format(elapsedSec / 60, elapsedSec % 60),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (recordingState.isRecording) StatusError else MaterialTheme.colorScheme.onSurface
                    )

                    // Primary Record / Stop Button
                    Surface(
                        onClick = {
                            if (recordingState.isRecording) onStopRecording() else requestOrStartRecording()
                        },
                        shape = CircleShape,
                        color = if (recordingState.isRecording) StatusError else EmeraldPrimary,
                        modifier = Modifier
                            .size(64.dp)
                            .testTag("studio_record_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (recordingState.isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = if (recordingState.isRecording) "Hentikan rekaman" else "Mulai rekam suara",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    if (playbackState.sourceType == PlaybackSourceType.COMPARE_QARI) {
                        Text(
                            text = "Membandingkan: 1/2 Bacaan Qari…",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldPrimary
                        )
                    } else if (playbackState.sourceType == PlaybackSourceType.COMPARE_USER) {
                        Text(
                            text = "Membandingkan: 2/2 Rekaman Anda…",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldPrimary
                        )
                    }

                    if (hasRecording && !recordingState.isRecording) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (isRecordingPlaying) onTogglePlayPause()
                                    else onPlayRecording(recordingState.currentFilePath!!, currentAyahNumber)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("studio_play_user_recording")
                            ) {
                                Icon(
                                    imageVector = if (isRecordingPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Putar Saya")
                            }
                            Button(
                                onClick = {
                                    onPlayCompareAB(currentAyahNumber, recordingState.currentFilePath!!)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("studio_compare_ab_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.CompareArrows,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Bandingkan")
                            }
                        }
                    }

                    Text(
                        text = "Rekaman suara disimpan secara privat di perangkat Anda untuk penilaian mandiri.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (isTargetMode) {
                qariComparisonCard()
                ayahDisplayCard()
            }

            // Normative Self-Assessment Checklist Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column {
                        Text(
                            text = "Penilaian Mandiri Ketepatan Bacaan",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Evaluasi bersifat normatif dari Anda setelah membandingkan dengan bacaan qari.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    AccuracyCheckRow(
                        title = "Ketepatan Huruf & Harakat",
                        checked = accuracyLetters,
                        onToggle = { accuracyLetters = !accuracyLetters },
                        testTag = "check_accuracy_letters"
                    )
                    AccuracyCheckRow(
                        title = "Ketepatan Panjang & Pendek (Mad)",
                        checked = accuracyMad,
                        onToggle = { accuracyMad = !accuracyMad },
                        testTag = "check_accuracy_mad"
                    )
                    AccuracyCheckRow(
                        title = "Kelancaran Tanpa Melihat Mushaf",
                        checked = accuracyFluency,
                        onToggle = { accuracyFluency = !accuracyFluency },
                        testTag = "check_accuracy_fluency"
                    )

                    Text("Status Evaluasi", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusChip(
                            label = "Tepat / Lulus",
                            selected = evalStatus == "LULUS",
                            selectedBg = EmeraldContainer,
                            selectedFg = EmeraldPrimary,
                            onClick = { evalStatus = "LULUS" },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("eval_status_lulus")
                        )
                        StatusChip(
                            label = "Murojaah",
                            selected = evalStatus == "MUROJAAH",
                            selectedBg = StatusWarningContainer,
                            selectedFg = StatusWarning,
                            onClick = { evalStatus = "MUROJAAH" },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("eval_status_murojaah")
                        )
                        StatusChip(
                            label = "Ulangi",
                            selected = evalStatus == "ULANGI",
                            selectedBg = StatusErrorContainer,
                            selectedFg = StatusError,
                            onClick = { evalStatus = "ULANGI" },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("eval_status_ulangi")
                        )
                    }

                    OutlinedTextField(
                        value = evalNote,
                        onValueChange = { evalNote = it.take(500) },
                        label = { Text("Catatan singkat (opsional)") },
                        placeholder = { Text("Mis. perbaiki panjang mad pada akhir ayat") },
                        singleLine = false,
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("eval_note_input")
                    )

                    Button(
                        onClick = {
                            if (isTargetMode) {
                                onStopAudio()
                                if (recordingState.isRecording) onStopRecording()
                            }
                            onSaveEvaluation(
                                targetId,
                                surahNumber,
                                currentAyahNumber,
                                recordingState.currentFilePath.orEmpty(),
                                recordingState.elapsedMs,
                                accuracyLetters,
                                accuracyMad,
                                accuracyFluency,
                                evalStatus,
                                evalNote,
                                isTargetMode
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("studio_save_evaluation_button")
                    ) {
                        Text(if (isTargetMode) "Simpan Cek Hafalan Target" else "Simpan Evaluasi Mandiri")
                    }
                }
            }

            if (!isTargetMode && relevantEvaluations.isNotEmpty()) {
                Text(
                    text = "Riwayat Evaluasi Ayat Ini",
                    style = MaterialTheme.typography.titleSmall
                )
                relevantEvaluations.take(3).forEach { ev ->
                    val statusLabel = when (ev.status) {
                        "LULUS" -> "Tepat / Lulus"
                        "MUROJAAH" -> "Perlu Murojaah"
                        else -> "Ulangi"
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(statusLabel, style = MaterialTheme.typography.labelLarge, color = EmeraldPrimary)
                                if (ev.note.isNotBlank()) {
                                    Text(
                                        ev.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = "${(ev.durationMs / 1000)} dtk",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun AccuracyCheckRow(
    title: String,
    checked: Boolean,
    onToggle: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(12.dp),
        color = if (checked) EmeraldContainer else Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (checked) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = if (checked) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun StatusChip(
    label: String,
    selected: Boolean,
    selectedBg: Color,
    selectedFg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = selectedBg,
            selectedLabelColor = selectedFg
        ),
        modifier = modifier
    )
}
