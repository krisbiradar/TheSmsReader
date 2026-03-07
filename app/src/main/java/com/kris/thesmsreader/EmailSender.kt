package com.kris.thesmsreader

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Properties
import javax.mail.Authenticator
import javax.mail.Message
import javax.mail.MessagingException
import javax.mail.PasswordAuthentication
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage

object EmailSender {

    private const val TAG = "EmailSender"

    suspend fun sendEmail(subject: String, body: String): Boolean {
        return withContext(Dispatchers.IO) {
            val props = Properties()
            props["mail.smtp.auth"] = "true"
            props["mail.smtp.starttls.enable"] = "true"
            props["mail.smtp.host"] = "smtp-relay.brevo.com"
            props["mail.smtp.port"] = "587"

            val session = Session.getInstance(props, object : Authenticator() {
                override fun getPasswordAuthentication(): PasswordAuthentication {
                    return PasswordAuthentication(Config.SMTP_LOGIN, Config.SENDER_APP_PASSWORD)
                }
            })

            try {
                val message = MimeMessage(session)
                message.setFrom(InternetAddress(Config.SENDER_EMAIL, Config.SENDER_NAME))
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(Config.RECEIVER_EMAIL))
                message.replyTo = arrayOf(InternetAddress(Config.SENDER_EMAIL, Config.SENDER_NAME))
                message.subject = subject
                message.setText(body)

                Transport.send(message)
                Log.d(TAG, "Email sent successfully.")
                true
            } catch (e: Exception) {
                Log.e(TAG, "Failed to send email", e)
                false
            }
        }
    }
}
