package com.example

import com.example.domain.CycleDate
import com.example.domain.LunarCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CycleDateTest {

    @Test
    fun epochDayRoundTrip_handlesLeapAndCenturyYears() {
        val dates = listOf(
            CycleDate(1970, 1, 1),
            CycleDate(2000, 2, 29),
            CycleDate(2024, 2, 29),
            CycleDate(2026, 12, 31),
            CycleDate(2027, 1, 1)
        )
        dates.forEach { d ->
            assertEquals(d, CycleDate.fromEpochDay(d.toEpochDay()))
        }
    }

    @Test
    fun leapYearRules_matchGregorianCalendar() {
        assertTrue(CycleDate.isLeapYear(2000))
        assertTrue(CycleDate.isLeapYear(2024))
        assertFalse(CycleDate.isLeapYear(1900))
        assertFalse(CycleDate.isLeapYear(2026))
    }

    @Test
    fun plusMonths_clampsEndOfMonthDates() {
        assertEquals(CycleDate(2026, 2, 28), CycleDate(2026, 1, 31).plusMonths(1))
        assertEquals(CycleDate(2024, 2, 29), CycleDate(2024, 1, 31).plusMonths(1))
        assertEquals(CycleDate(2027, 1, 15), CycleDate(2026, 12, 15).plusMonths(1))
        assertEquals(CycleDate(2025, 12, 15), CycleDate(2026, 1, 15).plusMonths(-1))
    }

    @Test
    fun dayOfWeek_matchesKnownDates() {
        // 1970-01-01 was Thursday (4); 2026-12-30 is Wednesday (3)
        assertEquals(4, CycleDate(1970, 1, 1).dayOfWeek())
        assertEquals(3, CycleDate(2026, 12, 30).dayOfWeek())
    }

    @Test
    fun parseIso_validatesFormatAndRange() {
        assertEquals(CycleDate(2026, 12, 21), CycleDate.parseIso("2026-12-21"))
        assertNull(CycleDate.parseIso("2026-02-30"))
        assertNull(CycleDate.parseIso("not-a-date"))
    }

    @Test
    fun lunarCalculator_returnsValidPhaseAndIllumination() {
        val info = LunarCalculator.phaseFor(CycleDate(2026, 12, 30))
        assertNotNull(info.name)
        assertTrue(info.illuminationPercent in 0..100)
        assertTrue(info.ageDays >= 0.0 && info.ageDays < 29.6)
    }
}
