package com.kris.thesmsreader

import android.app.Application
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfigSettings
import android.util.Log

class TheSmsReaderApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        Log.d("AppConfig", "Application onCreate - Initializing Remote Config")
        initRemoteConfig()
    }

    private fun initRemoteConfig() {
        val remoteConfig = Firebase.remoteConfig
        
        val configSettings = remoteConfigSettings {
            // Set to 0 for "always fetch" during testing/debugging
            // Change to 3600 (1 hour) before publishing to avoid throttling
            minimumFetchIntervalInSeconds = 0 
        }
        
        remoteConfig.setConfigSettingsAsync(configSettings)

        // Set defaults from your local Config class
        val defaults = mapOf(
            "sms_keywords" to Config.DEFAULT_KEYWORD,
            "forward_numbers" to Config.DEFAULT_FORWARD_NUMBERS
        )
        
        remoteConfig.setDefaultsAsync(defaults).addOnCompleteListener {
            Log.d("AppConfig", "Defaults set: $defaults")
        }
        
        // Fetch and Activate
        remoteConfig.fetchAndActivate().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val updated = task.result
                Log.d("AppConfig", "Fetch successful! New config activated: $updated")
                Log.d("AppConfig", "Active keywords: ${remoteConfig.getString("sms_keywords")}")
            } else {
                Log.e("AppConfig", "Fetch failed. Using cached/default values.")
            }
        }
    }
}
