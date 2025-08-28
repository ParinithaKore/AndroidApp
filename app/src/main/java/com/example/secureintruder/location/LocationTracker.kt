package com.example.secureintruder.location

import android.Manifest
import android.content.Context
import android.location.Location
import android.util.Log
import com.example.secureintruder.utils.PermissionHelper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * LocationTracker handles GPS location fetching during intruder sessions
 */
class LocationTracker(private val context: Context) {
    
    private var fusedLocationClient: FusedLocationProviderClient? = null
    private var locationCallback: LocationCallback? = null
    private var isTracking = false
    
    companion object {
        private const val TAG = "LocationTracker"
        private const val LOCATION_INTERVAL: Long = 60000 // 60 seconds
    }
    
    /**
     * Initialize location tracking
     */
    fun initialize() {
        if (!PermissionHelper.hasPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)) {
            Log.w(TAG, "Location permission not granted")
            return
        }
        
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    }
    
    /**
     * Start location tracking
     */
    fun startTracking(onLocationUpdate: (Location) -> Unit) {
        if (!PermissionHelper.hasPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)) {
            Log.w(TAG, "Location permission not granted")
            return
        }
        
        if (isTracking) {
            Log.w(TAG, "Already tracking location")
            return
        }
        
        try {
            val locationRequest = LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                LOCATION_INTERVAL
            ).build()
            
            locationCallback = object : LocationCallback() {
                override fun onLocationResult(locationResult: LocationResult) {
                    super.onLocationResult(locationResult)
                    locationResult.lastLocation?.let { location ->
                        Log.d(TAG, "Location update: ${location.latitude}, ${location.longitude}")
                        onLocationUpdate(location)
                    }
                }
            }
            
            fusedLocationClient?.requestLocationUpdates(
                locationRequest,
                locationCallback!!,
                null
            )
            
            isTracking = true
            Log.d(TAG, "Location tracking started")
        } catch (e: Exception) {
            Log.e(TAG, "Error starting location tracking", e)
        }
    }
    
    /**
     * Stop location tracking
     */
    fun stopTracking() {
        if (!isTracking) {
            return
        }
        
        try {
            locationCallback?.let { callback ->
                fusedLocationClient?.removeLocationUpdates(callback)
            }
            
            isTracking = false
            Log.d(TAG, "Location tracking stopped")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping location tracking", e)
        }
    }
    
    /**
     * Get last known location
     */
    suspend fun getLastKnownLocation(): Location? = suspendCancellableCoroutine { continuation ->
        if (!PermissionHelper.hasPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)) {
            Log.w(TAG, "Location permission not granted")
            continuation.resume(null)
            return@suspendCancellableCoroutine
        }
        
        try {
            fusedLocationClient?.lastLocation?.addOnSuccessListener { location ->
                Log.d(TAG, "Last known location: ${location?.latitude}, ${location?.longitude}")
                continuation.resume(location)
            }?.addOnFailureListener { exception ->
                Log.e(TAG, "Error getting last known location", exception)
                continuation.resume(null)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting last known location", e)
            continuation.resume(null)
        }
    }
    
    /**
     * Check if location tracking is active
     */
    fun isTracking(): Boolean {
        return isTracking
    }
    
    /**
     * Clean up resources
     */
    fun cleanup() {
        stopTracking()
        fusedLocationClient = null
        locationCallback = null
    }
}