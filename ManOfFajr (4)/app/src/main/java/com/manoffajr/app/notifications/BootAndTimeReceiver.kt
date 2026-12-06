package com.manoffajr.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.manoffajr.app.data.preferences.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootAndTimeReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val handledActions = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_DATE_CHANGED
        )
        if (action !in handledActions) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = PreferencesRepository(context.applicationContext)
                val prefs = repo.preferencesFlow.first()
                NotificationHelper.ensureChannel(context.applicationContext)
                PrayerAlarmScheduler.rescheduleAll(context.applicationContext, prefs)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
