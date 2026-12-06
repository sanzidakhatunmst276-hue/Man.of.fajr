package com.manoffajr.app.ui

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.manoffajr.app.data.location.LocationHelper
import com.manoffajr.app.data.model.AppCalculationMethod
import com.manoffajr.app.data.model.AppLanguage
import com.manoffajr.app.data.model.AppMadhab
import com.manoffajr.app.data.model.CityLocation
import com.manoffajr.app.data.model.DailyPrayerSchedule
import com.manoffajr.app.data.model.PrayerTimeItem
import com.manoffajr.app.data.model.PrayerType
import com.manoffajr.app.data.model.UserPreferences
import com.manoffajr.app.data.prayer.CalendarDateFormatter
import com.manoffajr.app.data.prayer.FormattedDates
import com.manoffajr.app.data.prayer.PrayerTimeCalculator
import com.manoffajr.app.data.preferences.PreferencesRepository
import com.manoffajr.app.notifications.NotificationHelper
import com.manoffajr.app.notifications.PrayerAlarmScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.ZonedDateTime

data class MainUiState(
    val prefs: UserPreferences = UserPreferences(),
    val now: ZonedDateTime = ZonedDateTime.now(PrayerTimeCalculator.safeZoneId("Asia/Dhaka")),
    val schedule: DailyPrayerSchedule? = null,
    val nextPrayer: PrayerTimeItem? = null,
    val countdown: Duration = Duration.ZERO,
    val dates: FormattedDates = FormattedDates("", "", ""),
    val isDetectingGps: Boolean = false,
    val showLocationRationale: Boolean = false,
    val showNotificationRationale: Boolean = false,
    val showCityPicker: Boolean = false,
    val hasLocationPermission: Boolean = false,
    val hasNotificationPermission: Boolean = true,
    val canScheduleExactAlarms: Boolean = true
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = PreferencesRepository(application)
    private val locationHelper = LocationHelper(application)

    private val tickerFlow = MutableStateFlow(
        ZonedDateTime.now(PrayerTimeCalculator.safeZoneId("Asia/Dhaka"))
    )
    private val isDetectingGps = MutableStateFlow(false)
    private val showLocationRationale = MutableStateFlow(false)
    private val showNotificationRationale = MutableStateFlow(false)
    private val showCityPicker = MutableStateFlow(false)
    private val permissionVersion = MutableStateFlow(0)

    private var lastCalculatedKey: String = ""

    val uiState: StateFlow<MainUiState> = combine(
        repo.preferencesFlow,
        tickerFlow,
        isDetectingGps,
        showLocationRationale,
        showNotificationRationale,
        showCityPicker,
        permissionVersion
    ) { values ->
        val prefs = values[0] as UserPreferences
        val rawNow = values[1] as ZonedDateTime
        val detecting = values[2] as Boolean
        val locDialog = values[3] as Boolean
        val notifDialog = values[4] as Boolean
        val cityDialog = values[5] as Boolean

        val zoneId = PrayerTimeCalculator.safeZoneId(prefs.timezoneId)
        val now = rawNow.withZoneSameInstant(zoneId)
        val today = now.toLocalDate()

        val todaySchedule = try {
            PrayerTimeCalculator.calculateForDate(
                date = today,
                latitude = prefs.latitude,
                longitude = prefs.longitude,
                locationName = prefs.locationDisplayName,
                timezoneId = prefs.timezoneId,
                method = prefs.calculationMethod,
                madhab = prefs.madhab,
                now = now
            )
        } catch (_: Exception) {
            prefs.cachedSchedule?.let { PrayerTimeCalculator.fromCachedSnapshot(it, now) }
        }

        val tomorrowSchedule = try {
            PrayerTimeCalculator.calculateForDate(
                date = today.plusDays(1),
                latitude = prefs.latitude,
                longitude = prefs.longitude,
                locationName = prefs.locationDisplayName,
                timezoneId = prefs.timezoneId,
                method = prefs.calculationMethod,
                madhab = prefs.madhab,
                now = now
            )
        } catch (_: Exception) {
            null
        }

        val nextTarget = if (todaySchedule != null && tomorrowSchedule != null) {
            PrayerTimeCalculator.findNextPrayerTarget(todaySchedule, tomorrowSchedule, now)
        } else {
            todaySchedule?.prayers?.firstOrNull { it.isNext }
        }

        val countdown = nextTarget?.let { Duration.between(now, it.time).coerceAtLeast(Duration.ZERO) }
            ?: Duration.ZERO

        val calcKey = "${today}_${prefs.latitude}_${prefs.longitude}_${prefs.timezoneId}_${prefs.calculationMethod}_${prefs.madhab}_${prefs.preReminderEnabled}_${prefs.atTimeReminderEnabled}_${prefs.enabledPrayers}"
        if (todaySchedule != null && calcKey != lastCalculatedKey) {
            lastCalculatedKey = calcKey
            viewModelScope.launch {
                repo.saveCachedSchedule(todaySchedule)
                PrayerAlarmScheduler.rescheduleAll(getApplication(), prefs)
            }
        }

        MainUiState(
            prefs = prefs,
            now = now,
            schedule = todaySchedule,
            nextPrayer = nextTarget,
            countdown = countdown,
            dates = CalendarDateFormatter.formatAllDates(today, prefs.language),
            isDetectingGps = detecting,
            showLocationRationale = locDialog,
            showNotificationRationale = notifDialog,
            showCityPicker = cityDialog,
            hasLocationPermission = locationHelper.hasLocationPermission(),
            hasNotificationPermission = NotificationHelper.hasNotificationPermission(getApplication()),
            canScheduleExactAlarms = PrayerAlarmScheduler.canScheduleExactAlarms(getApplication())
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )

    init {
        startClockTicker()
        NotificationHelper.ensureChannel(getApplication())
        refreshPermissionFlags()
        if (locationHelper.hasLocationPermission()) {
            detectGpsLocation()
        }
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (true) {
                tickerFlow.value = ZonedDateTime.now()
                delay(1_000L)
            }
        }
    }

    fun refreshPermissionFlags() {
        permissionVersion.value++
    }

    fun requestLocationFlow() {
        if (locationHelper.hasLocationPermission()) {
            detectGpsLocation()
        } else {
            showLocationRationale.value = true
        }
    }

    fun dismissLocationRationale(useDefaultChapai: Boolean) {
        showLocationRationale.value = false
        if (useDefaultChapai) {
            viewModelScope.launch {
                val lang = uiState.value.prefs.language
                repo.selectManualCity(CityLocation.CHAPAI_NAWABGANJ, lang)
            }
        }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        showLocationRationale.value = false
        refreshPermissionFlags()
        if (granted) {
            detectGpsLocation()
        } else {
            viewModelScope.launch {
                repo.selectManualCity(CityLocation.CHAPAI_NAWABGANJ, uiState.value.prefs.language)
            }
        }
    }

    fun detectGpsLocation() {
        if (!locationHelper.hasLocationPermission()) {
            showLocationRationale.value = true
            return
        }
        viewModelScope.launch {
            isDetectingGps.value = true
            try {
                val resolved = locationHelper.fetchCurrentLocation(uiState.value.prefs.language)
                if (resolved != null) {
                    repo.updateGpsLocation(
                        latitude = resolved.latitude,
                        longitude = resolved.longitude,
                        locationName = resolved.displayName,
                        timezoneId = resolved.timezoneId
                    )
                }
            } finally {
                isDetectingGps.value = false
            }
        }
    }

    fun openNotificationRationaleIfNeeded() {
        if (!NotificationHelper.hasNotificationPermission(getApplication())) {
            showNotificationRationale.value = true
        }
    }

    fun dismissNotificationRationale() {
        showNotificationRationale.value = false
    }

    fun onNotificationPermissionResult(granted: Boolean) {
        showNotificationRationale.value = false
        refreshPermissionFlags()
        if (granted) {
            PrayerAlarmScheduler.rescheduleAll(getApplication(), uiState.value.prefs)
        }
    }

    fun openCityPicker() {
        showCityPicker.value = true
    }

    fun dismissCityPicker() {
        showCityPicker.value = false
    }

    fun selectCity(city: CityLocation) {
        showCityPicker.value = false
        viewModelScope.launch {
            repo.selectManualCity(city, uiState.value.prefs.language)
        }
    }

    fun setUseGps(enabled: Boolean) {
        viewModelScope.launch {
            repo.setUseGps(enabled)
            if (enabled) {
                requestLocationFlow()
            }
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repo.setLanguage(language)
            AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(language.tag)
            )
        }
    }

    fun setDarkTheme(isDark: Boolean) {
        viewModelScope.launch { repo.setDarkTheme(isDark) }
    }

    fun setCalculationMethod(method: AppCalculationMethod) {
        viewModelScope.launch { repo.setCalculationMethod(method) }
    }

    fun setMadhab(madhab: AppMadhab) {
        viewModelScope.launch { repo.setMadhab(madhab) }
    }

    fun setPreReminderEnabled(enabled: Boolean) {
        viewModelScope.launch { repo.setPreReminderEnabled(enabled) }
    }

    fun setAtTimeReminderEnabled(enabled: Boolean) {
        viewModelScope.launch { repo.setAtTimeReminderEnabled(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { repo.setSoundEnabled(enabled) }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { repo.setVibrationEnabled(enabled) }
    }

    fun setPrayerEnabled(prayer: PrayerType, enabled: Boolean) {
        viewModelScope.launch { repo.setPrayerEnabled(prayer, enabled) }
    }

    fun toggleChecklist(prayer: PrayerType) {
        val todayIso = uiState.value.now.toLocalDate().toString()
        viewModelScope.launch {
            repo.togglePrayerChecklist(todayIso, prayer)
        }
    }

    fun resetChecklist() {
        val todayIso = uiState.value.now.toLocalDate().toString()
        viewModelScope.launch {
            repo.resetChecklist(todayIso)
        }
    }
}
