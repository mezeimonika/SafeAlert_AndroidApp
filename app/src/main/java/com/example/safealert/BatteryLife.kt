package com.example.safealert

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.widget.TextView
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BatteryLife(
    private val context: Context,
    private val batteryStatusText: TextView
) : BroadcastReceiver() {

    private val sendMessage = SendMessage(context)
    private val sendAlert=SendAlert(context)
private val getLocation=GetLocation(context)
    private fun suggestPowerSavingMode() {
        try {
            val intent = Intent(Intent.ACTION_POWER_USAGE_SUMMARY)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Nu se pot deschide setarile!", Toast.LENGTH_LONG).show()
        }
    }

    private fun sendLowBatterySms() {
        CoroutineScope(Dispatchers.IO).launch {
            sendMessage.sendSms("Baterie scazuta! Telefonul meu are sub 10% baterie.")
        }
    }

    fun registerBatteryReceiver() {
        val filter = IntentFilter()
        filter.addAction(Intent.ACTION_BATTERY_CHANGED)
        filter.addAction(Intent.ACTION_BATTERY_LOW)
        context.registerReceiver(this, filter)
    }

    fun updateBatteryStatus() {
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val batteryStatus: Intent? = context.registerReceiver(null, filter)

        batteryStatus?.let {
            val level = it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = it.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            val batteryPct = (level / scale.toFloat()) * 100
            batteryStatusText.text = "Nivel baterie: ${batteryPct.toInt()}%"

        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BATTERY_CHANGED) {
            getLocation.requestLocationUpdates()
            updateBatteryStatus()
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            val batteryPct = (level / scale.toFloat()) * 100
            batteryStatusText.text = "Nivel baterie: ${batteryPct.toInt()}%"

            if (batteryPct <= 10) {
                suggestPowerSavingMode()
                sendLowBatterySms()
                sendAlert.sendLocationToFavorites(getLocation.getLatitude(), getLocation.getLongitude())
            }
        }

        if (intent.action == Intent.ACTION_BATTERY_LOW) {
            batteryStatusText.text = "Baterie scazuta. Incarca telefonul!"
        }
    }
}
