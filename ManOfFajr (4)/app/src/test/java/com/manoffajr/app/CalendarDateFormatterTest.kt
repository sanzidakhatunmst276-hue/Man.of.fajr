package com.manoffajr.app

import com.manoffajr.app.data.model.AppLanguage
import com.manoffajr.app.data.prayer.CalendarDateFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CalendarDateFormatterTest {

    @Test
    fun banglaCalendarFormatsPohelaBoishakhAndDecemberCorrectly() {
        val pohela = LocalDate.of(2026, 4, 14)
        val formattedPohela = CalendarDateFormatter.formatBanglaCalendar(pohela, AppLanguage.ENGLISH)
        assertEquals("1 Boishakh 1433 BS", formattedPohela)

        val dec5 = LocalDate.of(2026, 12, 5)
        val formattedDec5 = CalendarDateFormatter.formatBanglaCalendar(dec5, AppLanguage.BENGALI)
        assertTrue(formattedDec5.contains("২০ অগ্রহায়ণ ১৪৩৩"))
    }

    @Test
    fun toBanglaDigitsConvertsAsciiNumerals() {
        assertEquals("১২:৩০:৪৫", CalendarDateFormatter.toBanglaDigits("12:30:45"))
    }
}
