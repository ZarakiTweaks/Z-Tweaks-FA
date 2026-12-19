package com.flagship.animations.adb

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import com.flagship.animations.MainActivity

object PairingNotificationHelper {

    const val CHANNEL_ID = "adb_wireless_pairing"
    const val NOTIFICATION_ID = 4041
    const val KEY_PAIRING_CODE = "key_pairing_code"
    const val EXTRA_HOST = "extra_host"
    const val EXTRA_PORT = "extra_port"

    private fun hasNotificationPermission(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    }

    private fun ensureChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Wireless Debugging Pairing",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Pair and connect Wireless Debugging directly from the notification shade"
        }
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(channel)
    }

    fun showPairingNotification(context: Context, host: String, port: Int) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val remoteInput = RemoteInput.Builder(KEY_PAIRING_CODE)
            .setLabel(if (port > 0) "Enter 6-digit code" else "Enter port:code (e.g. 37845:123456)")
            .build()

        val replyIntent = Intent(context, PairingReplyReceiver::class.java).apply {
            putExtra(EXTRA_HOST, host)
            putExtra(EXTRA_PORT, port)
        }
        val replyPendingIntent = PendingIntent.getBroadcast(
            context,
            NOTIFICATION_ID,
            replyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )

        val pairAction = NotificationCompat.Action.Builder(
            android.R.drawable.ic_menu_send,
            "Pair Now",
            replyPendingIntent
        )
            .addRemoteInput(remoteInput)
            .build()

        val devIntent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val devPendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID + 1,
            devIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID + 2,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (port > 0) {
            "Z-Tweaks FA • Pairing Port $port Ready"
        } else {
            "Z-Tweaks FA • Wireless Pairing Helper"
        }
        val text = if (port > 0) {
            "Tap 'Pair Now' and enter the 6-digit code from Developer Options"
        } else {
            "Open Wireless Debugging -> Pair device with code, then tap 'Pair Now'"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openAppPendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOngoing(true)
            .addAction(pairAction)
            .addAction(android.R.drawable.ic_menu_manage, "Dev Options", devPendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    fun showPairingResultNotification(context: Context, success: Boolean, message: String) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID + 2,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
            .setContentTitle(if (success) "Z-Tweaks FA • Wireless ADB Connected" else "Z-Tweaks FA • Pairing Failed")
            .setContentText(message)
            .setContentIntent(openAppPendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }
}
