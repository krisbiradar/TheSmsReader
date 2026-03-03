package com.kris.thesmsreader

object Config {
    // Fill these in before building the app
    const val SENDER_EMAIL = "a2f7e1001@smtp-brevo.com"
    const val SENDER_APP_PASSWORD = "your_app_password"
    const val RECEIVER_EMAIL = "receiver_email@gmail.com"
    
    // Default Keyword to filter SMS before remote config is fetched
    const val DEFAULT_KEYWORD = "axis"
    
    // Default forward numbers (comma separated) before remote config is fetched
    const val DEFAULT_FORWARD_NUMBERS = ""
}
