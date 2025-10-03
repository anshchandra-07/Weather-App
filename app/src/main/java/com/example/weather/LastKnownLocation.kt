package com.example.weather

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

suspend fun getLastKnownLocation(context: Context): Pair<Double, Double>? =
    suspendCancellableCoroutine { cont ->
        try {
            val permission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
            if (permission != PackageManager.PERMISSION_GRANTED) {
                cont.resume(null) // permission not granted
                return@suspendCancellableCoroutine
            }

            val fusedLocationClient: FusedLocationProviderClient =
                LocationServices.getFusedLocationProviderClient(context)

            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    cont.resume(Pair(it.latitude, it.longitude))
                } ?: cont.resume(null)
            }.addOnFailureListener {
                cont.resume(null)
            }

        } catch (e: Exception) {
            e.printStackTrace()
            cont.resume(null)
        }
    }
