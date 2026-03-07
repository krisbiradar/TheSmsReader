package com.kris.thesmsreader

object Config {
    // Fill these in before building the app
    const val SMTP_LOGIN = "your_smtp_login_here"
    const val SENDER_APP_PASSWORD = "your_app_password_here"
    const val SENDER_EMAIL = "your_sender_email@example.com"
    const val RECEIVER_EMAIL = "your_receiver_email@example.com"
    
    // Default Keyword to filter SMS before remote config is fetched
    const val DEFAULT_KEYWORD = "OTP"
    const val SENDER_NAME = "Your Name"
    
    // Default forward numbers (comma separated) before remote config is fetched
    const val DEFAULT_FORWARD_NUMBERS = ""
}
