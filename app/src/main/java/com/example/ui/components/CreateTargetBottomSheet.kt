package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.QuranCatalog
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import kotlinx.coroutines.launch
import kotlin.math.ceil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTargetBottomSheet(
    onDismiss: () -> Unit,
    onSave: (
        surahNumber: Int,
        startAyah: Int,
        endAyah: Int,
        durationDays: Int,
        reminderHour: Int,
        reminderMinute: Int,
        reminderEnabled: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    var selectedSurahNumber by remember { mutableIntStateOf(67) } // Al-Mulk popular default
    val surah = QuranCatalog.surahByNumber(selectedSurahNumber)

    var startAyahText by remember(selectedSurahNumber) { mutableStateOf("1") }
    var endAyahText by remember(selectedSurahNumber) {
        mutableStateOf(minOf(10, surah.ayahCount).toString())
    }
    var durationText by remember { mutableStateOf("7") }
    var reminderEnabled by remember { mutableStateOf(true) }
    var reminderHour by remember { mutableIntStateOf(5) }
    var reminderMinute by remember { mutableIntStateOf(30) }
    var showSurahPicker by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    val startVal = startAyahText.toIntOrNull()?.coerceIn(1, surah.ayahCount) ?: 1
    val endVal = endAyahText.toIntOrNull()?.coerceIn(startVal, surah.ayahCount) ?: startVal
    val daysVal = durationText.toIntOrNull()?.coerceIn(1, 3650) ?: 7
    val totalAyahs = (endVal - startVal + 1).coerceAtLeast(1)
    val pacePerDay = ceil(totalAyahs.toDouble() / daysVal.toDouble()).toInt()

    ModalBottomSheet(
        onDismissRequest = {
            if (!isSaving) onDismiss()
        },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Buat Target Hafalan", style = MaterialTheme.typography.titleLarge)
                IconButton(
                    onClick = {
                        scope.launch {
                            sheetState.hide()
                        }.invokeOnCompletion {
                            onDismiss()
                        }
                    }
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Tutup")
                }
            }

            Surface(
                onClick = { showSurahPicker = true },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_target_surah_picker")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Surat Pilihan",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${surah.number}. ${surah.nameLatin} (${surah.ayahCount} ayat)",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Text(
                        text = "Ubah",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldPrimary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = startAyahText,
                    onValueChange = { startAyahText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Ayat Mulai") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("create_target_start_ayah")
                )
                OutlinedTextField(
                    value = endAyahText,
                    onValueChange = { endAyahText = it.filter(Char::isDigit).take(3) },
                    label = { Text("Sampai Ayat") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("create_target_end_ayah")
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Lama Target (Hari)", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(3, 7, 14, 30).forEach { preset ->
                        FilterChip(
                            selected = durationText == preset.toString(),
                            onClick = { durationText = preset.toString() },
                            label = { Text("$preset hr") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldContainer,
                                selectedLabelColor = EmeraldPrimary
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it.filter(Char::isDigit).take(4) },
                    label = { Text("Durasi kustom (hari)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_target_duration")
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EmeraldContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Ringkasan: $totalAyahs ayat dalam $daysVal hari (~$pacePerDay ayat/hari)",
                    style = MaterialTheme.typography.labelLarge,
                    color = EmeraldPrimary,
                    modifier = Modifier.padding(14.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Pengingat Harian", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Notifikasi rutin setiap pukul %02d:%02d".format(reminderHour, reminderMinute),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = reminderEnabled,
                    onCheckedChange = { reminderEnabled = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = EmeraldPrimary
                    )
                )
            }

            if (reminderEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(5 to 0, 5 to 30, 18 to 30, 20 to 0).forEach { (h, m) ->
                        val selected = reminderHour == h && reminderMinute == m
                        FilterChip(
                            selected = selected,
                            onClick = {
                                reminderHour = h
                                reminderMinute = m
                            },
                            label = { Text("%02d:%02d".format(h, m)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldContainer,
                                selectedLabelColor = EmeraldPrimary
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                enabled = !isSaving,
                onClick = {
                    if (isSaving) return@Button
                    isSaving = true
                    showSurahPicker = false
                    val savedSurah = selectedSurahNumber
                    val savedStart = startVal
                    val savedEnd = endVal
                    val savedDays = daysVal
                    val savedHour = reminderHour
                    val savedMinute = reminderMinute
                    val savedReminderOn = reminderEnabled
                    scope.launch {
                        try {
                            sheetState.hide()
                        } catch (_: Exception) {
                            // Ignore animation cancellation if host leaves immediately
                        }
                        onSave(
                            savedSurah,
                            savedStart,
                            savedEnd,
                            savedDays,
                            savedHour,
                            savedMinute,
                            savedReminderOn
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("create_target_save_button")
            ) {
                Text("Simpan Target Hafalan")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showSurahPicker) {
        var query by remember { mutableStateOf("") }
        val filtered = remember(query) {
            val q = query.trim().lowercase()
            QuranCatalog.surahs.filter {
                q.isEmpty() || it.nameLatin.lowercase().contains(q) || it.number.toString() == q
            }
        }
        AlertDialog(
            onDismissRequest = { showSurahPicker = false },
            title = { Text("Pilih Surat") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Cari surat…") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyColumn(modifier = Modifier.height(300.dp)) {
                        items(filtered, key = { it.number }) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedSurahNumber = item.number
                                        showSurahPicker = false
                                    }
                                    .padding(vertical = 12.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${item.number}. ${item.nameLatin}", style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "${item.ayahCount} ayat",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSurahPicker = false }) { Text("Tutup") }
            }
        )
    }
}
