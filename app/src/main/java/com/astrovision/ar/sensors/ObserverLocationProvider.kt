package com.astrovision.ar.sensors

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import com.astrovision.ar.astro.ObserverLocation

class ObserverLocationProvider(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("astro_location", Context.MODE_PRIVATE)

    fun loadSavedLocation(): ObserverLocation {
        val name = prefs.getString("loc_name", ObserverLocation.DEFAULT.name) ?: ObserverLocation.DEFAULT.name
        val lat = prefs.getFloat("loc_lat", ObserverLocation.DEFAULT.latitudeDeg.toFloat()).toDouble()
        val lon = prefs.getFloat("loc_lon", ObserverLocation.DEFAULT.longitudeDeg.toFloat()).toDouble()
        return ObserverLocation(name, lat, lon)
    }

    fun saveLocation(loc: ObserverLocation) {
        prefs.edit()
            .putString("loc_name", loc.name)
            .putFloat("loc_lat", loc.latitudeDeg.toFloat())
            .putFloat("loc_lon", loc.longitudeDeg.toFloat())
            .apply()
    }

    @SuppressLint("MissingPermission")
    fun fetchLastKnownGpsLocation(): ObserverLocation? {
        val lm = appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
        val best: Location? = providers.mapNotNull { p ->
            runCatching { lm.getLastKnownLocation(p) }.getOrNull()
        }.maxByOrNull { it.time }
        return best?.let {
            val loc = ObserverLocation(
                name = String.format("GPS (%.2f°, %.2f°)", it.latitude, it.longitude),
                latitudeDeg = it.latitude,
                longitudeDeg = it.longitude
            )
            saveLocation(loc)
            loc
        }
    }
}
