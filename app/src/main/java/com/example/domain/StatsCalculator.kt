package com.example.domain

import com.example.data.FajrLogEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class FajrBadge(
    val id: String,
    val title: String,
    val description: String,
    val current: Int,
    val target: Int,
    val unlocked: Boolean
)

data class FajrStats(
    val totalDays: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val weeklyCount: Int = 0,
    val monthlyCount: Int = 0,
    val daysInCurrentMonth: Int = 30,
    val sharesCount: Int = 0,
    val confirmedToday: Boolean = false,
    val encouragingQuote: String = "الفجر حياة للقلب",
    val badges: List<FajrBadge> = emptyList()
)

object StatsCalculator {

    val encouragingQuotes = listOf(
        "بدأ يومك بأعظم بداية",
        "الفجر حياة للقلب",
        "استمر، فكل فجر فرصة جديدة",
        "من صلّى الصبح فهو في ذمّة الله",
        "ركعتا الفجر خير من الدنيا وما فيها",
        "بارك الله لك في بكورك وخطاك"
    )

    private fun parseDateKey(key: String): Calendar? {
        return try {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = fmt.parse(key) ?: return null
            Calendar.getInstance().apply {
                time = date
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        } catch (_: Exception) {
            null
        }
    }

    fun compute(
        logs: List<FajrLogEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): FajrStats {
        val nowCal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayKey = PrayerTimesCalculator.dateKeyOf(nowCal)
        val keys = logs.map { it.dateKey }.toSet()
        val confirmedToday = todayKey in keys

        // Current streak (counting backward from today, or from yesterday if not yet logged today)
        var currentStreak = 0
        val cursor = nowCal.clone() as Calendar
        if (!confirmedToday) {
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        }
        while (PrayerTimesCalculator.dateKeyOf(cursor) in keys) {
            currentStreak++
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        }

        // Best streak
        val sortedDates = keys.mapNotNull { parseDateKey(it) }.sortedBy { it.timeInMillis }
        var bestStreak = 0
        var run = 0
        var prev: Calendar? = null
        for (d in sortedDates) {
            if (prev == null) {
                run = 1
            } else {
                val diffDays = kotlin.math.round((d.timeInMillis - prev.timeInMillis) / 86_400_000.0).toInt()
                run = if (diffDays == 1) run + 1 else if (diffDays == 0) run else 1
            }
            if (run > bestStreak) bestStreak = run
            prev = d
        }

        // Weekly count (last 7 calendar days including today)
        var weeklyCount = 0
        val wCal = nowCal.clone() as Calendar
        repeat(7) {
            if (PrayerTimesCalculator.dateKeyOf(wCal) in keys) weeklyCount++
            wCal.add(Calendar.DAY_OF_YEAR, -1)
        }

        // Monthly count (current calendar month)
        val monthPrefix = String.format(
            Locale.US,
            "%04d-%02d-",
            nowCal.get(Calendar.YEAR),
            nowCal.get(Calendar.MONTH) + 1
        )
        val monthlyCount = keys.count { it.startsWith(monthPrefix) }
        val daysInMonth = nowCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val sharesCount = logs.sumOf { it.sharedCount }

        val quote = when {
            currentStreak >= 30 -> "ما شاء الله! شهر كامل من النور والثبات، حفظك الله وزادك توفيقًا"
            currentStreak >= 7 -> "أسبوع مبارك من المحافظة! ${encouragingQuotes[0]}"
            confirmedToday -> encouragingQuotes[(nowCal.get(Calendar.DAY_OF_YEAR)) % encouragingQuotes.size]
            else -> encouragingQuotes[(nowCal.get(Calendar.DAY_OF_YEAR) + 2) % encouragingQuotes.size]
        }

        val badges = listOf(
            FajrBadge(
                id = "first",
                title = "أول فجر مبارك",
                description = "توثيق أول استيقاظ لك لصلاة الفجر",
                current = keys.size.coerceAtMost(1),
                target = 1,
                unlocked = keys.isNotEmpty()
            ),
            FajrBadge(
                id = "week",
                title = "أسبوع من صلاة الفجر",
                description = "7 أيام متتالية من المحافظة على الفجر",
                current = bestStreak.coerceAtMost(7),
                target = 7,
                unlocked = bestStreak >= 7
            ),
            FajrBadge(
                id = "month",
                title = "30 يومًا من الالتزام",
                description = "توثيق 30 يومًا من الاستيقاظ لصلاة الفجر",
                current = keys.size.coerceAtMost(30),
                target = 30,
                unlocked = keys.size >= 30
            ),
            FajrBadge(
                id = "share",
                title = "صُحبة الخير",
                description = "مشاركة صورة فجر لتشجيع الأصدقاء",
                current = sharesCount.coerceAtMost(1),
                target = 1,
                unlocked = sharesCount >= 1
            )
        )

        return FajrStats(
            totalDays = keys.size,
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            weeklyCount = weeklyCount,
            monthlyCount = monthlyCount,
            daysInCurrentMonth = daysInMonth,
            sharesCount = sharesCount,
            confirmedToday = confirmedToday,
            encouragingQuote = quote,
            badges = badges
        )
    }
}
