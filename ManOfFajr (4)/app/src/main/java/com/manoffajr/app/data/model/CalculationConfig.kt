package com.manoffajr.app.data.model

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Madhab

enum class AppLanguage(val tag: String, val displayName: String) {
    BENGALI("bn", "বাংলা"),
    ENGLISH("en", "English");

    companion object {
        fun fromTag(tag: String?): AppLanguage =
            entries.firstOrNull { it.tag == tag } ?: BENGALI
    }
}

enum class AppCalculationMethod(
    val adhanMethod: CalculationMethod,
    val englishTitle: String,
    val bengaliTitle: String
) {
    KARACHI(
        CalculationMethod.KARACHI,
        "University of Islamic Sciences, Karachi",
        "কারাচি (বাংলাদেশ ও উপমহাদেশ)"
    ),
    MUSLIM_WORLD_LEAGUE(
        CalculationMethod.MUSLIM_WORLD_LEAGUE,
        "Muslim World League",
        "মুসলিম ওয়ার্ল্ড লিগ"
    ),
    EGYPTIAN(
        CalculationMethod.EGYPTIAN,
        "Egyptian General Authority",
        "মিশরীয় সাধারণ কর্তৃপক্ষ"
    ),
    UMM_AL_QURA(
        CalculationMethod.UMM_AL_QURA,
        "Umm al-Qura University, Makkah",
        "উম্মুল কুরা (মক্কা)"
    ),
    NORTH_AMERICA(
        CalculationMethod.NORTH_AMERICA,
        "ISNA (North America)",
        "ইসনা (উত্তর আমেরিকা)"
    ),
    SINGAPORE(
        CalculationMethod.SINGAPORE,
        "MUIS (Singapore)",
        "সিঙ্গাপুর (MUIS)"
    );

    fun displayName(language: AppLanguage): String =
        if (language == AppLanguage.BENGALI) bengaliTitle else englishTitle

    companion object {
        fun fromName(name: String?): AppCalculationMethod =
            entries.firstOrNull { it.name == name } ?: KARACHI
    }
}

enum class AppMadhab(
    val adhanMadhab: Madhab,
    val englishTitle: String,
    val bengaliTitle: String
) {
    HANAFI(Madhab.HANAFI, "Hanafi", "হানাফি"),
    SHAFI(Madhab.SHAFI, "Shafi'i / Standard", "শাফেয়ী / সাধারণ");

    fun displayName(language: AppLanguage): String =
        if (language == AppLanguage.BENGALI) bengaliTitle else englishTitle

    companion object {
        fun fromName(name: String?): AppMadhab =
            entries.firstOrNull { it.name == name } ?: HANAFI
    }
}
