package com.manoffajr.app.data.model

enum class PrayerType(
    val index: Int,
    val englishName: String,
    val bengaliName: String,
    val arabicName: String
) {
    FAJR(0, "Fajr", "ফজর", "الفجر"),
    DHUHR(1, "Dhuhr", "যোহর", "الظهر"),
    ASR(2, "Asr", "আসর", "العصر"),
    MAGHRIB(3, "Maghrib", "মাগরিব", "المغرب"),
    ISHA(4, "Isha", "ইশা", "العشاء");

    fun displayName(language: AppLanguage): String =
        if (language == AppLanguage.BENGALI) bengaliName else englishName

    companion object {
        fun fromName(name: String?): PrayerType? =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) }
    }
}
