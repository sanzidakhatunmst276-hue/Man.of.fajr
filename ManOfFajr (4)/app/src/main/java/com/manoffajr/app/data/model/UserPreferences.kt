package com.manoffajr.app.data.model

data class CachedPrayerSnapshot(
    val dateIso: String,
    val locationName: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneId: String,
    val sunriseEpochMillis: Long,
    val fajrEpochMillis: Long,
    val dhuhrEpochMillis: Long,
    val asrEpochMillis: Long,
    val maghribEpochMillis: Long,
    val ishaEpochMillis: Long
)

data class UserPreferences(
    val language: AppLanguage = AppLanguage.BENGALI,
    val isDarkTheme: Boolean = true,
    val useGps: Boolean = true,
    val selectedCityId: String = CityLocation.CHAPAI_NAWABGANJ.id,
    val latitude: Double = CityLocation.CHAPAI_NAWABGANJ.latitude,
    val longitude: Double = CityLocation.CHAPAI_NAWABGANJ.longitude,
    val locationDisplayName: String = CityLocation.CHAPAI_NAWABGANJ.bengaliName,
    val timezoneId: String = "Asia/Dhaka",
    val calculationMethod: AppCalculationMethod = AppCalculationMethod.KARACHI,
    val madhab: AppMadhab = AppMadhab.HANAFI,
    val preReminderEnabled: Boolean = true,
    val atTimeReminderEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val enabledPrayers: Map<PrayerType, Boolean> = PrayerType.entries.associateWith { true },
    val checklistDateIso: String = "",
    val completedPrayers: Set<PrayerType> = emptySet(),
    val cachedSchedule: CachedPrayerSnapshot? = null
) {
    fun isPrayerReminderEnabled(prayer: PrayerType): Boolean =
        enabledPrayers[prayer] ?: true
}
