package com.flagship.animations.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.flagship.animations.adb.ConnectionMode
import com.flagship.animations.ui.components.AnimationsSettingsScreen
import com.flagship.animations.ui.components.AodSettingsScreen
import com.flagship.animations.ui.components.BlursSettingsScreen
import com.flagship.animations.ui.components.DebloaterScreen
import com.flagship.animations.ui.components.DockTab
import com.flagship.animations.ui.components.FreezerScreen
import com.flagship.animations.ui.components.HomeTabContent
import com.flagship.animations.ui.components.LiquidFloatingDock
import com.flagship.animations.ui.components.LiveAlertsScreen
import com.flagship.animations.ui.components.ShelfLogo
import com.flagship.animations.ui.components.ShelfSettingsScreen
import com.flagship.animations.ui.components.TweaksSubPage
import com.flagship.animations.ui.components.MorphingTopBar
import com.flagship.animations.ui.components.OptimizationSectionHeader
import com.flagship.animations.ui.components.SettingsTabContent
import com.flagship.animations.ui.components.StackedAnimatedOption
import com.flagship.animations.ui.components.TerminalBottomSheet
import com.flagship.animations.ui.components.TweakFeatureCard
import com.flagship.animations.ui.components.TweaksTabContent
import com.flagship.animations.ui.theme.AmberWarn
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@Composable
fun MainScreen(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsState()
    val tabs = DockTab.entries
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })
    val coroutineScope = rememberCoroutineScope()

    var showThemesSubTab by remember { mutableStateOf(false) }
    var showRootSubTab by remember { mutableStateOf(false) }
    var activeTweaksSubPage by remember { mutableStateOf(TweaksSubPage.MAIN) }
    var activeOptimizeSubPage by remember { mutableStateOf("MAIN") }
    var showOtherStorage by remember { mutableStateOf(false) }
    var showTerminalSheet by remember { mutableStateOf(false) }
    val scrollStates = remember(tabs.size) { List(tabs.size) { ScrollState(0) } }
    val connected = state.connectionMode != ConnectionMode.NONE

    fun scrollToTab(tab: DockTab) {
        if (tab != DockTab.SETTINGS) {
            showThemesSubTab = false
            showRootSubTab = false
        }
        if (tab != DockTab.TWEAKS) {
            activeTweaksSubPage = TweaksSubPage.MAIN
        }
        if (tab != DockTab.OPTIMIZATION) {
            activeOptimizeSubPage = "MAIN"
        }
        coroutineScope.launch {
            pagerState.animateScrollToPage(
                page = tab.ordinal,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    val hasBackDestination = showTerminalSheet ||
        showOtherStorage ||
        state.showUpdateDialog ||
        (pagerState.currentPage == DockTab.SETTINGS.ordinal && (showThemesSubTab || showRootSubTab)) ||
        (pagerState.currentPage == DockTab.TWEAKS.ordinal && activeTweaksSubPage != TweaksSubPage.MAIN) ||
        (pagerState.currentPage == DockTab.OPTIMIZATION.ordinal && activeOptimizeSubPage != "MAIN") ||
        pagerState.currentPage != DockTab.HOME.ordinal

    BackHandler(enabled = hasBackDestination) {
        when {
            showTerminalSheet -> showTerminalSheet = false
            showOtherStorage -> showOtherStorage = false
            state.showUpdateDialog -> viewModel.dismissUpdateDialog()
            pagerState.currentPage == DockTab.SETTINGS.ordinal && (showThemesSubTab || showRootSubTab) -> {
                showThemesSubTab = false
                showRootSubTab = false
            }
            pagerState.currentPage == DockTab.TWEAKS.ordinal && activeTweaksSubPage != TweaksSubPage.MAIN -> {
                activeTweaksSubPage = TweaksSubPage.MAIN
            }
            pagerState.currentPage == DockTab.OPTIMIZATION.ordinal && activeOptimizeSubPage != "MAIN" -> {
                activeOptimizeSubPage = "MAIN"
            }
            pagerState.currentPage != DockTab.HOME.ordinal -> {
                scrollToTab(DockTab.HOME)
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.background.copy(alpha = 0.92f))) {
                MorphingTopBar(
                    connectionMode = state.connectionMode,
                    onDisconnect = { viewModel.disconnect() },
                    onOpenTerminal = { showTerminalSheet = true },
                    onStatusPillClick = {
                        showThemesSubTab = false
                        scrollToTab(DockTab.SETTINGS)
                    }
                )
                if (state.isBusy) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    )
                    state.logs.lastOrNull()?.let { latest ->
                        Text(
                            text = latest,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showTerminalSheet = true }
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        val backdropLayer = rememberGraphicsLayer()
        var backdropOriginInRoot by remember { mutableStateOf(Offset.Zero) }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { coords ->
                        backdropOriginInRoot = coords.positionInRoot()
                    }
                    .drawWithContent {
                        // Force draw-phase dependency on active vertical scroll & horizontal pager swipe
                        // so the live backdrop re-records on every frame across Home, Tweaks, Optimize & Settings.
                        val currentScroll = scrollStates[pagerState.currentPage].value
                        val currentOffset = pagerState.currentPageOffsetFraction
                        if (size.width > 0f && size.height > 0f && (currentScroll >= 0 || currentOffset >= -1f)) {
                            backdropLayer.record {
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(backdropLayer)
                        } else {
                            this@drawWithContent.drawContent()
                        }
                    }
            ) {
            // Mochy-Music inspired top ambient glow
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f),
                                Color.Transparent
                            )
                        )
                    )
            )
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 1
            ) { page ->
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                val tab = tabs[page]

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val scale = 1f - (pageOffset * 0.04f).coerceIn(0f, 0.04f)
                            scaleX = scale
                            scaleY = scale
                            alpha = (1f - pageOffset * 0.35f).coerceIn(0.65f, 1f)
                        }
                        .verticalScroll(scrollStates[page])
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (!connected && tab != DockTab.SETTINGS) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(AmberWarn.copy(alpha = 0.12f))
                                .border(1.dp, AmberWarn.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                .clickable {
                                    showThemesSubTab = false
                                    scrollToTab(DockTab.SETTINGS)
                                }
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.WifiOff, contentDescription = null, tint = AmberWarn, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "ADB / Root Not Connected",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = AmberWarn
                                    )
                                    Text(
                                        text = "Swipe to Settings to connect via Root, Shizuku, Wireless ADB, or USB",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = AmberWarn)
                        }
                    }

                    when (tab) {
                        DockTab.HOME -> {
                            HomeTabContent(
                                telemetry = state.telemetry,
                                tweaks = state.tweaks,
                                injectedTweakCount = state.injectedTweakIds.size,
                                connectionMode = state.connectionMode,
                                deviceInfo = state.deviceInfo,
                                onRefreshTelemetry = viewModel::refreshTelemetry,
                                onOpenOtherStorage = { showOtherStorage = true },
                                onRestartSystemUi = viewModel::restartSystemUi,
                                onRebootDevice = viewModel::rebootDevice
                            )
                        }

                        DockTab.TWEAKS -> {
                            AnimatedContent(
                                targetState = activeTweaksSubPage,
                                transitionSpec = {
                                    fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                                        fadeOut(spring(stiffness = Spring.StiffnessMediumLow))
                                },
                                label = "tweaks_subpage_transition"
                            ) { subPage ->
                                when (subPage) {
                                    TweaksSubPage.LIVE_ALERTS -> {
                                        LiveAlertsScreen(
                                            tweaks = state.tweaks,
                                            connected = connected,
                                            isBusy = state.isBusy,
                                            onBack = { activeTweaksSubPage = TweaksSubPage.MAIN },
                                            onRefresh = viewModel::refreshLiveAlertsState,
                                            onToggleLiveAlert = viewModel::setLiveAlertEnabled,
                                            onToggleLiveAlertAppSupport = viewModel::setLiveAlertAppSupportEnabled
                                        )
                                    }

                                    TweaksSubPage.AOD -> {
                                        AodSettingsScreen(
                                            tweaks = state.tweaks,
                                            connected = connected,
                                            isBusy = state.isBusy,
                                            onBack = { activeTweaksSubPage = TweaksSubPage.MAIN },
                                            onRefresh = viewModel::refreshTweaksState,
                                            onToggleAod = { viewModel.setAodEnabled(it) },
                                            onUpdateAodOptions = viewModel::updateAodOptions
                                        )
                                    }

                                    TweaksSubPage.ANIMATIONS -> {
                                        AnimationsSettingsScreen(
                                            tweaks = state.tweaks,
                                            connected = connected,
                                            isBusy = state.isBusy,
                                            onBack = { activeTweaksSubPage = TweaksSubPage.MAIN },
                                            onRefresh = viewModel::refreshTweaksState,
                                            onApplyAnimLevel = viewModel::applyAnimLevel
                                        )
                                    }

                                    TweaksSubPage.BLURS -> {
                                        BlursSettingsScreen(
                                            tweaks = state.tweaks,
                                            connected = connected,
                                            isBusy = state.isBusy,
                                            onBack = { activeTweaksSubPage = TweaksSubPage.MAIN },
                                            onRefresh = viewModel::refreshTweaksState,
                                            onToggleGlassBlur = viewModel::toggleGlassBlur,
                                            onToggleLiveBlur = viewModel::toggleLiveBlur,
                                            onToggleContourGlow = viewModel::toggleContourGlow,
                                            onToggleLiveAlertBlur = viewModel::toggleLiveAlertBlur,
                                            onRestartSystemUi = viewModel::restartSystemUi
                                        )
                                    }

                                    TweaksSubPage.SHELF -> {
                                        ShelfSettingsScreen(
                                            tweaks = state.tweaks,
                                            connected = connected,
                                            isBusy = state.isBusy,
                                            onBack = { activeTweaksSubPage = TweaksSubPage.MAIN },
                                            onRefresh = viewModel::refreshTweaksState,
                                            onApplyShelfMode = viewModel::applyShelfMode,
                                            logo = { ShelfLogo(modifier = Modifier.size(54.dp)) }
                                        )
                                    }

                                    TweaksSubPage.MAIN -> {
                                        TweaksTabContent(
                                            tweaks = state.tweaks,
                                            connected = connected,
                                            isBusy = state.isBusy,
                                            onRefresh = viewModel::refreshTweaksState,
                                            onToggleAod = { viewModel.setAodEnabled(it) },
                                            onUpdateAodOptions = viewModel::updateAodOptions,
                                            onApplyAnimLevel = viewModel::applyAnimLevel,
                                            onToggleGlassBlur = viewModel::toggleGlassBlur,
                                            onToggleLiveBlur = viewModel::toggleLiveBlur,
                                            onToggleContourGlow = viewModel::toggleContourGlow,
                                            onToggleLiveAlertBlur = viewModel::toggleLiveAlertBlur,
                                            onRestartSystemUi = viewModel::restartSystemUi,
                                            onApplyShelfMode = viewModel::applyShelfMode,
                                            onOpenLiveAlerts = { activeTweaksSubPage = TweaksSubPage.LIVE_ALERTS },
                                            onOpenSubPage = { activeTweaksSubPage = it }
                                        )
                                    }
                                }
                            }
                        }

                        DockTab.OPTIMIZATION -> {
                            AnimatedContent(
                                targetState = activeOptimizeSubPage,
                                transitionSpec = {
                                    fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                                        fadeOut(spring(stiffness = Spring.StiffnessMediumLow))
                                },
                                label = "optimize_subpage_transition"
                            ) { optPage ->
                                when (optPage) {
                                    "DEBLOATER" -> {
                                        DebloaterScreen(
                                            connected = connected,
                                            shellExecutor = viewModel::execShellSync,
                                            onBack = { activeOptimizeSubPage = "MAIN" }
                                        )
                                    }
                                    "FREEZER" -> {
                                        FreezerScreen(
                                            controller = viewModel.freezerController,
                                            connected = connected,
                                            onBack = { activeOptimizeSubPage = "MAIN" }
                                        )
                                    }
                                    else -> {
                                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                            StackedAnimatedOption(index = 0) {
                                                OptimizationSectionHeader()
                                            }
                                            // Custom App Debloater Entry Card (with APK Backup & Restore)
                                            StackedAnimatedOption(index = 1) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(18.dp))
                                                        .background(MaterialTheme.colorScheme.surface)
                                                        .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                                                        .clickable { activeOptimizeSubPage = "DEBLOATER" }
                                                        .padding(16.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(40.dp)
                                                                .clip(RoundedCornerShape(12.dp))
                                                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.14f)),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                                        }
                                                        Spacer(Modifier.width(12.dp))
                                                        Column {
                                                            Text("Custom App Debloater", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                            Text(
                                                                "Select apps, verify APK backups & restore anytime",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                    }
                                                    Icon(Icons.Default.ChevronRight, contentDescription = "Open Custom App Debloater", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                            // Separate Background Freezer Entry Card
                                            StackedAnimatedOption(index = 2) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(18.dp))
                                                        .background(MaterialTheme.colorScheme.surface)
                                                        .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                                                        .clickable { activeOptimizeSubPage = "FREEZER" }
                                                        .padding(16.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(40.dp)
                                                                .clip(RoundedCornerShape(12.dp))
                                                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f)),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(Icons.Default.AcUnit, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                                        }
                                                        Spacer(Modifier.width(12.dp))
                                                        Column {
                                                            Text("Background Freezer", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                            Text(
                                                                "Freeze selected apps after screen lock with delay",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                    }
                                                    Icon(Icons.Default.ChevronRight, contentDescription = "Open Background Freezer", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                            viewModel.getTweaks().forEachIndexed { idx, tweak ->
                                                StackedAnimatedOption(index = idx + 3) {
                                                    TweakFeatureCard(
                                                        tweak = tweak,
                                                        isInjected = tweak.id in state.injectedTweakIds,
                                                        connected = connected,
                                                        isBusy = state.isBusy,
                                                        isQualcommDevice = state.isQualcommDevice,
                                                        detectedSocLabel = state.detectedSocLabel,
                                                        debloaterSummary = state.debloaterSummary,
                                                        compileMode = state.compileMode,
                                                        compileProgress = state.compileProgress,
                                                        onCompileModeChange = viewModel::setCompileMode,
                                                        onToggle = { enable -> viewModel.toggleProfile(tweak, enable) },
                                                        onStartCompile = { mode -> viewModel.startCompilation(mode) }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        DockTab.SETTINGS -> {
                            SettingsTabContent(
                                showThemesSubTab = showThemesSubTab,
                                onToggleThemesSubTab = {
                                    showThemesSubTab = it
                                    if (it) showRootSubTab = false
                                },
                                showRootSubTab = showRootSubTab,
                                onToggleRootSubTab = {
                                    showRootSubTab = it
                                    if (it) showThemesSubTab = false
                                },
                                selectedTheme = state.selectedTheme,
                                onSelectTheme = viewModel::selectTheme,
                                themeMode = state.themeMode,
                                onSelectThemeMode = viewModel::selectThemeMode,
                                dockConfig = state.dockConfig,
                                onApplyDockConfig = viewModel::updateDockConfig,
                                connectionMode = state.connectionMode,
                                rootStatus = state.rootStatus,
                                isBusy = state.isBusy,
                                pairPort = state.discoveredPairPort,
                                connectPort = state.discoveredConnectPort,
                                pairingCode = state.pairingCodeInput,
                                deviceInfo = state.deviceInfo,
                                onPairPortChange = viewModel::updatePairPort,
                                onConnectPortChange = viewModel::updateConnectPort,
                                onPairingCodeChange = viewModel::updatePairingCode,
                                onOpenDevOptions = viewModel::openDeveloperOptions,
                                onPairViaNotification = viewModel::launchNotificationPairingHelper,
                                onPairAndConnect = viewModel::pairAndConnectWireless,
                                onAutoConnect = viewModel::autoConnectWireless,
                                onConnectUsbOrTcp = { viewModel.connectUsbOrLocalTcp() },
                                onConnectShizuku = viewModel::connectShizuku,
                                onConnectRoot = viewModel::connectRoot,
                                onRefreshRootStatus = viewModel::refreshRootStatus,
                                onRefreshDevice = viewModel::refreshDeviceInfo,
                                onOpenTelegramContact = viewModel::openTelegramContact,
                                onOpenZBoard = viewModel::openZBoardRepo,
                                isCheckingUpdate = state.isCheckingUpdate,
                                updateCheckStatus = state.updateCheckStatus,
                                onCheckForUpdates = { viewModel.checkForUpdates(silent = false) }
                            )
                        }
                    }

                    // Bottom clearance for the 3D Liquid Glass Floating Dock
                    Spacer(Modifier.height(104.dp))
                }
            }
            }

            LiquidFloatingDock(
                selectedTab = tabs[pagerState.currentPage],
                pageOffset = pagerState.currentPageOffsetFraction,
                onSelectTab = ::scrollToTab,
                modifier = Modifier.align(Alignment.BottomCenter),
                backdropLayer = backdropLayer,
                backdropOriginInRoot = backdropOriginInRoot,
                backdropInvalidateKey = {
                    val page = pagerState.currentPage
                    val scroll = scrollStates[page].value
                    val offsetBits = (pagerState.currentPageOffsetFraction * 1000f).toInt()
                    (page * 1_000_003) xor (scroll * 31) xor offsetBits
                },
                dockConfig = state.dockConfig
            )
        }
    }

    if (state.pendingConflictTweakId != null) {
        val conflictTweakTitle = viewModel.getTweaks()
            .firstOrNull { it.id == state.pendingConflictTweakId }?.title ?: "This profile"
        AlertDialog(
            onDismissRequest = viewModel::dismissConflictWarning,
            title = { Text("Profile Conflict Detected", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "$conflictTweakTitle modifies some of the same system settings/properties as: ${state.pendingConflictProfiles.joinToString(", ")}.\n\nContinuing will track shared key ownership so disabling one profile won't undo another active profile's values.",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(onClick = viewModel::confirmEnableDespiteConflict) {
                    Text("Apply Anyway")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissConflictWarning) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showOtherStorage) {
        com.flagship.animations.ui.components.OtherStorageDialog(
            onDismiss = { showOtherStorage = false },
            onStorageChanged = { viewModel.refreshTelemetry() }
        )
    }

    if (showTerminalSheet) {
        TerminalBottomSheet(
            logs = state.logs,
            connected = connected,
            onDismiss = { showTerminalSheet = false },
            onClearLogs = viewModel::clearLogs,
            onRunCommand = viewModel::runCustomShell
        )
    }

    val updateInfo = state.updateInfo
    if (state.showUpdateDialog && updateInfo != null) {
        val rawNotes = updateInfo.releaseNotes.ifBlank {
            "A new version (v${updateInfo.latestVersion}) is available on GitHub."
        }
        AlertDialog(
            onDismissRequest = viewModel::dismissUpdateDialog,
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Update Available",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${updateInfo.title} (v${updateInfo.latestVersion})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState())
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rawNotes.lines().forEach { line ->
                        val trimmed = line.trim()
                        when {
                            trimmed.isEmpty() || trimmed == "---" -> Spacer(Modifier.height(2.dp))
                            trimmed.startsWith("#") -> {
                                val heading = trimmed.trimStart('#', ' ')
                                    .replace("**", "")
                                    .replace("`", "")
                                Text(
                                    text = heading,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                                val itemText = trimmed.drop(2)
                                    .replace("**", "")
                                    .replace("`", "")
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "•",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = itemText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            else -> {
                                Text(
                                    text = trimmed.replace("**", "").replace("`", ""),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = viewModel::openUpdateDownload) {
                    Text("Update Now")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissUpdateDialog) {
                    Text("Dismiss")
                }
            }
        )
    }
}
