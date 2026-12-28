package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.PlaybackSourceType
import com.example.audio.PlaybackState
import com.example.data.model.QuranCatalog
import com.example.data.tajweed.TajweedChapter
import com.example.data.tajweed.TajweedLessonsCatalog
import com.example.data.tajweed.TajweedParser
import com.example.data.tajweed.TajweedSubRule
import com.example.ui.theme.AmiriArabic
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary

@Composable
fun TajwidScreen(
    activeReciterId: String,
    playbackState: PlaybackState,
    onPlayExampleAudio: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onStopAudio: () -> Unit,
    onOpenInMushaf: (surahNumber: Int, ayahNumber: Int) -> Unit
) {
    val reciter = remember(activeReciterId) { QuranCatalog.reciterById(activeReciterId) }
    var searchQuery by remember { mutableStateOf("") }
    var expandedChapterIds by remember {
        mutableStateOf(setOf(TajweedLessonsCatalog.chapters.first().id))
    }

    val filteredChapters by remember(searchQuery) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) {
                TajweedLessonsCatalog.chapters
            } else {
                TajweedLessonsCatalog.chapters.mapNotNull { chapter ->
                    val chapterMatches = chapter.title.lowercase().contains(q) ||
                        "bab ${chapter.chapterNumber}".contains(q) ||
                        chapter.summary.lowercase().contains(q)
                    if (chapterMatches) {
                        chapter
                    } else {
                        val matchingRules = chapter.subRules.filter { rule ->
                            rule.title.lowercase().contains(q) ||
                                (rule.groupLabel?.lowercase()?.contains(q) == true) ||
                                rule.shortDescription.lowercase().contains(q) ||
                                rule.readingGuide.lowercase().contains(q)
                        }
                        if (matchingRules.isNotEmpty()) {
                            chapter.copy(subRules = matchingRules)
                        } else {
                            null
                        }
                    }
                }
            }
        }
    }

    val totalMatchingRules = remember(filteredChapters) {
        filteredChapters.sumOf { it.subRules.size }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Materi Tajwid",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Bab 1–8 lengkap dengan panduan baca dan contoh audio ${reciter.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari hukum bacaan, mis. Iqlab, Mad, Ra'…") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Cari materi tajwid"
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Hapus pencarian")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tajwid_search_input")
                )
            }

            if (searchQuery.isNotBlank()) {
                item {
                    Text(
                        text = "Ditemukan $totalMatchingRules materi dalam ${filteredChapters.size} bab",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldPrimary
                    )
                }
            }

            if (filteredChapters.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Materi tidak ditemukan",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Coba kata kunci lain seperti Izhar, Ghunnah, Qalqalah, atau Mad.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            items(filteredChapters, key = { it.id }) { chapter ->
                val isExpanded = searchQuery.isNotBlank() || chapter.id in expandedChapterIds
                TajwidChapterAccordion(
                    chapter = chapter,
                    isExpanded = isExpanded,
                    playbackState = playbackState,
                    onToggleExpand = {
                        expandedChapterIds = if (chapter.id in expandedChapterIds) {
                            expandedChapterIds - chapter.id
                        } else {
                            expandedChapterIds + chapter.id
                        }
                    },
                    onPlayExample = { surah, ayah ->
                        val isSame = playbackState.sourceType == PlaybackSourceType.QARI &&
                            playbackState.currentSurah == surah &&
                            playbackState.currentAyah == ayah &&
                            (playbackState.isPlaying || playbackState.isPreparing)
                        if (isSame) onTogglePlayPause() else onPlayExampleAudio(surah, ayah)
                    },
                    onOpenInMushaf = onOpenInMushaf
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }

        // Sticky minimalist player bar when playing a Tajwid example
        AnimatedVisibility(
            visible = playbackState.sourceType == PlaybackSourceType.QARI &&
                (playbackState.isPlaying || playbackState.isPreparing)
        ) {
            val surah = QuranCatalog.surahByNumber(playbackState.currentSurah)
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
                            text = "Contoh: QS. ${surah.nameLatin}:${playbackState.currentAyah}",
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
                            onClick = onTogglePlayPause,
                            modifier = Modifier.testTag("tajwid_player_toggle")
                        ) {
                            if (playbackState.isPreparing) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Putar atau jeda",
                                    tint = Color.White
                                )
                            }
                        }
                        IconButton(
                            onClick = onStopAudio,
                            modifier = Modifier.testTag("tajwid_player_stop")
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
}

@Composable
private fun TajwidChapterAccordion(
    chapter: TajweedChapter,
    isExpanded: Boolean,
    playbackState: PlaybackState,
    onToggleExpand: () -> Unit,
    onPlayExample: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onOpenInMushaf: (surahNumber: Int, ayahNumber: Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tajwid_chapter_${chapter.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = onToggleExpand,
                color = Color.Transparent,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tajwid_chapter_header_${chapter.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(EmeraldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = chapter.chapterNumber.toString(),
                                style = MaterialTheme.typography.titleSmall,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Bab ${chapter.chapterNumber}: ${chapter.title}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${chapter.subRules.size} hukum bacaan",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldPrimary
                            )
                        }
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (isExpanded) "Tutup bab" else "Buka bab",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    )
                    Text(
                        text = chapter.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    var lastGroupLabel: String? = null
                    chapter.subRules.forEach { rule ->
                        if (rule.groupLabel != null && rule.groupLabel != lastGroupLabel) {
                            lastGroupLabel = rule.groupLabel
                            Text(
                                text = rule.groupLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                            )
                        }
                        TajwidSubRuleCard(
                            rule = rule,
                            playbackState = playbackState,
                            onPlayExample = { onPlayExample(rule.exampleSurah, rule.exampleAyah) },
                            onOpenInMushaf = { onOpenInMushaf(rule.exampleSurah, rule.exampleAyah) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TajwidSubRuleCard(
    rule: TajweedSubRule,
    playbackState: PlaybackState,
    onPlayExample: () -> Unit,
    onOpenInMushaf: () -> Unit
) {
    val surah = remember(rule.exampleSurah) { QuranCatalog.surahByNumber(rule.exampleSurah) }
    val isActiveExample = playbackState.sourceType == PlaybackSourceType.QARI &&
        playbackState.currentSurah == rule.exampleSurah &&
        playbackState.currentAyah == rule.exampleAyah &&
        (playbackState.isPlaying || playbackState.isPreparing)

    val defaultInk = MaterialTheme.colorScheme.onSurface
    val coloredArabic = remember(rule.exampleArabicTajweed, rule.highlightRule, defaultInk) {
        TajweedParser.parseToAnnotatedString(
            tajweedText = rule.exampleArabicTajweed,
            fallbackUthmani = TajweedParser.stripMarkup(rule.exampleArabicTajweed),
            defaultColor = defaultInk,
            highlightOnlyRule = rule.highlightRule
        )
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tajwid_rule_${rule.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = rule.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = rule.shortDescription,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 19.sp
            )

            // Specific reading guide box
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EmeraldContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Cara Membaca",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = rule.readingGuide,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 18.sp
                    )
                }
            }

            // Arabic example in Amiri with matching Tajwid color highlight
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = coloredArabic,
                            fontFamily = AmiriArabic,
                            fontSize = 25.sp,
                            lineHeight = 46.sp,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "QS. ${surah.nameLatin}: ${rule.exampleAyah}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onPlayExample,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isActiveExample) EmeraldPrimary else EmeraldContainer,
                                    contentColor = if (isActiveExample) Color.White else EmeraldPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("tajwid_play_${rule.id}")
                            ) {
                                Icon(
                                    imageVector = if (isActiveExample && playbackState.isPlaying) {
                                        Icons.Rounded.Pause
                                    } else {
                                        Icons.Rounded.PlayArrow
                                    },
                                    contentDescription = "Putar contoh bacaan",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isActiveExample && playbackState.isPlaying) "Jeda" else "Dengar",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            OutlinedButton(
                                onClick = onOpenInMushaf,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("tajwid_open_mushaf_${rule.id}")
                            ) {
                                Text(
                                    text = "Mushaf",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Buka di Mushaf",
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
