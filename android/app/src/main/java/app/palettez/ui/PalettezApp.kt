package app.palettez.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.core.content.pm.PackageInfoCompat
import app.palettez.fonts.FontsScreen
import app.palettez.fonts.FontsViewModel
import app.palettez.grid.GridScreen
import app.palettez.grid.GridViewModel
import app.palettez.onboarding.OnboardingScreen
import app.palettez.palette.PaletteScreen
import app.palettez.palette.PaletteViewModel
import app.palettez.settings.SettingsScreen
import app.palettez.settings.SettingsViewModel
import app.palettez.ui.components.FloatingTabBar
import app.palettez.ui.components.PalettezTab
import app.palettez.ui.components.PalettezToastHost
import app.palettez.ui.components.PalettezToastHostState
import app.palettez.ui.theme.PalettezTheme
import app.palettez.update.RemoteReleaseInfo
import app.palettez.update.UpdateAvailableDialog
import app.palettez.update.UpdateCheckResult
import app.palettez.update.UpdateChecker
import app.palettez.update.WhatsNewDialog
import app.palettez.update.WhatsNewRegistry
import app.palettez.util.LocalMessenger
import kotlinx.coroutines.launch

@Composable
fun PalettezApp(
    paletteViewModel: PaletteViewModel,
    settingsViewModel: SettingsViewModel,
) {
    val context = LocalContext.current
    val gridViewModel: GridViewModel = viewModel()
    val fontsViewModel: FontsViewModel = viewModel()
    val settings by settingsViewModel.settings.collectAsState()

    var currentTab by rememberSaveable { mutableStateOf(PalettezTab.Palette) }
    var isSubscreenActive by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showReplayIntro by rememberSaveable { mutableStateOf(false) }
    var showWhatsNew by rememberSaveable { mutableStateOf(false) }
    var availableUpdate by remember { mutableStateOf<RemoteReleaseInfo?>(null) }
    val toastState = remember { PalettezToastHostState() }
    val scope = rememberCoroutineScope()

    fun getCurrentVersionCode(): Int = try {
        val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        PackageInfoCompat.getLongVersionCode(pInfo).toInt()
    } catch (_: Exception) {
        WhatsNewRegistry.getLatestRelease().versionCode
    }

    // Automatic local changelog + remote homepage update detection (WN-1, WN-7)
    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("palettez_updates", Context.MODE_PRIVATE)
        val lastSeenVersion = prefs.getInt("last_seen_version_code", 0)
        val currentVersionCode = getCurrentVersionCode()

        if (lastSeenVersion < currentVersionCode) {
            showWhatsNew = true
        }

        val dismissedRemote = prefs.getInt("dismissed_remote_version_code", 0)
        val remote = UpdateChecker.checkForUpdate(currentVersionCode)
        prefs.edit().putLong("last_update_check_ms", System.currentTimeMillis()).apply()
        if (remote != null && remote.versionCode > dismissedRemote) {
            availableUpdate = remote
        }
    }

    // Re-check for updates on foreground resume (throttled to every 15 minutes)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val prefs = context.getSharedPreferences("palettez_updates", Context.MODE_PRIVATE)
                val lastCheck = prefs.getLong("last_update_check_ms", 0L)
                if (System.currentTimeMillis() - lastCheck >= 15 * 60_000L) {
                    scope.launch {
                        val currentVersionCode = getCurrentVersionCode()
                        val dismissedRemote = prefs.getInt("dismissed_remote_version_code", 0)
                        val remote = UpdateChecker.checkForUpdate(currentVersionCode)
                        prefs.edit().putLong("last_update_check_ms", System.currentTimeMillis()).apply()
                        if (remote != null && remote.versionCode > dismissedRemote) {
                            availableUpdate = remote
                        }
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val messenger: (String) -> Unit = { msg ->
        scope.launch {
            toastState.show(msg)
        }
    }

    // Shared images jump to the Palette tab
    LaunchedEffect(paletteViewModel.shareCounter) {
        if (paletteViewModel.shareCounter > 0) {
            currentTab = PalettezTab.Palette
            showSettings = false
            showReplayIntro = false
            isSubscreenActive = false
        }
    }

    BackHandler(enabled = showSettings || showReplayIntro) {
        if (showReplayIntro) {
            showReplayIntro = false
            showSettings = true
        } else {
            showSettings = false
        }
    }

    // Sync settings with fontsViewModel
    LaunchedEffect(settings.refreshFonts, settings.newWindowDays, settings.enabledFontSources) {
        fontsViewModel.applySettings(settings.refreshFonts, settings.newWindowDays, settings.enabledFontSources)
    }

    CompositionLocalProvider(LocalMessenger provides messenger) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PalettezTheme.colors.ground)
        ) {
            val enableAllOnboardingFeatures = {
                settingsViewModel.setPosterAnalysisEnabled(true)
                settingsViewModel.setDailySpotlightsEnabled(true)
                settingsViewModel.setFontPairingEnabled(true)
                settingsViewModel.enableAllFontSources()
            }

            if (!settings.onboardingDone) {
                // Initial Onboarding Flow (ON-1 .. ON-6)
                OnboardingScreen(
                    currentTheme = settings.theme,
                    onThemeSelected = { settingsViewModel.setTheme(it) },
                    settings = settings,
                    onPosterAnalysisChanged = { settingsViewModel.setPosterAnalysisEnabled(it) },
                    onDailySpotlightsChanged = { settingsViewModel.setDailySpotlightsEnabled(it) },
                    onFontPairingChanged = { settingsViewModel.setFontPairingEnabled(it) },
                    onToggleFontSource = { settingsViewModel.toggleFontSource(it) },
                    onEnableAllFeatures = enableAllOnboardingFeatures,
                    onComplete = {
                        scope.launch { settingsViewModel.repository.setOnboardingDone(true) }
                    }
                )
            } else if (showReplayIntro) {
                // Replaying intro from Settings (ON-5: Replay ends back on Settings)
                OnboardingScreen(
                    isReplay = true,
                    currentTheme = settings.theme,
                    onThemeSelected = { settingsViewModel.setTheme(it) },
                    settings = settings,
                    onPosterAnalysisChanged = { settingsViewModel.setPosterAnalysisEnabled(it) },
                    onDailySpotlightsChanged = { settingsViewModel.setDailySpotlightsEnabled(it) },
                    onFontPairingChanged = { settingsViewModel.setFontPairingEnabled(it) },
                    onToggleFontSource = { settingsViewModel.toggleFontSource(it) },
                    onEnableAllFeatures = enableAllOnboardingFeatures,
                    onComplete = {
                        showReplayIntro = false
                        showSettings = true
                    }
                )
            } else if (showSettings) {
                // Settings Screen (SE-1 .. SE-7)
                SettingsScreen(
                    vm = settingsViewModel,
                    onBack = { showSettings = false },
                    onReplayIntro = {
                        showSettings = false
                        showReplayIntro = true
                    },
                    onOpenWhatsNew = {
                        showWhatsNew = true
                    },
                    onCheckForUpdates = {
                        scope.launch {
                            toastState.show("Checking for updates…")
                            when (val result = UpdateChecker.checkDetailed(getCurrentVersionCode())) {
                                is UpdateCheckResult.UpdateAvailable -> {
                                    availableUpdate = result.info
                                }
                                is UpdateCheckResult.UpToDate -> {
                                    val info = result.info
                                    if (info != null && (info.stable != null || info.beta != null)) {
                                        availableUpdate = info
                                    } else {
                                        toastState.show("You're on the latest build!")
                                    }
                                }
                                is UpdateCheckResult.Error -> {
                                    toastState.show("Couldn't reach update server")
                                }
                            }
                        }
                    },
                    onBackupRestored = {
                        paletteViewModel.loadRecents()
                        gridViewModel.reloadSpec()
                    },
                    onCacheCleared = {
                        fontsViewModel.loader.clearCache()
                    }
                )
            } else {
                // Normal 3-Tab Main App
                Box(modifier = Modifier.fillMaxSize()) {
                    when (currentTab) {
                        PalettezTab.Palette -> PaletteScreen(
                            paletteViewModel,
                            copyFormat = settings.copyFormat,
                            dailySpotlightsEnabled = settings.dailySpotlightsEnabled,
                            onOpenSettings = { showSettings = true },
                            onSubscreenChanged = { isSubscreenActive = it }
                        )
                        PalettezTab.Grid -> GridScreen(
                            gridViewModel,
                            paletteColors = paletteViewModel.swatches.map { it.argb },
                            rememberGrid = settings.rememberGrid,
                            posterAnalysisEnabled = settings.posterAnalysisEnabled,
                            onSubscreenChanged = { isSubscreenActive = it }
                        )
                        PalettezTab.Fonts -> FontsScreen(
                            fontsViewModel,
                            dailySpotlightsEnabled = settings.dailySpotlightsEnabled,
                            pairingStudioEnabled = settings.fontPairingEnabled,
                            onSubscreenChanged = { isSubscreenActive = it }
                        )
                    }
                }

                // Floating Pill Tab Bar (only shown on root screens)
                if (!isSubscreenActive) {
                    FloatingTabBar(
                        selectedTab = currentTab,
                        onTabSelect = { currentTab = it },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }

            // Toast floating above bottom area
            PalettezToastHost(
                hostState = toastState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (isSubscreenActive || showSettings || showReplayIntro || !settings.onboardingDone) 28.dp else 100.dp)
            )

            // What's New Dialog (WN-1 .. WN-6)
            val pendingUpdate = availableUpdate
            if (showWhatsNew) {
                WhatsNewDialog(
                    releaseNote = WhatsNewRegistry.getLatestRelease(),
                    onDismiss = {
                        showWhatsNew = false
                        val prefs = context.getSharedPreferences("palettez_updates", Context.MODE_PRIVATE)
                        prefs.edit().putInt("last_seen_version_code", getCurrentVersionCode()).apply()
                    }
                )
            } else if (pendingUpdate != null && settings.onboardingDone) {
                UpdateAvailableDialog(
                    remote = pendingUpdate,
                    currentVersionCode = getCurrentVersionCode(),
                    onDownloadUrl = { url ->
                        val prefs = context.getSharedPreferences("palettez_updates", Context.MODE_PRIVATE)
                        prefs.edit().putInt("dismissed_remote_version_code", pendingUpdate.versionCode).apply()
                        availableUpdate = null
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    },
                    onDismiss = {
                        val prefs = context.getSharedPreferences("palettez_updates", Context.MODE_PRIVATE)
                        prefs.edit().putInt("dismissed_remote_version_code", pendingUpdate.versionCode).apply()
                        availableUpdate = null
                    }
                )
            }
        }
    }
}
