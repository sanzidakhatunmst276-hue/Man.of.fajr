package com.manoffajr.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.manoffajr.app.data.model.AppCalculationMethod
import com.manoffajr.app.data.model.AppLanguage
import com.manoffajr.app.data.model.AppMadhab
import com.manoffajr.app.data.model.CachedPrayerSnapshot
import com.manoffajr.app.data.model.CityLocation
import com.manoffajr.app.data.model.DailyPrayerSchedule
import com.manoffajr.app.data.model.PrayerType
import com.manoffajr.app.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "man_of_fajr_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val USE_GPS = booleanPreferencesKey("use_gps")
        val SELECTED_CITY_ID = stringPreferencesKey("selected_city_id")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val LOCATION_NAME = stringPreferencesKey("location_name")
        val TIMEZONE_ID = stringPreferencesKey("timezone_id")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val MADHAB = stringPreferencesKey("madhab")
        val PRE_REMINDER = booleanPreferencesKey("pre_reminder_enabled")
        val AT_TIME_REMINDER = booleanPreferencesKey("at_time_reminder_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")

        val FAJR_ENABLED = booleanPreferencesKey("prayer_fajr_enabled")
        val DHUHR_ENABLED = booleanPreferencesKey("prayer_dhuhr_enabled")
        val ASR_ENABLED = booleanPreferencesKey("prayer_asr_enabled")
        val MAGHRIB_ENABLED = booleanPreferencesKey("prayer_maghrib_enabled")
        val ISHA_ENABLED = booleanPreferencesKey("prayer_isha_enabled")

        val CHECKLIST_DATE = stringPreferencesKey("checklist_date_iso")
        val COMPLETED_PRAYERS = stringSetPreferencesKey("completed_prayers")

        val CACHE_DATE = stringPreferencesKey("cache_date_iso")
        val CACHE_LOCATION_NAME = stringPreferencesKey("cache_location_name")
        val CACHE_LAT = doublePreferencesKey("cache_lat")
        val CACHE_LON = doublePreferencesKey("cache_lon")
        val CACHE_TZ = stringPreferencesKey("cache_tz")
        val CACHE_SUNRISE = longPreferencesKey("cache_sunrise")
        val CACHE_FAJR = longPreferencesKey("cache_fajr")
        val CACHE_DHUHR = longPreferencesKey("cache_dhuhr")
        val CACHE_ASR = longPreferencesKey("cache_asr")
        val CACHE_MAGHRIB = longPreferencesKey("cache_maghrib")
        val CACHE_ISHA = longPreferencesKey("cache_isha")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val language = AppLanguage.fromTag(prefs[Keys.LANGUAGE])
        val defaultCity = CityLocation.CHAPAI_NAWABGANJ

        val enabledMap = mapOf(
            PrayerType.FAJR to (prefs[Keys.FAJR_ENABLED] ?: true),
            PrayerType.DHUHR to (prefs[Keys.DHUHR_ENABLED] ?: true),
            PrayerType.ASR to (prefs[Keys.ASR_ENABLED] ?: true),
            PrayerType.MAGHRIB to (prefs[Keys.MAGHRIB_ENABLED] ?: true),
            PrayerType.ISHA to (prefs[Keys.ISHA_ENABLED] ?: true)
        )

        val completed = prefs[Keys.COMPLETED_PRAYERS]
            ?.mapNotNull { PrayerType.fromName(it) }
            ?.toSet()
            ?: emptySet()

        val cacheDate = prefs[Keys.CACHE_DATE]
        val cachedSnapshot = if (!cacheDate.isNullOrBlank() && prefs[Keys.CACHE_FAJR] != null) {
            CachedPrayerSnapshot(
                dateIso = cacheDate,
                locationName = prefs[Keys.CACHE_LOCATION_NAME] ?: defaultCity.displayName(language),
                latitude = prefs[Keys.CACHE_LAT] ?: defaultCity.latitude,
                longitude = prefs[Keys.CACHE_LON] ?: defaultCity.longitude,
                timezoneId = prefs[Keys.CACHE_TZ] ?: "Asia/Dhaka",
                sunriseEpochMillis = prefs[Keys.CACHE_SUNRISE] ?: 0L,
                fajrEpochMillis = prefs[Keys.CACHE_FAJR] ?: 0L,
                dhuhrEpochMillis = prefs[Keys.CACHE_DHUHR] ?: 0L,
                asrEpochMillis = prefs[Keys.CACHE_ASR] ?: 0L,
                maghribEpochMillis = prefs[Keys.CACHE_MAGHRIB] ?: 0L,
                ishaEpochMillis = prefs[Keys.CACHE_ISHA] ?: 0L
            )
        } else {
            null
        }

        UserPreferences(
            language = language,
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: true,
            useGps = prefs[Keys.USE_GPS] ?: true,
            selectedCityId = prefs[Keys.SELECTED_CITY_ID] ?: defaultCity.id,
            latitude = prefs[Keys.LATITUDE] ?: defaultCity.latitude,
            longitude = prefs[Keys.LONGITUDE] ?: defaultCity.longitude,
            locationDisplayName = prefs[Keys.LOCATION_NAME] ?: defaultCity.displayName(language),
            timezoneId = prefs[Keys.TIMEZONE_ID] ?: "Asia/Dhaka",
            calculationMethod = AppCalculationMethod.fromName(prefs[Keys.CALC_METHOD]),
            madhab = AppMadhab.fromName(prefs[Keys.MADHAB]),
            preReminderEnabled = prefs[Keys.PRE_REMINDER] ?: true,
            atTimeReminderEnabled = prefs[Keys.AT_TIME_REMINDER] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            enabledPrayers = enabledMap,
            checklistDateIso = prefs[Keys.CHECKLIST_DATE] ?: "",
            completedPrayers = completed,
            cachedSchedule = cachedSnapshot
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.tag
            val cityId = prefs[Keys.SELECTED_CITY_ID]
            val useGps = prefs[Keys.USE_GPS] ?: true
            if (!useGps && cityId != null) {
                prefs[Keys.LOCATION_NAME] = CityLocation.findById(cityId).displayName(language)
            } else if (prefs[Keys.LOCATION_NAME] == null) {
                prefs[Keys.LOCATION_NAME] = CityLocation.CHAPAI_NAWABGANJ.displayName(language)
            }
        }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.dataStore.edit { it[Keys.IS_DARK_THEME] = isDark }
    }

    suspend fun setUseGps(useGps: Boolean) {
        context.dataStore.edit { it[Keys.USE_GPS] = useGps }
    }

    suspend fun updateGpsLocation(
        latitude: Double,
        longitude: Double,
        locationName: String,
        timezoneId: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USE_GPS] = true
            prefs[Keys.LATITUDE] = latitude
            prefs[Keys.LONGITUDE] = longitude
            prefs[Keys.LOCATION_NAME] = locationName
            prefs[Keys.TIMEZONE_ID] = timezoneId
        }
    }

    suspend fun selectManualCity(city: CityLocation, language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USE_GPS] = false
            prefs[Keys.SELECTED_CITY_ID] = city.id
            prefs[Keys.LATITUDE] = city.latitude
            prefs[Keys.LONGITUDE] = city.longitude
            prefs[Keys.LOCATION_NAME] = city.displayName(language)
            prefs[Keys.TIMEZONE_ID] = city.timezoneId
        }
    }

    suspend fun setCalculationMethod(method: AppCalculationMethod) {
        context.dataStore.edit { it[Keys.CALC_METHOD] = method.name }
    }

    suspend fun setMadhab(madhab: AppMadhab) {
        context.dataStore.edit { it[Keys.MADHAB] = madhab.name }
    }

    suspend fun setTimezoneId(timezoneId: String) {
        context.dataStore.edit { it[Keys.TIMEZONE_ID] = timezoneId }
    }

    suspend fun setPreReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PRE_REMINDER] = enabled }
    }

    suspend fun setAtTimeReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AT_TIME_REMINDER] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setPrayerEnabled(prayer: PrayerType, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            when (prayer) {
                PrayerType.FAJR -> prefs[Keys.FAJR_ENABLED] = enabled
                PrayerType.DHUHR -> prefs[Keys.DHUHR_ENABLED] = enabled
                PrayerType.ASR -> prefs[Keys.ASR_ENABLED] = enabled
                PrayerType.MAGHRIB -> prefs[Keys.MAGHRIB_ENABLED] = enabled
                PrayerType.ISHA -> prefs[Keys.ISHA_ENABLED] = enabled
            }
        }
    }

    suspend fun togglePrayerChecklist(dateIso: String, prayer: PrayerType) {
        context.dataStore.edit { prefs ->
            val storedDate = prefs[Keys.CHECKLIST_DATE]
            val currentSet = if (storedDate == dateIso) {
                prefs[Keys.COMPLETED_PRAYERS]?.toMutableSet() ?: mutableSetOf()
            } else {
                mutableSetOf()
            }
            if (currentSet.contains(prayer.name)) {
                currentSet.remove(prayer.name)
            } else {
                currentSet.add(prayer.name)
            }
            prefs[Keys.CHECKLIST_DATE] = dateIso
            prefs[Keys.COMPLETED_PRAYERS] = currentSet
        }
    }

    suspend fun resetChecklist(dateIso: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CHECKLIST_DATE] = dateIso
            prefs[Keys.COMPLETED_PRAYERS] = emptySet()
        }
    }

    suspend fun saveCachedSchedule(schedule: DailyPrayerSchedule) {
        val map = schedule.prayers.associate { it.type to it.time.toInstant().toEpochMilli() }
        context.dataStore.edit { prefs ->
            prefs[Keys.CACHE_DATE] = schedule.dateIso
            prefs[Keys.CACHE_LOCATION_NAME] = schedule.locationName
            prefs[Keys.CACHE_LAT] = schedule.latitude
            prefs[Keys.CACHE_LON] = schedule.longitude
            prefs[Keys.CACHE_TZ] = schedule.timezoneId
            prefs[Keys.CACHE_SUNRISE] = schedule.sunrise.toInstant().toEpochMilli()
            prefs[Keys.CACHE_FAJR] = map[PrayerType.FAJR] ?: 0L
            prefs[Keys.CACHE_DHUHR] = map[PrayerType.DHUHR] ?: 0L
            prefs[Keys.CACHE_ASR] = map[PrayerType.ASR] ?: 0L
            prefs[Keys.CACHE_MAGHRIB] = map[PrayerType.MAGHRIB] ?: 0L
            prefs[Keys.CACHE_ISHA] = map[PrayerType.ISHA] ?: 0L
        }
    }
}
