package com.example.domain

import androidx.compose.runtime.Immutable
import java.util.Calendar
import java.util.Locale

/**
 * Pure-Kotlin Gregorian calendar date compatible with API 24+ and JVM unit tests.
 * Uses Howard Hinnant's civil-from-days / days-from-civil algorithms for exact day math.
 */
@Immutable
data class CycleDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) : Comparable<CycleDate> {

    init {
        require(month in 1..12) { "Invalid month: $month" }
        require(day in 1..daysInMonth(year, month)) { "Invalid day $day for $year-$month" }
    }

    fun toEpochDay(): Long {
        val y = year.toLong() - if (month <= 2) 1L else 0L
        val era = (if (y >= 0) y else y - 399) / 400
        val yoe = y - era * 400
        val mp = month + if (month > 2) -3 else 9
        val doy = (153 * mp + 2) / 5 + day - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }

    fun plusDays(days: Int): CycleDate = fromEpochDay(toEpochDay() + days.toLong())

    fun minusDays(days: Int): CycleDate = plusDays(-days)

    fun daysUntil(other: CycleDate): Int = (other.toEpochDay() - this.toEpochDay()).toInt()

    /** Returns 1 for Monday .. 7 for Sunday. */
    fun dayOfWeek(): Int {
        val d = toEpochDay()
        // 1970-01-01 (epochDay 0) was Thursday (4)
        val mod = ((d + 3L) % 7L + 7L) % 7L // 0 = Mon .. 6 = Sun
        return mod.toInt() + 1
    }

    fun firstOfMonth(): CycleDate = CycleDate(year, month, 1)

    fun lengthOfMonth(): Int = daysInMonth(year, month)

    fun plusMonths(months: Int): CycleDate {
        val total = (year * 12 + (month - 1)) + months
        val newYear = Math.floorDiv(total, 12)
        val newMonth = Math.floorMod(total, 12) + 1
        val maxDay = daysInMonth(newYear, newMonth)
        return CycleDate(newYear, newMonth, minOf(day, maxDay))
    }

    fun toIso(): String = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    fun formatMonthDay(): String = "${MONTH_SHORT[month - 1]} $day"

    fun formatShort(): String = "${MONTH_SHORT[month - 1]} $day, $year"

    fun formatMonthYear(): String = "${MONTH_FULL[month - 1]} $year"

    fun formatDayOfWeekFull(): String = DAY_FULL[dayOfWeek() - 1]

    fun formatFull(): String = "${DAY_FULL[dayOfWeek() - 1]}, ${MONTH_FULL[month - 1]} $day"

    override fun compareTo(other: CycleDate): Int {
        return toEpochDay().compareTo(other.toEpochDay())
    }

    companion object {
        private val MONTH_SHORT = arrayOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )
        private val MONTH_FULL = arrayOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )
        private val DAY_FULL = arrayOf(
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
        )

        fun today(): CycleDate {
            val cal = Calendar.getInstance()
            return CycleDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun fromEpochDay(epochDay: Long): CycleDate {
            val z = epochDay + 719468
            val era = (if (z >= 0) z else z - 146096) / 146097
            val doe = z - era * 146097
            val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
            val y = yoe + era * 400
            val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
            val mp = (5 * doy + 2) / 153
            val d = doy - (153 * mp + 2) / 5 + 1
            val m = mp + if (mp < 10) 3 else -9
            val finalYear = y + if (m <= 2) 1 else 0
            return CycleDate(finalYear.toInt(), m.toInt(), d.toInt())
        }

        fun parseIso(iso: String): CycleDate? {
            val parts = iso.trim().split("-")
            if (parts.size != 3) return null
            return runCatching {
                CycleDate(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
            }.getOrNull()
        }

        fun isLeapYear(year: Int): Boolean =
            (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

        fun daysInMonth(year: Int, month: Int): Int = when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeapYear(year)) 29 else 28
            else -> 30
        }
    }
}
