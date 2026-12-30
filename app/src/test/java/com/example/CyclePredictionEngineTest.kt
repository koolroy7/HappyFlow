package com.example

import com.example.domain.CycleConfig
import com.example.domain.CycleDate
import com.example.domain.CyclePredictionEngine
import com.example.domain.DailyLog
import com.example.domain.FlowLevel
import com.example.domain.CyclePhase
import com.example.domain.MoodTag
import com.example.domain.RegularityStatus
import com.example.domain.SymptomTag
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CyclePredictionEngineTest {

    private fun periodLogs(start: CycleDate, durationDays: Int): List<DailyLog> {
        return (0 until durationDays).map { i ->
            DailyLog(date = start.plusDays(i), flow = FlowLevel.MEDIUM)
        }
    }

    @Test
    fun emptyLogs_usesDefaultFallback() {
        val today = CycleDate(2026, 12, 20)
        val result = CyclePredictionEngine.analyze(
            logs = emptyList(),
            config = CycleConfig(defaultCycleLength = 29, defaultPeriodLength = 4, lutealPhaseLength = 14),
            today = today
        )
        assertEquals(29, result.stats.predictedCycleLength)
        assertEquals(4, result.stats.predictedPeriodLength)
        assertTrue(result.stats.usedDefaultCycleFallback)
        assertEquals(RegularityStatus.CALIBRATING, result.stats.regularity)
    }

    @Test
    fun regularCycles_calculatesMeanDurationAndFertileWindow() {
        // Cycles of 28, 28, 29, 28 days; each period 5 days
        val s1 = CycleDate(2026, 8, 1)
        val s2 = s1.plusDays(28)
        val s3 = s2.plusDays(28)
        val s4 = s3.plusDays(29)
        val s5 = s4.plusDays(28)
        val logs = periodLogs(s1, 5) + periodLogs(s2, 5) + periodLogs(s3, 5) +
            periodLogs(s4, 5) + periodLogs(s5, 5)

        val today = s5.plusDays(10)
        val result = CyclePredictionEngine.analyze(logs, CycleConfig(lutealPhaseLength = 14), today)

        assertEquals(4, result.stats.totalCyclesLogged)
        assertEquals(4, result.stats.validCyclesUsed)
        assertEquals(0, result.stats.outliersExcluded)
        assertEquals(28, result.stats.predictedCycleLength)
        assertEquals(5, result.stats.predictedPeriodLength)
        assertEquals(RegularityStatus.VERY_REGULAR, result.stats.regularity)
        assertEquals(s5.plusDays(28), result.nextPredictedCycle?.startDate)
        assertEquals(s5.plusDays(13), result.currentOvulationDate)
        assertEquals(s5.plusDays(8), result.currentFertileStart)
        assertEquals(s5.plusDays(14), result.currentFertileEnd)
        assertEquals(6, result.upcomingCycles.size)
    }

    @Test
    fun outlierCycle_isExcludedFromWeightedPrediction() {
        // 4 regular cycles of 28, 29, 28, 28 and 1 anomalous 47-day cycle (stress/travel)
        val s1 = CycleDate(2026, 5, 1)
        val s2 = s1.plusDays(28)
        val s3 = s2.plusDays(29)
        val s4 = s3.plusDays(47) // statistical outlier
        val s5 = s4.plusDays(28)
        val s6 = s5.plusDays(28)
        val logs = periodLogs(s1, 4) + periodLogs(s2, 4) + periodLogs(s3, 4) +
            periodLogs(s4, 4) + periodLogs(s5, 4) + periodLogs(s6, 4)

        val result = CyclePredictionEngine.analyze(logs, CycleConfig(), s6.plusDays(6))

        assertEquals(5, result.stats.totalCyclesLogged)
        assertEquals(1, result.stats.outliersExcluded)
        assertEquals(4, result.stats.validCyclesUsed)
        assertEquals(28, result.stats.predictedCycleLength)
        assertNotNull(result.stats.cycleStdDev)
        assertTrue((result.stats.cycleStdDev ?: 99.0) < 1.0)
    }

    @Test
    fun midPeriodPauseOfOneDay_keepsSingleEpisode() {
        val logs = listOf(
            DailyLog(CycleDate(2026, 10, 1), flow = FlowLevel.MEDIUM),
            DailyLog(CycleDate(2026, 10, 2), flow = FlowLevel.HEAVY),
            // 1 day gap on Oct 3
            DailyLog(CycleDate(2026, 10, 4), flow = FlowLevel.LIGHT),
            DailyLog(CycleDate(2026, 10, 5), flow = FlowLevel.LIGHT)
        )
        val episodes = CyclePredictionEngine.extractPeriodEpisodes(logs, CycleDate(2026, 10, 15))
        assertEquals(1, episodes.size)
        assertEquals(5, episodes.first().durationDays)
    }

    @Test
    fun recencyWeighting_adaptsTowardNewerCycles() {
        // Older cycles 26, 26; newer cycles 30, 30 -> weighted average shifts above 28.0
        val s1 = CycleDate(2026, 6, 1)
        val s2 = s1.plusDays(26)
        val s3 = s2.plusDays(26)
        val s4 = s3.plusDays(30)
        val s5 = s4.plusDays(30)
        val logs = periodLogs(s1, 5) + periodLogs(s2, 5) + periodLogs(s3, 5) +
            periodLogs(s4, 5) + periodLogs(s5, 5)

        val result = CyclePredictionEngine.analyze(logs, CycleConfig(), s5.plusDays(3))
        val simpleMean = result.stats.simpleMeanCycleLength ?: 0.0
        val weighted = result.stats.weightedCycleLength ?: 0.0
        assertEquals(28.0, simpleMean, 0.01)
        assertTrue("Expected weighted ($weighted) > simple mean ($simpleMean)", weighted > simpleMean)
    }

    @Test
    fun shortCycle_clampsOvulationAfterPeriodEnds() {
        val start = CycleDate(2026, 12, 1)
        val logs = periodLogs(start, 6)
        val config = CycleConfig(defaultCycleLength = 21, defaultPeriodLength = 6, lutealPhaseLength = 16)
        val result = CyclePredictionEngine.analyze(logs, config, start.plusDays(6))

        val ovDate = result.currentOvulationDate
        val fertileStart = result.currentFertileStart
        assertNotNull(ovDate)
        assertNotNull(fertileStart)
        // Period ends on day 6 (Dec 6); ovulation & fertile window must not overlap Dec 1..6
        assertTrue(ovDate!! > start.plusDays(5))
        assertTrue(fertileStart!! > start.plusDays(5))
        assertEquals(CyclePhase.OVULATION, result.currentPhase)
    }

    @Test
    fun latePeriod_reportsPositiveLateDays() {
        val start = CycleDate(2026, 11, 1)
        val logs = periodLogs(start, 5)
        val today = start.plusDays(33) // 5 days past 28-day predicted start
        val result = CyclePredictionEngine.analyze(logs, CycleConfig(defaultCycleLength = 28), today)

        assertEquals(5, result.isPeriodLateDays)
        assertEquals(-5, result.daysUntilNextPeriod)
    }

    @Test
    fun wellnessSummary_computesAveragesAndLatestBbt() {
        val d1 = CycleDate(2026, 12, 10)
        val d2 = CycleDate(2026, 12, 11)
        val d3 = CycleDate(2026, 12, 12)
        val logs = listOf(
            DailyLog(d1, waterGlasses = 6, sleepHours = 7.0f, basalTempCelsius = 36.4f, moods = setOf(MoodTag.CALM)),
            DailyLog(d2, waterGlasses = 8, sleepHours = 8.0f, basalTempCelsius = 36.6f, symptoms = setOf(SymptomTag.FATIGUE)),
            DailyLog(d3, waterGlasses = 0, sleepHours = 0f, basalTempCelsius = null, moods = setOf(MoodTag.CALM))
        )
        val result = CyclePredictionEngine.analyze(logs, CycleConfig(), d3)

        assertTrue(result.wellness.hasAnyMetric)
        assertEquals(2, result.wellness.waterDaysLogged)
        assertEquals(7.0, result.wellness.avgWaterGlasses ?: 0.0, 0.01)
        assertEquals(2, result.wellness.sleepDaysLogged)
        assertEquals(7.5, result.wellness.avgSleepHours ?: 0.0, 0.01)
        assertEquals(2, result.wellness.bbtDaysLogged)
        assertEquals(36.5, result.wellness.avgBasalTempCelsius ?: 0.0, 0.01)
        assertEquals(36.6f, result.wellness.latestBasalTempCelsius)
        assertEquals("Calm", result.topMoods.first().label)
        assertEquals(2, result.topMoods.first().count)
        assertEquals("Fatigue", result.topSymptoms.first().label)
    }
}
