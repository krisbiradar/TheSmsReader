package com.kris.thesmsreader

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.provider.Telephony
import android.telephony.SmsManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig

class SmsReceiver : BroadcastReceiver() {

    private val TAG = "SmsReceiver"

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        
        // Remote Config is already initialized by TheSmsReaderApplication
        val remoteConfig = Firebase.remoteConfig
        
        // 1. Get Keywords (Support comma separated list)
        val keywordsStr = remoteConfig.getString("sms_keywords").ifBlank { Config.DEFAULT_KEYWORD }
        val keywords = keywordsStr.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        
        // 2. Get Forward Numbers
        val forwardNumbersStr = remoteConfig.getString("forward_numbers").ifBlank { Config.DEFAULT_FORWARD_NUMBERS }
        val forwardNumbers = forwardNumbersStr.split(",").map { it.trim() }.filter { it.isNotEmpty() }

        for (sms in messages) {
            val body = sms.displayMessageBody ?: ""
            val sender = sms.displayOriginatingAddress ?: "Unknown"
            val bodyLower = body.lowercase()

            // Check if ANY of the keywords exist in the message
            val match = keywords.any { bodyLower.contains(it) }

            if (match) {
                Log.d(TAG, "MATCH: Found keyword in message from $sender")
                
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        var emailSent = false
                        if (isNetworkAvailable(context)) {
                            Log.d(TAG, "Action: Attempting to send Email")
                            emailSent = EmailSender.sendEmail("Fwd from $sender", body)
                        }

                        if (!emailSent) {
                            Log.d(TAG, "Action: Forwarding via SMS (Reason: Offline or Email Failed)")
                            forwardSms(context, sender, body, forwardNumbers)
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            } else {
                Log.d(TAG, "No match for message from $sender. Keywords: $keywords")
            }
        }
    }

    private fun forwardSms(context: Context, sender: String, body: String, numbers: List<String>) {
        if (numbers.isEmpty()) {
            Log.e(TAG, "No forward numbers configured!")
            return
        }
        val smsManager: SmsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(SmsManager::class.java)
        } else {
            SmsManager.getDefault()
        }
        val message = "Fwd from $sender: $body"
        for (num in numbers) {
            try {
                smsManager.sendTextMessage(num, null, message, null, null)
                Log.d(TAG, "SMS sent to $num")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to send to $num", e)
            }
        }
    }

    private fun isNetworkAvailable(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val capabilities = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
