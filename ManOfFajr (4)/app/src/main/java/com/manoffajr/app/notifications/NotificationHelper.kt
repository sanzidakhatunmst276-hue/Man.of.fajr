package com.manoffajr.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.manoffajr.app.MainActivity
import com.manoffajr.app.R
import com.manoffajr.app.data.model.AppLanguage
import com.manoffajr.app.data.model.PrayerType

object NotificationHelper {

    const val CHANNEL_ID = "man_of_fajr_prayer_channel"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttributes = AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .build()

        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notif_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notif_channel_desc)
            enableLights(true)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 350, 150, 350)
            setSound(soundUri, audioAttributes)
        }
        manager.createNotificationChannel(channel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showPrayerNotification(
        context: Context,
        prayer: PrayerType,
        isPreReminder: Boolean,
        formattedTime: String,
        locationName: String,
        language: AppLanguage,
        soundEnabled: Boolean,
        vibrationEnabled: Boolean
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val localizedContext = createLocalizedContext(context, language)
        val prayerName = prayer.displayName(language)

        val title = if (isPreReminder) {
            localizedContext.getString(R.string.notif_pre_title, prayerName)
        } else {
            localizedContext.getString(R.string.notif_exact_title, prayerName)
        }

        val body = if (isPreReminder) {
            localizedContext.getString(R.string.notif_pre_body, prayerName, formattedTime, locationName)
        } else {
            localizedContext.getString(R.string.notif_exact_body, prayerName, formattedTime, locationName)
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            prayer.index + 900,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_crescent)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)

        if (!soundEnabled && !vibrationEnabled) {
            builder.setSilent(true)
        } else {
            if (!soundEnabled) {
                builder.setSound(null)
            }
            if (!vibrationEnabled) {
                builder.setVibrate(longArrayOf(0L))
            }
        }

        val notificationId = (if (isPreReminder) 1000 else 2000) + prayer.index
        NotificationManagerCompat.from(context).notify(notificationId, builder.build())
    }

    private fun createLocalizedContext(context: Context, language: AppLanguage): Context {
        val locale = java.util.Locale(language.tag)
        val config = android.content.res.Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }
}
