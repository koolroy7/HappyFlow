package com.example.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.domain.IndiaRegion
import com.example.domain.IndianSeasonEngine
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * Privacy-first helper that resolves the user's coarse Indian climate region on-device.
 * Coordinates are converted immediately to an [IndiaRegion] enum and discarded —
 * raw latitude/longitude are never persisted, logged, or transmitted.
 */
object RegionLocationHelper {

    fun hasCoarseLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    suspend fun detectRegion(context: Context): IndiaRegion? {
        if (!hasCoarseLocationPermission(context)) return null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null

        val lastKnown = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
            LocationManager.GPS_PROVIDER
        ).mapNotNull { provider ->
            runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }

        if (lastKnown != null) {
            return IndianSeasonEngine.classifyRegion(lastKnown.latitude, lastKnown.longitude)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val fresh: Location? = withTimeoutOrNull(4_000L) {
                suspendCancellableCoroutine { cont ->
                    val provider = when {
                        runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false) ->
                            LocationManager.NETWORK_PROVIDER
                        runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ->
                            LocationManager.GPS_PROVIDER
                        else -> {
                            cont.resume(null)
                            return@suspendCancellableCoroutine
                        }
                    }
                    runCatching {
                        manager.getCurrentLocation(
                            provider,
                            null,
                            context.mainExecutor
                        ) { loc ->
                            if (cont.isActive) cont.resume(loc)
                        }
                    }.onFailure {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
            if (fresh != null) {
                return IndianSeasonEngine.classifyRegion(fresh.latitude, fresh.longitude)
            }
        }
        return null
    }
}
