package com.kris.thesmsreader

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfigSettings
import android.util.Log

class MainActivity : AppCompatActivity() {

    private val SMS_PERMISSION_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val statusText: TextView = findViewById(R.id.statusText)

        val hasReceiveSms = ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED
        val hasSendSms = ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED

        if (hasReceiveSms && hasSendSms) {
            statusText.text = "SMS Permissions Granted.\nThe app is ready to listen and forward in the background."
        } else {
            statusText.text = "SMS Permissions Required.\nPlease grant permissions."
            ActivityCompat.requestPermissions(
                this, 
                arrayOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.SEND_SMS), 
                SMS_PERMISSION_CODE
            )
        }

        initFirebaseRemoteConfig()
    }

    private fun initFirebaseRemoteConfig() {
        val remoteConfig = Firebase.remoteConfig
        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = 3600 // 1 hour for production, set to 0 during testing
        }
        remoteConfig.setConfigSettingsAsync(configSettings)
        remoteConfig.setDefaultsAsync(
            mapOf(
                "sms_keywords" to Config.DEFAULT_KEYWORD,
                "forward_numbers" to Config.DEFAULT_FORWARD_NUMBERS
            )
        )

        remoteConfig.fetchAndActivate().addOnCompleteListener(this) { task ->
            if (task.isSuccessful) {
                val updated = task.result
                Log.d("MainActivity", "Config params updated: $updated")
                Log.d("MainActivity", "Fetched Remote keyword: ${remoteConfig.getString("sms_keywords")}")
            } else {
                Log.e("MainActivity", "Fetch failed")
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        val statusText: TextView = findViewById(R.id.statusText)
        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                statusText.text = "SMS Permission Granted.\nThe app is ready to listen in the background."
            } else {
                statusText.text = "Permission denied.\nThe app cannot function."
            }
        }
    }
}
