package com.example.myapplication.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

object OverlayPermissionHelper {
    fun openSettings(context: Context) {
        val packageUri = Uri.parse("package:${context.packageName}")

        val overlayIntent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            packageUri,
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        if (overlayIntent.resolveActivity(context.packageManager) != null) {
            try {
                context.startActivity(overlayIntent)
                return
            } catch (_: Exception) {
                // Fall through to app-details screen.
            }
        }

        val appDetailsIntent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            packageUri,
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(appDetailsIntent)
    }
}
