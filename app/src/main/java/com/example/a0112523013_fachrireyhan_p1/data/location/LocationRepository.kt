package com.example.a0112523013_fachrireyhan_p1.data.location

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.Tasks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LocationRepository @Suppress("UNUSED_PARAMETER") constructor(
    private val context: Context
) {

    private val fusedLocationClient: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    fun hasCoarseLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    suspend fun getCurrentLocation(): Result<LocationData> = withContext(Dispatchers.IO) {
        if (!hasCoarseLocationPermission()) {
            return@withContext Result.failure(
                SecurityException("Permission ACCESS_COARSE_LOCATION tidak diberikan")
            )
        }

        return@withContext try {
            val task = fusedLocationClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            val location = Tasks.await(task)

            if (location == null) {
                Result.failure(LocationUnavailableException("Lokasi tidak tersedia. Periksa GPS/Location Settings."))
            } else {
                Result.success(LocationData(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    accuracy = location.accuracy,
                    timestamp = location.time
                ))
            }
        } catch (e: SecurityException) {
            Result.failure(SecurityException("Permission ditolak: ${e.message}"))
        } catch (e: Exception) {
            Result.failure(LocationUnavailableException("Gagal mendapatkan lokasi: ${e.message}"))
        }
    }

    data class LocationData(
        val latitude: Double,
        val longitude: Double,
        val accuracy: Float,
        val timestamp: Long
    )

    class LocationUnavailableException(message: String) : Exception(message)
}