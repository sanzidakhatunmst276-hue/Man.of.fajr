package com.manoffajr.app.data.model

import java.time.ZonedDateTime

data class PrayerTimeItem(
    val type: PrayerType,
    val time: ZonedDateTime,
    val isCurrent: Boolean = false,
    val isNext: Boolean = false
)

data class DailyPrayerSchedule(
    val dateIso: String,
    val locationName: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneId: String,
    val sunrise: ZonedDateTime,
    val prayers: List<PrayerTimeItem>,
    val isFromOfflineCache: Boolean = false
)
