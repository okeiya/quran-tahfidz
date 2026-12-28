package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.PlaybackSourceType
import com.example.audio.PlaybackState
import com.example.data.audio.DownloadProgress
import com.example.data.local.AyahEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadedSurahEntity
import com.example.data.local.HafalanTargetEntity
import com.example.data.model.QuranCatalog
import com.example.data.tajweed.TajweedParser
import com.example.ui.SurahLoadState
import com.example.ui.components.buildAyahMarkerInlineContent
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.StatusError

private const val FLOWING_CHUNK_SIZE = 25

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class
)
@Composable
fun SurahReaderScreen(
    surahNumber: Int,
    initialAyah: Int,
    loadState: SurahLoadState?,
    showTranslation: Boolean,
    arabicFontSizeSp: Int,
    activeReciterId: String,
    bookmarks: List<BookmarkEntity>,
    targets: List<HafalanTargetEntity>,
    downloads: List<DownloadedSurahEntity>,
    downloadProgress: DownloadProgress?,
    playbackState: PlaybackState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onToggleTranslation: (Boolean) -> Unit,
    onChangeFontSize: (Int) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onPlayAyah: (Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onToggleLoop: () -> Unit,
    onChangeSpeed: (Float) -> Unit,
    onStopAudio: () -> Unit,
    onDownloadSurah: () -> Unit,
    onDeleteSurahAudio: () -> Unit,
    onOpenStudio: (targetId: String, surahNumber: Int, ayahNumber: Int) -> Unit
) {
    BackHandler { onBack() }

    val haptics = LocalHapticFeedback.current
    val surah = remember(surahNumber) { QuranCatalog.surahByNumber(surahNumber) }
    val reciter = remember(activeReciterId) { QuranCatalog.reciterById(activeReciterId) }
    val downloadRecord = remember(downloads, activeReciterId, surahNumber) {
        downloads.firstOrNull { it.reciterId == activeReciterId && it.surahNumber == surahNumber }
    }
    val isDownloaded = downloadRecord != null
    val bookmarkedAyahs = remember(bookmarks, surahNumber) {
        bookmarks.filter { it.surahNumber == surahNumber }.map { it.ayahNumber }.toSet()
    }
    val passedAyahs = remember(targets, surahNumber) {
        targets.filter { it.surahNumber == surahNumber }
            .flatMap { it.passedAyahSet }
            .toSet()
    }
    val matchingTargetId = remember(targets, surahNumber) {
        targets.firstOrNull { it.surahNumber == surahNumber && !it.completed }?.id ?: ""
    }

    val listState = rememberLazyListState()
    var showReaderOptions by remember { mutableStateOf(false) }
    var selectedAyahForMenu by remember { mutableStateOf<AyahEntity?>(null) }
    var showDeleteAudioDialog by remember { mutableStateOf(false) }

    val sanitizedAyahs = remember(loadState, surahNumber) {
        if (loadState is SurahLoadState.Success) {
            loadState.ayahs.map { ayah ->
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
        } else {
            emptyList()
        }
    }

    val ayahChunks = remember(sanitizedAyahs) {
        sanitizedAyahs.chunked(FLOWING_CHUNK_SIZE)
    }

    LaunchedEffect(sanitizedAyahs.size, initialAyah, showTranslation) {
        if (sanitizedAyahs.isNotEmpty() && initialAyah > 1) {
            val safeAyah = initialAyah.coerceIn(1, sanitizedAyahs.size)
            val targetItemIndex = if (showTranslation) {
                safeAyah // +1 for header, -1 for 0-based
            } else {
                ((safeAyah - 1) / FLOWING_CHUNK_SIZE) + 1
            }
            listState.scrollToItem(targetItemIndex)
        }
    }

    val defaultInkColor = MaterialTheme.colorScheme.onBackground
    val playingAyahNumber = if (
        playbackState.sourceType == PlaybackSourceType.QARI &&
        playbackState.currentSurah == surahNumber &&
        (playbackState.isPlaying || playbackState.isPreparing)
    ) {
        playbackState.currentAyah
    } else {
        -1
    }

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
                        modifier = Modifier.testTag("reader_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                },
                title = {
                    Text(
                        text = surah.nameLatin,
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                actions = {
                    IconButton(
                        onClick = { onToggleTranslation(!showTranslation) },
                        modifier = Modifier.testTag("reader_toggle_translation")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Translate,
                            contentDescription = "Tampilkan atau sembunyikan terjemahan Indonesia",
                            tint = if (showTranslation) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            if (isDownloaded) {
                                showDeleteAudioDialog = true
                            } else if (downloadProgress == null) {
                                onDownloadSurah()
                            }
                        },
                        modifier = Modifier.testTag("reader_download_audio")
                    ) {
                        Icon(
                            imageVector = if (isDownloaded) Icons.Rounded.OfflinePin else Icons.Outlined.CloudDownload,
                            contentDescription = if (isDownloaded) "Kelola atau hapus audio luring" else "Unduh audio surat",
                            tint = if (isDownloaded) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = { showReaderOptions = true },
                        modifier = Modifier.testTag("reader_font_options")
                    ) {
                        Text(
                            text = "Aa",
                            style = MaterialTheme.typography.titleSmall,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        },
        bottomBar = {
            AnimatedVisibility(visible = playbackState.sourceType == PlaybackSourceType.QARI && playbackState.currentSurah == surahNumber) {
                Surface(
                    color = EmeraldPrimary,
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${surah.nameLatin} · Ayat ${playbackState.currentAyah}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                            Text(
                                text = reciter.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f),
                                maxLines = 1
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    val nextSpeed = when (playbackState.playbackSpeed) {
                                        0.75f -> 1.0f
                                        1.0f -> 1.25f
                                        else -> 0.75f
                                    }
                                    onChangeSpeed(nextSpeed)
                                },
                                modifier = Modifier.testTag("player_speed_button")
                            ) {
                                Text(
                                    text = "${playbackState.playbackSpeed}x",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            IconButton(
                                onClick = onToggleLoop,
                                modifier = Modifier.testTag("player_loop_button")
                            ) {
                                Icon(
                                    imageVector = if (playbackState.loopEnabled) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                    contentDescription = "Ulangi ayat",
                                    tint = if (playbackState.loopEnabled) Color.White else Color.White.copy(alpha = 0.65f)
                                )
                            }
                            IconButton(
                                onClick = onTogglePlayPause,
                                modifier = Modifier.testTag("player_play_pause_button")
                            ) {
                                Icon(
                                    imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Putar atau jeda",
                                    tint = Color.White
                                )
                            }
                            IconButton(
                                onClick = onStopAudio,
                                modifier = Modifier.testTag("player_stop_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Stop,
                                    contentDescription = "Hentikan",
                                    tint = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (downloadProgress != null && !downloadProgress.isFailed) {
                Surface(
                    color = EmeraldContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Mengunduh ${reciter.name} (${downloadProgress.currentAyah}/${downloadProgress.totalAyahs} ayat)",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldPrimary
                        )
                        LinearProgressIndicator(
                            progress = { downloadProgress.fraction },
                            color = EmeraldPrimary,
                            trackColor = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
            }

            when (loadState) {
                null, SurahLoadState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = EmeraldPrimary)
                            Text(
                                text = "Memuat ayat ${surah.nameLatin}…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                is SurahLoadState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Surat belum dapat dimuat",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = loadState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onRetry,
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier.testTag("reader_retry_button")
                            ) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }
                }

                is SurahLoadState.Success -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 28.dp)
                    ) {
                        // Clean Mushaf Header: Arabic Surah name + Basmalah (except Al-Fatihah #1 & At-Tawbah #9)
                        item(key = "surah_header") {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 14.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 20.dp, horizontal = 16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = surah.nameArabic,
                                        fontFamily = AmiriArabic,
                                        fontSize = 36.sp,
                                        color = EmeraldPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    if (surah.number != 1 && surah.number != 9) {
                                        Text(
                                            text = stringResource(R.string.bismillah),
                                            fontFamily = AmiriArabic,
                                            fontSize = 27.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        if (!showTranslation) {
                            // Continuous flowing Mushaf paragraph mode with inline classic ornate markers ﴿١﴾
                            itemsIndexed(
                                items = ayahChunks,
                                key = { idx, _ -> "chunk_$idx" }
                            ) { chunkIndex, chunkAyahs ->
                                val ayahByNumber = remember(chunkAyahs) {
                                    chunkAyahs.associateBy { it.ayahNumber }
                                }
                                val inlineContent = remember(
                                    chunkAyahs,
                                    arabicFontSizeSp,
                                    bookmarkedAyahs,
                                    passedAyahs
                                ) {
                                    chunkAyahs.associate { ayah ->
                                        val markerId = "ayah_${ayah.ayahNumber}"
                                        markerId to buildAyahMarkerInlineContent(
                                            ayahNumber = ayah.ayahNumber,
                                            arabicFontSizeSp = arabicFontSizeSp,
                                            isBookmarked = ayah.ayahNumber in bookmarkedAyahs,
                                            isPassed = ayah.ayahNumber in passedAyahs
                                        )
                                    }
                                }
                                val flowingText = remember(
                                    chunkAyahs,
                                    playingAyahNumber,
                                    defaultInkColor
                                ) {
                                    buildAnnotatedString {
                                        chunkAyahs.forEachIndexed { idx, ayah ->
                                            val isPlaying = ayah.ayahNumber == playingAyahNumber

                                            pushStringAnnotation(
                                                tag = "ayah",
                                                annotation = ayah.ayahNumber.toString()
                                            )
                                            if (isPlaying) {
                                                pushStyle(SpanStyle(background = EmeraldContainer))
                                            }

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
                                            // Non-breaking space keeps the marker attached to its own ayah end
                                            append("\u00A0")
                                            appendInlineContent(
                                                id = "ayah_${ayah.ayahNumber}",
                                                alternateText = QuranCatalog.formatAyahMarker(ayah.ayahNumber)
                                            )

                                            if (isPlaying) {
                                                pop()
                                            }
                                            pop()

                                            // Single crisp space between ayahs (no extra gap)
                                            if (idx < chunkAyahs.lastIndex) {
                                                append(" ")
                                            }
                                        }
                                    }
                                }

                                var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = flowingText,
                                        inlineContent = inlineContent,
                                        fontFamily = AmiriArabic,
                                        fontSize = arabicFontSizeSp.sp,
                                        lineHeight = (arabicFontSizeSp * 2.08f).sp,
                                        color = defaultInkColor,
                                        textAlign = TextAlign.Justify,
                                        onTextLayout = { layoutResult = it },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp)
                                            .pointerInput(flowingText, ayahByNumber) {
                                                detectTapGestures(
                                                    onLongPress = { offset ->
                                                        val lr = layoutResult ?: return@detectTapGestures
                                                        val charOffset = lr.getOffsetForPosition(offset)
                                                            .coerceIn(0, (flowingText.length - 1).coerceAtLeast(0))
                                                        val hit = flowingText
                                                            .getStringAnnotations("ayah", charOffset, charOffset)
                                                            .firstOrNull()
                                                            ?.item
                                                            ?.toIntOrNull()
                                                            ?.let { ayahByNumber[it] }
                                                        if (hit != null) {
                                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            selectedAyahForMenu = hit
                                                        }
                                                    }
                                                )
                                            }
                                            .testTag("flowing_ayah_chunk_$chunkIndex")
                                    )
                                }
                                if (chunkIndex < ayahChunks.lastIndex) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                }
                            }
                        } else {
                            // Translation ON: one paragraph per ayah with inline classic ornate marker ﴿١﴾
                            items(sanitizedAyahs, key = { it.ayahNumber }) { ayah ->
                                val isPlaying = ayah.ayahNumber == playingAyahNumber
                                val isBookmarked = ayah.ayahNumber in bookmarkedAyahs
                                val isPassed = ayah.ayahNumber in passedAyahs
                                val markerId = "ayah_${ayah.ayahNumber}"

                                val inlineContent = remember(
                                    ayah.ayahNumber,
                                    arabicFontSizeSp,
                                    isBookmarked,
                                    isPassed
                                ) {
                                    mapOf(
                                        markerId to buildAyahMarkerInlineContent(
                                            ayahNumber = ayah.ayahNumber,
                                            arabicFontSizeSp = arabicFontSizeSp,
                                            isBookmarked = isBookmarked,
                                            isPassed = isPassed
                                        )
                                    )
                                }

                                val renderedAyahWithMarker: AnnotatedString = remember(
                                    ayah.textUthmani,
                                    ayah.textTajweed,
                                    ayah.ayahNumber,
                                    defaultInkColor
                                ) {
                                    buildAnnotatedString {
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
                                            id = markerId,
                                            alternateText = QuranCatalog.formatAyahMarker(ayah.ayahNumber)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (isPlaying) EmeraldContainer.copy(alpha = 0.55f)
                                            else MaterialTheme.colorScheme.background
                                        )
                                        .combinedClickable(
                                            onClick = {},
                                            onLongClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                selectedAyahForMenu = ayah
                                            }
                                        )
                                        .padding(horizontal = 20.dp, vertical = 16.dp)
                                        .testTag("ayah_item_${ayah.ayahNumber}"),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = renderedAyahWithMarker,
                                            inlineContent = inlineContent,
                                            fontFamily = AmiriArabic,
                                            fontSize = arabicFontSizeSp.sp,
                                            lineHeight = (arabicFontSizeSp * 2.05f).sp,
                                            color = defaultInkColor,
                                            textAlign = TextAlign.Justify,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    Text(
                                        text = ayah.translationId,
                                        style = MaterialTheme.typography.bodyMedium,
                                        lineHeight = 22.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                                    thickness = 0.7.dp,
                                    modifier = Modifier.padding(horizontal = 20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Long-press contextual menu bottom sheet (ONLY: Putar Murottal, Rekam, Penanda Bacaan)
    selectedAyahForMenu?.let { ayah ->
        val isBookmarked = ayah.ayahNumber in bookmarkedAyahs
        val isPlayingThis = playbackState.sourceType == PlaybackSourceType.QARI &&
            playbackState.currentSurah == surahNumber &&
            playbackState.currentAyah == ayah.ayahNumber &&
            playbackState.isPlaying

        ModalBottomSheet(
            onDismissRequest = { selectedAyahForMenu = null },
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "QS. ${surah.nameLatin} · Ayat ${ayah.ayahNumber}",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldPrimary
                    )
                    IconButton(onClick = { selectedAyahForMenu = null }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup")
                    }
                }

                AyahActionRow(
                    icon = if (isPlayingThis) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    title = if (isPlayingThis) "Jeda Murottal" else "Putar Murottal",
                    subtitle = reciter.name,
                    testTag = "menu_play_ayah_${ayah.ayahNumber}",
                    onClick = {
                        selectedAyahForMenu = null
                        if (isPlayingThis) onTogglePlayPause() else onPlayAyah(ayah.ayahNumber)
                    }
                )

                AyahActionRow(
                    icon = Icons.Rounded.Mic,
                    title = "Rekam & Evaluasi Mandiri",
                    subtitle = "Bandingkan bacaan Anda dengan qari pilihan",
                    testTag = "menu_record_ayah_${ayah.ayahNumber}",
                    onClick = {
                        selectedAyahForMenu = null
                        onOpenStudio(matchingTargetId, surahNumber, ayah.ayahNumber)
                    }
                )

                AyahActionRow(
                    icon = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    title = if (isBookmarked) "Hapus Penanda Bacaan" else "Tambah Penanda Bacaan",
                    subtitle = if (isBookmarked) "Ayat ini tersimpan di daftar penanda" else "Simpan untuk kembali dengan cepat",
                    testTag = "menu_bookmark_ayah_${ayah.ayahNumber}",
                    onClick = {
                        selectedAyahForMenu = null
                        onToggleBookmark(ayah.ayahNumber)
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    // Delete downloaded audio confirmation dialog right inside Surah Reader
    if (showDeleteAudioDialog && downloadRecord != null) {
        val sizeMb = "%.1f MB".format(downloadRecord.totalBytes / (1024.0 * 1024.0))
        AlertDialog(
            onDismissRequest = { showDeleteAudioDialog = false },
            title = { Text("Audio Tersedia Luring") },
            text = {
                Text(
                    "Audio ${surah.nameLatin} oleh ${reciter.name} (${downloadRecord.ayahCount} ayat, $sizeMb) tersimpan di perangkat. Hapus file ini untuk menghemat ruang?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteSurahAudio()
                        showDeleteAudioDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError),
                    modifier = Modifier.testTag("reader_confirm_delete_audio")
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Hapus Audio")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAudioDialog = false }) {
                    Text("Tutup")
                }
            }
        )
    }

    if (showReaderOptions) {
        ModalBottomSheet(
            onDismissRequest = { showReaderOptions = false },
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tampilan Bacaan",
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = { showReaderOptions = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.translation_indonesian),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Matikan untuk tampilan mushaf mengalir",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = showTranslation,
                        onCheckedChange = onToggleTranslation,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = EmeraldPrimary
                        )
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Ukuran Huruf Arab (Amiri)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "${arabicFontSizeSp}sp",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldPrimary
                        )
                    }
                    Slider(
                        value = arabicFontSizeSp.toFloat(),
                        onValueChange = { onChangeFontSize(it.toInt()) },
                        valueRange = 22f..42f,
                        colors = SliderDefaults.colors(
                            thumbColor = EmeraldPrimary,
                            activeTrackColor = EmeraldPrimary
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun AyahActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(EmeraldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
