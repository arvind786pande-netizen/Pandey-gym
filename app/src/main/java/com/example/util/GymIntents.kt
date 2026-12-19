package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import com.example.data.GymData
import java.net.URLEncoder

object GymIntents {
    fun dialGym(context: Context) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${GymData.PHONE_RAW}"))
        launchSafely(context, intent, "Phone dialer unavailable. Call ${GymData.PHONE_DISPLAY}")
    }

    fun openWhatsApp(context: Context, message: String) {
        val encoded = URLEncoder.encode(message, "UTF-8")
        val url = "https://wa.me/${GymData.WHATSAPP_DIGITS}?text=$encoded"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        launchSafely(context, intent, "WhatsApp unavailable. Message ${GymData.PHONE_DISPLAY}")
    }

    fun sendEmail(context: Context, subject: String, body: String = "") {
        val uri = Uri.parse(
            "mailto:${GymData.EMAIL}?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}",
        )
        val intent = Intent(Intent.ACTION_SENDTO, uri)
        launchSafely(context, intent, "Email app unavailable. Write to ${GymData.EMAIL}")
    }

    fun openMaps(context: Context) {
        val geoUri = Uri.parse("geo:0,0?q=${GymData.MAPS_QUERY}")
        val intent = Intent(Intent.ACTION_VIEW, geoUri)
        if (!tryLaunch(context, intent)) {
            val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${GymData.MAPS_QUERY}")
            launchSafely(context, Intent(Intent.ACTION_VIEW, webUri), "Maps unavailable.")
        }
    }

    fun openWebsite(context: Context) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(GymData.WEBSITE_URL))
        launchSafely(context, intent, "Browser unavailable. Visit ${GymData.WEBSITE_URL}")
    }

    @Suppress("DEPRECATION")
    fun vibrateTimerComplete(context: Context) {
        runCatching {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        VibrationEffect.createWaveform(longArrayOf(0, 180, 90, 220), -1),
                    )
                } else {
                    vibrator.vibrate(350)
                }
            }
        }
    }

    private fun tryLaunch(context: Context, intent: Intent): Boolean {
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private fun launchSafely(context: Context, intent: Intent, fallbackMessage: String) {
        if (!tryLaunch(context, intent)) {
            Toast.makeText(context, fallbackMessage, Toast.LENGTH_LONG).show()
        }
    }
}
