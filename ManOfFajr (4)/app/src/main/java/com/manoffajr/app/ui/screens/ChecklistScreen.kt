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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.manoffajr.app.R
import com.manoffajr.app.data.model.PrayerType
import com.manoffajr.app.data.prayer.CalendarDateFormatter
import com.manoffajr.app.ui.MainUiState
import com.manoffajr.app.ui.components.GlassGradientCard

@Composable
fun ChecklistScreen(
    state: MainUiState,
    onTogglePrayer: (PrayerType) -> Unit,
    onResetToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = state.prefs
    val language = prefs.language
    val isDark = prefs.isDarkTheme
    val todayIso = state.now.toLocalDate().toString()
    val completedToday = if (prefs.checklistDateIso == todayIso) {
        prefs.completedPrayers
    } else {
        emptySet()
    }
    val completedCount = completedToday.size
    val progress = completedCount / 5f
    val prayerTimesMap = state.schedule?.prayers?.associate { it.type to it.time } ?: emptyMap()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = stringResource(R.string.checklist_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.checklist_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            GlassGradientCard(
                isDarkTheme = isDark,
                highlighted = completedCount == 5,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = state.dates.hijri,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = CalendarDateFormatter.formatDigits(
                            stringResource(R.string.checklist_completed_format, completedCount),
                            language
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(MaterialTheme.shapes.small),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }

        items(PrayerType.entries, key = { it.name }) { prayer ->
            val checked = prayer in completedToday
            val prayerTime = prayerTimesMap[prayer]

            GlassGradientCard(
                isDarkTheme = isDark,
                cornerRadius = 18.dp,
                highlighted = checked,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onTogglePrayer(prayer) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "${prayer.displayName(language)} (${prayer.arabicName})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (prayerTime != null) {
                            Text(
                                text = CalendarDateFormatter.formatTime(prayerTime, language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Checkbox(
                        checked = checked,
                        onCheckedChange = { onTogglePrayer(prayer) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = MaterialTheme.colorScheme.primary,
                            checkmarkColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onResetToday,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.checklist_reset_today))
            }
        }
    }
}
