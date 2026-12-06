package com.manoffajr.app

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.os.LocaleListCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.manoffajr.app.ui.MainViewModel
import com.manoffajr.app.ui.components.CityPickerDialog
import com.manoffajr.app.ui.components.LocationRationaleDialog
import com.manoffajr.app.ui.components.NotificationRationaleDialog
import com.manoffajr.app.ui.screens.AboutAndPrivacyScreen
import com.manoffajr.app.ui.screens.ChecklistScreen
import com.manoffajr.app.ui.screens.HomeScreen
import com.manoffajr.app.ui.screens.SettingsScreen
import com.manoffajr.app.ui.theme.IvoryBackground
import com.manoffajr.app.ui.theme.ManOfFajrTheme
import com.manoffajr.app.ui.theme.NavyBackground
import com.manoffajr.app.ui.theme.NavyDeep

private enum class NavTab(val labelRes: Int, val icon: ImageVector) {
    HOME(R.string.nav_home, Icons.Rounded.Home),
    CHECKLIST(R.string.nav_checklist, Icons.Rounded.CheckCircleOutline),
    SETTINGS(R.string.nav_settings, Icons.Rounded.Settings),
    ABOUT(R.string.nav_about, Icons.Rounded.Info)
}

class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (AppCompatDelegate.getApplicationLocales().isEmpty) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("bn"))
        }

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            ManOfFajrTheme(darkTheme = state.prefs.isDarkTheme) {
                ManOfFajrRoot(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPermissionFlags()
    }
}

@Composable
private fun ManOfFajrRoot(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.onLocationPermissionResult(granted)
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onNotificationPermissionResult(granted)
    }

    LaunchedEffect(Unit) {
        if (!state.hasLocationPermission && state.prefs.useGps) {
            viewModel.requestLocationFlow()
        }
    }

    val backgroundBrush = if (state.prefs.isDarkTheme) {
        Brush.verticalGradient(listOf(NavyDeep, NavyBackground, NavyDeep))
    } else {
        Brush.verticalGradient(listOf(IvoryBackground, IvoryBackground))
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
            ) {
                NavTab.entries.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(stringResource(tab.labelRes)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .padding(innerPadding)
        ) {
            when (NavTab.entries[selectedTab]) {
                NavTab.HOME -> HomeScreen(
                    state = state,
                    onRefreshGps = { viewModel.requestLocationFlow() },
                    onOpenCityPicker = { viewModel.openCityPicker() },
                    onRequestNotificationPermission = { viewModel.openNotificationRationaleIfNeeded() }
                )

                NavTab.CHECKLIST -> ChecklistScreen(
                    state = state,
                    onTogglePrayer = { viewModel.toggleChecklist(it) },
                    onResetToday = { viewModel.resetChecklist() }
                )

                NavTab.SETTINGS -> SettingsScreen(
                    state = state,
                    onSetPreReminder = { viewModel.setPreReminderEnabled(it) },
                    onSetAtTimeReminder = { viewModel.setAtTimeReminderEnabled(it) },
                    onSetSound = { viewModel.setSoundEnabled(it) },
                    onSetVibration = { viewModel.setVibrationEnabled(it) },
                    onSetPrayerEnabled = { prayer, enabled ->
                        viewModel.setPrayerEnabled(prayer, enabled)
                    },
                    onSetUseGps = { viewModel.setUseGps(it) },
                    onOpenCityPicker = { viewModel.openCityPicker() },
                    onSetCalculationMethod = { viewModel.setCalculationMethod(it) },
                    onSetMadhab = { viewModel.setMadhab(it) },
                    onSetLanguage = { viewModel.setLanguage(it) },
                    onSetDarkTheme = { viewModel.setDarkTheme(it) },
                    onOpenExactAlarmSettings = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                data = Uri.parse("package:${context.packageName}")
                            }
                            context.startActivity(intent)
                        }
                    },
                    onOpenBatterySettings = {
                        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                        context.startActivity(intent)
                    }
                )

                NavTab.ABOUT -> AboutAndPrivacyScreen(state = state)
            }
        }
    }

    if (state.showLocationRationale) {
        LocationRationaleDialog(
            onConfirm = {
                locationLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            },
            onUseDefaultCity = { viewModel.dismissLocationRationale(useDefaultChapai = true) }
        )
    }

    if (state.showNotificationRationale) {
        NotificationRationaleDialog(
            onConfirm = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    viewModel.dismissNotificationRationale()
                }
            },
            onDismiss = { viewModel.dismissNotificationRationale() }
        )
    }

    if (state.showCityPicker) {
        CityPickerDialog(
            language = state.prefs.language,
            selectedCityId = state.prefs.selectedCityId,
            onCitySelected = { viewModel.selectCity(it) },
            onDismiss = { viewModel.dismissCityPicker() }
        )
    }
}
