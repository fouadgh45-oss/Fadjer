package com.example.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.AlarmTone
import com.example.data.FajrSettings

class SoundPreviewPlayer(private val context: Context) {
    private var activeRingtone: Ringtone? = null

    fun playPreview(settings: FajrSettings) {
        stop()
        if (settings.alarmTone == AlarmTone.VIBRATE_ONLY) {
            vibrateOnce()
            return
        }

        val uri: Uri? = when (settings.alarmTone) {
            AlarmTone.FAJR_CHIME -> NotificationHelper.chimeUri(context)
            AlarmTone.SYSTEM_ALARM -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            AlarmTone.CUSTOM_RINGTONE -> settings.customRingtoneUri?.let { Uri.parse(it) }
                ?: NotificationHelper.chimeUri(context)
            AlarmTone.VIBRATE_ONLY -> null
        }

        if (uri != null) {
            try {
                val rt = RingtoneManager.getRingtone(context, uri)
                if (rt != null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        rt.audioAttributes = AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    }
                    rt.play()
                    activeRingtone = rt
                }
            } catch (_: Exception) {
                // Ignore playback errors on restricted devices.
            }
        }
    }

    fun stop() {
        try {
            activeRingtone?.stop()
        } catch (_: Exception) {
        }
        activeRingtone = null
    }

    @Suppress("DEPRECATION")
    private fun vibrateOnce() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator.vibrate(
                    VibrationEffect.createOneShot(350L, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                val v = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v.vibrate(VibrationEffect.createOneShot(350L, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    v.vibrate(350L)
                }
            }
        } catch (_: Exception) {
        }
    }
}
