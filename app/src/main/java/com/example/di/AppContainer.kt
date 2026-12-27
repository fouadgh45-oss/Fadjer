package com.example.di

import android.content.Context
import com.example.alarm.FajrAlarmScheduler
import com.example.alarm.SoundPreviewPlayer
import com.example.data.AppDatabase
import com.example.data.FajrRepository
import com.example.data.SettingsDataStore

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: AppDatabase = AppDatabase.getInstance(appContext)
    val repository: FajrRepository = FajrRepository(database.fajrLogDao())
    val settingsStore: SettingsDataStore = SettingsDataStore(appContext)
    val alarmScheduler: FajrAlarmScheduler = FajrAlarmScheduler(appContext)
    val soundPreviewPlayer: SoundPreviewPlayer = SoundPreviewPlayer(appContext)
}
