package com.example.safealert

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.core.app.ActivityCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.pow
import kotlin.math.sqrt

class GetLocation(private val context: Context) {

    private val getWeather = GetWeather(context)
    private val locationManager: LocationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private var latitude: Double = 0.0
    private var longitude: Double = 0.0
//bucuresti
    private val GEOFENCE_LATITUDE = 44.4268
    private val GEOFENCE_LONGITUDE = 26.1025

    private val GEOFENCE_RADIUS_METERS = 1000.0
//targu mures
    /*
    private val GEOFENCE_LATITUDE = 46.5386
    private val GEOFENCE_LONGITUDE = 24.5575
*/
    private val locationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            latitude = location.latitude
            longitude = location.longitude

            if (isOutsideGeofence(latitude, longitude)) {
                sendGeofenceAlert(latitude, longitude)
            }

            getWeather.checkWeather(latitude, longitude)
        }

        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
    }

    fun requestLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {

            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 5000, 10f, locationListener)
            locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 5000, 10f, locationListener)
        }
    }

    private fun isOutsideGeofence(lat: Double, lon: Double): Boolean {
        val distance = calculateDistance(lat, lon, GEOFENCE_LATITUDE, GEOFENCE_LONGITUDE)
        return distance > GEOFENCE_RADIUS_METERS
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dx = (lat2 - lat1) * 111000
        val dy = (lon2 - lon1) * 111000
        return sqrt(dx.pow(2) + dy.pow(2))
    }

    private fun sendGeofenceAlert(lat: Double, lon: Double) {
        val sendMessage = SendMessage(context)
        val message = "Am iesit din zona sigura! Locatia mea: https://maps.google.com/?q=$lat,$lon"

        CoroutineScope(Dispatchers.IO).launch {
            sendMessage.sendSms(message)
        }
    }

    fun getLatitude(): Double = latitude
    fun getLongitude(): Double = longitude
}
