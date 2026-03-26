package com.dadadadev.impl.fcm

import android.content.Context

class NotificationsInitializer(
    private val context: Context,
) {
    fun init() {
        NotificationChannelFactory.ensureCreated(context)
    }
}
