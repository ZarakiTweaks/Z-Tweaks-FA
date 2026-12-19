package com.flagship.animations.adb

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.RemoteInput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PairingReplyReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val results = RemoteInput.getResultsFromIntent(intent) ?: return
        val rawInput = results.getCharSequence(PairingNotificationHelper.KEY_PAIRING_CODE)
            ?.toString()
            ?.trim()
            ?: return

        val host = intent.getStringExtra(PairingNotificationHelper.EXTRA_HOST) ?: "127.0.0.1"
        var port = intent.getIntExtra(PairingNotificationHelper.EXTRA_PORT, -1)
        var code = rawInput

        // Support both "123456" (mDNS port) and "37845:123456" / "37845 123456"
        val split = rawInput.split(Regex("[:\\s]+"))
        if (split.size == 2) {
            val parsedPort = split[0].toIntOrNull()
            if (parsedPort != null && parsedPort > 0) {
                port = parsedPort
                code = split[1]
            }
        }

        if (port <= 0 || code.length < 6) {
            PairingNotificationHelper.showPairingResultNotification(
                context,
                success = false,
                message = "Enter a valid 6-digit code (or port:code if port wasn't auto-detected)."
            )
            return
        }

        val pendingResult = goAsync()
        val adb = AdbClientManager.getInstance(context)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val (paired, detail) = adb.pairWirelessDetailed(host, port, code)
                if (paired) {
                    val connected = adb.autoConnectWireless(5000L)
                    PairingNotificationHelper.showPairingResultNotification(
                        context,
                        success = connected,
                        message = if (connected) {
                            "$detail & connected! Tap to return to Z-Tweaks FA."
                        } else {
                            "$detail! Tap to return & auto-connect."
                        }
                    )
                } else {
                    PairingNotificationHelper.showPairingResultNotification(
                        context,
                        success = false,
                        message = "Pairing failed: $detail"
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
