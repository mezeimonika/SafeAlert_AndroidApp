package com.example.safealert

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SendAlert(private val context: Context) {

    private val sendMessage=SendMessage(context)
    fun sendLocationToFavorites( latitude: Double,longitude:Double) {

        if (latitude == 0.0 && longitude == 0.0) {
            sendMessage.showToastOnMainThread("Locatia nu este disponibila!")
            return
        }
        val message = "Locatia mea: https://maps.google.com/?q=$latitude,$longitude"

        CoroutineScope(Dispatchers.IO).launch {
            sendMessage.sendSms(message)
        }
    }
}
