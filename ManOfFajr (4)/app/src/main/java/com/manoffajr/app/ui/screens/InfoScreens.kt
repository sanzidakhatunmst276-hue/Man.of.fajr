package com.manoffajr.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.manoffajr.app.BuildConfig
import com.manoffajr.app.R
import com.manoffajr.app.data.model.AppLanguage
import com.manoffajr.app.ui.MainUiState
import com.manoffajr.app.ui.components.GlassGradientCard
import com.manoffajr.app.ui.components.MosqueIllustration

@Composable
fun AboutAndPrivacyScreen(
    state: MainUiState,
    modifier: Modifier = Modifier
) {
    val language = state.prefs.language
    val isDark = state.prefs.isDarkTheme
    val isBn = language == AppLanguage.BENGALI

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // About MAN OF FAJR
        item {
            GlassGradientCard(isDarkTheme = isDark, highlighted = true, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    MosqueIllustration(isDarkTheme = isDark)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.about_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isBn) {
                            "MAN OF FAJR একটি আধুনিক, অফলাইন-প্রথম ইসলামিক নামাজের সময় ও রিমাইন্ডার অ্যাপ। চাঁপাইনবাবগঞ্জ, বাংলাদেশ-কে ডিফল্ট লোকেশন হিসেবে রেখে এটি আপনার জিপিএস বা নির্বাচিত শহরের জন্য ফজর, যোহর, আসর, মাগরিব ও ইশার নির্ভুল সময় হিসাব করে এবং প্রতিটি ওয়াক্তের ১০ মিনিট আগে ও ওয়াক্ত শুরুতে স্মার্ট রিমাইন্ডার পাঠায়।"
                        } else {
                            "MAN OF FAJR is an offline-first Islamic prayer times and smart reminder app. Defaulting to Chapai Nawabganj, Bangladesh, it accurately calculates Fajr, Dhuhr, Asr, Maghrib, and Isha for your GPS or selected city and delivers local reminders 10 minutes before and at exact prayer times."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isBn) {
                            "সংস্করণ: ${BuildConfig.VERSION_NAME} • কোনো অ্যাকাউন্ট বা লগইন প্রয়োজন নেই"
                        } else {
                            "Version: ${BuildConfig.VERSION_NAME} • No accounts or login required"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Privacy Policy
        item {
            GlassGradientCard(isDarkTheme = isDark, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.privacy_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isBn) {
                            "১. কোনো ব্যক্তিগত অ্যাকাউন্ট নেই: MAN OF FAJR কোনো নাম, ইমেইল, ফোন নম্বর বা পাসওয়ার্ড সংগ্রহ করে না।\n\n" +
                                "২. লোকেশন ব্যবহার: আপনার জিপিএস স্থানাঙ্ক শুধুমাত্র আপনার ফোনের ভেতরেই নামাজের সময় হিসাব করতে ব্যবহৃত হয় এবং কোনো সার্ভারে পাঠানো হয় না।\n\n" +
                                "৩. স্থানীয় ডেটা সংরক্ষণ: আপনার সেটিংস, নামাজের চেকলিস্ট এবং অফলাইন সময়সূচি শুধুমাত্র আপনার ডিভাইসের Jetpack DataStore-এ সংরক্ষিত থাকে।\n\n" +
                                "৪. স্থানীয় নোটিফিকেশন: সমস্ত রিমাইন্ডার অ্যান্ড্রয়েডের AlarmManager-এর মাধ্যমে সরাসরি আপনার ডিভাইস থেকেই পরিচালিত হয়।"
                        } else {
                            "1. No Accounts or Tracking: MAN OF FAJR does not require registration and does not collect names, emails, or personal identifiers.\n\n" +
                                "2. On-Device Location: Your GPS coordinates are used solely on your device to calculate local prayer times and are never uploaded to external servers.\n\n" +
                                "3. Local Storage Only: Preferences, daily prayer checklists, and cached offline schedules are stored locally using Jetpack DataStore.\n\n" +
                                "4. Local Notifications: All prayer reminders are scheduled and delivered locally on your device via Android AlarmManager."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
