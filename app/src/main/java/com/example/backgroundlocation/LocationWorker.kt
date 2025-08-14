package com.example.backgroundlocation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.tasks.await

class LocationWorker(context: Context, workerParams: WorkerParameters) : CoroutineWorker(context, workerParams) {

    private val fusedLocationClient: FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)

    override suspend fun doWork(): Result {
        return try {
            // Periksa izin sebelum mengambil lokasi
            if (ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
            ) {
                val location = fusedLocationClient.lastLocation.await()
                location?.let {
                    Log.d("LocationWorker", "Lat: ${it.latitude}, Lng: ${it.longitude}")
                }
                Result.success()
            } else {
                Log.e("LocationWorker", "Izin lokasi tidak diberikan.")
                Result.failure()
            }
        } catch (e: Exception) {
            Log.e("LocationWorker", "Failed to get location: ${e.message}")
            Result.failure()
        }
    }
}
