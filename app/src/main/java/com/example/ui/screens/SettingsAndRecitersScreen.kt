package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.audio.DownloadProgress
import com.example.data.cloud.onGoogleSignInClicked
import com.example.data.cloud.signOutGoogle
import com.example.data.local.DownloadedSurahEntity
import com.example.data.model.QuranCatalog
import com.example.data.preferences.UserSettings
import com.example.ui.CloudAccountState
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusErrorContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsAndRecitersScreen(
    settings: UserSettings,
    downloads: List<DownloadedSurahEntity>,
    activeDownloads: Map<String, DownloadProgress>,
    cloudState: CloudAccountState,
    onSelectReciter: (String) -> Unit,
    onDownloadSurah: (reciterId: String, surahNumber: Int) -> Unit,
    onDeleteSurahAudio: (reciterId: String, surahNumber: Int) -> Unit,
    onDeleteAllAudio: () -> Unit,
    onToggleGlobalReminder: (Boolean, Int, Int) -> Unit,
    onTestReminder: () -> Unit,
    onToggleTranslation: (Boolean) -> Unit,
    onChangeFontSize: (Int) -> Unit,
    onSyncNow: () -> Unit,
    onEmitMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLinkingGoogle by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var showDownloadPicker by remember { mutableStateOf(false) }
    var pendingDeleteDownload by remember { mutableStateOf<DownloadedSurahEntity?>(null) }
    var showDeleteAllConfirm by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleGlobalReminder(true, settings.globalReminderHour, settings.globalReminderMinute)
        } else {
            onEmitMessage("Izin notifikasi ditolak")
        }
    }

    val totalBytes = remember(downloads) { downloads.sumOf { it.totalBytes } }
    val totalMb = remember(totalBytes) { "%.1f MB".format(totalBytes / (1024.0 * 1024.0)) }
    val sortedDownloads = remember(downloads) {
        downloads.sortedWith(compareBy({ it.reciterId }, { it.surahNumber }))
    }
    val dateFormat = remember { SimpleDateFormat("dd MMM HH:mm", Locale.forLanguageTag("id-ID")) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.nav_settings),
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Kelola unduhan audio qari, pengingat harian, dan cadangan cloud",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Optional Google Account Cloud Sync Card
        item {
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (cloudState.user != null) Icons.Rounded.CloudDone else Icons.Outlined.CloudOff,
                            contentDescription = null,
                            tint = if (cloudState.user != null) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column {
                            Text(
                                text = if (cloudState.user != null) {
                                    stringResource(R.string.cloud_linked)
                                } else {
                                    stringResource(R.string.cloud_local_only)
                                },
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = if (cloudState.user != null) {
                                    cloudState.user.email ?: cloudState.user.displayName ?: "Akun Google aktif"
                                } else {
                                    "Opsional: tautkan akun Google untuk mencadangkan target & penanda"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (settings.lastSyncMillis > 0L && cloudState.user != null) {
                        Text(
                            text = "Sinkronisasi terakhir: ${dateFormat.format(Date(settings.lastSyncMillis))}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldPrimary
                        )
                    }

                    val shownError = authError ?: cloudState.errorMessage
                    if (shownError != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = StatusErrorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = shownError,
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusError,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    if (cloudState.user == null) {
                        Button(
                            onClick = {
                                authError = null
                                isLinkingGoogle = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onAuthSuccess = {
                                        isLinkingGoogle = false
                                        onEmitMessage("Akun Google berhasil ditautkan")
                                        onSyncNow()
                                    },
                                    onAuthError = { msg ->
                                        isLinkingGoogle = false
                                        authError = msg
                                    },
                                    onAuthCancelled = {
                                        isLinkingGoogle = false
                                    }
                                )
                            },
                            enabled = !isLinkingGoogle,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("link_google_account_button")
                        ) {
                            if (isLinkingGoogle) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text(stringResource(R.string.link_google_account))
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onSyncNow,
                                enabled = !cloudState.isSyncing,
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("sync_cloud_now_button")
                            ) {
                                if (cloudState.isSyncing) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.sync_now))
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    signOutGoogle(credentialManager, scope) {
                                        onEmitMessage("Akun dilepas. Data lokal tetap aman.")
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("unlink_google_account_button")
                            ) {
                                Text(stringResource(R.string.unlink_account))
                            }
                        }
                    }
                }
            }
        }

        // Reciter Selector & Offline Audio Manager
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Qari & Unduhan Audio", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Penyimpanan luring: $totalMb",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = { showDownloadPicker = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("download_new_surah_button")
                ) {
                    Icon(Icons.Outlined.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Unduh")
                }
            }
        }

        items(QuranCatalog.reciters, key = { it.id }) { reciter ->
            val selected = settings.activeReciterId == reciter.id
            val offlineCount = downloads.count { it.reciterId == reciter.id }
            Surface(
                onClick = { onSelectReciter(reciter.id) },
                shape = RoundedCornerShape(16.dp),
                color = if (selected) EmeraldContainer else MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reciter_item_${reciter.id}")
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
                        Icon(
                            imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (selected) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column {
                            Text(
                                text = reciter.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${reciter.origin} · ${reciter.style} · ${reciter.bitrate} kbps",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (offlineCount > 0) {
                        Surface(shape = RoundedCornerShape(50), color = Color.White) {
                            Text(
                                text = "$offlineCount surat",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Active Downloads Progress
        if (activeDownloads.isNotEmpty()) {
            item {
                Text("Sedang Mengunduh", style = MaterialTheme.typography.titleSmall)
            }
            items(activeDownloads.entries.toList(), key = { it.key }) { (_, prog) ->
                val surah = QuranCatalog.surahByNumber(prog.surahNumber)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (prog.isFailed) {
                                "Gagal mengunduh ${surah.nameLatin}: ${prog.errorMessage}"
                            } else {
                                "Mengunduh ${surah.nameLatin} (${prog.currentAyah}/${prog.totalAyahs} ayat)"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (prog.isFailed) StatusError else EmeraldPrimary
                        )
                        if (!prog.isFailed) {
                            LinearProgressIndicator(
                                progress = { prog.fraction },
                                color = EmeraldPrimary,
                                trackColor = Color.White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }
        }

        // Downloaded Surahs across all reciters
        if (sortedDownloads.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Audio Luring Tersimpan", style = MaterialTheme.typography.titleSmall)
                    TextButton(
                        onClick = { showDeleteAllConfirm = true },
                        modifier = Modifier.testTag("delete_all_audio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            tint = StatusError,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Hapus Semua",
                            color = StatusError,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
            items(sortedDownloads, key = { "${it.reciterId}_${it.surahNumber}" }) { dl ->
                val surah = QuranCatalog.surahByNumber(dl.surahNumber)
                val reciter = QuranCatalog.reciterById(dl.reciterId)
                val sizeMb = "%.1f MB".format(dl.totalBytes / (1024.0 * 1024.0))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("downloaded_audio_${dl.reciterId}_${dl.surahNumber}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.OfflinePin, contentDescription = null, tint = EmeraldPrimary)
                            Column {
                                Text(
                                    text = "${surah.number}. ${surah.nameLatin}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "${reciter.name} · ${dl.ayahCount} ayat · $sizeMb",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = { pendingDeleteDownload = dl },
                            modifier = Modifier.testTag("delete_audio_${dl.reciterId}_${dl.surahNumber}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Hapus audio ${surah.nameLatin}",
                                tint = StatusError
                            )
                        }
                    }
                }
            }
        }

        // Daily Reminder Card
        item {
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsActive,
                                contentDescription = null,
                                tint = EmeraldPrimary
                            )
                            Column {
                                Text("Pengingat Harian", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Pukul %02d:%02d setiap hari".format(
                                        settings.globalReminderHour,
                                        settings.globalReminderMinute
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.globalReminderEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (!granted) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        return@Switch
                                    }
                                }
                                onToggleGlobalReminder(
                                    enabled,
                                    settings.globalReminderHour,
                                    settings.globalReminderMinute
                                )
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = EmeraldPrimary
                            ),
                            modifier = Modifier.testTag("global_reminder_switch")
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5 to 0, 5 to 30, 18 to 30, 20 to 0).forEach { (h, m) ->
                            val selected = settings.globalReminderHour == h && settings.globalReminderMinute == m
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    onToggleGlobalReminder(settings.globalReminderEnabled, h, m)
                                },
                                label = { Text("%02d:%02d".format(h, m)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldContainer,
                                    selectedLabelColor = EmeraldPrimary
                                )
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED
                                if (!granted) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    return@OutlinedButton
                                }
                            }
                            onTestReminder()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("test_reminder_button")
                    ) {
                        Text("Kirim Notifikasi Uji Coba")
                    }
                }
            }
        }

        // Reading Preferences
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Preferensi Bacaan", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Terjemahan Indonesia", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = settings.showTranslation,
                            onCheckedChange = onToggleTranslation,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = EmeraldPrimary
                            ),
                            modifier = Modifier.testTag("settings_translation_switch")
                        )
                    }
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Ukuran Huruf Arab", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${settings.arabicFontSizeSp}sp",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldPrimary
                            )
                        }
                        Slider(
                            value = settings.arabicFontSizeSp.toFloat(),
                            onValueChange = { onChangeFontSize(it.toInt()) },
                            valueRange = 22f..40f,
                            colors = SliderDefaults.colors(
                                thumbColor = EmeraldPrimary,
                                activeTrackColor = EmeraldPrimary
                            )
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showDownloadPicker) {
        var query by remember { mutableStateOf("") }
        val filtered = remember(query) {
            val q = query.trim().lowercase()
            QuranCatalog.surahs.filter {
                q.isEmpty() || it.nameLatin.lowercase().contains(q) || it.number.toString() == q
            }
        }
        val activeReciter = QuranCatalog.reciterById(settings.activeReciterId)
        AlertDialog(
            onDismissRequest = { showDownloadPicker = false },
            title = { Text("Unduh Audio · ${activeReciter.name}") },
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
                    LazyColumn(modifier = Modifier.height(320.dp)) {
                        items(filtered, key = { it.number }) { item ->
                            val alreadyDownloaded = downloads.any {
                                it.reciterId == settings.activeReciterId && it.surahNumber == item.number
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (!alreadyDownloaded) {
                                            onDownloadSurah(settings.activeReciterId, item.number)
                                        }
                                        showDownloadPicker = false
                                    }
                                    .padding(vertical = 12.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${item.number}. ${item.nameLatin}", style = MaterialTheme.typography.bodyMedium)
                                if (alreadyDownloaded) {
                                    Icon(
                                        Icons.Rounded.OfflinePin,
                                        contentDescription = "Sudah diunduh",
                                        tint = EmeraldPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Text(
                                        "Unduh",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmeraldPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDownloadPicker = false }) { Text("Tutup") }
            }
        )
    }

    pendingDeleteDownload?.let { dl ->
        val surah = QuranCatalog.surahByNumber(dl.surahNumber)
        val reciter = QuranCatalog.reciterById(dl.reciterId)
        val sizeMb = "%.1f MB".format(dl.totalBytes / (1024.0 * 1024.0))
        AlertDialog(
            onDismissRequest = { pendingDeleteDownload = null },
            title = { Text("Hapus Audio Murottal?") },
            text = {
                Text(
                    "Audio ${surah.nameLatin} oleh ${reciter.name} ($sizeMb) akan dihapus dari penyimpanan luring perangkat."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteSurahAudio(dl.reciterId, dl.surahNumber)
                        pendingDeleteDownload = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError),
                    modifier = Modifier.testTag("confirm_delete_audio_button")
                ) {
                    Text("Hapus Audio")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteDownload = null }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showDeleteAllConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteAllConfirm = false },
            title = { Text("Hapus Semua Audio?") },
            text = {
                Text(
                    "Seluruh ${downloads.size} file audio murottal luring ($totalMb) akan dihapus dari perangkat. Anda dapat mengunduhnya kembali kapan saja."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAllAudio()
                        showDeleteAllConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError),
                    modifier = Modifier.testTag("confirm_delete_all_audio_button")
                ) {
                    Text("Hapus Semua")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllConfirm = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
