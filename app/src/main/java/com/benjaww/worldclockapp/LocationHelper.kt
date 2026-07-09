package com.benjaww.worldclockapp

import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.core.content.ContextCompat

object LocationHelper {
    
    fun getMaidenheadLocator(lat: Double, lon: Double): String {
        val adjLat = lat + 90.0
        val adjLon = lon + 180.0

        val fieldLat = ('A' + (adjLat / 10).toInt())
        val fieldLon = ('A' + (adjLon / 20).toInt())
        
        val squareLat = (adjLat % 10).toInt().toString()
        val squareLon = ((adjLon / 2) % 10).toInt().toString()
        
        val latRemainder = adjLat - adjLat.toInt()
        val subSquareLat = ('a' + (latRemainder * 24).toInt())
        
        val lonHalfRemainder = (adjLon / 2.0) - (adjLon / 2.0).toInt()
        val subSquareLon = ('a' + (lonHalfRemainder * 24).toInt())

        return "$fieldLon$fieldLat$squareLon$squareLat$subSquareLon$subSquareLat"
    }

    fun updateGridLocator(context: Context, onUpdated: (String) -> Unit = {}) {
        if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return
        }

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return
        val sharedPrefs = context.getSharedPreferences("WorldClockPrefs", Context.MODE_PRIVATE)

        // Try getting last known location first
        val providers = locationManager.getProviders(true)
        var bestLocation: Location? = null
        for (provider in providers) {
            val loc = try {
                locationManager.getLastKnownLocation(provider)
            } catch (e: SecurityException) {
                null
            } ?: continue
            
            if (bestLocation == null || loc.accuracy < bestLocation.accuracy) {
                bestLocation = loc
            }
        }

        if (bestLocation != null) {
            val locator = getMaidenheadLocator(bestLocation.latitude, bestLocation.longitude)
            sharedPrefs.edit().putString("lastGridLocator", locator).apply()
            onUpdated(locator)
        }

        // Also request a single update to refresh it asynchronously
        try {
            val activeProvider = when {
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                else -> null
            }
            if (activeProvider != null) {
                locationManager.requestSingleUpdate(activeProvider, object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        val locator = getMaidenheadLocator(location.latitude, location.longitude)
                        sharedPrefs.edit().putString("lastGridLocator", locator).apply()
                        onUpdated(locator)
                    }
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                }, null)
            }
        } catch (e: Exception) {
            // Ignore error
        }
    }
}
