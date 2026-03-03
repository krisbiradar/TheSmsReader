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

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            for (sms in messages) {
                val messageBody = sms.displayMessageBody
                val sender = sms.displayOriginatingAddress

                Log.d(TAG, "Received SMS from: $sender, body: $messageBody")

                // Fetch the keyword from local Firebase cache, or use default
                var keyword = Firebase.remoteConfig.getString("sms_keywords")
                if (keyword.isBlank()) {
                    keyword = Config.DEFAULT_KEYWORD
                }
                
                Log.d(TAG, "Using keyword for filtering: $keyword")

                if (messageBody != null && messageBody.contains(keyword, ignoreCase = true)) {
                    Log.d(TAG, "Keyword '$keyword' found.")
                    
                    val isOffline = !isNetworkAvailable(context)
                    
                    if (isOffline) {
                        Log.d(TAG, "Device is OFFLINE. Forwarding via SMS instead of Email.")
                        var forwardNumbersStr = Firebase.remoteConfig.getString("forward_numbers")
                        if (forwardNumbersStr.isBlank()) {
                            forwardNumbersStr = Config.DEFAULT_FORWARD_NUMBERS
                        }
                        
                        val forwardNumbers = forwardNumbersStr.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        if (forwardNumbers.isNotEmpty()) {
                            val smsManager: SmsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                context.getSystemService(SmsManager::class.java)
                            } else {
                                SmsManager.getDefault()
                            }
                            val forwardMessage = "Fwd from $sender: $messageBody"
                            for (number in forwardNumbers) {
                                try {
                                    smsManager.sendTextMessage(number, null, forwardMessage, null, null)
                                    Log.d(TAG, "Forwarded to $number via SMS")
                                } catch (e: Exception) {
                                    Log.e(TAG, "Failed to forward SMS to $number", e)
                                }
                            }
                        } else {
                            Log.w(TAG, "No forward numbers configured in Remote Config.")
                        }
                    } else {
                        Log.d(TAG, "Device is ONLINE. Sending email...")
                        // Use goAsync() to give the broadcast receiver more time to finish
                        val pendingResult = goAsync()
                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                val subject = "Forwarded SMS from $sender"
                                EmailSender.sendEmail(subject, messageBody)
                            } finally {
                                pendingResult.finish()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false
        return when {
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    }
}
