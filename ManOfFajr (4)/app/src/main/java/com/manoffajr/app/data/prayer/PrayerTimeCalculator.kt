package com.manoffajr.app.data.prayer

import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import com.manoffajr.app.data.model.AppCalculationMethod
import com.manoffajr.app.data.model.AppMadhab
import com.manoffajr.app.data.model.CachedPrayerSnapshot
import com.manoffajr.app.data.model.DailyPrayerSchedule
import com.manoffajr.app.data.model.PrayerTimeItem
import com.manoffajr.app.data.model.PrayerType
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Date

object PrayerTimeCalculator {

    fun calculateForDate(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        locationName: String,
        timezoneId: String,
        method: AppCalculationMethod,
        madhab: AppMadhab,
        now: ZonedDateTime = ZonedDateTime.now(safeZoneId(timezoneId))
    ): DailyPrayerSchedule {
        val zoneId = safeZoneId(timezoneId)
        val coordinates = Coordinates(latitude, longitude)
        val dateComponents = DateComponents(date.year, date.monthValue, date.dayOfMonth)
        val params = method.adhanMethod.parameters.apply {
            this.madhab = madhab.adhanMadhab
        }

        val adhanTimes = PrayerTimes(coordinates, dateComponents, params)

        val fajr = adhanTimes.fajr.toZonedDateTime(zoneId)
        val sunrise = adhanTimes.sunrise.toZonedDateTime(zoneId)
        val dhuhr = adhanTimes.dhuhr.toZonedDateTime(zoneId)
        val asr = adhanTimes.asr.toZonedDateTime(zoneId)
        val maghrib = adhanTimes.maghrib.toZonedDateTime(zoneId)
        val isha = adhanTimes.isha.toZonedDateTime(zoneId)

        val rawList = listOf(
            PrayerTimeItem(PrayerType.FAJR, fajr),
            PrayerTimeItem(PrayerType.DHUHR, dhuhr),
            PrayerTimeItem(PrayerType.ASR, asr),
            PrayerTimeItem(PrayerType.MAGHRIB, maghrib),
            PrayerTimeItem(PrayerType.ISHA, isha)
        )

        val annotated = annotateCurrentAndNext(rawList, sunrise, now)

        return DailyPrayerSchedule(
            dateIso = date.toString(),
            locationName = locationName,
            latitude = latitude,
            longitude = longitude,
            timezoneId = zoneId.id,
            sunrise = sunrise,
            prayers = annotated,
            isFromOfflineCache = false
        )
    }

    fun fromCachedSnapshot(
        snapshot: CachedPrayerSnapshot,
        now: ZonedDateTime = ZonedDateTime.now(safeZoneId(snapshot.timezoneId))
    ): DailyPrayerSchedule {
        val zoneId = safeZoneId(snapshot.timezoneId)
        val sunrise = Instant.ofEpochMilli(snapshot.sunriseEpochMillis).atZone(zoneId)
        val rawList = listOf(
            PrayerTimeItem(PrayerType.FAJR, Instant.ofEpochMilli(snapshot.fajrEpochMillis).atZone(zoneId)),
            PrayerTimeItem(PrayerType.DHUHR, Instant.ofEpochMilli(snapshot.dhuhrEpochMillis).atZone(zoneId)),
            PrayerTimeItem(PrayerType.ASR, Instant.ofEpochMilli(snapshot.asrEpochMillis).atZone(zoneId)),
            PrayerTimeItem(PrayerType.MAGHRIB, Instant.ofEpochMilli(snapshot.maghribEpochMillis).atZone(zoneId)),
            PrayerTimeItem(PrayerType.ISHA, Instant.ofEpochMilli(snapshot.ishaEpochMillis).atZone(zoneId))
        )
        return DailyPrayerSchedule(
            dateIso = snapshot.dateIso,
            locationName = snapshot.locationName,
            latitude = snapshot.latitude,
            longitude = snapshot.longitude,
            timezoneId = zoneId.id,
            sunrise = sunrise,
            prayers = annotateCurrentAndNext(rawList, sunrise, now),
            isFromOfflineCache = true
        )
    }

    fun findNextPrayerTarget(
        todaySchedule: DailyPrayerSchedule,
        tomorrowSchedule: DailyPrayerSchedule,
        now: ZonedDateTime
    ): PrayerTimeItem {
        val nextToday = todaySchedule.prayers.firstOrNull { it.time.isAfter(now) }
        return nextToday ?: tomorrowSchedule.prayers.first().copy(isNext = true)
    }

    fun annotateCurrentAndNext(
        prayers: List<PrayerTimeItem>,
        sunrise: ZonedDateTime,
        now: ZonedDateTime
    ): List<PrayerTimeItem> {
        val nextIndex = prayers.indexOfFirst { it.time.isAfter(now) }
        val currentIndex = when {
            nextIndex == 0 -> -1 // Before Fajr
            nextIndex == 1 && !now.isBefore(sunrise) -> -1 // Between Sunrise and Dhuhr (Fajr ended at Sunrise)
            nextIndex > 0 -> nextIndex - 1
            else -> prayers.lastIndex // After Isha
        }

        return prayers.mapIndexed { index, item ->
            item.copy(
                isCurrent = index == currentIndex,
                isNext = index == nextIndex
            )
        }
    }

    fun safeZoneId(timezoneId: String): ZoneId =
        try {
            ZoneId.of(timezoneId)
        } catch (_: Exception) {
            ZoneId.of("Asia/Dhaka")
        }

    private fun Date.toZonedDateTime(zoneId: ZoneId): ZonedDateTime =
        Instant.ofEpochMilli(time).atZone(zoneId)
}
