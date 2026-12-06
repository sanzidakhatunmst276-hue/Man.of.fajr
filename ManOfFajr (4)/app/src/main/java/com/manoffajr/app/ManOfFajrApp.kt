package com.manoffajr.app

import android.app.Application
import com.manoffajr.app.notifications.NotificationHelper

class ManOfFajrApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannel(this)
    }
}
