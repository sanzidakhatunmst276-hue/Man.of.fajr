package com.manoffajr.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.manoffajr.app.data.model.PrayerType
import com.manoffajr.app.data.model.UserPreferences
import com.manoffajr.app.data.prayer.CalendarDateFormatter
import com.manoffajr.app.data.prayer.PrayerTimeCalculator
import java.time.LocalDate
import java.time.ZonedDateTime

object PrayerAlarmScheduler {

    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_IS_PRE_REMINDER = "extra_is_pre_reminder"
    const val EXTRA_FORMATTED_TIME = "extra_formatted_time"
    const val EXTRA_LOCATION_NAME = "extra_location_name"

    private const val CODE_TODAY_PRE_BASE = 100
    private const val CODE_TODAY_EXACT_BASE = 200
    private const val CODE_TOMORROW_PRE_BASE = 300
    private const val CODE_TOMORROW_EXACT_BASE = 400

    fun canScheduleExactAlarms(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun rescheduleAll(context: Context, prefs: UserPreferences) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelAllAlarms(context, alarmManager)

        val zoneId = PrayerTimeCalculator.safeZoneId(prefs.timezoneId)
        val now = ZonedDateTime.now(zoneId)
        val today = now.toLocalDate()
        val tomorrow = today.plusDays(1)

        val todaySchedule = PrayerTimeCalculator.calculateForDate(
            date = today,
            latitude = prefs.latitude,
            longitude = prefs.longitude,
            locationName = prefs.locationDisplayName,
            timezoneId = prefs.timezoneId,
            method = prefs.calculationMethod,
            madhab = prefs.madhab,
            now = now
        )

        val tomorrowSchedule = PrayerTimeCalculator.calculateForDate(
            date = tomorrow,
            latitude = prefs.latitude,
            longitude = prefs.longitude,
            locationName = prefs.locationDisplayName,
            timezoneId = prefs.timezoneId,
            method = prefs.calculationMethod,
            madhab = prefs.madhab,
            now = now
        )

        scheduleForDay(
            context = context,
            alarmManager = alarmManager,
            prayers = todaySchedule.prayers.associate { it.type to it.time },
            prefs = prefs,
            now = now,
            preBaseCode = CODE_TODAY_PRE_BASE,
            exactBaseCode = CODE_TODAY_EXACT_BASE
        )

        scheduleForDay(
            context = context,
            alarmManager = alarmManager,
            prayers = tomorrowSchedule.prayers.associate { it.type to it.time },
            prefs = prefs,
            now = now,
            preBaseCode = CODE_TOMORROW_PRE_BASE,
            exactBaseCode = CODE_TOMORROW_EXACT_BASE
        )
    }

    private fun scheduleForDay(
        context: Context,
        alarmManager: AlarmManager,
        prayers: Map<PrayerType, ZonedDateTime>,
        prefs: UserPreferences,
        now: ZonedDateTime,
        preBaseCode: Int,
        exactBaseCode: Int
    ) {
        val useExact = canScheduleExactAlarms(context)

        PrayerType.entries.forEach { prayer ->
            if (!prefs.isPrayerReminderEnabled(prayer)) return@forEach
            val prayerTime = prayers[prayer] ?: return@forEach
            val formattedTime = CalendarDateFormatter.formatTime(prayerTime, prefs.language)

            if (prefs.preReminderEnabled) {
                val preTime = prayerTime.minusMinutes(10)
                if (preTime.isAfter(now)) {
                    setAlarm(
                        context = context,
                        alarmManager = alarmManager,
                        requestCode = preBaseCode + prayer.index,
                        triggerAtMillis = preTime.toInstant().toEpochMilli(),
                        prayer = prayer,
                        isPreReminder = true,
                        formattedTime = formattedTime,
                        locationName = prefs.locationDisplayName,
                        useExact = useExact
                    )
                }
            }

            if (prefs.atTimeReminderEnabled && prayerTime.isAfter(now)) {
                setAlarm(
                    context = context,
                    alarmManager = alarmManager,
                    requestCode = exactBaseCode + prayer.index,
                    triggerAtMillis = prayerTime.toInstant().toEpochMilli(),
                    prayer = prayer,
                    isPreReminder = false,
                    formattedTime = formattedTime,
                    locationName = prefs.locationDisplayName,
                    useExact = useExact
                )
            }
        }
    }

    private fun setAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        triggerAtMillis: Long,
        prayer: PrayerType,
        isPreReminder: Boolean,
        formattedTime: String,
        locationName: String,
        useExact: Boolean
    ) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_NAME, prayer.name)
            putExtra(EXTRA_IS_PRE_REMINDER, isPreReminder)
            putExtra(EXTRA_FORMATTED_TIME, formattedTime)
            putExtra(EXTRA_LOCATION_NAME, locationName)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (useExact) {
            try {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
                return
            } catch (_: SecurityException) {
                // Fall back gracefully if exact alarm permission was revoked
            }
        }

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }

    private fun cancelAllAlarms(context: Context, alarmManager: AlarmManager) {
        val bases = listOf(
            CODE_TODAY_PRE_BASE,
            CODE_TODAY_EXACT_BASE,
            CODE_TOMORROW_PRE_BASE,
            CODE_TOMORROW_EXACT_BASE
        )
        for (base in bases) {
            for (prayer in PrayerType.entries) {
                val intent = Intent(context, PrayerAlarmReceiver::class.java)
                val existing = PendingIntent.getBroadcast(
                    context,
                    base + prayer.index,
                    intent,
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                )
                if (existing != null) {
                    alarmManager.cancel(existing)
                    existing.cancel()
                }
            }
        }
    }
}
