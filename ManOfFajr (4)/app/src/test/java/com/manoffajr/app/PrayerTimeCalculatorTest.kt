package com.manoffajr.app

import com.manoffajr.app.data.model.AppCalculationMethod
import com.manoffajr.app.data.model.AppMadhab
import com.manoffajr.app.data.model.CityLocation
import com.manoffajr.app.data.model.PrayerType
import com.manoffajr.app.data.prayer.PrayerTimeCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class PrayerTimeCalculatorTest {

    @Test
    fun chapaiNawabganjPrayerTimesAreChronological() {
        val city = CityLocation.CHAPAI_NAWABGANJ
        val date = LocalDate.of(2026, 12, 5)
        val zone = ZoneId.of("Asia/Dhaka")
        val now = ZonedDateTime.of(2026, 12, 5, 10, 0, 0, 0, zone)

        val schedule = PrayerTimeCalculator.calculateForDate(
            date = date,
            latitude = city.latitude,
            longitude = city.longitude,
            locationName = city.englishName,
            timezoneId = city.timezoneId,
            method = AppCalculationMethod.KARACHI,
            madhab = AppMadhab.HANAFI,
            now = now
        )

        assertEquals(5, schedule.prayers.size)
        assertEquals(PrayerType.FAJR, schedule.prayers[0].type)
        assertEquals(PrayerType.ISHA, schedule.prayers[4].type)

        for (i in 0 until schedule.prayers.size - 1) {
            assertTrue(schedule.prayers[i].time.isBefore(schedule.prayers[i + 1].time))
        }
        assertTrue(schedule.prayers[0].time.isBefore(schedule.sunrise))
        assertTrue(schedule.sunrise.isBefore(schedule.prayers[1].time))
        assertTrue(schedule.prayers[1].isNext)
    }
}
