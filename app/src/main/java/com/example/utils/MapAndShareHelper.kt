package com.example.utils

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.example.data.model.AdmissionNotice
import kotlin.math.roundToInt

object MapAndShareHelper {

    fun openGoogleMaps(context: Context, lat: Double, lng: Double, label: String) {
        val encodedLabel = Uri.encode(label)
        val geoUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng($encodedLabel)")
        val mapIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
            setPackage("com.google.android.apps.maps")
        }
        if (mapIntent.resolveActivity(context.packageManager) != null) {
            context.startActivity(mapIntent)
        } else {
            val webUri = Uri.parse("https://maps.google.com/?q=$lat,$lng")
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
                .onFailure { Toast.makeText(context, "No maps app available", Toast.LENGTH_SHORT).show() }
        }
    }

    fun openGoogleDirections(context: Context, lat: Double, lng: Double) {
        val navUri = Uri.parse("google.navigation:q=$lat,$lng")
        val navIntent = Intent(Intent.ACTION_VIEW, navUri).apply {
            setPackage("com.google.android.apps.maps")
        }
        if (navIntent.resolveActivity(context.packageManager) != null) {
            context.startActivity(navIntent)
        } else {
            val webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$lat,$lng")
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
                .onFailure { Toast.makeText(context, "No maps app available", Toast.LENGTH_SHORT).show() }
        }
    }

    fun hasCoarseLocationPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    fun estimateDistanceKmFromLastKnown(context: Context, targetLat: Double, targetLng: Double): Int? {
        if (!hasCoarseLocationPermission(context)) return null
        val lm = context.getSystemService(LocationManager::class.java) ?: return null
        return try {
            @Suppress("MissingPermission")
            val loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
                ?: return null
            val results = FloatArray(1)
            Location.distanceBetween(loc.latitude, loc.longitude, targetLat, targetLng, results)
            (results[0] / 1000f).roundToInt()
        } catch (_: Exception) {
            null
        }
    }

    fun openUrl(context: Context, url: String) {
        if (url.isBlank()) return
        val normalized = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalized)))
        }.onFailure {
            Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
        }
    }

    fun dialPhone(context: Context, phone: String) {
        if (phone.isBlank()) return
        runCatching {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${phone.trim()}")))
        }.onFailure {
            Toast.makeText(context, "Unable to open dialer", Toast.LENGTH_SHORT).show()
        }
    }

    fun sendEmail(context: Context, email: String, subject: String = "Admission Inquiry") {
        if (email.isBlank()) return
        runCatching {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:${email.trim()}")
                putExtra(Intent.EXTRA_SUBJECT, subject)
            }
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "No email app available", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareNotice(context: Context, notice: AdmissionNotice) {
        val text = buildString {
            appendLine("${notice.universityName} (${notice.universityShort})")
            appendLine(notice.title)
            appendLine("Unit: ${notice.unit}")
            appendLine("Application Deadline: ${notice.applicationDeadline}")
            appendLine("Exam Date: ${notice.examDate}")
            if (notice.applicationFee.isNotBlank()) appendLine("Fee: ${notice.applicationFee}")
            if (notice.officialUrl.isNotBlank()) appendLine("Portal: ${notice.officialUrl}")
            append("Shared via Admission Tracker Pro")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, notice.title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share Admission Notice"))
    }
}
