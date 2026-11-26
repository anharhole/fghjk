package com.example.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.os.Build
import com.example.model.CustomerLocation
import com.example.model.KeralaLocations
import com.example.model.LocationSource
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

sealed interface GpsResult {
    data class Success(val location: CustomerLocation) : GpsResult
    data class Failure(val message: String) : GpsResult
}

class LocationRepository(private val context: Context) {

    private val fusedClient = LocationServices.getFusedLocationProviderClient(context.applicationContext)

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentGpsLocation(): GpsResult {
        return try {
            val location = getCurrentOrLastLocation()
                ?: return GpsResult.Failure("GPS signal unavailable. Enable device location or choose a Kerala town manually.")

            // NEVER silently replace real GPS coordinates with a district centre!
            val lat = location.latitude
            val lng = location.longitude
            val nearest = KeralaLocations.nearestLocality(lat, lng)
            val geocoded = reverseGeocodeLabel(lat, lng)

            val label = geocoded?.first ?: String.format(Locale.US, "GPS (%.4f, %.4f)", lat, lng)
            val locality = geocoded?.second ?: nearest.name
            val district = geocoded?.third ?: nearest.district.displayName

            GpsResult.Success(
                CustomerLocation(
                    label = label,
                    locality = locality,
                    district = district,
                    pinCode = nearest.pinCode,
                    latitude = lat,
                    longitude = lng,
                    source = LocationSource.GPS
                )
            )
        } catch (e: SecurityException) {
            GpsResult.Failure("Location permission is required to use live GPS.")
        } catch (e: Exception) {
            GpsResult.Failure(e.localizedMessage ?: "Unable to read GPS location.")
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun getCurrentOrLastLocation(): android.location.Location? {
        val current = suspendCancellableCoroutine { cont ->
            val cts = CancellationTokenSource()
            cont.invokeOnCancellation { cts.cancel() }
            fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                .addOnSuccessListener { loc -> cont.resume(loc) }
                .addOnFailureListener { cont.resume(null) }
        }
        if (current != null) return current

        return suspendCancellableCoroutine { cont ->
            fusedClient.lastLocation
                .addOnSuccessListener { loc -> cont.resume(loc) }
                .addOnFailureListener { cont.resume(null) }
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocodeLabel(lat: Double, lng: Double): Triple<String, String, String>? =
        withContext(Dispatchers.IO) {
            try {
                if (!Geocoder.isPresent()) return@withContext null
                val geocoder = Geocoder(context, Locale.getDefault())
                val address = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocation(lat, lng, 1) { list ->
                            cont.resume(list.firstOrNull())
                        }
                    }
                } else {
                    geocoder.getFromLocation(lat, lng, 1)?.firstOrNull()
                }
                address?.let {
                    val sub = it.subLocality ?: it.locality ?: it.featureName ?: "Current GPS"
                    val city = it.locality ?: it.subAdminArea ?: "Kerala"
                    val label = if (sub != city) "$sub, $city" else city
                    Triple(label, sub, it.subAdminArea ?: it.adminArea ?: "Kerala")
                }
            } catch (_: Exception) {
                null
            }
        }
}
