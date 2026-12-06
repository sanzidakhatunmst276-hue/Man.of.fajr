package com.manoffajr.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.manoffajr.app.data.model.PrayerType
import com.manoffajr.app.data.preferences.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val prayer = PrayerType.fromName(intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME))
            ?: return
        val isPreReminder = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_IS_PRE_REMINDER, false)
        val formattedTime = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_FORMATTED_TIME) ?: ""
        val locationName = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_LOCATION_NAME) ?: ""

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = PreferencesRepository(context.applicationContext)
                val prefs = repo.preferencesFlow.first()

                val isAllowed = prefs.isPrayerReminderEnabled(prayer) &&
                    if (isPreReminder) prefs.preReminderEnabled else prefs.atTimeReminderEnabled

                if (isAllowed) {
                    NotificationHelper.showPrayerNotification(
                        context = context.applicationContext,
                        prayer = prayer,
                        isPreReminder = isPreReminder,
                        formattedTime = formattedTime,
                        locationName = locationName.ifBlank { prefs.locationDisplayName },
                        language = prefs.language,
                        soundEnabled = prefs.soundEnabled,
                        vibrationEnabled = prefs.vibrationEnabled
                    )
                }

                // Keep upcoming days scheduled continuously
                PrayerAlarmScheduler.rescheduleAll(context.applicationContext, prefs)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
