package com.usayeedautomotives.carlauncher.location

import android.annotation.SuppressLint
import android.content.Context
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Singleton GPS tracker.
 *
 * Usage:
 *  - Call [start] from Activity.onResume() after ACCESS_FINE_LOCATION is granted.
 *  - Call [stop] from Activity.onStop() to release the location client.
 *  - Collect [position] StateFlow from the ViewModel.
 *
 * Duplicate [start] calls are safely ignored (idempotent).
 */
object LocationTracker {

    data class Position(
        val lat: Double,
        val lon: Double,
        /** Speed in km/h derived from the GPS fix (0 when stationary or unknown). */
        val speedKmh: Int
    )

    private val _position = MutableStateFlow<Position?>(null)
    val position: StateFlow<Position?> = _position

    private var fusedClient: FusedLocationProviderClient? = null
    private var locationCallback: LocationCallback? = null

    @SuppressLint("MissingPermission")
    fun start(context: Context) {
        if (fusedClient != null) return // already running

        fusedClient = LocationServices.getFusedLocationProviderClient(context)

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000L)
            .setMinUpdateDistanceMeters(5f)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                _position.value = Position(
                    lat = loc.latitude,
                    lon = loc.longitude,
                    speedKmh = (loc.speed * 3.6f).toInt().coerceAtLeast(0)
                )
            }
        }

        runCatching {
            fusedClient?.requestLocationUpdates(request, locationCallback!!, Looper.getMainLooper())
        }
    }

    fun stop() {
        locationCallback?.let { fusedClient?.removeLocationUpdates(it) }
        locationCallback = null
        fusedClient = null
    }
}
