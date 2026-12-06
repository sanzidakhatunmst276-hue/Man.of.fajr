package com.manoffajr.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.manoffajr.app.R
import com.manoffajr.app.data.model.AppCalculationMethod
import com.manoffajr.app.data.model.AppLanguage
import com.manoffajr.app.data.model.AppMadhab
import com.manoffajr.app.data.model.PrayerType
import com.manoffajr.app.ui.MainUiState
import com.manoffajr.app.ui.components.GlassGradientCard

@Composable
fun SettingsScreen(
    state: MainUiState,
    onSetPreReminder: (Boolean) -> Unit,
    onSetAtTimeReminder: (Boolean) -> Unit,
    onSetSound: (Boolean) -> Unit,
    onSetVibration: (Boolean) -> Unit,
    onSetPrayerEnabled: (PrayerType, Boolean) -> Unit,
    onSetUseGps: (Boolean) -> Unit,
    onOpenCityPicker: () -> Unit,
    onSetCalculationMethod: (AppCalculationMethod) -> Unit,
    onSetMadhab: (AppMadhab) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = state.prefs
    val language = prefs.language
    val isDark = prefs.isDarkTheme

    var methodExpanded by remember { mutableStateOf(false) }
    var madhabExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // 1. Prayer Reminders & Per-Prayer Toggles
        item {
            GlassGradientCard(isDarkTheme = isDark, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.section_prayer_reminders),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    SettingSwitchRow(
                        title = stringResource(R.string.pre_reminder_toggle),
                        checked = prefs.preReminderEnabled,
                        onCheckedChange = onSetPreReminder
                    )
                    SettingSwitchRow(
                        title = stringResource(R.string.at_time_reminder_toggle),
                        checked = prefs.atTimeReminderEnabled,
                        onCheckedChange = onSetAtTimeReminder
                    )
                    SettingSwitchRow(
                        title = stringResource(R.string.sound_toggle),
                        checked = prefs.soundEnabled,
                        onCheckedChange = onSetSound
                    )
                    SettingSwitchRow(
                        title = stringResource(R.string.vibration_toggle),
                        checked = prefs.vibrationEnabled,
                        onCheckedChange = onSetVibration
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    )

                    PrayerType.entries.forEach { prayer ->
                        SettingSwitchRow(
                            title = "${prayer.displayName(language)} (${prayer.arabicName})",
                            checked = prefs.isPrayerReminderEnabled(prayer),
                            onCheckedChange = { onSetPrayerEnabled(prayer, it) }
                        )
                    }
                }
            }
        }

        // 2. Location & Calculation Settings
        item {
            GlassGradientCard(isDarkTheme = isDark, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.section_location_calc),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    SettingSwitchRow(
                        title = stringResource(R.string.use_gps_toggle),
                        checked = prefs.useGps,
                        onCheckedChange = onSetUseGps
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenCityPicker() }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.manual_city_label),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = prefs.locationDisplayName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = stringResource(R.string.select_city),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Calculation Method Dropdown
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { methodExpanded = true }
                            .padding(vertical = 10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.calc_method_label),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = prefs.calculationMethod.displayName(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        DropdownMenu(
                            expanded = methodExpanded,
                            onDismissRequest = { methodExpanded = false }
                        ) {
                            AppCalculationMethod.entries.forEach { method ->
                                DropdownMenuItem(
                                    text = { Text(method.displayName(language)) },
                                    onClick = {
                                        methodExpanded = false
                                        onSetCalculationMethod(method)
                                    }
                                )
                            }
                        }
                    }

                    // Madhab Dropdown
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { madhabExpanded = true }
                            .padding(vertical = 10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.madhab_label),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = prefs.madhab.displayName(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        DropdownMenu(
                            expanded = madhabExpanded,
                            onDismissRequest = { madhabExpanded = false }
                        ) {
                            AppMadhab.entries.forEach { madhab ->
                                DropdownMenuItem(
                                    text = { Text(madhab.displayName(language)) },
                                    onClick = {
                                        madhabExpanded = false
                                        onSetMadhab(madhab)
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.timezone_label),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = prefs.timezoneId,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // 3. Language & Theme
        item {
            GlassGradientCard(isDarkTheme = isDark, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.section_appearance),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = stringResource(R.string.language_label),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            val selected = prefs.language == lang
                            if (selected) {
                                Button(
                                    onClick = { onSetLanguage(lang) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Text(lang.displayName)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { onSetLanguage(lang) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(lang.displayName)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    SettingSwitchRow(
                        title = stringResource(R.string.theme_label),
                        checked = prefs.isDarkTheme,
                        onCheckedChange = onSetDarkTheme
                    )
                }
            }
        }

        // 4. Exact Alarm & Battery Optimization Reliability
        item {
            GlassGradientCard(isDarkTheme = isDark, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.section_reliability),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (state.canScheduleExactAlarms) {
                            stringResource(R.string.exact_alarm_granted)
                        } else {
                            stringResource(R.string.exact_alarm_fallback)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (state.canScheduleExactAlarms) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )

                    if (!state.canScheduleExactAlarms) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onOpenExactAlarmSettings,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.open_exact_alarm_settings))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.battery_optimization_info),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onOpenBatterySettings,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.open_battery_settings))
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
