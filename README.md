# TheSmsReader

An Android application designed to monitor incoming SMS messages, filter them based on specific keywords, and forward them automatically. It supports dual-mode forwarding: via Email (primary) and SMS (fallback).

## Features

- **SMS Monitoring**: Automatically scans incoming SMS messages.
- **Keyword Filtering**: Only forwards messages containing specific keywords (e.g., "OTP").
- **Email Forwarding**: Uses the JavaMail API to send filtered messages to a designated email address via Brevo (formerly Sendinblue) SMTP.
- **Offline Fallback**: If the device is offline or the email fails to send, the app automatically forwards the message to a list of predefined phone numbers.
- **Firebase Remote Config**: Dynamically update keywords and forwarding numbers without redeploying the app.
- **Auto-Start**: Includes a `BootReceiver` to ensure the service starts automatically after a device reboot.

## Setup & Configuration

### 1. Firebase Integration
- Create a project in the [Firebase Console](https://console.firebase.google.com/).
- Add an Android app with the package name `com.kris.thesmsreader`.
- Download `google-services.json` and place it in the `app/` directory.
- Enable **Remote Config** and add the following parameters:
    - `sms_keywords`: Comma-separated list of keywords (e.g., `OTP,Bank,Verification`).
    - `forward_numbers`: Comma-separated list of phone numbers for SMS fallback.

### 2. Local Configuration
Modify `app/src/main/java/com/kris/thesmsreader/Config.kt` with your credentials:

```kotlin
object Config {
    const val SMTP_LOGIN = "your_smtp_login_id"
    const val SENDER_APP_PASSWORD = "your_brevo_smtp_key"
    const val SENDER_EMAIL = "sender@example.com"
    const val RECEIVER_EMAIL = "receiver@example.com"
    const val SENDER_NAME = "Your App Name"
    
    const val DEFAULT_KEYWORD = "OTP"
    const val DEFAULT_FORWARD_NUMBERS = "1234567890"
}
```

## Building the App

To generate a release build:

1. Open the project in Android Studio.
2. Go to **Build > Generate Signed Bundle / APK...**
3. Select **APK** and follow the instructions to create/use a local keystore.
4. The signed APK will be generated in `app/release/`.

## Permissions
The app requires the following permissions to function:
- `RECEIVE_SMS`: To detect incoming messages.
- `READ_SMS`: To read the message content.
- `SEND_SMS`: For the fallback forwarding mechanism.
- `INTERNET`: To send emails and fetch Remote Config.
- `RECEIVE_BOOT_COMPLETED`: To start the service on boot.

## Disclaimer
This application is for educational and personal use. Ensure you have the necessary permissions to monitor and forward SMS messages on the target device.
