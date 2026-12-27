package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.FajrSettings
import com.example.domain.PrayerTimesCalculator

class FajrAlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    companion object {
        const val ACTION_FAJR_ALARM = "com.example.action.FAJR_ALARM"
        const val ACTION_PRE_ALARM = "com.example.action.FAJR_PRE_ALARM"
        const val ACTION_CHECKIN_REMINDER = "com.example.action.FAJR_CHECKIN_REMINDER"
        const val EXTRA_MINUTES_BEFORE = "extra_minutes_before"

        private const val REQ_FAJR = 4100
        private const val REQ_PRE = 4101
        private const val REQ_CHECKIN = 4102
    }

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun rescheduleAll(settings: FajrSettings) {
        cancelAll()
        if (!settings.alarmEnabled || !settings.notificationsEnabled) return
        if (settings.activeDays.isEmpty()) return

        NotificationHelper.ensureChannels(context, settings.customRingtoneUri)

        // 1. Main Fajr alarm
        PrayerTimesCalculator.nextScheduledFajrMillis(
            latitude = settings.latitude,
            longitude = settings.longitude,
            method = settings.calculationMethod,
            activeDays = settings.activeDays,
            offsetMinutes = 0
        )?.let { triggerMillis ->
            scheduleTrigger(
                action = ACTION_FAJR_ALARM,
                requestCode = REQ_FAJR,
                triggerMillis = triggerMillis,
                useAlarmClock = true
            )
        }

        // 2. Optional pre-Fajr reminder (10 / 15 / 30 min before)
        if (settings.preAlarmMinutes > 0) {
            PrayerTimesCalculator.nextScheduledFajrMillis(
                latitude = settings.latitude,
                longitude = settings.longitude,
                method = settings.calculationMethod,
                activeDays = settings.activeDays,
                offsetMinutes = -settings.preAlarmMinutes
            )?.let { preTriggerMillis ->
                scheduleTrigger(
                    action = ACTION_PRE_ALARM,
                    requestCode = REQ_PRE,
                    triggerMillis = preTriggerMillis,
                    useAlarmClock = false,
                    minutesBefore = settings.preAlarmMinutes
                )
            }
        }

        // 3. Post-Fajr check-in & photo reminder
        if (settings.reminderDelayMinutes > 0) {
            PrayerTimesCalculator.nextScheduledFajrMillis(
                latitude = settings.latitude,
                longitude = settings.longitude,
                method = settings.calculationMethod,
                activeDays = settings.activeDays,
                offsetMinutes = settings.reminderDelayMinutes
            )?.let { checkInMillis ->
                scheduleTrigger(
                    action = ACTION_CHECKIN_REMINDER,
                    requestCode = REQ_CHECKIN,
                    triggerMillis = checkInMillis,
                    useAlarmClock = false
                )
            }
        }
    }

    fun cancelAll() {
        listOf(
            ACTION_FAJR_ALARM to REQ_FAJR,
            ACTION_PRE_ALARM to REQ_PRE,
            ACTION_CHECKIN_REMINDER to REQ_CHECKIN
        ).forEach { (action, req) ->
            val pi = buildPendingIntent(action, req, 0, PendingIntent.FLAG_NO_CREATE)
            if (pi != null) {
                alarmManager.cancel(pi)
                pi.cancel()
            }
        }
    }

    private fun scheduleTrigger(
        action: String,
        requestCode: Int,
        triggerMillis: Long,
        useAlarmClock: Boolean,
        minutesBefore: Int = 0
    ) {
        val pendingIntent = buildPendingIntent(
            action = action,
            requestCode = requestCode,
            minutesBefore = minutesBefore,
            flags = PendingIntent.FLAG_UPDATE_CURRENT
        ) ?: return

        try {
            if (canScheduleExactAlarms()) {
                if (useAlarmClock) {
                    val info = AlarmManager.AlarmClockInfo(triggerMillis, pendingIntent)
                    alarmManager.setAlarmClock(info, pendingIntent)
                } else {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerMillis,
                pendingIntent
            )
        }
    }

    private fun buildPendingIntent(
        action: String,
        requestCode: Int,
        minutesBefore: Int,
        flags: Int
    ): PendingIntent? {
        val intent = Intent(context, FajrAlarmReceiver::class.java).apply {
            this.action = action
            if (minutesBefore > 0) {
                putExtra(EXTRA_MINUTES_BEFORE, minutesBefore)
            }
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            flags or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
