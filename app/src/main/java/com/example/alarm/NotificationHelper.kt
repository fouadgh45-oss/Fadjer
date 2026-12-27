package com.example.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AlarmTone
import com.example.data.FajrSettings

object NotificationHelper {
    const val CHANNEL_ALARM_CHIME = "fajr_alarm_chime_v1"
    const val CHANNEL_ALARM_SYSTEM = "fajr_alarm_system_v1"
    const val CHANNEL_ALARM_VIBRATE = "fajr_alarm_vibrate_v1"
    const val CHANNEL_ALARM_CUSTOM = "fajr_alarm_custom_v1"
    const val CHANNEL_REMINDER = "fajr_checkin_reminder_v1"

    const val NOTIFICATION_ID_PRE_ALARM = 1001
    const val NOTIFICATION_ID_FAJR_ALARM = 1002
    const val NOTIFICATION_ID_CHECKIN = 1003

    const val EXTRA_OPEN_CHECKIN = "extra_open_checkin"

    fun chimeUri(context: Context): Uri =
        Uri.parse("android.resource://${context.packageName}/${R.raw.fajr_chime}")

    fun ensureChannels(context: Context, customRingtoneUri: String? = null) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val alarmAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val reminderAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val chimeChannel = NotificationChannel(
            CHANNEL_ALARM_CHIME,
            context.getString(R.string.channel_fajr_alarm_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_fajr_alarm_desc)
            setSound(chimeUri(context), alarmAttrs)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 500, 300, 500, 300, 700)
        }

        val systemChannel = NotificationChannel(
            CHANNEL_ALARM_SYSTEM,
            "${context.getString(R.string.channel_fajr_alarm_name)} (النظام)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_fajr_alarm_desc)
            setSound(
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                alarmAttrs
            )
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 600, 300, 600)
        }

        val vibrateChannel = NotificationChannel(
            CHANNEL_ALARM_VIBRATE,
            "${context.getString(R.string.channel_fajr_alarm_name)} (اهتزاز)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_fajr_alarm_desc)
            setSound(null, null)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 500, 250, 500, 250, 800)
        }

        val reminderChannel = NotificationChannel(
            CHANNEL_REMINDER,
            context.getString(R.string.channel_fajr_reminder_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.channel_fajr_reminder_desc)
            setSound(chimeUri(context), reminderAttrs)
            enableVibration(true)
        }

        nm.createNotificationChannels(
            listOf(chimeChannel, systemChannel, vibrateChannel, reminderChannel)
        )

        if (!customRingtoneUri.isNullOrBlank()) {
            val customChannel = NotificationChannel(
                CHANNEL_ALARM_CUSTOM,
                "${context.getString(R.string.channel_fajr_alarm_name)} (مخصص)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.channel_fajr_alarm_desc)
                setSound(Uri.parse(customRingtoneUri), alarmAttrs)
                enableVibration(true)
            }
            nm.createNotificationChannel(customChannel)
        }
    }

    private fun channelForTone(settings: FajrSettings): String = when (settings.alarmTone) {
        AlarmTone.FAJR_CHIME -> CHANNEL_ALARM_CHIME
        AlarmTone.SYSTEM_ALARM -> CHANNEL_ALARM_SYSTEM
        AlarmTone.VIBRATE_ONLY -> CHANNEL_ALARM_VIBRATE
        AlarmTone.CUSTOM_RINGTONE -> {
            if (!settings.customRingtoneUri.isNullOrBlank()) CHANNEL_ALARM_CUSTOM
            else CHANNEL_ALARM_CHIME
        }
    }

    private fun openAppPendingIntent(context: Context, openCheckIn: Boolean, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_CHECKIN, openCheckIn)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun showFajrAlarmNotification(context: Context, settings: FajrSettings) {
        ensureChannels(context, settings.customRingtoneUri)
        val channelId = channelForTone(settings)
        val contentIntent = openAppPendingIntent(context, openCheckIn = true, requestCode = 201)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(context.getString(R.string.checkin_alarm_title))
            .setContentText(context.getString(R.string.checkin_alarm_body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .addAction(
                0,
                context.getString(R.string.checkin_confirm_button),
                contentIntent
            )
            .build()

        postSafely(context, NOTIFICATION_ID_FAJR_ALARM, notification)
    }

    fun showPreAlarmNotification(context: Context, settings: FajrSettings, minutesBefore: Int) {
        ensureChannels(context, settings.customRingtoneUri)
        val channelId = if (settings.alarmTone == AlarmTone.VIBRATE_ONLY) {
            CHANNEL_ALARM_VIBRATE
        } else {
            CHANNEL_REMINDER
        }
        val contentIntent = openAppPendingIntent(context, openCheckIn = false, requestCode = 202)
        val body = "تبقّى $minutesBefore دقيقة على أذان الفجر في ${settings.cityName}"

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(context.getString(R.string.checkin_pre_alarm_title))
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        postSafely(context, NOTIFICATION_ID_PRE_ALARM, notification)
    }

    fun showCheckInReminderNotification(context: Context) {
        ensureChannels(context)
        val contentIntent = openAppPendingIntent(context, openCheckIn = true, requestCode = 203)

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDER)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(context.getString(R.string.checkin_notification_title))
            .setContentText(context.getString(R.string.checkin_notification_body))
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(context.getString(R.string.checkin_notification_body))
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .addAction(
                0,
                context.getString(R.string.checkin_take_photo),
                contentIntent
            )
            .build()

        postSafely(context, NOTIFICATION_ID_CHECKIN, notification)
    }

    private fun postSafely(context: Context, id: Int, notification: android.app.Notification) {
        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS not granted yet; ignore gracefully.
        }
    }
}
