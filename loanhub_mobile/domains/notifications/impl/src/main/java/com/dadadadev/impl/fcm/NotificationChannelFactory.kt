package com.dadadadev.impl.fcm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

internal object NotificationChannelFactory {
    const val CHANNEL_ID = "loanhub_general_notifications"

    fun ensureCreated(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            "LoanHub Notifications",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "General push notifications"
        }
        manager.createNotificationChannel(channel)
    }
}
