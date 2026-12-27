package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.fajrDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "fajr_settings"
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val ALARM_ENABLED = booleanPreferencesKey("alarm_enabled")
        val PRE_ALARM_MINUTES = intPreferencesKey("pre_alarm_minutes")
        val REMINDER_DELAY_MINUTES = intPreferencesKey("reminder_delay_minutes")
        val ACTIVE_DAYS = stringSetPreferencesKey("active_days")
        val CALCULATION_METHOD = stringPreferencesKey("calculation_method")
        val ALARM_TONE = stringPreferencesKey("alarm_tone")
        val CUSTOM_RINGTONE_URI = stringPreferencesKey("custom_ringtone_uri")
        val CUSTOM_RINGTONE_TITLE = stringPreferencesKey("custom_ringtone_title")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val CITY_NAME = stringPreferencesKey("city_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
    }

    val settingsFlow: Flow<FajrSettings> = context.fajrDataStore.data.map { prefs ->
        val rawDays = prefs[Keys.ACTIVE_DAYS]
        val activeDays = rawDays?.mapNotNull { it.toIntOrNull() }?.toSet()
            ?.takeIf { it.isNotEmpty() }
            ?: ArabicWeekdays.allDayInts

        val methodName = prefs[Keys.CALCULATION_METHOD]
        val method = CalculationMethod.entries.firstOrNull { it.name == methodName }
            ?: CalculationMethod.UMM_AL_QURA

        val toneName = prefs[Keys.ALARM_TONE]
        val tone = AlarmTone.entries.firstOrNull { it.name == toneName }
            ?: AlarmTone.FAJR_CHIME

        FajrSettings(
            alarmEnabled = prefs[Keys.ALARM_ENABLED] ?: true,
            preAlarmMinutes = prefs[Keys.PRE_ALARM_MINUTES] ?: 15,
            reminderDelayMinutes = prefs[Keys.REMINDER_DELAY_MINUTES] ?: 20,
            activeDays = activeDays,
            calculationMethod = method,
            alarmTone = tone,
            customRingtoneUri = prefs[Keys.CUSTOM_RINGTONE_URI],
            customRingtoneTitle = prefs[Keys.CUSTOM_RINGTONE_TITLE],
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            darkMode = prefs[Keys.DARK_MODE] ?: true,
            cityName = prefs[Keys.CITY_NAME] ?: "مكة المكرمة",
            latitude = prefs[Keys.LATITUDE] ?: 21.4225,
            longitude = prefs[Keys.LONGITUDE] ?: 39.8262
        )
    }

    suspend fun setAlarmEnabled(enabled: Boolean) {
        context.fajrDataStore.edit { it[Keys.ALARM_ENABLED] = enabled }
    }

    suspend fun setPreAlarmMinutes(minutes: Int) {
        context.fajrDataStore.edit { it[Keys.PRE_ALARM_MINUTES] = minutes }
    }

    suspend fun setReminderDelayMinutes(minutes: Int) {
        context.fajrDataStore.edit { it[Keys.REMINDER_DELAY_MINUTES] = minutes }
    }

    suspend fun setActiveDays(days: Set<Int>) {
        val safeDays = days.ifEmpty { ArabicWeekdays.allDayInts }
        context.fajrDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_DAYS] = safeDays.map { it.toString() }.toSet()
        }
    }

    suspend fun setCalculationMethod(method: CalculationMethod) {
        context.fajrDataStore.edit { it[Keys.CALCULATION_METHOD] = method.name }
    }

    suspend fun setAlarmTone(tone: AlarmTone) {
        context.fajrDataStore.edit { it[Keys.ALARM_TONE] = tone.name }
    }

    suspend fun setCustomRingtone(uri: String?, title: String?) {
        context.fajrDataStore.edit { prefs ->
            if (uri != null) {
                prefs[Keys.CUSTOM_RINGTONE_URI] = uri
                prefs[Keys.CUSTOM_RINGTONE_TITLE] = title ?: "نغمة مخصصة"
                prefs[Keys.ALARM_TONE] = AlarmTone.CUSTOM_RINGTONE.name
            } else {
                prefs.remove(Keys.CUSTOM_RINGTONE_URI)
                prefs.remove(Keys.CUSTOM_RINGTONE_TITLE)
            }
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.fajrDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setDarkMode(dark: Boolean) {
        context.fajrDataStore.edit { it[Keys.DARK_MODE] = dark }
    }

    suspend fun setLocation(cityName: String, latitude: Double, longitude: Double) {
        context.fajrDataStore.edit { prefs ->
            prefs[Keys.CITY_NAME] = cityName
            prefs[Keys.LATITUDE] = latitude
            prefs[Keys.LONGITUDE] = longitude
        }
    }
}
