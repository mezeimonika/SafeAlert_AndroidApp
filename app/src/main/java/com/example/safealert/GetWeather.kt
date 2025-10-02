package com.example.safealert

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class GetWeather(private val context: Context) {


    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.openweathermap.org/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val weatherService = retrofit.create(WeatherService::class.java)

    fun checkWeather(latitude: Double, longitude: Double) {
        val call = weatherService.getWeatherMyLocation(latitude, longitude, apiKey)

        call.enqueue(object : Callback<WeatherResponse> {
            override fun onResponse(call: Call<WeatherResponse>, response: Response<WeatherResponse>) {
                if (response.isSuccessful) {
                    val weatherResponse = response.body()
                    weatherResponse?.let {
                        handleWeatherAlert(it)
                    }
                }
            }

            override fun onFailure(call: Call<WeatherResponse>, t: Throwable) {
            }
        })
    }

    private fun handleWeatherAlert(weatherResponse: WeatherResponse) {
        val dangerousWeather = weatherResponse.weather.any { it.main == "Thunderstorm" }
        Log.d("Weather", "Weather conditions: ${weatherResponse.weather.joinToString(", ") { it.main }}")
        CoroutineScope(Dispatchers.Main).launch {
            Toast.makeText(context, "Weather conditions: ${weatherResponse.weather.joinToString(", ") { it.main }}", Toast.LENGTH_LONG).show()
        }
        if (dangerousWeather) {
            CoroutineScope(Dispatchers.IO).launch {
                sendWeatherNotification(weatherResponse)
            }
        }
    }

    private fun sendWeatherNotification(weatherResponse: WeatherResponse) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notificationChannelId = "weather_alert_channel"

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(notificationChannelId, "Weather Alerts", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, notificationChannelId)
            .setContentTitle("Dangerous Weather Alert")
            .setContentText("A thunderstorm is approaching in ${weatherResponse.name}. Please stay safe!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1, notification)
    }
}

