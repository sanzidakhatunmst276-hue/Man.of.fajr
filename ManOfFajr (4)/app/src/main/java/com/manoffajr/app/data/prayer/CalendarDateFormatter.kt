package com.manoffajr.app.data.prayer

import com.manoffajr.app.data.model.AppLanguage
import java.time.Duration
import java.time.LocalDate
import java.time.Year
import java.time.ZonedDateTime
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoField
import java.time.temporal.ChronoUnit
import java.util.Locale

data class FormattedDates(
    val gregorian: String,
    val bengali: String,
    val hijri: String
)

object CalendarDateFormatter {

    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    private val banglaMonthsBn = listOf(
        "বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন",
        "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র"
    )

    private val banglaMonthsEn = listOf(
        "Boishakh", "Joishtho", "Asharh", "Srabon", "Bhadro", "Ashwin",
        "Kartik", "Ogrohayon", "Poush", "Magh", "Falgun", "Choitro"
    )

    private val hijriMonthsBn = listOf(
        "মুহাররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি",
        "জুমাদাল উলা", "জুমাদাস সানি", "রজব", "শাবান",
        "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ"
    )

    private val hijriMonthsEn = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Thani", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    private val gregorianMonthsBn = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    private val weekdaysBn = listOf(
        "সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার", "রবিবার"
    )

    fun toBanglaDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(banglaDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatDigits(input: String, language: AppLanguage): String =
        if (language == AppLanguage.BENGALI) toBanglaDigits(input) else input

    fun formatAllDates(date: LocalDate, language: AppLanguage): FormattedDates {
        return FormattedDates(
            gregorian = formatGregorian(date, language),
            bengali = formatBanglaCalendar(date, language),
            hijri = formatHijri(date, language)
        )
    }

    fun formatGregorian(date: LocalDate, language: AppLanguage): String {
        return if (language == AppLanguage.BENGALI) {
            val weekday = weekdaysBn[date.dayOfWeek.value - 1]
            val month = gregorianMonthsBn[date.monthValue - 1]
            toBanglaDigits("$weekday, ${date.dayOfMonth} $month ${date.year}")
        } else {
            date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH))
        }
    }

    fun formatHijri(date: LocalDate, language: AppLanguage): String {
        val hijrah = HijrahDate.from(date)
        val day = hijrah.get(ChronoField.DAY_OF_MONTH)
        val monthIndex = hijrah.get(ChronoField.MONTH_OF_YEAR) - 1
        val year = hijrah.get(ChronoField.YEAR_OF_ERA)

        return if (language == AppLanguage.BENGALI) {
            val monthName = hijriMonthsBn.getOrElse(monthIndex) { "" }
            toBanglaDigits("$day $monthName $year হিজরি")
        } else {
            val monthName = hijriMonthsEn.getOrElse(monthIndex) { "" }
            "$day $monthName $year AH"
        }
    }

    /**
     * Computes the revised Bangla Academy (Bangladesh) calendar date.
     * Pohela Boishakh is fixed at April 14.
     */
    fun formatBanglaCalendar(date: LocalDate, language: AppLanguage): String {
        val pohelaThisYear = LocalDate.of(date.year, 4, 14)
        val (banglaYear, startOfBanglaYear, leapCheckYear) = if (!date.isBefore(pohelaThisYear)) {
            Triple(date.year - 593, pohelaThisYear, date.year + 1)
        } else {
            Triple(date.year - 594, LocalDate.of(date.year - 1, 4, 14), date.year)
        }

        val falgunDays = if (Year.isLeap(leapCheckYear.toLong())) 30 else 29
        val monthLengths = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, falgunDays, 30)

        var remainingDays = ChronoUnit.DAYS.between(startOfBanglaYear, date).toInt()
        var monthIdx = 0
        while (monthIdx < monthLengths.size - 1 && remainingDays >= monthLengths[monthIdx]) {
            remainingDays -= monthLengths[monthIdx]
            monthIdx++
        }
        val banglaDay = remainingDays + 1

        return if (language == AppLanguage.BENGALI) {
            val monthName = banglaMonthsBn[monthIdx]
            toBanglaDigits("$banglaDay $monthName $banglaYear বঙ্গাব্দ")
        } else {
            val monthName = banglaMonthsEn[monthIdx]
            "$banglaDay $monthName $banglaYear BS"
        }
    }

    fun formatTime(time: ZonedDateTime, language: AppLanguage, includeSeconds: Boolean = false): String {
        val pattern = if (includeSeconds) "hh:mm:ss a" else "hh:mm a"
        val formatted = time.format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH))
        return if (language == AppLanguage.BENGALI) {
            val localizedPeriod = formatted
                .replace("AM", "পূর্বাহ্ণ")
                .replace("PM", "অপরাহ্ণ")
            toBanglaDigits(localizedPeriod)
        } else {
            formatted
        }
    }

    fun formatCountdown(duration: Duration, language: AppLanguage): String {
        val totalSeconds = duration.seconds.coerceAtLeast(0)
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        val raw = String.format(Locale.ENGLISH, "%02d:%02d:%02d", hours, minutes, seconds)
        return formatDigits(raw, language)
    }
}
