package com.flagship.animations.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.net.Uri
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.flagship.animations.adb.AdbClientManager
import com.flagship.animations.adb.ConnectionMode
import com.flagship.animations.adb.PairingNotificationHelper
import com.flagship.animations.adb.RootBridge
import com.flagship.animations.adb.RootStatus
import com.flagship.animations.adb.ShizukuBridge
import com.flagship.animations.adb.WirelessDiscoveryHelper
import com.flagship.animations.ui.components.DeviceTelemetry
import com.flagship.animations.update.AppUpdateChecker
import com.flagship.animations.update.AppUpdateInfo
import com.flagship.animations.engine.AssetStatus
import com.flagship.animations.engine.DeviceSecurityInfo
import com.flagship.animations.engine.OptimizationEngine
import com.flagship.animations.engine.StepState
import com.flagship.animations.engine.TpPipelineStep
import com.flagship.animations.engine.TransitionPlayerSetup
import com.flagship.animations.engine.TweakOption
import com.flagship.animations.core.DockConfig
import com.flagship.animations.freezer.FreezerController
import com.flagship.animations.ui.theme.AppThemeId
import com.flagship.animations.ui.theme.ThemeMode
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TweaksState(
    val aodEnabled: Boolean = false,
    val aodFullScreen: Boolean = true,
    val aodAllDayPanoramic: Boolean = true,
    val animLevel: String = "",
    val glassBlurEnabled: Boolean = false,
    val liveBlurEnabled: Boolean = false,
    val contourGlowEnabled: Boolean = false,
    val liveAlertBlurEnabled: Boolean = false,
    val pendingSystemUiRestart: Boolean = false,
    val assistantScreenType: String = "",
    val liveAlertEnabled: Boolean = false,
    val liveAlertAppSupportEnabled: Boolean = true,
    val liveAlertStatusMessage: String = "",
    val liveAlertIsError: Boolean = false
)

data class UiState(
    val connectionMode: ConnectionMode = ConnectionMode.NONE,
    val isBusy: Boolean = false,
    val discoveredPairHost: String = "127.0.0.1",
    val discoveredPairPort: String = "",
    val discoveredConnectPort: String = "",
    val pairingCodeInput: String = "",
    val assetStatus: AssetStatus = AssetStatus(
        apkPresent = false,
        apkIsPlaceholder = true,
        tpShPresent = false,
        tpStartShPresent = false
    ),
    val deviceInfo: DeviceSecurityInfo? = null,
    val rootStatus: RootStatus = RootStatus(),
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val isQualcommDevice: Boolean = true,
    val detectedSocLabel: String = "",
    val debloaterSummary: String = "",
    val compileProgress: String = "",
    val pendingConflictTweakId: String? = null,
    val pendingConflictProfiles: List<String> = emptyList(),
    val updateInfo: AppUpdateInfo? = null,
    val showUpdateDialog: Boolean = false,
    val isCheckingUpdate: Boolean = false,
    val updateCheckStatus: String = "Tap to check GitHub releases",
    val tpSteps: Map<TpPipelineStep, StepState> = TpPipelineStep.entries.associateWith { StepState.IDLE },
    val injectedTweakIds: Set<String> = emptySet(),
    val compileMode: String = "everything",
    val selectedTheme: AppThemeId = AppThemeId.ZT_VIOLET,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val dockConfig: DockConfig = DockConfig(),
    val tweaks: TweaksState = TweaksState(),
    val logs: List<String> = listOf("Ready. Connect via Root, Shizuku, Wireless ADB, or USB Debugging.")
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("ztweaks_prefs", Context.MODE_PRIVATE)
    private val tweaksBackupPrefs = application.getSharedPreferences("ztweaks_tweaks_backup", Context.MODE_PRIVATE)
    private val memoryPrefs = application.getSharedPreferences("ztweaks_memory_recorder", Context.MODE_PRIVATE)
    private val adb = AdbClientManager.getInstance(application)
    private val tpSetup = TransitionPlayerSetup(application)
    private val optEngine = OptimizationEngine(application)
    val freezerController = FreezerController(
        context = application,
        isBackendAvailable = { adb.checkConnected() },
        executeShell = { cmd ->
            val res = adb.execShell(cmd)
            (res.exitCode == 0) to res.output
        }
    )

    private fun loadSavedTweaksState(): TweaksState = TweaksState(
        aodEnabled = memoryPrefs.getBoolean("aodEnabled", false),
        aodFullScreen = memoryPrefs.getBoolean("aodFullScreen", true),
        aodAllDayPanoramic = memoryPrefs.getBoolean("aodAllDayPanoramic", true),
        animLevel = memoryPrefs.getString("animLevel", "") ?: "",
        glassBlurEnabled = memoryPrefs.getBoolean("glassBlurEnabled", false),
        liveBlurEnabled = memoryPrefs.getBoolean("liveBlurEnabled", false),
        contourGlowEnabled = memoryPrefs.getBoolean("contourGlowEnabled", false),
        liveAlertBlurEnabled = memoryPrefs.getBoolean("liveAlertBlurEnabled", false),
        pendingSystemUiRestart = memoryPrefs.getBoolean("pendingSystemUiRestart", false),
        assistantScreenType = memoryPrefs.getString("assistantScreenType", "") ?: "",
        liveAlertEnabled = memoryPrefs.getBoolean("liveAlertEnabled", false),
        liveAlertAppSupportEnabled = memoryPrefs.getBoolean("liveAlertAppSupportEnabled", true)
    )

    private fun saveTweaksState(t: TweaksState) {
        memoryPrefs.edit()
            .putBoolean("aodEnabled", t.aodEnabled)
            .putBoolean("aodFullScreen", t.aodFullScreen)
            .putBoolean("aodAllDayPanoramic", t.aodAllDayPanoramic)
            .putString("animLevel", t.animLevel)
            .putBoolean("glassBlurEnabled", t.glassBlurEnabled)
            .putBoolean("liveBlurEnabled", t.liveBlurEnabled)
            .putBoolean("contourGlowEnabled", t.contourGlowEnabled)
            .putBoolean("liveAlertBlurEnabled", t.liveAlertBlurEnabled)
            .putBoolean("pendingSystemUiRestart", t.pendingSystemUiRestart)
            .putString("assistantScreenType", t.assistantScreenType)
            .putBoolean("liveAlertEnabled", t.liveAlertEnabled)
            .putBoolean("liveAlertAppSupportEnabled", t.liveAlertAppSupportEnabled)
            .apply()
    }

    private val _uiState = MutableStateFlow(
        UiState(
            assetStatus = tpSetup.inspectBundledAssets(),
            selectedTheme = runCatching {
                AppThemeId.valueOf(prefs.getString("selected_theme", AppThemeId.ZT_VIOLET.name)!!)
            }.getOrDefault(AppThemeId.ZT_VIOLET),
            themeMode = ThemeMode.parse(prefs.getString("theme_mode", ThemeMode.DARK.name)),
            dockConfig = DockConfig.load(application),
            injectedTweakIds = memoryPrefs.getStringSet("injectedTweakIds", emptySet())?.toSet() ?: emptySet(),
            tweaks = loadSavedTweaksState(),
            isQualcommDevice = OptimizationEngine.detectLocalChipset().isQualcomm,
            detectedSocLabel = OptimizationEngine.detectLocalChipset().label,
            debloaterSummary = optEngine.getDebloaterBackupSummary()
        )
    )
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val discoveryHelper = WirelessDiscoveryHelper(
        context = application,
        onPairingServiceResolved = { host, port ->
            _uiState.update {
                it.copy(discoveredPairHost = host, discoveredPairPort = port.toString())
            }
            appendLog("[mDNS] Wireless pairing port detected: $host:$port")
            PairingNotificationHelper.showPairingNotification(application, host, port)
        },
        onConnectServiceResolved = { host, port ->
            _uiState.update {
                it.copy(discoveredPairHost = host, discoveredConnectPort = port.toString())
            }
            appendLog("[mDNS] Wireless ADB connect port detected: $host:$port")
        }
    )

    private val shizukuPermissionListener = rikka.shizuku.Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == ShizukuBridge.REQUEST_CODE_SHIZUKU &&
            grantResult == android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            if (adb.connectShizuku()) {
                appendLog("[CONNECTED] Shizuku permission granted — bridge active!")
            }
        }
    }

    init {
        runCatching {
            rikka.shizuku.Shizuku.addRequestPermissionResultListener(shizukuPermissionListener)
        }
        runCatching { freezerController.registerLifecycleObserver() }
        viewModelScope.launch {
            adb.connectionMode.collect { mode ->
                _uiState.update {
                    it.copy(
                        connectionMode = mode,
                        deviceInfo = if (mode == ConnectionMode.NONE) null else it.deviceInfo
                    )
                }
                if (mode != ConnectionMode.NONE) {
                    refreshDeviceInfo()
                    refreshChipsetInfo()
                }
            }
        }
        viewModelScope.launch {
            _uiState.collect { state ->
                saveTweaksState(state.tweaks)
            }
        }
        runCatching { discoveryHelper.startDiscovery() }.onFailure {
            appendLog("[WARN] mDNS discovery unavailable: ${it.message}")
        }
        refreshTelemetry()
        viewModelScope.launch {
            val status = RootBridge.inspectRootStatus()
            _uiState.update { it.copy(rootStatus = status) }
            if (!adb.checkConnected()) {
                if (adb.hasSavedSession()) {
                    appendLog("Restoring previous session...")
                    val ok = adb.ensureConnected()
                    if (ok) {
                        appendLog("[RECONNECTED] Persistent session restored.")
                    }
                }
                if (!adb.checkConnected() && status.isGranted && adb.connectRoot()) {
                    appendLog("[AUTO-CONNECTED] Root access granted (${status.managerHint}) — superuser shell active.")
                }
            }
        }
        viewModelScope.launch {
            while (true) {
                kotlinx.coroutines.delay(10_000L)
                refreshTelemetry()
            }
        }
        checkForUpdates(silent = true)
    }

    fun checkForUpdates(silent: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingUpdate = true, updateCheckStatus = "Checking GitHub...") }
            val currentVersion = runCatching {
                val ctx = getApplication<Application>()
                ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: com.flagship.animations.BuildConfig.VERSION_NAME
            }.getOrDefault(com.flagship.animations.BuildConfig.VERSION_NAME)
            val result = AppUpdateChecker.checkLatestRelease(currentVersion)
            result.onSuccess { info ->
                if (info != null) {
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            updateInfo = info,
                            showUpdateDialog = true,
                            updateCheckStatus = "Update available: v${info.latestVersion}"
                        )
                    }
                    appendLog("[UPDATE] New version available: v${info.latestVersion}")
                } else {
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            updateCheckStatus = "Up to date (v$currentVersion)"
                        )
                    }
                    if (!silent) appendLog("[UPDATE] You are on the latest version (v$currentVersion).")
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isCheckingUpdate = false,
                        updateCheckStatus = if (silent) "Offline / check failed" else "Check failed: ${err.message}"
                    )
                }
                if (!silent) appendLog("[UPDATE] Check failed: ${err.message}")
            }
        }
    }

    fun dismissUpdateDialog() {
        _uiState.update { it.copy(showUpdateDialog = false) }
    }

    fun openUpdateDownload() {
        val info = _uiState.value.updateInfo ?: return
        val url = info.apkDownloadUrl ?: info.releaseUrl
        val ctx = getApplication<Application>()
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(intent) }.onFailure {
            appendLog("[UPDATE] Could not open download URL: ${it.message}")
        }
        _uiState.update { it.copy(showUpdateDialog = false) }
    }

    fun refreshTelemetry() {
        val t = runCatching { DeviceTelemetry.read(getApplication()) }.getOrNull() ?: return
        _uiState.update { it.copy(telemetry = t) }
    }

    fun refreshRootStatus() {
        viewModelScope.launch {
            val status = RootBridge.inspectRootStatus()
            _uiState.update { it.copy(rootStatus = status) }
        }
    }

    fun connectRoot() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val status = RootBridge.inspectRootStatus()
            _uiState.update { it.copy(rootStatus = status) }
            if (status.isGranted && adb.connectRoot()) {
                appendLog("[CONNECTED] Root (su) shell active (${status.managerHint}, ${status.suPath}).")
            } else {
                appendLog("[ERROR] Root access not granted or su binary not found.")
            }
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    fun appendLog(line: String) {
        _uiState.update { state ->
            state.copy(logs = (state.logs + line).takeLast(200))
        }
    }

    fun clearLogs() {
        _uiState.update { it.copy(logs = emptyList()) }
    }

    fun updatePairPort(port: String) {
        _uiState.update { it.copy(discoveredPairPort = port) }
    }

    fun updateConnectPort(port: String) {
        _uiState.update { it.copy(discoveredConnectPort = port) }
    }

    fun updatePairingCode(code: String) {
        _uiState.update { it.copy(pairingCodeInput = code) }
    }

    fun setCompileMode(mode: String) {
        _uiState.update { it.copy(compileMode = mode) }
    }

    fun selectTheme(themeId: AppThemeId) {
        prefs.edit().putString("selected_theme", themeId.name).apply()
        _uiState.update { it.copy(selectedTheme = themeId) }
    }

    fun selectThemeMode(mode: ThemeMode) {
        prefs.edit().putString("theme_mode", mode.name).apply()
        _uiState.update { it.copy(themeMode = mode) }
    }

    fun updateDockConfig(config: DockConfig) {
        val clean = config.sanitized()
        DockConfig.save(getApplication(), clean)
        _uiState.update { it.copy(dockConfig = clean) }
    }

    fun execShellSync(cmd: String): Pair<Boolean, String> = runBlocking {
        val res = adb.execShell(cmd)
        (res.exitCode == 0) to res.output
    }

    fun launchNotificationPairingHelper() {
        val ctx = getApplication<Application>()
        val port = _uiState.value.discoveredPairPort.trim().toIntOrNull() ?: -1
        PairingNotificationHelper.showPairingNotification(ctx, _uiState.value.discoveredPairHost, port)
        appendLog("[NOTIFY] Wireless Pairing notification posted. Opening Developer Options...")
        openDeveloperOptions()
    }

    fun openZBoardRepo() {
        val ctx = getApplication<Application>()
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/ZarakiTweaks/zboard-gboard-patches")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(intent) }.onFailure {
            appendLog("[ERROR] Could not open ZBoard repository: ${it.message}")
        }
    }

    fun openTelegramContact() {
        val ctx = getApplication<Application>()
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/+S6UvUsf_gs8zNjE9")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(intent) }.onFailure {
            appendLog("[ERROR] Could not open Telegram link: ${it.message}")
        }
    }

    fun refreshDeviceInfo() {
        viewModelScope.launch {
            if (!adb.checkConnected()) return@launch
            val info = tpSetup.detectOxygenOsInfo()
            _uiState.update { it.copy(deviceInfo = info) }
            appendLog("[DEVICE] ${info.model} | ${info.rawVersion} (Android ${info.androidVersion})")
        }
    }

    fun openDeveloperOptions() {
        val ctx = getApplication<Application>()
        val intent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(intent) }.onFailure {
            appendLog("[ERROR] Enable Developer Options in Settings -> About Device -> Version first.")
        }
    }

    fun pairAndConnectWireless() {
        val state = _uiState.value
        val port = state.discoveredPairPort.trim().toIntOrNull()
        val code = state.pairingCodeInput.trim()
        if (port == null || code.length < 6) {
            appendLog("[ERROR] Enter valid pairing port and 6-digit pairing code.")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            appendLog("Pairing on port $port (trying ${state.discoveredPairHost} + local Wi-Fi IP)...")
            val (paired, detail) = adb.pairWirelessDetailed(state.discoveredPairHost, port, code)
            if (paired) {
                appendLog("[OK] $detail! Auto-connecting Wireless ADB ...")
                val connected = adb.autoConnectWireless(5000L)
                appendLog(
                    if (connected) "[CONNECTED] Wireless Debugging active."
                    else "[WARN] Paired, now tap 'Auto-Connect' once Wireless Debugging is enabled."
                )
            } else {
                appendLog("[FAIL] $detail")
            }
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    fun autoConnectWireless() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val manualPort = _uiState.value.discoveredConnectPort.trim().toIntOrNull()
            appendLog("Connecting to Wireless Debugging ...")
            val ok = adb.autoConnectWireless(4500L) ||
                (manualPort != null && adb.connectTcp(_uiState.value.discoveredPairHost, manualPort))

            if (ok) {
                val model = adb.execShell("getprop ro.product.model").output
                appendLog("[CONNECTED] Wireless ADB ready on $model")
            } else {
                appendLog("[FAIL] Could not connect. Make sure Wireless Debugging is ON and device is paired.")
            }
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    fun connectUsbOrLocalTcp(usbDevice: UsbDevice? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val ctx = getApplication<Application>()
            val usbManager = ctx.getSystemService(Context.USB_SERVICE) as UsbManager

            val targetUsb = usbDevice ?: usbManager.deviceList.values.firstOrNull { dev ->
                (0 until dev.interfaceCount).any { idx ->
                    val intf = dev.getInterface(idx)
                    intf.interfaceClass == 255 &&
                        intf.interfaceSubclass == 66 &&
                        intf.interfaceProtocol == 1
                }
            }

            if (targetUsb != null && usbManager.hasPermission(targetUsb)) {
                appendLog("Connecting via USB-C OTG to ${targetUsb.productName ?: targetUsb.deviceName} ...")
                val ok = adb.connectUsbDevice(targetUsb)
                appendLog(if (ok) "[CONNECTED] USB Debugging OTG active." else "[FAIL] USB ADB handshake failed.")
            } else {
                appendLog("No authorized USB OTG device found; trying local USB-ADB TCP bridge (127.0.0.1:5555) ...")
                val ok = adb.connectTcp("127.0.0.1", 5555)
                appendLog(
                    if (ok) "[CONNECTED] Connected to ADB over 127.0.0.1:5555."
                    else "[FAIL] USB OTG not attached and TCP 5555 not active."
                )
            }
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    fun connectShizuku() {
        if (!ShizukuBridge.isBinderAvailable()) {
            appendLog("[WARN] Shizuku is not running. Start Shizuku first.")
            return
        }
        val ok = adb.connectShizuku()
        if (ok) {
            appendLog("[CONNECTED] Shizuku bridge active!")
        } else {
            appendLog("[INFO] Requesting Shizuku permission... Tap 'Allow' then tap Connect via Shizuku again.")
        }
    }

    fun disconnect() {
        viewModelScope.launch {
            adb.disconnectAdb()
            appendLog("Disconnected ADB session.")
        }
    }

    fun installAndStartTransitionPlayer() {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isBusy = true,
                    tpSteps = TpPipelineStep.entries.associateWith { StepState.IDLE }
                )
            }
            tpSetup.installAndStart(
                onLog = ::appendLog,
                onStepUpdate = { step, status ->
                    _uiState.update { s ->
                        s.copy(tpSteps = s.tpSteps.toMutableMap().apply { put(step, status) })
                    }
                }
            )
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    fun restartTransitionPlayerScript() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            tpSetup.restartScriptOnly(::appendLog)
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    fun cleanTransitionPlayer() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            tpSetup.stopAndClean(::appendLog)
            _uiState.update { state ->
                state.copy(
                    isBusy = false,
                    tpSteps = TpPipelineStep.entries.associateWith { StepState.IDLE }
                )
            }
        }
    }

    fun refreshChipsetInfo() {
        viewModelScope.launch {
            val soc = optEngine.detectChipsetWithShell()
            _uiState.update {
                it.copy(isQualcommDevice = soc.isQualcomm, detectedSocLabel = soc.label)
            }
            appendLog("[SOC] Detected: ${soc.label} (${if (soc.isQualcomm) "Qualcomm" else "Non-Qualcomm"})")
        }
    }

    fun getTweaks(): List<TweakOption> = optEngine.availableTweaks

    fun toggleProfile(tweak: TweakOption, enable: Boolean, ignoreConflict: Boolean = false) {
        if (!tweak.isToggleable) return
        if (enable && !ignoreConflict) {
            val conflicts = optEngine.findConflictingActiveProfiles(tweak, _uiState.value.injectedTweakIds)
            if (conflicts.isNotEmpty()) {
                _uiState.update {
                    it.copy(
                        pendingConflictTweakId = tweak.id,
                        pendingConflictProfiles = conflicts
                    )
                }
                appendLog("[CONFLICT] ${tweak.title} shares keys with: ${conflicts.joinToString(", ")}")
                return
            }
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, pendingConflictTweakId = null, pendingConflictProfiles = emptyList()) }
            val tpActive = tpSetup.isTpActive()
            val ok = if (enable) {
                optEngine.applyTweak(
                    tweak = tweak,
                    compileMode = _uiState.value.compileMode,
                    tpActive = tpActive,
                    activeProfileIds = _uiState.value.injectedTweakIds,
                    onLog = ::appendLog
                )
            } else {
                optEngine.disableProfile(
                    tweak = tweak,
                    activeProfileIds = _uiState.value.injectedTweakIds,
                    onLog = ::appendLog
                )
            }
            _uiState.update { state ->
                val updatedIds = when {
                    ok && enable -> state.injectedTweakIds + tweak.id
                    ok && !enable -> state.injectedTweakIds - tweak.id
                    else -> state.injectedTweakIds
                }
                memoryPrefs.edit().putStringSet("injectedTweakIds", updatedIds).apply()
                state.copy(
                    isBusy = false,
                    injectedTweakIds = updatedIds,
                    debloaterSummary = optEngine.getDebloaterBackupSummary()
                )
            }
        }
    }

    fun dismissConflictWarning() {
        _uiState.update { it.copy(pendingConflictTweakId = null, pendingConflictProfiles = emptyList()) }
    }

    fun confirmEnableDespiteConflict() {
        val id = _uiState.value.pendingConflictTweakId ?: return
        val tweak = optEngine.availableTweaks.firstOrNull { it.id == id } ?: return
        toggleProfile(tweak, enable = true, ignoreConflict = true)
    }

    fun startCompilation(mode: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, compileMode = mode, compileProgress = "Starting $mode compilation...") }
            val ok = optEngine.compileAllSystemApps(
                mode = mode,
                onProgress = { msg -> _uiState.update { it.copy(compileProgress = msg) } },
                onLog = ::appendLog
            )
            _uiState.update {
                it.copy(
                    isBusy = false,
                    compileProgress = if (ok) "Completed ($mode)" else "Finished with warnings ($mode)"
                )
            }
        }
    }

    fun applyTweak(tweak: TweakOption) {
        toggleProfile(tweak, enable = true)
    }

    fun restoreStock() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            optEngine.restoreAllStockSettings(::appendLog)
            memoryPrefs.edit().remove("injectedTweakIds").apply()
            _uiState.update { it.copy(isBusy = false, injectedTweakIds = emptySet()) }
        }
    }

    fun rebootDevice() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            optEngine.rebootDevice(::appendLog)
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    fun runCustomShell(cmd: String) {
        if (cmd.isBlank()) return
        viewModelScope.launch {
            appendLog("$ $cmd")
            val res = adb.execShell(cmd)
            appendLog(res.output.ifBlank { "(exit ${res.exitCode})" })
        }
    }

    // --- Tweaks Tab (AOD, Animations, Blurs) ---

    fun refreshTweaksState() {
        viewModelScope.launch {
            if (!adb.ensureConnected()) return@launch
            val aodState = adb.execShell("settings get secure Setting_AodState").output.trim()
            val panoramic = adb.execShell("settings get secure oplus_keyguard_panoramic_aod_all_day_support").output.trim()
            val animLvl = adb.execShell("getprop persist.sys.oplus.anim_level").output.trim()
            val gaussBlur = adb.execShell("getprop debug.systemui.gaussblur_level").output.trim()
            val matBlur = adb.execShell("settings get system system_material_blur_enable").output.trim()
            val matStroke = adb.execShell("settings get system system_material_stroke_enable").output.trim()
            val liveAlert = adb.execShell("getprop debug.systemui.anim_level").output.trim()
            val shelfTypeRaw = adb.execShell("settings get secure assistant_screen_type").output.trim()
            val shelfLeftEnable = adb.execShell("settings get secure assistant_screen_type_left_enable").output.trim()
            val resolvedShelf = when {
                shelfLeftEnable == "0" -> "0"
                shelfTypeRaw == "0" || shelfTypeRaw == "1" || shelfTypeRaw == "2" -> shelfTypeRaw
                else -> "2"
            }
            val liveAlertFlag = adb.execShell("settings get global seedling_bubble_switch").output.trim()
            val liveAlertExcl = adb.execShell("settings get global livealert_disable_seedling").output.trim()

            _uiState.update { s ->
                s.copy(
                    tweaks = s.tweaks.copy(
                        aodEnabled = aodState == "1" || aodState == "2",
                        aodFullScreen = aodState != "1",
                        aodAllDayPanoramic = panoramic == "1",
                        animLevel = animLvl,
                        glassBlurEnabled = gaussBlur == "1",
                        liveBlurEnabled = matBlur == "1",
                        contourGlowEnabled = matStroke == "1",
                        liveAlertBlurEnabled = liveAlert == "1",
                        assistantScreenType = resolvedShelf,
                        liveAlertEnabled = liveAlertFlag == "1",
                        liveAlertAppSupportEnabled = !isPackageExcluded(liveAlertExcl, ZOMATO_PACKAGE)
                    )
                )
            }
        }
    }

    // --- Live Alerts (Settings.Global: seedling_bubble_switch & livealert_disable_seedling) ---

    private fun parseExclusionPackages(raw: String): List<String> {
        val cleaned = raw.trim()
        if (cleaned.isEmpty() || cleaned.equals("null", ignoreCase = true)) return emptyList()
        return cleaned.split(';')
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
    }

    private fun isPackageExcluded(raw: String, pkg: String): Boolean =
        parseExclusionPackages(raw).any { it == pkg }

    private fun removePackageFromExclusion(raw: String, pkg: String): String {
        val remaining = parseExclusionPackages(raw).filterNot { it == pkg }
        return if (remaining.isEmpty()) "" else remaining.joinToString(separator = ";", postfix = ";")
    }

    private fun addPackageToExclusion(raw: String, pkg: String): String {
        val current = parseExclusionPackages(raw).toMutableList()
        if (pkg !in current) {
            current.add(pkg)
        }
        return current.joinToString(separator = ";", postfix = ";")
    }

    private fun shellSingleQuote(value: String): String =
        "'" + value.replace("'", "'\\''") + "'"

    fun refreshLiveAlertsState() {
        viewModelScope.launch {
            if (!adb.ensureConnected()) {
                _uiState.update { s ->
                    s.copy(
                        tweaks = s.tweaks.copy(
                            liveAlertStatusMessage = "Connect via Root, Shizuku, Wireless ADB, or USB first.",
                            liveAlertIsError = true
                        )
                    )
                }
                return@launch
            }
            val flagRes = adb.execShell("settings get global seedling_bubble_switch")
            val exclRes = adb.execShell("settings get global livealert_disable_seedling")

            if (!flagRes.isSuccess || !exclRes.isSuccess) {
                val err = listOf(flagRes, exclRes).firstOrNull { !it.isSuccess }?.output.orEmpty()
                appendLog("[LIVE ALERTS] Failed to read system settings: $err")
                _uiState.update { s ->
                    s.copy(
                        tweaks = s.tweaks.copy(
                            liveAlertStatusMessage = "Could not read Live Alert settings. Check privileged access.",
                            liveAlertIsError = true
                        )
                    )
                }
                return@launch
            }

            val flagVal = flagRes.output.trim()
            val exclVal = exclRes.output.trim()
            _uiState.update { s ->
                s.copy(
                    tweaks = s.tweaks.copy(
                        liveAlertEnabled = flagVal == "1",
                        liveAlertAppSupportEnabled = !isPackageExcluded(exclVal, ZOMATO_PACKAGE),
                        liveAlertStatusMessage = "",
                        liveAlertIsError = false
                    )
                )
            }
        }
    }

    fun setLiveAlertEnabled(enabled: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            if (!adb.ensureConnected()) {
                _uiState.update { s ->
                    s.copy(
                        isBusy = false,
                        tweaks = s.tweaks.copy(
                            liveAlertStatusMessage = "Connect via Root, Shizuku, Wireless ADB, or USB first.",
                            liveAlertIsError = true
                        )
                    )
                }
                return@launch
            }

            val target = if (enabled) "1" else "0"
            val writeRes = adb.execShell("settings put global seedling_bubble_switch $target")
            val verifyRes = adb.execShell("settings get global seedling_bubble_switch")
            val readback = verifyRes.output.trim()
            val verified = writeRes.isSuccess && verifyRes.isSuccess && readback == target

            if (verified) {
                appendLog("[LIVE ALERTS] Live Alert ${if (enabled) "enabled" else "disabled"} (readback=$readback)")
                _uiState.update { s ->
                    s.copy(
                        isBusy = false,
                        tweaks = s.tweaks.copy(
                            liveAlertEnabled = readback == "1",
                            liveAlertStatusMessage = "Live Alert ${if (enabled) "enabled" else "disabled"} successfully.",
                            liveAlertIsError = false
                        )
                    )
                }
            } else {
                appendLog("[LIVE ALERTS] Write failed (exit=${writeRes.exitCode}, readback='$readback', out='${writeRes.output}')")
                _uiState.update { s ->
                    s.copy(
                        isBusy = false,
                        tweaks = s.tweaks.copy(
                            liveAlertEnabled = readback == "1",
                            liveAlertStatusMessage = "Failed to update Live Alert. Verify Root/Shizuku/ADB permission.",
                            liveAlertIsError = true
                        )
                    )
                }
            }
        }
    }

    fun setLiveAlertAppSupportEnabled(enabled: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            if (!adb.ensureConnected()) {
                _uiState.update { s ->
                    s.copy(
                        isBusy = false,
                        tweaks = s.tweaks.copy(
                            liveAlertStatusMessage = "Connect via Root, Shizuku, Wireless ADB, or USB first.",
                            liveAlertIsError = true
                        )
                    )
                }
                return@launch
            }

            val currentRes = adb.execShell("settings get global livealert_disable_seedling")
            if (!currentRes.isSuccess) {
                appendLog("[LIVE ALERTS] Failed to read current app exclusion list: ${currentRes.output}")
                _uiState.update { s ->
                    s.copy(
                        isBusy = false,
                        tweaks = s.tweaks.copy(
                            liveAlertStatusMessage = "Could not read current exclusion list. No changes were made.",
                            liveAlertIsError = true
                        )
                    )
                }
                return@launch
            }

            val currentRaw = currentRes.output.trim()
            val updatedList = if (enabled) {
                removePackageFromExclusion(currentRaw, ZOMATO_PACKAGE)
            } else {
                addPackageToExclusion(currentRaw, ZOMATO_PACKAGE)
            }

            val writeRes = if (enabled && updatedList.isEmpty()) {
                adb.execShell("settings delete global livealert_disable_seedling")
            } else {
                adb.execShell("settings put global livealert_disable_seedling ${shellSingleQuote(updatedList)}")
            }

            val verifyRes = adb.execShell("settings get global livealert_disable_seedling")
            val readbackRaw = verifyRes.output.trim()
            val isExcludedAfter = isPackageExcluded(readbackRaw, ZOMATO_PACKAGE)
            val verified = writeRes.isSuccess && verifyRes.isSuccess && (isExcludedAfter == !enabled)

            if (verified) {
                appendLog("[LIVE ALERTS] App support ${if (enabled) "enabled" else "disabled"} for $ZOMATO_PACKAGE")
                _uiState.update { s ->
                    s.copy(
                        isBusy = false,
                        tweaks = s.tweaks.copy(
                            liveAlertAppSupportEnabled = !isExcludedAfter,
                            liveAlertStatusMessage = if (enabled) {
                                "Zomato removed from the Live Alert exclusion list."
                            } else {
                                "Zomato added to the Live Alert exclusion list."
                            },
                            liveAlertIsError = false
                        )
                    )
                }
            } else {
                appendLog("[LIVE ALERTS] Exclusion list update failed (exit=${writeRes.exitCode}, out='${writeRes.output}')")
                _uiState.update { s ->
                    s.copy(
                        isBusy = false,
                        tweaks = s.tweaks.copy(
                            liveAlertAppSupportEnabled = !isExcludedAfter,
                            liveAlertStatusMessage = "Failed to update Live Alert App Support. Verify Root/Shizuku/ADB permission.",
                            liveAlertIsError = true
                        )
                    )
                }
            }
        }
    }

    companion object {
        private const val ZOMATO_PACKAGE = "com.application.zomato"
    }

    fun setAodEnabled(enabled: Boolean, fullScreen: Boolean = _uiState.value.tweaks.aodFullScreen, allDay: Boolean = _uiState.value.tweaks.aodAllDayPanoramic) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val cmd = if (enabled) {
                val modeVal = if (fullScreen) 2 else 1
                val allDayVal = if (allDay) 1 else 0
                "settings put secure Setting_AodState $modeVal; " +
                    "settings put secure Setting_AodState_Local 1; " +
                    "settings put secure Setting_AodUserEnergySavingSet 0; " +
                    "settings put secure panoramic_aod_enable 1; " +
                    "settings put secure oplus_keyguard_panoramic_aod_support 1; " +
                    "settings put secure oplus_keyguard_panoramic_aod_all_day_support $allDayVal"
            } else {
                "settings put secure Setting_AodState 0; " +
                    "settings put secure Setting_AodState_Local 0; " +
                    "settings put secure Setting_AodUserEnergySavingSet 0; " +
                    "settings put secure panoramic_aod_enable 0; " +
                    "settings put secure oplus_keyguard_panoramic_aod_support 0; " +
                    "settings put secure oplus_keyguard_panoramic_aod_all_day_support 0"
            }
            val res = adb.execShell(cmd)
            val readback = adb.execShell("settings get secure Setting_AodState").output.trim()
            appendLog("[AOD] ${if (enabled) "Enabled" else "Disabled"} (Setting_AodState=$readback, exit=${res.exitCode})")
            _uiState.update { s ->
                s.copy(
                    isBusy = false,
                    tweaks = s.tweaks.copy(
                        aodEnabled = readback == "1" || readback == "2",
                        aodFullScreen = fullScreen,
                        aodAllDayPanoramic = allDay
                    )
                )
            }
        }
    }

    fun updateAodOptions(fullScreen: Boolean, allDay: Boolean) {
        _uiState.update { s ->
            s.copy(tweaks = s.tweaks.copy(aodFullScreen = fullScreen, aodAllDayPanoramic = allDay))
        }
        if (_uiState.value.tweaks.aodEnabled) {
            setAodEnabled(enabled = true, fullScreen = fullScreen, allDay = allDay)
        }
    }

    fun applyAnimLevel(level: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val isRoot = _uiState.value.connectionMode == ConnectionMode.ROOT
            if (!tweaksBackupPrefs.contains("prop:persist.sys.oplus.anim_level")) {
                val orig = adb.execShell("getprop persist.sys.oplus.anim_level").output.trim()
                tweaksBackupPrefs.edit().putString("prop:persist.sys.oplus.anim_level", orig).apply()
            }
            val res = if (isRoot) {
                adb.execShell("setprop persist.sys.oplus.anim_level $level")
            } else {
                val tpActive = tpSetup.isTpActive()
                if (tpActive) {
                    adb.execShell("""sh ${TransitionPlayerSetup.REMOTE_TP_SH} exec "setprop persist.sys.oplus.anim_level $level"""")
                } else {
                    adb.execShell("setprop persist.sys.oplus.anim_level $level")
                }
            }
            val verified = adb.execShell("getprop persist.sys.oplus.anim_level").output.trim()
            val modeTag = if (isRoot) "[ROOT] " else ""
            appendLog("[ANIM] ${modeTag}Set persist.sys.oplus.anim_level=$level -> readback='$verified' (exit=${res.exitCode})")
            _uiState.update { s ->
                s.copy(isBusy = false, tweaks = s.tweaks.copy(animLevel = verified.ifBlank { level }))
            }
        }
    }

    fun toggleGlassBlur(enabled: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            if (enabled) {
                if (!tweaksBackupPrefs.contains("prop:debug.systemui.gaussblur_level")) {
                    val orig = adb.execShell("getprop debug.systemui.gaussblur_level").output.trim()
                    tweaksBackupPrefs.edit().putString("prop:debug.systemui.gaussblur_level", orig).apply()
                }
                adb.execShell("setprop debug.systemui.gaussblur_level 1")
                appendLog("[BLUR] Control center glass blur enabled (debug.systemui.gaussblur_level=1)")
            } else {
                val orig = tweaksBackupPrefs.getString("prop:debug.systemui.gaussblur_level", "") ?: ""
                adb.execShell("setprop debug.systemui.gaussblur_level '$orig'")
                appendLog("[BLUR] Control center glass blur restored ('$orig')")
            }
            _uiState.update { s ->
                s.copy(isBusy = false, tweaks = s.tweaks.copy(glassBlurEnabled = enabled, pendingSystemUiRestart = true))
            }
        }
    }

    fun toggleLiveBlur(enabled: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            if (enabled) {
                if (!tweaksBackupPrefs.contains("sys:system_material_blur_enable")) {
                    tweaksBackupPrefs.edit()
                        .putString("sys:system_material_blur_enable", adb.execShell("settings get system system_material_blur_enable").output.trim())
                        .putString("sys:animationBlurrySwitch", adb.execShell("settings get system animationBlurrySwitch").output.trim())
                        .apply()
                }
                adb.execShell("settings put system system_material_blur_enable 1; settings put system animationBlurrySwitch 1; setprop debug.systemui.gaussblur_level 1")
                appendLog("[BLUR] Live blur in control center enabled")
            } else {
                restoreSystemSetting("system_material_blur_enable")
                restoreSystemSetting("animationBlurrySwitch")
                appendLog("[BLUR] Live blur in control center restored")
            }
            _uiState.update { s ->
                s.copy(isBusy = false, tweaks = s.tweaks.copy(liveBlurEnabled = enabled, pendingSystemUiRestart = true))
            }
        }
    }

    fun toggleContourGlow(enabled: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            if (enabled) {
                if (!tweaksBackupPrefs.contains("sys:system_material_stroke_enable")) {
                    tweaksBackupPrefs.edit()
                        .putString("sys:system_material_stroke_enable", adb.execShell("settings get system system_material_stroke_enable").output.trim())
                        .apply()
                }
                adb.execShell("settings put system system_material_stroke_enable 1")
                appendLog("[BLUR] Contour glow enabled (system_material_stroke_enable=1)")
            } else {
                val orig = tweaksBackupPrefs.getString("sys:system_material_stroke_enable", "0")
                val target = if (orig.isNullOrBlank() || orig == "null") "0" else orig
                adb.execShell("settings put system system_material_stroke_enable $target")
                appendLog("[BLUR] Contour glow disabled (system_material_stroke_enable=$target)")
            }
            _uiState.update { s ->
                s.copy(isBusy = false, tweaks = s.tweaks.copy(contourGlowEnabled = enabled, pendingSystemUiRestart = true))
            }
        }
    }

    fun toggleLiveAlertBlur(enabled: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            if (enabled) {
                if (!tweaksBackupPrefs.contains("prop:debug.systemui.anim_level")) {
                    val orig = adb.execShell("getprop debug.systemui.anim_level").output.trim()
                    tweaksBackupPrefs.edit().putString("prop:debug.systemui.anim_level", orig).apply()
                }
                adb.execShell("setprop debug.systemui.anim_level 1")
                appendLog("[BLUR] Live alert blur enabled (debug.systemui.anim_level=1)")
            } else {
                val orig = tweaksBackupPrefs.getString("prop:debug.systemui.anim_level", "") ?: ""
                adb.execShell("setprop debug.systemui.anim_level '$orig'")
                appendLog("[BLUR] Live alert blur restored ('$orig')")
            }
            _uiState.update { s ->
                s.copy(isBusy = false, tweaks = s.tweaks.copy(liveAlertBlurEnabled = enabled, pendingSystemUiRestart = true))
            }
        }
    }

    fun restartSystemUi() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val oldPid = adb.execShell("pidof com.android.systemui").output.trim()
            val res1 = adb.execShell("am crash com.android.systemui")
            if (!res1.isSuccess) {
                adb.execShell("cmd activity crash com.android.systemui")
            }
            adb.execShell("killall com.android.systemui 2>/dev/null")
            kotlinx.coroutines.delay(1800)
            val newPid = adb.execShell("pidof com.android.systemui").output.trim()
            appendLog("[SYSTEMUI] Restarted (PID ${oldPid.ifBlank { "?" }} -> ${newPid.ifBlank { "?" }})")
            _uiState.update { s ->
                s.copy(isBusy = false, tweaks = s.tweaks.copy(pendingSystemUiRestart = false))
            }
        }
    }

    fun applyShelfMode(mode: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            val leftEnable = if (mode == "0") "0" else "1"
            val cmd = "settings put secure assistant_screen_type $mode; " +
                "settings put secure assistant_screen_type_left_enable $leftEnable"
            val res = adb.execShell(cmd)
            val verified = adb.execShell("settings get secure assistant_screen_type").output.trim()
            val label = when (mode) {
                "1" -> "OnePlus Shelf"
                "0" -> "Disabled"
                "2" -> "Google Discover"
                else -> mode
            }
            appendLog("[SHELF] Set $label (type=$mode, left_enable=$leftEnable) -> readback='$verified' (exit=${res.exitCode})")
            _uiState.update { s ->
                val updated = s.tweaks.copy(assistantScreenType = if (verified == "null") mode else verified)
                saveTweaksState(updated)
                s.copy(isBusy = false, tweaks = updated)
            }
        }
    }

    private suspend fun restoreSystemSetting(key: String) {
        val orig = tweaksBackupPrefs.getString("sys:$key", null)
        if (orig.isNullOrBlank() || orig == "null") {
            adb.execShell("settings delete system $key")
        } else {
            adb.execShell("settings put system $key $orig")
        }
    }

    override fun onCleared() {
        runCatching {
            rikka.shizuku.Shizuku.removeRequestPermissionResultListener(shizukuPermissionListener)
        }
        runCatching { freezerController.unregisterLifecycleObserver() }
        discoveryHelper.stopDiscovery()
        super.onCleared()
    }
}
