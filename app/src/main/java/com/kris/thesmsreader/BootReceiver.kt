package com.kris.thesmsreader

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == "android.intent.action.QUICKBOOT_POWERON") {
            Log.d("BootReceiver", "Device booted. The SMS Reader process has been started.")
            // By simply receiving this broadcast, the Android OS wakes up our application process.
            // Because our SmsReceiver is statically registered in the Manifest, it will now be fully ready 
            // to receive SMS broadcasts even if the app was swiped away before the reboot.
        }
    }
}
