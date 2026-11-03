package com.example.studentpsychologicalsupport.data.local

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

data class LocationCoordinates(
    val latitude: Double,
    val longitude: Double
)

/**
 * Trợ thủ lấy tọa độ vị trí GPS hiện tại theo quy định bảo mật:
 * - KHÔNG xin quyền khi đang kích hoạt SOS (chỉ kiểm tra quyền đã cấp trước đó).
 * - Sử dụng LocationManager gốc của Android (không phụ thuộc thư viện ngoài).
 * - Tối đa 2 giây chờ đợi; nếu không có kết quả thì gửi null, không chặn luồng SOS.
 * - Tuyệt đối KHÔNG log tọa độ để bảo vệ quyền riêng tư người dùng.
 */
class LocationHelper(private val context: Context) {

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(timeoutMillis: Long = 2000L): LocationCoordinates? {
        val hasFine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            return null
        }

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null

        // 1. Kiểm tra vị trí gần nhất (last known location)
        val lastGps = try { locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER) } catch (_: Exception) { null }
        val lastNetwork = try { locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) } catch (_: Exception) { null }
        val lastPassive = try { locationManager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER) } catch (_: Exception) { null }

        val bestLast = pickBestLocation(pickBestLocation(lastGps, lastNetwork), lastPassive)
        if (bestLast != null && isFresh(bestLast, maxAgeMillis = 15 * 60 * 1000L)) {
            return LocationCoordinates(bestLast.latitude, bestLast.longitude)
        }

        // 2. Chờ vị trí mới tối đa timeoutMillis (~2 giây)
        return withTimeoutOrNull(timeoutMillis) {
            suspendCancellableCoroutine { continuation ->
                val provider = when {
                    locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                    locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                    locationManager.isProviderEnabled(LocationManager.PASSIVE_PROVIDER) -> LocationManager.PASSIVE_PROVIDER
                    else -> null
                }

                if (provider == null) {
                    if (continuation.isActive) continuation.resume(bestLast?.let { LocationCoordinates(it.latitude, it.longitude) })
                    return@suspendCancellableCoroutine
                }

                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        val cancellationSignal = CancellationSignal()
                        continuation.invokeOnCancellation {
                            cancellationSignal.cancel()
                        }
                        locationManager.getCurrentLocation(
                            provider,
                            cancellationSignal,
                            ContextCompat.getMainExecutor(context)
                        ) { loc ->
                            if (continuation.isActive) {
                                val result = loc?.let { LocationCoordinates(it.latitude, it.longitude) }
                                    ?: bestLast?.let { LocationCoordinates(it.latitude, it.longitude) }
                                continuation.resume(result)
                            }
                        }
                    } else {
                        val listener = object : LocationListener {
                            override fun onLocationChanged(loc: Location) {
                                try {
                                    locationManager.removeUpdates(this)
                                } catch (_: Exception) {}
                                if (continuation.isActive) {
                                    continuation.resume(LocationCoordinates(loc.latitude, loc.longitude))
                                }
                            }

                            @Deprecated("Deprecated in Java")
                            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                            override fun onProviderEnabled(provider: String) {}
                            override fun onProviderDisabled(provider: String) {}
                        }

                        locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
                        continuation.invokeOnCancellation {
                            try {
                                locationManager.removeUpdates(listener)
                            } catch (_: Exception) {}
                        }
                    }
                } catch (_: Exception) {
                    if (continuation.isActive) {
                        continuation.resume(bestLast?.let { LocationCoordinates(it.latitude, it.longitude) })
                    }
                }
            }
        }
    }

    private fun pickBestLocation(locA: Location?, locB: Location?): Location? {
        if (locA == null) return locB
        if (locB == null) return locA
        return if (locA.time > locB.time) locA else locB
    }

    private fun isFresh(location: Location, maxAgeMillis: Long): Boolean {
        val now = System.currentTimeMillis()
        val age = Math.abs(now - location.time)
        return age <= maxAgeMillis
    }
}
