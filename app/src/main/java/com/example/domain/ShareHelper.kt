package com.example.domain

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object ShareHelper {

    fun createCameraPhotoUri(context: Context): Uri {
        val dir = File(context.filesDir, "fajr_photos").apply { mkdirs() }
        val file = File(dir, "fajr_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    /** Copies a picked gallery URI into app-internal storage so it stays accessible after restart and can be shared cleanly. */
    fun copyUriToInternalStorage(context: Context, sourceUri: Uri): Uri? {
        return try {
            val dir = File(context.filesDir, "fajr_photos").apply { mkdirs() }
            val dest = File(dir, "fajr_pick_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                dest
            )
        } catch (_: Exception) {
            null
        }
    }

    fun isWhatsAppInstalled(context: Context): Boolean {
        val pm = context.packageManager
        return listOf("com.whatsapp", "com.whatsapp.w4b").any { pkg ->
            try {
                pm.getPackageInfo(pkg, 0)
                true
            } catch (_: PackageManager.NameNotFoundException) {
                false
            }
        }
    }

    fun buildShareCaption(streak: Int, quote: String): String {
        val streakPart = if (streak > 0) "\nالسلسلة الحالية: $streak ${if (streak == 1) "يوم" else "أيام"} 🌙" else ""
        return "الحمد لله، قمت لصلاة الفجر اليوم 🌙\n«$quote»$streakPart\n\nاللهم اجعلنا من المحافظين على الفجر — شاركوني في الخير 🤍"
    }

    fun shareFajr(
        context: Context,
        photoUri: Uri?,
        caption: String,
        preferWhatsApp: Boolean
    ) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            if (photoUri != null) {
                type = "image/*"
                putExtra(Intent.EXTRA_STREAM, photoUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } else {
                type = "text/plain"
            }
            putExtra(Intent.EXTRA_TEXT, caption)
        }

        if (preferWhatsApp) {
            val pkg = listOf("com.whatsapp", "com.whatsapp.w4b").firstOrNull { candidate ->
                try {
                    context.packageManager.getPackageInfo(candidate, 0)
                    true
                } catch (_: PackageManager.NameNotFoundException) {
                    false
                }
            }
            if (pkg != null) {
                sendIntent.setPackage(pkg)
                try {
                    context.startActivity(sendIntent)
                    return
                } catch (_: Exception) {
                    sendIntent.setPackage(null)
                }
            }
        }

        val chooser = Intent.createChooser(sendIntent, "مشاركة في القروب").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
