package com.manoffajr.app.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.manoffajr.app.data.model.AppLanguage
import com.manoffajr.app.data.model.CityLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

data class ResolvedLocation(
    val latitude: Double,
    val longitude: Double,
    val displayName: String,
    val timezoneId: String
)

class LocationHelper(private val context: Context) {

    private val fusedClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(language: AppLanguage): ResolvedLocation? {
        if (!hasLocationPermission()) return null

        val location = suspendCancellableCoroutine { cont ->
            val cts = CancellationTokenSource()
            cont.invokeOnCancellation { cts.cancel() }

            fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        cont.resume(loc)
                    } else {
                        fusedClient.lastLocation
                            .addOnSuccessListener { last -> cont.resume(last) }
                            .addOnFailureListener { cont.resume(null) }
                    }
                }
                .addOnFailureListener {
                    fusedClient.lastLocation
                        .addOnSuccessListener { last -> cont.resume(last) }
                        .addOnFailureListener { cont.resume(null) }
                }
        } ?: return null

        val cityName = reverseGeocode(location.latitude, location.longitude, language)
            ?: CityLocation.CHAPAI_NAWABGANJ.displayName(language)

        return ResolvedLocation(
            latitude = location.latitude,
            longitude = location.longitude,
            displayName = cityName,
            timezoneId = java.util.TimeZone.getDefault().id.ifBlank { "Asia/Dhaka" }
        )
    }

    private suspend fun reverseGeocode(
        latitude: Double,
        longitude: Double,
        language: AppLanguage
    ): String? = withContext(Dispatchers.IO) {
        try {
            val locale = if (language == AppLanguage.BENGALI) Locale("bn", "BD") else Locale.ENGLISH
            val geocoder = Geocoder(context, locale)
            val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(latitude, longitude, 1) { list ->
                        cont.resume(list)
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(latitude, longitude, 1)
            }
            val addr = addresses?.firstOrNull() ?: return@withContext null
            val city = addr.locality ?: addr.subAdminArea ?: addr.adminArea
            val country = addr.countryName
            listOfNotNull(city, country).joinToString(", ").ifBlank { null }
        } catch (_: Exception) {
            null
        }
    }
}
