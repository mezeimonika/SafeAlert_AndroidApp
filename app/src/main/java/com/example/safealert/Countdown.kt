package com.example.safealert

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.CountDownTimer
import android.widget.Button
import android.widget.EditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class Countdown(
    private val context: Context,
    private val alertButton: Button,
    private val scheduleButton:Button,
    private val timeInput: EditText
) {
    private val sendMessage=SendMessage(context)
    private var countdownTimer: CountDownTimer? = null
    private var isTimerRunning = false


    fun startCountdown() {
        if (!isTimerRunning) {
            isTimerRunning = true

            countdownTimer = object : CountDownTimer(10*1000, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    alertButton.text = "ALERTA (${millisUntilFinished / 1000})"
                }

                override fun onFinish() {
                    callEmergencyNumber()
                    resetUI()
                }
            }.start()
        }
    }

    fun cancelCountdown() {
        countdownTimer?.cancel()
        resetUI()
    }
    fun startMessageCountdown(message: String) {
        val timeText = timeInput.text.toString()
        val timeInMinutes = timeText.toLongOrNull()

        if (timeInMinutes == null || timeInMinutes <= 0) {
            return
        }

      //  val timeInMillis = timeInMinutes * 60 * 1000

        if (!isTimerRunning) {
            isTimerRunning = true

            countdownTimer = object : CountDownTimer(2000, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    scheduleButton.text = "(${millisUntilFinished / 1000}s)"
                }

                override fun onFinish() {
                    CoroutineScope(Dispatchers.IO).launch {
                        sendMessage.sendSms(message)
                    }
                    resetUI()
                }
            }.start()
        }
    }

    private fun callEmergencyNumber() {
        val emergencyNumber = "+40770814114"
        val callIntent = Intent(Intent.ACTION_CALL)
        callIntent.data = Uri.parse("tel:$emergencyNumber")
        context.startActivity(callIntent)

    }

    private fun resetUI() {
        isTimerRunning = false
        alertButton.text = "ALERTA"
        scheduleButton.text="Programeaza mesaj"
    }
}
