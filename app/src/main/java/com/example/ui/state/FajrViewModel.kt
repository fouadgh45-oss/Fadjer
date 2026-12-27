package com.example.ui.state

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.alarm.FajrAlarmScheduler
import com.example.alarm.NotificationHelper
import com.example.alarm.SoundPreviewPlayer
import com.example.data.AlarmTone
import com.example.data.CalculationMethod
import com.example.data.FajrLogEntity
import com.example.data.FajrRepository
import com.example.data.FajrSettings
import com.example.data.PresetCity
import com.example.data.SettingsDataStore
import com.example.domain.DailyPrayerTimes
import com.example.domain.FajrStats
import com.example.domain.LocationHelper
import com.example.domain.NextFajrInfo
import com.example.domain.PrayerTimesCalculator
import com.example.domain.ShareHelper
import com.example.domain.StatsCalculator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppDestination(val route: String) {
    HOME("home"),
    CHECKIN("checkin"),
    LOG("log"),
    SETTINGS("settings")
}

data class FajrUiState(
    val nowMillis: Long = System.currentTimeMillis(),
    val settings: FajrSettings = FajrSettings(),
    val todayPrayers: DailyPrayerTimes = PrayerTimesCalculator.calculateToday(21.4225, 39.8262, CalculationMethod.UMM_AL_QURA),
    val nextFajr: NextFajrInfo = PrayerTimesCalculator.nextFajr(21.4225, 39.8262, CalculationMethod.UMM_AL_QURA),
    val logs: List<FajrLogEntity> = emptyList(),
    val logsByDate: Map<String, FajrLogEntity> = emptyMap(),
    val stats: FajrStats = FajrStats(),
    val todayPhotoUri: String? = null,
    val exactAlarmAllowed: Boolean = true,
    val isLocating: Boolean = false,
    val statusMessage: String? = null
)

class FajrViewModel(
    private val repository: FajrRepository,
    private val settingsStore: SettingsDataStore,
    private val alarmScheduler: FajrAlarmScheduler,
    private val soundPreviewPlayer: SoundPreviewPlayer
) : ViewModel() {

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    private val _isLocating = MutableStateFlow(false)
    private val _statusMessage = MutableStateFlow<String?>(null)
    private val _exactAlarmAllowed = MutableStateFlow(alarmScheduler.canScheduleExactAlarms())

    private val _currentTab = MutableStateFlow(AppDestination.HOME)
    val currentTab: StateFlow<AppDestination> = _currentTab.asStateFlow()

    val uiState: StateFlow<FajrUiState> = combine(
        _nowMillis,
        settingsStore.settingsFlow,
        repository.allLogs,
        _isLocating,
        _statusMessage
    ) { now, settings, logs, locating, message ->
        val today = PrayerTimesCalculator.calculateToday(
            latitude = settings.latitude,
            longitude = settings.longitude,
            method = settings.calculationMethod,
            nowMillis = now
        )
        val next = PrayerTimesCalculator.nextFajr(
            latitude = settings.latitude,
            longitude = settings.longitude,
            method = settings.calculationMethod,
            nowMillis = now
        )
        val stats = StatsCalculator.compute(logs, now)
        val map = logs.associateBy { it.dateKey }
        val todayKey = PrayerTimesCalculator.todayDateKey()

        FajrUiState(
            nowMillis = now,
            settings = settings,
            todayPrayers = today,
            nextFajr = next,
            logs = logs,
            logsByDate = map,
            stats = stats,
            todayPhotoUri = map[todayKey]?.photoUri,
            exactAlarmAllowed = _exactAlarmAllowed.value,
            isLocating = locating,
            statusMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FajrUiState()
    )

    init {
        // Tick every second so live clock & countdown to Fajr stay accurate.
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _nowMillis.value = System.currentTimeMillis()
            }
        }
        // Keep alarms synced with persisted settings on startup and changes.
        viewModelScope.launch {
            settingsStore.settingsFlow.collect { settings ->
                _exactAlarmAllowed.value = alarmScheduler.canScheduleExactAlarms()
                alarmScheduler.rescheduleAll(settings)
            }
        }
    }

    fun navigateTo(destination: AppDestination) {
        _currentTab.value = destination
    }

    fun refreshExactAlarmStatus() {
        _exactAlarmAllowed.value = alarmScheduler.canScheduleExactAlarms()
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun toggleAlarm() {
        viewModelScope.launch {
            val next = !uiState.value.settings.alarmEnabled
            settingsStore.setAlarmEnabled(next)
            _statusMessage.value = if (next) {
                "تم تفعيل منبه صلاة الفجر بنجاح 🌙"
            } else {
                "تم إيقاف منبه صلاة الفجر"
            }
        }
    }

    fun confirmFajrToday() {
        viewModelScope.launch {
            val key = PrayerTimesCalculator.todayDateKey()
            repository.confirmFajr(key)
            _statusMessage.value = "الحمد لله! تم توثيق قيامك لصلاة الفجر اليوم — تقبّل الله منك"
        }
    }

    fun toggleDateLog(dateKey: String) {
        viewModelScope.launch {
            val exists = uiState.value.logsByDate.containsKey(dateKey)
            if (exists) {
                repository.removeLog(dateKey)
            } else {
                repository.confirmFajr(dateKey)
            }
        }
    }

    fun saveTodayPhoto(uri: Uri) {
        viewModelScope.launch {
            val key = PrayerTimesCalculator.todayDateKey()
            repository.savePhotoForDate(key, uri.toString())
            _statusMessage.value = "تم حفظ صورة الفجر المباركة 📸"
        }
    }

    fun recordShareToday() {
        viewModelScope.launch {
            val key = PrayerTimesCalculator.todayDateKey()
            repository.recordShareForDate(key)
        }
    }

    fun setCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch {
            settingsStore.setCalculationMethod(method)
            _statusMessage.value = "تم تحديث طريقة الحساب إلى ${method.titleAr}"
        }
    }

    fun setPreAlarmMinutes(minutes: Int) {
        viewModelScope.launch {
            settingsStore.setPreAlarmMinutes(minutes)
        }
    }

    fun setReminderDelayMinutes(minutes: Int) {
        viewModelScope.launch {
            settingsStore.setReminderDelayMinutes(minutes)
        }
    }

    fun toggleWeekday(calendarDay: Int) {
        viewModelScope.launch {
            val current = uiState.value.settings.activeDays
            val next = if (calendarDay in current) {
                if (current.size > 1) current - calendarDay else current
            } else {
                current + calendarDay
            }
            settingsStore.setActiveDays(next)
        }
    }

    fun selectAllWeekdays() {
        viewModelScope.launch {
            settingsStore.setActiveDays(com.example.data.ArabicWeekdays.allDayInts)
        }
    }

    fun setAlarmTone(tone: AlarmTone) {
        viewModelScope.launch {
            settingsStore.setAlarmTone(tone)
        }
    }

    fun setCustomRingtone(uri: String?, title: String?) {
        viewModelScope.launch {
            settingsStore.setCustomRingtone(uri, title)
            _statusMessage.value = "تم اختيار النغمة المخصصة"
        }
    }

    fun previewAlarmSound() {
        soundPreviewPlayer.playPreview(uiState.value.settings)
    }

    fun stopSoundPreview() {
        soundPreviewPlayer.stop()
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setNotificationsEnabled(enabled)
        }
    }

    fun setDarkMode(dark: Boolean) {
        viewModelScope.launch {
            settingsStore.setDarkMode(dark)
        }
    }

    fun selectPresetCity(city: PresetCity) {
        viewModelScope.launch {
            settingsStore.setLocation(city.nameAr, city.latitude, city.longitude)
            _statusMessage.value = "تم ضبط الموقع على ${city.nameAr}"
        }
    }

    fun detectLocation(context: Context) {
        viewModelScope.launch {
            _isLocating.value = true
            val result = LocationHelper.fetchCurrentLocation(context)
            result.onSuccess { resolved ->
                settingsStore.setLocation(
                    resolved.cityName,
                    resolved.latitude,
                    resolved.longitude
                )
                _statusMessage.value = "تم تحديث موقعك: ${resolved.cityName}"
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "تعذّر تحديد الموقع الحالي"
            }
            _isLocating.value = false
        }
    }

    fun sendPreviewCheckInNotification(context: Context) {
        NotificationHelper.showCheckInReminderNotification(context)
        _statusMessage.value = "تم إرسال إشعار معاينة لتوثيق الفجر 🌙"
    }

    fun shareToday(context: Context, preferWhatsApp: Boolean) {
        val state = uiState.value
        val photoUri = state.todayPhotoUri?.let { Uri.parse(it) }
        val caption = ShareHelper.buildShareCaption(
            streak = state.stats.currentStreak,
            quote = state.stats.encouragingQuote
        )
        recordShareToday()
        try {
            ShareHelper.shareFajr(
                context = context,
                photoUri = photoUri,
                caption = caption,
                preferWhatsApp = preferWhatsApp
            )
        } catch (_: Exception) {
            _statusMessage.value = "تعذّر فتح قائمة المشاركة على هذا الجهاز"
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundPreviewPlayer.stop()
    }

    class Factory(
        private val repository: FajrRepository,
        private val settingsStore: SettingsDataStore,
        private val alarmScheduler: FajrAlarmScheduler,
        private val soundPreviewPlayer: SoundPreviewPlayer
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FajrViewModel(repository, settingsStore, alarmScheduler, soundPreviewPlayer) as T
        }
    }
}
