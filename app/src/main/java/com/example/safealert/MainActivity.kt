package com.example.safealert

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var sendAlert: SendAlert
    private lateinit var countdownAlert:Countdown
    private lateinit var batteryLife: BatteryLife
    private lateinit var getLocation: GetLocation
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val alertButton = findViewById<Button>(R.id.alertButton)
        val cancelButton = findViewById<Button>(R.id.cancelButton)
        val batteryLifeText = findViewById<TextView>(R.id.batteryLifeText)
        val locationText = findViewById<TextView>(R.id.locationTextView)
        val checkButton=findViewById<Button>(R.id.checkButton)
        val getLocationButton=findViewById<Button>(R.id.getLocationButton)
        val scheduleButton=findViewById<Button>(R.id.scheduleButton)
        val cancelScheduleButton=findViewById<Button>(R.id.cancelScheduleButton)
        val messageInput = findViewById<EditText>(R.id.messageInput)
        val timeInput = findViewById<EditText>(R.id.timeInput)

        getLocation = GetLocation(this)
        getLocation.requestLocationUpdates()
        countdownAlert = Countdown(this, alertButton, scheduleButton, timeInput)
        batteryLife = BatteryLife(this, batteryLifeText)
        batteryLife.registerBatteryReceiver()
        batteryLife.updateBatteryStatus()
        sendAlert = SendAlert(this)

        alertButton.setOnClickListener {
            if (checkPermissions()) {
                sendAlert.sendLocationToFavorites(getLocation.getLatitude(),getLocation.getLongitude())
                cancelButton.visibility = Button.VISIBLE
                countdownAlert.startCountdown()
            }
        }
        cancelButton.setOnClickListener {
            cancelButton.visibility = Button.GONE
            countdownAlert.cancelCountdown()
        }
        checkButton.setOnClickListener{
            requestPermissions()
            if(checkPermissions())
                checkButton.visibility=Button.GONE
        }
        getLocationButton.setOnClickListener {
            val latitude = getLocation.getLatitude()
            val longitude = getLocation.getLongitude()

            if (latitude != 0.0 && longitude != 0.0)
                locationText.text = "Locatie curenta: \nLat: $latitude \nLong: $longitude"
            else
                locationText.text = "Aplicatia nu are acces la locatie"
        }
        scheduleButton.setOnClickListener()
        {
            countdownAlert.startMessageCountdown(messageInput.text.toString())
            cancelScheduleButton.visibility=Button.VISIBLE
        }
        cancelScheduleButton.setOnClickListener()
        {
            countdownAlert.cancelCountdown()
            cancelScheduleButton.visibility=Button.GONE
        }
    }

    private fun checkPermissions(): Boolean {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestPermissions() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.SEND_SMS, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.CALL_PHONE, Manifest.permission.ACCESS_COARSE_LOCATION),
            1
        )
    }
}
