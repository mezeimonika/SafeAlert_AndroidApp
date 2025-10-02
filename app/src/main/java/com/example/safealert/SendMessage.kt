package com.example.safealert

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.telephony.SmsManager
import android.widget.Toast
import androidx.core.content.ContextCompat


class SendMessage(private val context: Context) {
    fun sendSms(message: String) {
        val favoriteContacts = listOf("+40345678902", "+40876543213", "+40774678381", "+40123456789", "+40121212121")

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
            val smsManager = SmsManager.getDefault()
            var success = false

            for (number in favoriteContacts) {
                try {
                    smsManager.sendTextMessage(number, null, message, null, null)
                    success = true
                } catch (e: Exception) {
                    showToastOnMainThread("Eroare la trimiterea mesajului catre $number!")
                }
            }

            if (success) {
                showToastOnMainThread("Mesaj trimis catre contactele favorite!")
            }
        } else {
            showToastOnMainThread("Permisiunea pentru SMS nu este acordata!")
        }
    }


    fun showToastOnMainThread(message: String) {
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }
}