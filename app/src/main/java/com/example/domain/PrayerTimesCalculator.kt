package com.example.domain

import com.example.data.CalculationMethod
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class DailyPrayerTimes(
    val dateKey: String,
    val fajrMillis: Long,
    val sunriseMillis: Long,
    val dhuhrMillis: Long,
    val asrMillis: Long,
    val maghribMillis: Long,
    val ishaMillis: Long
)

data class NextFajrInfo(
    val fajrMillis: Long,
    val isTomorrow: Boolean,
    val dateKey: String,
    val remainingMillis: Long,
    val progressToFajr: Float
)

object PrayerTimesCalculator {

    private val isoFormatThread = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat {
            return SimpleDateFormat("yyyy-MM-dd", Locale.US)
        }
    }

    fun dateKeyOf(calendar: Calendar): String {
        val fmt = isoFormatThread.get() ?: SimpleDateFormat("yyyy-MM-dd", Locale.US)
        fmt.timeZone = calendar.timeZone
        return fmt.format(calendar.time)
    }

    fun todayDateKey(): String = dateKeyOf(Calendar.getInstance())

    fun calculateForDate(
        year: Int,
        monthZeroBased: Int,
        dayOfMonth: Int,
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        timeZone: TimeZone = TimeZone.getDefault()
    ): DailyPrayerTimes {
        val cal = Calendar.getInstance(timeZone).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tzOffsetHours = timeZone.getOffset(cal.timeInMillis) / 3_600_000.0
        val jd = julianDate(year, monthZeroBased + 1, dayOfMonth) - longitude / (15.0 * 24.0)

        // Initial approximations (in fractional days)
        var tFajr = 5.0 / 24.0
        var tSunrise = 6.0 / 24.0
        var tDhuhr = 12.0 / 24.0
        var tAsr = 13.0 / 24.0
        var tSunset = 18.0 / 24.0
        var tIsha = 18.0 / 24.0

        // One refinement pass for sub-minute accuracy
        repeat(2) {
            tFajr = sunAngleTime(jd + tFajr, method.fajrAngle, latitude, counterClockWise = true) / 24.0
            tSunrise = sunAngleTime(jd + tSunrise, 0.833, latitude, counterClockWise = true) / 24.0
            tDhuhr = midDay(jd + tDhuhr) / 24.0
            tAsr = asrTime(jd + tAsr, shadowFactor = 1.0, latitude = latitude) / 24.0
            tSunset = sunAngleTime(jd + tSunset, 0.833, latitude, counterClockWise = false) / 24.0
            tIsha = if (method.ishaIntervalMinutes != null) {
                tSunset + (method.ishaIntervalMinutes / 60.0) / 24.0
            } else {
                sunAngleTime(jd + tIsha, method.ishaAngle, latitude, counterClockWise = false) / 24.0
            }
        }

        val shift = tzOffsetHours - longitude / 15.0
        fun toMillis(dayFraction: Double): Long {
            val hours = fixHour(dayFraction * 24.0 + shift)
            val totalMinutes = kotlin.math.round(hours * 60.0).toInt()
            val hh = (totalMinutes / 60) % 24
            val mm = totalMinutes % 60
            return Calendar.getInstance(timeZone).apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, monthZeroBased)
                set(Calendar.DAY_OF_MONTH, dayOfMonth)
                set(Calendar.HOUR_OF_DAY, hh)
                set(Calendar.MINUTE, mm)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }

        val dateKey = String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroBased + 1, dayOfMonth)
        return DailyPrayerTimes(
            dateKey = dateKey,
            fajrMillis = toMillis(tFajr),
            sunriseMillis = toMillis(tSunrise),
            dhuhrMillis = toMillis(tDhuhr),
            asrMillis = toMillis(tAsr),
            maghribMillis = toMillis(tSunset),
            ishaMillis = toMillis(tIsha)
        )
    }

    fun calculateToday(
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        nowMillis: Long = System.currentTimeMillis()
    ): DailyPrayerTimes {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return calculateForDate(
            year = cal.get(Calendar.YEAR),
            monthZeroBased = cal.get(Calendar.MONTH),
            dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
            latitude = latitude,
            longitude = longitude,
            method = method,
            timeZone = cal.timeZone
        )
    }

    fun nextFajr(
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        nowMillis: Long = System.currentTimeMillis()
    ): NextFajrInfo {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val today = calculateForDate(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH),
            latitude,
            longitude,
            method,
            cal.timeZone
        )
        return if (nowMillis < today.fajrMillis) {
            val prevCal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, -1)
            }
            val yesterday = calculateForDate(
                prevCal.get(Calendar.YEAR),
                prevCal.get(Calendar.MONTH),
                prevCal.get(Calendar.DAY_OF_MONTH),
                latitude,
                longitude,
                method,
                prevCal.timeZone
            )
            val span = (today.fajrMillis - yesterday.fajrMillis).coerceAtLeast(1L)
            val elapsed = (nowMillis - yesterday.fajrMillis).coerceIn(0L, span)
            NextFajrInfo(
                fajrMillis = today.fajrMillis,
                isTomorrow = false,
                dateKey = today.dateKey,
                remainingMillis = today.fajrMillis - nowMillis,
                progressToFajr = elapsed.toFloat() / span.toFloat()
            )
        } else {
            val nextCal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, 1)
            }
            val tomorrow = calculateForDate(
                nextCal.get(Calendar.YEAR),
                nextCal.get(Calendar.MONTH),
                nextCal.get(Calendar.DAY_OF_MONTH),
                latitude,
                longitude,
                method,
                nextCal.timeZone
            )
            val span = (tomorrow.fajrMillis - today.fajrMillis).coerceAtLeast(1L)
            val elapsed = (nowMillis - today.fajrMillis).coerceIn(0L, span)
            NextFajrInfo(
                fajrMillis = tomorrow.fajrMillis,
                isTomorrow = true,
                dateKey = tomorrow.dateKey,
                remainingMillis = tomorrow.fajrMillis - nowMillis,
                progressToFajr = elapsed.toFloat() / span.toFloat()
            )
        }
    }

    /** Returns the next active Fajr alarm timestamp honoring the user's selected weekday mask. */
    fun nextScheduledFajrMillis(
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        activeDays: Set<Int>,
        offsetMinutes: Int = 0,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {
        if (activeDays.isEmpty()) return null
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        for (dayShift in 0..7) {
            val candidate = (cal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, dayShift)
            }
            val dow = candidate.get(Calendar.DAY_OF_WEEK)
            if (dow !in activeDays) continue
            val times = calculateForDate(
                candidate.get(Calendar.YEAR),
                candidate.get(Calendar.MONTH),
                candidate.get(Calendar.DAY_OF_MONTH),
                latitude,
                longitude,
                method,
                candidate.timeZone
            )
            val trigger = times.fajrMillis + offsetMinutes * 60_000L
            if (trigger > nowMillis + 15_000L) {
                return trigger
            }
        }
        return null
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2.0 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        val eqT = q / 15.0 - fixHour(ra)
        return decl to eqT
    }

    private fun midDay(jd: Double): Double {
        val (_, eqT) = sunPosition(jd)
        return fixHour(12.0 - eqT)
    }

    private fun sunAngleTime(
        jd: Double,
        angle: Double,
        latitude: Double,
        counterClockWise: Boolean
    ): Double {
        val (decl, _) = sunPosition(jd)
        val noon = midDay(jd)
        val num = -sinDeg(angle) - sinDeg(decl) * sinDeg(latitude)
        val den = cosDeg(decl) * cosDeg(latitude)
        val cosH = (num / den).coerceIn(-0.9999, 0.9999)
        val t = acosDeg(cosH) / 15.0
        return noon + if (counterClockWise) -t else t
    }

    private fun asrTime(jd: Double, shadowFactor: Double, latitude: Double): Double {
        val (decl, _) = sunPosition(jd)
        val angle = -arccotDeg(shadowFactor + tanDeg(abs(latitude - decl)))
        return sunAngleTime(jd, angle, latitude, counterClockWise = false)
    }

    private fun sinDeg(d: Double) = sin(d * PI / 180.0)
    private fun cosDeg(d: Double) = cos(d * PI / 180.0)
    private fun tanDeg(d: Double) = tan(d * PI / 180.0)
    private fun asinDeg(x: Double) = asin(x) * 180.0 / PI
    private fun acosDeg(x: Double) = acos(x) * 180.0 / PI
    private fun atan2Deg(y: Double, x: Double) = atan2(y, x) * 180.0 / PI
    private fun arccotDeg(x: Double) = atan(1.0 / x) * 180.0 / PI
    private fun fixAngle(a: Double): Double {
        val r = a - 360.0 * floor(a / 360.0)
        return if (r < 0) r + 360.0 else r
    }

    private fun fixHour(h: Double): Double {
        val r = h - 24.0 * floor(h / 24.0)
        return if (r < 0) r + 24.0 else r
    }
}
