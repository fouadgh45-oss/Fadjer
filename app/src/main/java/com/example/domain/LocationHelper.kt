package com.example.domain

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

data class ResolvedLocation(
    val cityName: String,
    val latitude: Double,
    val longitude: Double
)

object LocationHelper {

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): Result<ResolvedLocation> =
        withContext(Dispatchers.IO) {
            try {
                val client = LocationServices.getFusedLocationProviderClient(context)
                val last = suspendCancellableCoroutine<android.location.Location?> { cont ->
                    client.lastLocation
                        .addOnSuccessListener { cont.resume(it) }
                        .addOnFailureListener { cont.resume(null) }
                }

                val location = last ?: suspendCancellableCoroutine<android.location.Location?> { cont ->
                    val cts = CancellationTokenSource()
                    cont.invokeOnCancellation { cts.cancel() }
                    client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                        .addOnSuccessListener { cont.resume(it) }
                        .addOnFailureListener { cont.resume(null) }
                }

                if (location == null) {
                    return@withContext Result.failure(
                        IllegalStateException("تعذّر الحصول على الموقع الحالي، يمكنك اختيار مدينتك من القائمة.")
                    )
                }

                val cityName = resolveCityName(context, location.latitude, location.longitude)
                Result.success(
                    ResolvedLocation(
                        cityName = cityName,
                        latitude = location.latitude,
                        longitude = location.longitude
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    @Suppress("DEPRECATION")
    private fun resolveCityName(context: Context, lat: Double, lng: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale("ar"))
            val results = geocoder.getFromLocation(lat, lng, 1)
            val addr = results?.firstOrNull()
            addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea ?: String.format(Locale.US, "%.2f, %.2f", lat, lng)
        } catch (_: Exception) {
            String.format(Locale.US, "%.2f, %.2f", lat, lng)
        }
    }
}
