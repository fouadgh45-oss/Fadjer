package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.SettingsDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FajrAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val action = intent.action ?: ""
        val minutesBefore = intent.getIntExtra(FajrAlarmScheduler.EXTRA_MINUTES_BEFORE, 15)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = SettingsDataStore(context.applicationContext).settingsFlow.first()
                if (settings.notificationsEnabled) {
                    when (action) {
                        FajrAlarmScheduler.ACTION_FAJR_ALARM ->
                            NotificationHelper.showFajrAlarmNotification(context, settings)
                        FajrAlarmScheduler.ACTION_PRE_ALARM ->
                            NotificationHelper.showPreAlarmNotification(context, settings, minutesBefore)
                        FajrAlarmScheduler.ACTION_CHECKIN_REMINDER ->
                            NotificationHelper.showCheckInReminderNotification(context)
                    }
                }
                // Always schedule the next active day's alarms after firing.
                FajrAlarmScheduler(context.applicationContext).rescheduleAll(settings)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
