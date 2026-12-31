package com.flagship.animations.freezer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.flagship.animations.core.NativeCore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Completely standalone Background Freezer module.
 *
 * Observes [Intent.ACTION_SCREEN_OFF] and [Intent.ACTION_SCREEN_ON] through standard Android
 * broadcast lifecycle APIs, waits the user-configured delay, cancels pending actions on unlock,
 * and applies authorized background freeze (`pm suspend` / `am set-inactive`) only when a
 * privileged backend (Root, Shizuku, or Wireless ADB) is connected.
 *
 * Never falsely reports [FreezerStatus.FROZEN] unless the shell command succeeds.
 */
class FreezerController(
    private val context: Context,
    private val isBackendAvailable: () -> Boolean,
    private val executeShell: suspend (String) -> Pair<Boolean, String>
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _config = MutableStateFlow(loadConfig())
    val config: StateFlow<FreezerConfig> = _config.asStateFlow()

    private val _apps = MutableStateFlow<List<FreezerAppItem>>(emptyList())
    val apps: StateFlow<List<FreezerAppItem>> = _apps.asStateFlow()

    private val _lastMessage = MutableStateFlow<String?>(null)
    val lastMessage: StateFlow<String?> = _lastMessage.asStateFlow()

    private var pendingFreezeJob: Job? = null
    private var receiverRegistered = false
    private var isDeviceLocked = false

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> onScreenLocked()
                Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT -> onScreenUnlocked()
            }
        }
    }

    fun registerLifecycleObserver() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        ContextCompat.registerReceiver(context, screenReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        receiverRegistered = true
    }

    fun unregisterLifecycleObserver() {
        pendingFreezeJob?.cancel()
        if (receiverRegistered) {
            runCatching { context.unregisterReceiver(screenReceiver) }
            receiverRegistered = false
        }
    }

    private fun loadConfig(): FreezerConfig {
        return FreezerConfig(
            masterEnabled = prefs.getBoolean("master_enabled", false),
            delaySeconds = NativeCore.validateFreezerDelay(prefs.getInt("delay_seconds", 60)),
            selectedPackages = prefs.getStringSet("selected_packages", emptySet()).orEmpty().toSet(),
            frozenPackages = prefs.getStringSet("frozen_packages", emptySet()).orEmpty().toSet(),
            excludedPackages = prefs.getStringSet("excluded_packages", emptySet()).orEmpty().toSet()
        )
    }

    private fun saveConfig(cfg: FreezerConfig) {
        prefs.edit().apply {
            putBoolean("master_enabled", cfg.masterEnabled)
            putInt("delay_seconds", NativeCore.validateFreezerDelay(cfg.delaySeconds))
            putStringSet("selected_packages", cfg.selectedPackages)
            putStringSet("frozen_packages", cfg.frozenPackages)
            putStringSet("excluded_packages", cfg.excludedPackages)
            apply()
        }
        _config.value = cfg
    }

    suspend fun refreshInstalledApps() = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val cfg = _config.value
        val backendOk = isBackendAvailable()
        val list = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.getInstalledApplications(0)
            }
        }.getOrDefault(emptyList())

        _apps.value = list.map { info ->
            val pkg = info.packageName
            val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val protected = NativeCore.isProtected(pkg) || pkg in cfg.excludedPackages
            val selected = !protected && pkg in cfg.selectedPackages
            val wasFrozen = pkg in cfg.frozenPackages
            val status = when {
                protected || !backendOk -> FreezerStatus.UNAVAILABLE
                wasFrozen -> FreezerStatus.FROZEN
                !cfg.masterEnabled || !selected -> FreezerStatus.DISABLED
                isDeviceLocked -> FreezerStatus.WAITING
                else -> FreezerStatus.DISABLED
            }
            val statusReason = when {
                pkg in cfg.excludedPackages -> "Excluded by user"
                NativeCore.isProtected(pkg) -> "Protected system, alarm, auth, or launcher component"
                !backendOk -> "No privileged backend connected (connect Root, Shizuku, or Wireless ADB)"
                wasFrozen -> "Suspended & inactive until unlock"
                !cfg.masterEnabled -> "Master freezer switch is off"
                !selected -> "Not selected for lock freezing"
                isDeviceLocked -> "Waiting for lock delay (${cfg.delaySeconds}s)"
                else -> "Ready — will freeze ${cfg.delaySeconds}s after screen lock"
            }
            FreezerAppItem(
                packageName = pkg,
                label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(pkg),
                isSystemApp = isSystem,
                protected = protected,
                selected = selected,
                status = status,
                statusReason = statusReason,
                icon = runCatching { info.loadIcon(pm) }.getOrNull()
            )
        }.sortedWith(
            compareBy<FreezerAppItem>(
                { !it.selected },
                { it.protected },
                { it.label.lowercase() }
            )
        )
    }

    fun setMasterEnabled(enabled: Boolean) {
        val cfg = _config.value.copy(masterEnabled = enabled)
        saveConfig(cfg)
        if (!enabled) {
            pendingFreezeJob?.cancel()
            _lastMessage.value = "Background Freezer disabled. Pending freeze timers cancelled."
        } else {
            _lastMessage.value = "Background Freezer enabled (delay: ${cfg.delaySeconds}s after lock)."
        }
        scope.launch { refreshInstalledApps() }
    }

    fun setDelaySeconds(seconds: Int) {
        val clamped = NativeCore.validateFreezerDelay(seconds)
        saveConfig(_config.value.copy(delaySeconds = clamped))
    }

    fun toggleAppSelected(packageName: String, selected: Boolean) {
        if (NativeCore.isProtected(packageName)) return
        val cfg = _config.value
        val next = cfg.selectedPackages.toMutableSet().apply {
            if (selected) add(packageName) else remove(packageName)
        }
        saveConfig(cfg.copy(selectedPackages = next))
        scope.launch { refreshInstalledApps() }
    }

    fun toggleAppExcluded(packageName: String, excluded: Boolean) {
        val cfg = _config.value
        val nextEx = cfg.excludedPackages.toMutableSet().apply {
            if (excluded) add(packageName) else remove(packageName)
        }
        val nextSel = if (excluded) cfg.selectedPackages - packageName else cfg.selectedPackages
        saveConfig(cfg.copy(excludedPackages = nextEx, selectedPackages = nextSel))
        scope.launch { refreshInstalledApps() }
    }

    private fun onScreenLocked() {
        isDeviceLocked = true
        val cfg = _config.value
        if (!cfg.masterEnabled || cfg.selectedPackages.isEmpty() || !isBackendAvailable()) return

        pendingFreezeJob?.cancel()
        updateStatuses(cfg.selectedPackages, FreezerStatus.WAITING)

        pendingFreezeJob = scope.launch {
            delay(cfg.delaySeconds * 1000L)
            if (!isDeviceLocked || !_config.value.masterEnabled) return@launch
            executeFreezeBatch(_config.value.selectedPackages)
        }
    }

    private fun onScreenUnlocked() {
        isDeviceLocked = false
        pendingFreezeJob?.cancel()
        val cfg = _config.value
        if (cfg.frozenPackages.isNotEmpty() && isBackendAvailable()) {
            scope.launch { unfreezeAll() }
        } else {
            scope.launch { refreshInstalledApps() }
        }
    }

    private suspend fun executeFreezeBatch(packages: Set<String>) {
        if (!isBackendAvailable()) {
            _lastMessage.value = "Cannot freeze: no privileged backend connected."
            return
        }
        val cfg = _config.value
        val newlyFrozen = cfg.frozenPackages.toMutableSet()
        var okCount = 0
        var failCount = 0

        for (pkg in packages) {
            if (NativeCore.isProtected(pkg) || pkg in cfg.excludedPackages) continue
            val (ok, out) = executeShell("am set-inactive $pkg true && pm suspend --user 0 $pkg")
            val succeeded = ok && !out.contains("Error", ignoreCase = true) && !out.contains("Exception", ignoreCase = true)
            val statusStr = NativeCore.computeFreezerStatus(
                packageName = pkg,
                masterEnabled = cfg.masterEnabled,
                selected = true,
                backendAvailable = true,
                isLocked = isDeviceLocked,
                delayElapsed = true,
                commandSucceeded = succeeded,
                wasFrozen = pkg in cfg.frozenPackages
            )
            if (statusStr == "FROZEN") {
                newlyFrozen.add(pkg)
                okCount++
            } else {
                failCount++
            }
        }
        saveConfig(_config.value.copy(frozenPackages = newlyFrozen))
        _lastMessage.value = "Freeze run complete: $okCount frozen, $failCount unavailable/failed."
        refreshInstalledApps()
    }

    suspend fun unfreezeApp(packageName: String): Boolean = withContext(Dispatchers.IO) {
        if (!isBackendAvailable()) {
            _lastMessage.value = "Cannot unfreeze $packageName: connect Root, Shizuku, or Wireless ADB."
            return@withContext false
        }
        val (ok, _) = executeShell("pm unsuspend --user 0 $packageName && am set-inactive $packageName false")
        if (ok) {
            val nextFrozen = _config.value.frozenPackages - packageName
            saveConfig(_config.value.copy(frozenPackages = nextFrozen))
            _lastMessage.value = "Restored $packageName."
            updateStatuses(setOf(packageName), FreezerStatus.RESTORED)
        } else {
            _lastMessage.value = "Failed to restore $packageName."
        }
        ok
    }

    suspend fun unfreezeAll() = withContext(Dispatchers.IO) {
        val frozen = _config.value.frozenPackages.toList()
        if (frozen.isEmpty()) return@withContext
        var restored = 0
        for (pkg in frozen) {
            val (ok, _) = executeShell("pm unsuspend --user 0 $pkg && am set-inactive $pkg false")
            if (ok) restored++
        }
        saveConfig(_config.value.copy(frozenPackages = emptySet()))
        _lastMessage.value = "Restored $restored/${frozen.size} apps."
        refreshInstalledApps()
    }

    private fun updateStatuses(pkgs: Set<String>, status: FreezerStatus) {
        _apps.value = _apps.value.map { item ->
            if (item.packageName in pkgs && !item.protected) item.copy(status = status) else item
        }
    }

    companion object {
        private const val PREFS_NAME = "ztweaks_freezer_prefs"
    }
}
