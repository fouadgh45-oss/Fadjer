package com.example

import com.example.data.CalculationMethod
import com.example.data.FajrLogEntity
import com.example.domain.PrayerTimesCalculator
import com.example.domain.StatsCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class FajrDomainTest {

    @Test
    fun makkahPrayerTimesAreOrderedAndReasonable() {
        val tz = TimeZone.getTimeZone("Asia/Riyadh")
        val times = PrayerTimesCalculator.calculateForDate(
            year = 2026,
            monthZeroBased = Calendar.DECEMBER,
            dayOfMonth = 26,
            latitude = 21.4225,
            longitude = 39.8262,
            method = CalculationMethod.UMM_AL_QURA,
            timeZone = tz
        )
        val cal = Calendar.getInstance(tz).apply { timeInMillis = times.fajrMillis }
        val fajrHour = cal.get(Calendar.HOUR_OF_DAY)
        val fajrMin = cal.get(Calendar.MINUTE)
        assertTrue("Fajr hour in Makkah Dec should be 5 AM, was $fajrHour:$fajrMin", fajrHour in 4..6)
        assertTrue(times.fajrMillis < times.sunriseMillis)
        assertTrue(times.sunriseMillis < times.dhuhrMillis)
        assertTrue(times.dhuhrMillis < times.asrMillis)
        assertTrue(times.asrMillis < times.maghribMillis)
        assertTrue(times.maghribMillis < times.ishaMillis)
    }

    @Test
    fun cairoPrayerTimesAreOrderedAndReasonable() {
        val tz = TimeZone.getTimeZone("Africa/Cairo")
        val times = PrayerTimesCalculator.calculateForDate(
            year = 2026,
            monthZeroBased = Calendar.JUNE,
            dayOfMonth = 21,
            latitude = 30.0444,
            longitude = 31.2357,
            method = CalculationMethod.EGYPT,
            timeZone = tz
        )
        val cal = Calendar.getInstance(tz).apply { timeInMillis = times.fajrMillis }
        val fajrHour = cal.get(Calendar.HOUR_OF_DAY)
        assertTrue("Fajr hour in Cairo summer should be 3-4 AM, was $fajrHour", fajrHour in 3..5)
        assertTrue(times.fajrMillis < times.sunriseMillis)
        assertTrue(times.maghribMillis < times.ishaMillis)
    }

    @Test
    fun statsComputesStreakAndUnlocksWeekBadge() {
        val base = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 26, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val logs = (0..6).map { shift ->
            val c = (base.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -shift) }
            FajrLogEntity(
                dateKey = PrayerTimesCalculator.dateKeyOf(c),
                confirmedAtMillis = c.timeInMillis,
                sharedCount = if (shift == 0) 1 else 0
            )
        }
        val stats = StatsCalculator.compute(logs, base.timeInMillis)
        assertEquals(7, stats.totalDays)
        assertEquals(7, stats.currentStreak)
        assertEquals(7, stats.bestStreak)
        assertEquals(7, stats.weeklyCount)
        assertTrue(stats.confirmedToday)
        assertTrue(stats.badges.first { it.id == "week" }.unlocked)
        assertTrue(stats.badges.first { it.id == "share" }.unlocked)
        assertFalse(stats.badges.first { it.id == "month" }.unlocked)
    }
}
