package com.example.data

import java.util.Calendar

enum class CalculationMethod(
    val titleAr: String,
    val subtitleAr: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaIntervalMinutes: Int? = null
) {
    UMM_AL_QURA(
        titleAr = "أم القرى",
        subtitleAr = "مكة المكرمة والخليج العربي",
        fajrAngle = 18.5,
        ishaAngle = 0.0,
        ishaIntervalMinutes = 90
    ),
    MWL(
        titleAr = "رابطة العالم الإسلامي",
        subtitleAr = "عالمية — أوروبا وأغلب الدول",
        fajrAngle = 18.0,
        ishaAngle = 17.0
    ),
    EGYPT(
        titleAr = "الهيئة المصرية العامة",
        subtitleAr = "مصر وشمال أفريقيا والشام",
        fajrAngle = 19.5,
        ishaAngle = 17.5
    ),
    KARACHI(
        titleAr = "جامعة العلوم الإسلامية بكراتشي",
        subtitleAr = "جنوب آسيا وبعض الدول الإسلامية",
        fajrAngle = 18.0,
        ishaAngle = 18.0
    ),
    ISNA(
        titleAr = "الجمعية الإسلامية لأمريكا الشمالية",
        subtitleAr = "أمريكا وكندا",
        fajrAngle = 15.0,
        ishaAngle = 15.0
    )
}

enum class AlarmTone(
    val titleAr: String,
    val subtitleAr: String
) {
    FAJR_CHIME(
        titleAr = "نغمة الفجر الهادئة",
        subtitleAr = "نغمة مدمجة دافئة لإيقاظ لطيف"
    ),
    SYSTEM_ALARM(
        titleAr = "صوت المنبه الافتراضي",
        subtitleAr = "نغمة المنبه الأساسية في جهازك"
    ),
    CUSTOM_RINGTONE(
        titleAr = "أذان أو نغمة مخصصة",
        subtitleAr = "اختر ملف أذان أو نغمة من جهازك"
    ),
    VIBRATE_ONLY(
        titleAr = "اهتزاز فقط",
        subtitleAr = "بدون صوت — تنبيه صامت بالاهتزاز"
    )
}

data class PresetCity(
    val nameAr: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double
)

object PresetCities {
    val all: List<PresetCity> = listOf(
        PresetCity("مكة المكرمة", "السعودية", 21.4225, 39.8262),
        PresetCity("المدينة المنورة", "السعودية", 24.4672, 39.6111),
        PresetCity("الرياض", "السعودية", 24.7136, 46.6753),
        PresetCity("جدة", "السعودية", 21.4858, 39.1925),
        PresetCity("القاهرة", "مصر", 30.0444, 31.2357),
        PresetCity("الدار البيضاء", "المغرب", 33.5731, -7.5898),
        PresetCity("عمّان", "الأردن", 31.9454, 35.9284),
        PresetCity("القدس", "فلسطين", 31.7683, 35.2137),
        PresetCity("دبي", "الإمارات", 25.2048, 55.2708),
        PresetCity("الدوحة", "قطر", 25.2854, 51.5310),
        PresetCity("الكويت", "الكويت", 29.3759, 47.9774),
        PresetCity("بغداد", "العراق", 33.3152, 44.3661),
        PresetCity("تونس", "تونس", 36.8065, 10.1815),
        PresetCity("الجزائر", "الجزائر", 36.7538, 3.0588),
        PresetCity("إسطنبول", "تركيا", 41.0082, 28.9784),
        PresetCity("لندن", "المملكة المتحدة", 51.5072, -0.1276),
        PresetCity("باريس", "فرنسا", 48.8566, 2.3522)
    )
}

/** Standard Calendar.DAY_OF_WEEK values (1=Sun..7=Sat) ordered for Arabic weeks (Sat..Fri). */
data class WeekdayOption(val calendarDay: Int, val shortLabel: String, val fullLabel: String)

object ArabicWeekdays {
    val ordered: List<WeekdayOption> = listOf(
        WeekdayOption(Calendar.SATURDAY, "س", "السبت"),
        WeekdayOption(Calendar.SUNDAY, "ح", "الأحد"),
        WeekdayOption(Calendar.MONDAY, "ن", "الاثنين"),
        WeekdayOption(Calendar.TUESDAY, "ث", "الثلاثاء"),
        WeekdayOption(Calendar.WEDNESDAY, "ر", "الأربعاء"),
        WeekdayOption(Calendar.THURSDAY, "خ", "الخميس"),
        WeekdayOption(Calendar.FRIDAY, "ج", "الجمعة")
    )
    val allDayInts: Set<Int> = ordered.map { it.calendarDay }.toSet()
}

data class FajrSettings(
    val alarmEnabled: Boolean = true,
    val preAlarmMinutes: Int = 15, // 0, 10, 15, 30
    val reminderDelayMinutes: Int = 20, // 10, 15, 20, 30, 45
    val activeDays: Set<Int> = ArabicWeekdays.allDayInts,
    val calculationMethod: CalculationMethod = CalculationMethod.UMM_AL_QURA,
    val alarmTone: AlarmTone = AlarmTone.FAJR_CHIME,
    val customRingtoneUri: String? = null,
    val customRingtoneTitle: String? = null,
    val notificationsEnabled: Boolean = true,
    val darkMode: Boolean = true,
    val cityName: String = "مكة المكرمة",
    val latitude: Double = 21.4225,
    val longitude: Double = 39.8262
)
