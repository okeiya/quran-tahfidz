package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.MurattalViewModel
import com.example.ui.screens.HafalanScreen
import com.example.ui.screens.HafalanTargetDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MushafListScreen
import com.example.ui.screens.RecitationStudioScreen
import com.example.ui.screens.SettingsAndRecitersScreen
import com.example.ui.screens.SurahReaderScreen
import com.example.ui.screens.TajwidScreen
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MurattalTheme
import java.net.URLDecoder
import java.net.URLEncoder

private object Routes {
    const val HOME = "home"
    const val MUSHAF = "mushaf"
    const val TAJWID = "tajwid"
    const val HAFALAN = "hafalan"
    const val TARGET_DETAIL = "target_detail/{targetId}"
    const val SETTINGS = "settings"
    const val READER = "reader/{surahNumber}/{initialAyah}"
    const val STUDIO = "studio/{surahNumber}/{ayahNumber}?targetId={targetId}"

    fun targetDetail(targetId: String): String {
        val encoded = URLEncoder.encode(targetId, "UTF-8")
        return "target_detail/$encoded"
    }
    fun reader(surahNumber: Int, initialAyah: Int = 1) = "reader/$surahNumber/$initialAyah"
    fun studio(targetId: String, surahNumber: Int, ayahNumber: Int): String {
        val encoded = URLEncoder.encode(targetId, "UTF-8")
        return "studio/$surahNumber/$ayahNumber?targetId=$encoded"
    }
}

private data class TopLevelTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelTabs = listOf(
    TopLevelTab(Routes.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    TopLevelTab(Routes.MUSHAF, R.string.nav_mushaf, Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_mushaf"),
    TopLevelTab(Routes.TAJWID, R.string.nav_tajwid, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_tajwid"),
    TopLevelTab(Routes.HAFALAN, R.string.nav_hafalan, Icons.Rounded.Mic, Icons.Outlined.Mic, "nav_hafalan"),
    TopLevelTab(Routes.SETTINGS, R.string.nav_settings, Icons.Rounded.Tune, Icons.Outlined.Tune, "nav_settings")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MurattalTheme {
                MurattalApp()
            }
        }
    }
}

@Composable
fun MurattalApp(vm: MurattalViewModel = viewModel()) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    fun maybeRequestNotificationPermission() {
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

    val settings by vm.settings.collectAsStateWithLifecycle()
    val bookmarks by vm.bookmarks.collectAsStateWithLifecycle()
    val targets by vm.targets.collectAsStateWithLifecycle()
    val evaluations by vm.allEvaluations.collectAsStateWithLifecycle()
    val downloads by vm.downloads.collectAsStateWithLifecycle()
    val activeDownloads by vm.activeDownloads.collectAsStateWithLifecycle()
    val surahLoadStates by vm.surahLoadState.collectAsStateWithLifecycle()
    val playbackState by vm.playbackState.collectAsStateWithLifecycle()
    val recordingState by vm.recordingState.collectAsStateWithLifecycle()
    val cloudState by vm.cloudState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        vm.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(playbackState.errorMessage) {
        playbackState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.audioPlayer.clearError()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showChrome = currentRoute in topLevelTabs.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.background,
                        tonalElevation = 0.dp
                    ) {
                        topLevelTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(Routes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes), maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = EmeraldPrimary,
                                    selectedTextColor = EmeraldPrimary,
                                    indicatorColor = EmeraldContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.background
                    ) {
                        topLevelTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(Routes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes), maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = EmeraldPrimary,
                                    selectedTextColor = EmeraldPrimary,
                                    indicatorColor = EmeraldContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                bookmarks = bookmarks,
                                targets = targets,
                                downloads = downloads,
                                activeReciterId = settings.activeReciterId,
                                isCloudLinked = cloudState.user != null,
                                onOpenMushaf = {
                                    navController.navigate(Routes.MUSHAF) {
                                        popUpTo(Routes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onOpenTajwid = {
                                    navController.navigate(Routes.TAJWID) {
                                        popUpTo(Routes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onOpenSurah = { surah, ayah ->
                                    navController.navigate(Routes.reader(surah, ayah))
                                },
                                onOpenHafalan = {
                                    navController.navigate(Routes.HAFALAN) {
                                        popUpTo(Routes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onCreateTarget = { surahNum, start, end, days, hour, minute, reminderOn ->
                                    if (reminderOn) maybeRequestNotificationPermission()
                                    vm.createHafalanTarget(
                                        surahNumber = surahNum,
                                        startAyah = start,
                                        endAyah = end,
                                        durationDays = days,
                                        reminderHour = hour,
                                        reminderMinute = minute,
                                        reminderEnabled = reminderOn,
                                        onCreated = { newTargetId ->
                                            navController.navigate(Routes.HAFALAN) {
                                                popUpTo(Routes.HOME) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                            navController.navigate(Routes.targetDetail(newTargetId))
                                        }
                                    )
                                },
                                onOpenStudio = { targetId, surah, ayah ->
                                    navController.navigate(Routes.studio(targetId, surah, ayah))
                                },
                                onOpenSettings = {
                                    navController.navigate(Routes.SETTINGS) {
                                        popUpTo(Routes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }

                        composable(Routes.MUSHAF) {
                            MushafListScreen(
                                bookmarks = bookmarks,
                                downloads = downloads,
                                activeReciterId = settings.activeReciterId,
                                onOpenSurah = { surah, ayah ->
                                    navController.navigate(Routes.reader(surah, ayah))
                                },
                                onDeleteBookmark = vm::deleteBookmark
                            )
                        }

                        composable(Routes.TAJWID) {
                            TajwidScreen(
                                activeReciterId = settings.activeReciterId,
                                playbackState = playbackState,
                                onPlayExampleAudio = { surah, ayah ->
                                    vm.playQariAyah(surah, ayah, null)
                                },
                                onTogglePlayPause = { vm.audioPlayer.togglePlayPause() },
                                onStopAudio = { vm.audioPlayer.stop() },
                                onOpenInMushaf = { surah, ayah ->
                                    navController.navigate(Routes.reader(surah, ayah))
                                }
                            )
                        }

                        composable(Routes.HAFALAN) {
                            HafalanScreen(
                                targets = targets,
                                evaluations = evaluations,
                                onCreateTarget = { surahNum, start, end, days, hour, minute, reminderOn ->
                                    vm.createHafalanTarget(
                                        surahNumber = surahNum,
                                        startAyah = start,
                                        endAyah = end,
                                        durationDays = days,
                                        reminderHour = hour,
                                        reminderMinute = minute,
                                        reminderEnabled = reminderOn,
                                        onCreated = { newTargetId ->
                                            navController.navigate(Routes.targetDetail(newTargetId))
                                        }
                                    )
                                },
                                onUpdateReminder = vm::updateTargetReminder,
                                onDeleteTarget = vm::deleteTarget,
                                onOpenTargetDetail = { targetId ->
                                    navController.navigate(Routes.targetDetail(targetId))
                                },
                                onOpenSurah = { surah, ayah ->
                                    navController.navigate(Routes.reader(surah, ayah))
                                }
                            )
                        }

                        composable(
                            route = Routes.TARGET_DETAIL,
                            arguments = listOf(
                                navArgument("targetId") { type = NavType.StringType }
                            )
                        ) { entry ->
                            val rawTargetId = entry.arguments?.getString("targetId").orEmpty()
                            val targetId = remember(rawTargetId) {
                                try {
                                    URLDecoder.decode(rawTargetId, "UTF-8")
                                } catch (_: Exception) {
                                    rawTargetId
                                }
                            }
                            val target = targets.firstOrNull { it.id == targetId }
                            HafalanTargetDetailScreen(
                                target = target,
                                evaluations = evaluations,
                                onBack = { navController.popBackStack() },
                                onUpdateReminder = vm::updateTargetReminder,
                                onDeleteTarget = vm::deleteTarget,
                                onOpenStudio = { id, surah, ayah ->
                                    navController.navigate(Routes.studio(id, surah, ayah))
                                },
                                onOpenSurah = { surah, ayah ->
                                    navController.navigate(Routes.reader(surah, ayah))
                                }
                            )
                        }

                        composable(Routes.SETTINGS) {
                            SettingsAndRecitersScreen(
                                settings = settings,
                                downloads = downloads,
                                activeDownloads = activeDownloads,
                                cloudState = cloudState,
                                onSelectReciter = vm::setActiveReciter,
                                onDownloadSurah = vm::downloadSurahAudio,
                                onDeleteSurahAudio = vm::deleteSurahAudio,
                                onDeleteAllAudio = vm::deleteAllAudio,
                                onToggleGlobalReminder = vm::toggleGlobalReminder,
                                onTestReminder = vm::sendTestReminder,
                                onToggleTranslation = vm::setShowTranslation,
                                onChangeFontSize = vm::setArabicFontSize,
                                onSyncNow = vm::syncCloudNow,
                                onEmitMessage = vm::emitMessage
                            )
                        }

                        composable(
                            route = Routes.READER,
                            arguments = listOf(
                                navArgument("surahNumber") { type = NavType.IntType },
                                navArgument("initialAyah") { type = NavType.IntType }
                            )
                        ) { entry ->
                            val surahNumber = entry.arguments?.getInt("surahNumber") ?: 1
                            val initialAyah = entry.arguments?.getInt("initialAyah") ?: 1

                            LaunchedEffect(surahNumber) {
                                vm.loadSurah(surahNumber)
                            }

                            val dlKey = "${settings.activeReciterId}_$surahNumber"
                            SurahReaderScreen(
                                surahNumber = surahNumber,
                                initialAyah = initialAyah,
                                loadState = surahLoadStates[surahNumber],
                                showTranslation = settings.showTranslation,
                                arabicFontSizeSp = settings.arabicFontSizeSp,
                                activeReciterId = settings.activeReciterId,
                                bookmarks = bookmarks,
                                targets = targets,
                                downloads = downloads,
                                downloadProgress = activeDownloads[dlKey],
                                playbackState = playbackState,
                                onBack = { navController.popBackStack() },
                                onRetry = { vm.loadSurah(surahNumber, forceRefresh = true) },
                                onToggleTranslation = vm::setShowTranslation,
                                onChangeFontSize = vm::setArabicFontSize,
                                onToggleBookmark = { ayah -> vm.toggleBookmark(surahNumber, ayah) },
                                onPlayAyah = { ayah -> vm.playQariAyah(surahNumber, ayah, ayah + 1) },
                                onTogglePlayPause = { vm.audioPlayer.togglePlayPause() },
                                onToggleLoop = { vm.audioPlayer.toggleLoop() },
                                onChangeSpeed = { vm.audioPlayer.setSpeed(it) },
                                onStopAudio = { vm.audioPlayer.stop() },
                                onDownloadSurah = {
                                    vm.downloadSurahAudio(settings.activeReciterId, surahNumber)
                                },
                                onDeleteSurahAudio = {
                                    vm.deleteSurahAudio(settings.activeReciterId, surahNumber)
                                },
                                onOpenStudio = { targetId, s, a ->
                                    navController.navigate(Routes.studio(targetId, s, a))
                                }
                            )
                        }

                        composable(
                            route = Routes.STUDIO,
                            arguments = listOf(
                                navArgument("surahNumber") { type = NavType.IntType },
                                navArgument("ayahNumber") { type = NavType.IntType },
                                navArgument("targetId") {
                                    type = NavType.StringType
                                    defaultValue = ""
                                }
                            )
                        ) { entry ->
                            val surahNumber = entry.arguments?.getInt("surahNumber") ?: 1
                            val ayahNumber = entry.arguments?.getInt("ayahNumber") ?: 1
                            val rawTargetId = entry.arguments?.getString("targetId").orEmpty()
                            val targetId = remember(rawTargetId) {
                                try {
                                    URLDecoder.decode(rawTargetId, "UTF-8")
                                } catch (_: Exception) {
                                    rawTargetId
                                }
                            }

                            LaunchedEffect(surahNumber) {
                                vm.loadSurah(surahNumber)
                            }

                            val studioTarget = remember(targets, targetId) {
                                targets.firstOrNull { it.id == targetId }
                            }

                            RecitationStudioScreen(
                                targetId = targetId,
                                target = studioTarget,
                                surahNumber = surahNumber,
                                initialAyah = ayahNumber,
                                loadState = surahLoadStates[surahNumber],
                                activeReciterId = settings.activeReciterId,
                                isAyahDownloaded = vm::isAyahDownloaded,
                                evaluations = evaluations,
                                playbackState = playbackState,
                                recordingState = recordingState,
                                showTranslationDefault = settings.showTranslation,
                                onBack = { navController.popBackStack() },
                                onRetryLoad = { vm.loadSurah(surahNumber, forceRefresh = true) },
                                onPlayQari = { ayah -> vm.playQariAyah(surahNumber, ayah, null) },
                                onPlayQariRange = { start, end ->
                                    vm.playQariAyah(surahNumber, start, start + 1, endAyahLimit = end)
                                },
                                onPlayRecording = { path, ayah ->
                                    vm.audioPlayer.playRecording(path, surahNumber, ayah)
                                },
                                onPlayCompareAB = { ayah, path ->
                                    vm.playCompareAB(surahNumber, ayah, path)
                                },
                                onTogglePlayPause = { vm.audioPlayer.togglePlayPause() },
                                onToggleLoop = { vm.audioPlayer.toggleLoop() },
                                onChangeSpeed = { vm.audioPlayer.setSpeed(it) },
                                onStopAudio = { vm.audioPlayer.stop() },
                                onStartRecording = { ayah ->
                                    vm.voiceRecorder.startRecording(surahNumber, ayah)
                                },
                                onStopRecording = { vm.voiceRecorder.stopRecording() },
                                onLoadExistingRecording = { path, dur ->
                                    vm.voiceRecorder.setExistingRecording(path, dur)
                                },
                                onSaveEvaluation = { tId, sNum, aNum, recPath, durMs, accLet, accMad, accFlu, status, note, markWhole ->
                                    vm.saveSelfEvaluation(
                                        targetId = tId,
                                        surahNumber = sNum,
                                        ayahNumber = aNum,
                                        recordingPath = recPath,
                                        durationMs = durMs,
                                        accuracyLetters = accLet,
                                        accuracyMad = accMad,
                                        accuracyFluency = accFlu,
                                        status = status,
                                        note = note,
                                        markWholeTarget = markWhole,
                                        onSaved = {
                                            if (markWhole && tId.isNotBlank()) {
                                                val prevRoute = navController.previousBackStackEntry?.destination?.route
                                                if (prevRoute == Routes.TARGET_DETAIL) {
                                                    navController.popBackStack()
                                                } else {
                                                    navController.navigate(Routes.targetDetail(tId)) {
                                                        popUpTo(Routes.STUDIO) { inclusive = true }
                                                    }
                                                }
                                            }
                                        }
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
