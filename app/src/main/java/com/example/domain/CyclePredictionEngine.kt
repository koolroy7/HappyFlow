package com.example.domain

import androidx.compose.runtime.Immutable
import kotlin.math.ceil
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class RegularityStatus(val label: String, val summary: String) {
    CALIBRATING(
        "Getting Ready",
        "Log at least 2 full cycles so we can learn your unique rhythm."
    ),
    VERY_REGULAR(
        "Very Steady",
        "Your cycles arrive right on cue with very little variation."
    ),
    REGULAR(
        "Steady",
        "Your cycle keeps a comfortable, reliable rhythm month to month."
    ),
    MODERATELY_VARIED(
        "A Little Varied",
        "A bit of natural shift shows up, so your fertile window stays wider."
    ),
    IRREGULAR(
        "Shifting Rhythm",
        "Your cycles vary more than usual—consider checking in with a doctor if that feels new."
    )
}

@Immutable
data class PeriodEpisode(
    val startDate: CycleDate,
    val endDate: CycleDate,
    val durationDays: Int,
    val isOngoing: Boolean
)

@Immutable
data class CycleRecord(
    val startDate: CycleDate,
    val endDate: CycleDate,
    val cycleLengthDays: Int,
    val periodDurationDays: Int,
    val isOutlier: Boolean,
    val outlierReason: String? = null,
    val weight: Double = 0.0
)

@Immutable
data class PredictedCycle(
    val index: Int, // 1 = next upcoming cycle
    val startDate: CycleDate,
    val earliestStart: CycleDate,
    val latestStart: CycleDate,
    val endDate: CycleDate,
    val ovulationDate: CycleDate,
    val fertileStart: CycleDate,
    val fertileEnd: CycleDate,
    val peakStart: CycleDate,
    val adaptiveFertileStart: CycleDate,
    val adaptiveFertileEnd: CycleDate
)

@Immutable
data class CycleStatistics(
    val totalCyclesLogged: Int,
    val validCyclesUsed: Int,
    val outliersExcluded: Int,
    val simpleMeanCycleLength: Double?,
    val medianCycleLength: Double?,
    val weightedCycleLength: Double?,
    val predictedCycleLength: Int,
    val cycleStdDev: Double?,
    val minCycleLength: Int?,
    val maxCycleLength: Int?,
    val meanPeriodDuration: Double?,
    val weightedPeriodDuration: Double?,
    val predictedPeriodLength: Int,
    val lutealPhaseLength: Int,
    val uncertaintyDays: Int,
    val regularity: RegularityStatus,
    val confidencePercent: Int,
    val usedDefaultCycleFallback: Boolean,
    val usedDefaultPeriodFallback: Boolean,
    val oginoEarliestDay: Int?,
    val oginoLatestDay: Int?
)

@Immutable
data class FrequencyStat(
    val label: String,
    val count: Int,
    val fractionOfMax: Float
)

@Immutable
data class WellnessSummary(
    val avgWaterGlasses: Double? = null,
    val waterDaysLogged: Int = 0,
    val avgSleepHours: Double? = null,
    val sleepDaysLogged: Int = 0,
    val avgBasalTempCelsius: Double? = null,
    val latestBasalTempCelsius: Float? = null,
    val bbtDaysLogged: Int = 0
) {
    val hasAnyMetric: Boolean
        get() = waterDaysLogged > 0 || sleepDaysLogged > 0 || bbtDaysLogged > 0
}

@Immutable
data class DayCycleInfo(
    val date: CycleDate,
    val cycleDay: Int?,
    val phase: CyclePhase,
    val isLoggedPeriod: Boolean,
    val isSpotting: Boolean,
    val isPredictedPeriod: Boolean,
    val isFertileWindow: Boolean,
    val isAdaptiveFertileOnly: Boolean,
    val isOvulationDay: Boolean,
    val isPeakFertile: Boolean,
    val hasSymptomLog: Boolean,
    val isToday: Boolean,
    val daysUntilNextPeriod: Int?
)

@Immutable
data class CyclePredictionResult(
    val today: CycleDate,
    val episodes: List<PeriodEpisode>,
    val cycleRecords: List<CycleRecord>,
    val upcomingCycles: List<PredictedCycle>,
    val stats: CycleStatistics,
    val currentCycleStart: CycleDate?,
    val currentCycleDay: Int?,
    val currentPhase: CyclePhase,
    val daysUntilNextPeriod: Int?,
    val isPeriodLateDays: Int,
    val currentFertileStart: CycleDate?,
    val currentFertileEnd: CycleDate?,
    val currentOvulationDate: CycleDate?,
    val topSymptoms: List<FrequencyStat>,
    val topMoods: List<FrequencyStat>,
    val wellness: WellnessSummary = WellnessSummary(),
    val logsByDate: Map<CycleDate, DailyLog>
) {
    val hasData: Boolean get() = episodes.isNotEmpty()
    val nextPredictedCycle: PredictedCycle? get() = upcomingCycles.firstOrNull()

    fun infoFor(date: CycleDate): DayCycleInfo {
        val log = logsByDate[date]
        val isLoggedPeriod = log?.flow?.isPeriodBleeding == true
        val isSpotting = log?.flow == FlowLevel.SPOTTING
        val hasSymptomLog = log != null && (
            log.moods.isNotEmpty() ||
                log.symptoms.isNotEmpty() ||
                log.notes.isNotBlank() ||
                log.waterGlasses > 0 ||
                log.sleepHours > 0f ||
                log.basalTempCelsius != null
            )

        if (episodes.isEmpty()) {
            return DayCycleInfo(
                date = date,
                cycleDay = null,
                phase = if (isLoggedPeriod) CyclePhase.MENSTRUAL else CyclePhase.UNKNOWN,
                isLoggedPeriod = isLoggedPeriod,
                isSpotting = isSpotting,
                isPredictedPeriod = false,
                isFertileWindow = false,
                isAdaptiveFertileOnly = false,
                isOvulationDay = false,
                isPeakFertile = false,
                hasSymptomLog = hasSymptomLog,
                isToday = date == today,
                daysUntilNextPeriod = null
            )
        }

        val lastStart = episodes.last().startDate
        val cycleLen = stats.predictedCycleLength
        val periodLen = stats.predictedPeriodLength
        val luteal = stats.lutealPhaseLength

        // Determine if date matches any predicted future cycle window
        val matchingPred = upcomingCycles.firstOrNull { pred ->
            date >= pred.startDate && date < pred.startDate.plusDays(cycleLen)
        }

        val isPredictedPeriod = !isLoggedPeriod && upcomingCycles.any { pred ->
            date >= pred.startDate && date <= pred.endDate
        }

        val isOvulationDay = matchingPred?.let { date == it.ovulationDate }
            ?: (currentOvulationDate != null && date == currentOvulationDate)

        val isPeakFertile = (matchingPred?.let { date == it.peakStart || date == it.ovulationDate } == true) ||
            (currentOvulationDate != null && (date == currentOvulationDate.minusDays(1) || date == currentOvulationDate))

        val isCurrentFertile = currentFertileStart != null && currentFertileEnd != null &&
            date >= currentFertileStart && date <= currentFertileEnd
        val isFutureFertile = upcomingCycles.any { date >= it.fertileStart && date <= it.fertileEnd }
        val isFertileWindow = isCurrentFertile || isFutureFertile

        val isAdaptiveOnly = !isFertileWindow && upcomingCycles.any {
            date >= it.adaptiveFertileStart && date <= it.adaptiveFertileEnd
        }

        // Compute cycle day relative to the most recent episode start <= date
        val priorEpisode = episodes.lastOrNull { it.startDate <= date }
        val cycleDay: Int? = when {
            priorEpisode != null && date >= lastStart && matchingPred == null -> {
                priorEpisode.startDate.daysUntil(date) + 1
            }
            matchingPred != null -> {
                matchingPred.startDate.daysUntil(date) + 1
            }
            priorEpisode != null -> {
                priorEpisode.startDate.daysUntil(date) + 1
            }
            else -> null
        }

        // Resolve phase
        val phase = when {
            isLoggedPeriod || isPredictedPeriod -> CyclePhase.MENSTRUAL
            isOvulationDay -> CyclePhase.OVULATION
            isFertileWindow -> CyclePhase.FERTILE
            priorEpisode != null && date < lastStart -> {
                val nextEpStart = episodes.firstOrNull { it.startDate > priorEpisode.startDate }?.startDate
                val localLen = nextEpStart?.let { priorEpisode.startDate.daysUntil(it) } ?: cycleLen
                val localOvDay = (localLen - luteal).coerceIn(periodLen + 1, (localLen - 6).coerceAtLeast(periodLen + 1))
                val dayNum = priorEpisode.startDate.daysUntil(date) + 1
                when {
                    dayNum <= priorEpisode.durationDays -> CyclePhase.MENSTRUAL
                    dayNum == localOvDay -> CyclePhase.OVULATION
                    dayNum in (localOvDay - 5)..(localOvDay + 1) -> CyclePhase.FERTILE
                    dayNum < localOvDay - 5 -> CyclePhase.FOLLICULAR
                    else -> CyclePhase.LUTEAL
                }
            }
            cycleDay != null -> {
                val ovDay = (cycleLen - luteal).coerceIn(periodLen + 1, (cycleLen - 6).coerceAtLeast(periodLen + 1))
                when {
                    cycleDay <= periodLen -> CyclePhase.MENSTRUAL
                    cycleDay == ovDay -> CyclePhase.OVULATION
                    cycleDay in (ovDay - 5)..(ovDay + 1) -> CyclePhase.FERTILE
                    cycleDay < ovDay - 5 -> CyclePhase.FOLLICULAR
                    else -> CyclePhase.LUTEAL
                }
            }
            else -> CyclePhase.UNKNOWN
        }

        val daysUntilNext = upcomingCycles.firstOrNull()?.startDate?.let { date.daysUntil(it) }

        return DayCycleInfo(
            date = date,
            cycleDay = cycleDay,
            phase = phase,
            isLoggedPeriod = isLoggedPeriod,
            isSpotting = isSpotting,
            isPredictedPeriod = isPredictedPeriod,
            isFertileWindow = isFertileWindow,
            isAdaptiveFertileOnly = isAdaptiveOnly,
            isOvulationDay = isOvulationDay,
            isPeakFertile = isPeakFertile,
            hasSymptomLog = hasSymptomLog,
            isToday = date == today,
            daysUntilNextPeriod = daysUntilNext
        )
    }
}

/**
 * Statistical cycle prediction algorithm:
 * - Groups bleeding days into period episodes (tolerating a 1-day mid-period pause).
 * - Filters physiological outliers (< 18d or > 60d) and statistical IQR outliers (when >= 4 valid cycles).
 * - Computes simple mean, median, and exponentially recency-weighted moving average (decay = 0.85).
 * - Calculates sample standard deviation, regularity classification, and confidence score.
 * - Derives ovulation, 7-day fertile window, and Ogino-Knaus variability-adjusted fertile range.
 * - Projects the next 6 cycles with earliest/latest prediction confidence intervals.
 */
object CyclePredictionEngine {

    private const val RECENCY_DECAY = 0.85
    private const val MIN_PHYSIO_CYCLE = 18
    private const val MAX_PHYSIO_CYCLE = 60
    private const val MIN_PHYSIO_PERIOD = 1
    private const val MAX_PHYSIO_PERIOD = 14
    private const val HORIZON_CYCLES = 6

    fun analyze(
        logs: List<DailyLog>,
        config: CycleConfig = CycleConfig(),
        today: CycleDate = CycleDate.today()
    ): CyclePredictionResult {
        val logsByDate = logs.associateBy { it.date }
        val episodes = extractPeriodEpisodes(logs, today)

        // Build raw cycle records between consecutive episode start dates
        val rawRecords = mutableListOf<CycleRecord>()
        for (i in 0 until episodes.size - 1) {
            val start = episodes[i].startDate
            val nextStart = episodes[i + 1].startDate
            val length = start.daysUntil(nextStart)
            val physioValid = length in MIN_PHYSIO_CYCLE..MAX_PHYSIO_CYCLE
            rawRecords.add(
                CycleRecord(
                    startDate = start,
                    endDate = nextStart.minusDays(1),
                    cycleLengthDays = length,
                    periodDurationDays = episodes[i].durationDays,
                    isOutlier = !physioValid,
                    outlierReason = if (!physioValid) "Outside 18–60d range" else null
                )
            )
        }

        // Apply IQR Tukey fence outlier filtering when >= 4 physiologically valid cycles exist
        val physioValidLengths = rawRecords.filter { !it.isOutlier }.map { it.cycleLengthDays }.sorted()
        val finalRecords = if (physioValidLengths.size >= 4) {
            val q1 = percentile(physioValidLengths, 25.0)
            val q3 = percentile(physioValidLengths, 75.0)
            val iqr = q3 - q1
            val fence = maxOf(1.5 * iqr, 4.5)
            val lower = q1 - fence
            val upper = q3 + fence
            rawRecords.map { rec ->
                if (rec.isOutlier) {
                    rec
                } else if (rec.cycleLengthDays < lower || rec.cycleLengthDays > upper) {
                    rec.copy(isOutlier = true, outlierReason = "Statistical outlier (IQR)")
                } else {
                    rec
                }
            }
        } else {
            rawRecords
        }

        // Compute exponential recency weights for valid cycles
        val validIndices = finalRecords.indices.filter { !finalRecords[it].isOutlier }
        val weightedSumWeights = if (validIndices.isNotEmpty()) {
            validIndices.indices.sumOf { pos ->
                RECENCY_DECAY.pow((validIndices.size - 1 - pos).toDouble())
            }
        } else 0.0

        val weightedRecords = finalRecords.mapIndexed { idx, rec ->
            val validPos = validIndices.indexOf(idx)
            if (validPos >= 0 && weightedSumWeights > 0.0) {
                val w = RECENCY_DECAY.pow((validIndices.size - 1 - validPos).toDouble()) / weightedSumWeights
                rec.copy(weight = w)
            } else {
                rec.copy(weight = 0.0)
            }
        }

        val validLengths = weightedRecords.filter { !it.isOutlier }.map { it.cycleLengthDays }
        val outliersExcluded = weightedRecords.count { it.isOutlier }

        val simpleMeanCycle: Double? = if (validLengths.isNotEmpty()) validLengths.average() else null
        val medianCycle: Double? = if (validLengths.isNotEmpty()) median(validLengths) else null
        val weightedCycle: Double? = if (validLengths.isNotEmpty()) {
            weightedRecords.filter { !it.isOutlier }.sumOf { it.cycleLengthDays * it.weight }
        } else null

        val predictedCycleLength = (weightedCycle?.roundToInt() ?: config.defaultCycleLength).coerceIn(21, 45)
        val stdDev: Double? = if (validLengths.size >= 2) sampleStdDev(validLengths) else null
        val minCycle = validLengths.minOrNull()
        val maxCycle = validLengths.maxOrNull()

        // Period duration calculation (exclude short ongoing episode started very recently)
        val completedDurations = episodes
            .filter { ep ->
                val isShortOngoing = ep.isOngoing && ep.durationDays < config.defaultPeriodLength
                !isShortOngoing && ep.durationDays in MIN_PHYSIO_PERIOD..MAX_PHYSIO_PERIOD
            }
            .map { it.durationDays }

        val meanPeriod: Double? = if (completedDurations.isNotEmpty()) completedDurations.average() else null
        val weightedPeriod: Double? = if (completedDurations.isNotEmpty()) {
            val weights = completedDurations.indices.map { pos ->
                RECENCY_DECAY.pow((completedDurations.size - 1 - pos).toDouble())
            }
            val totalW = weights.sum()
            completedDurations.indices.sumOf { completedDurations[it] * (weights[it] / totalW) }
        } else null
        val predictedPeriodLength = (weightedPeriod?.roundToInt() ?: config.defaultPeriodLength).coerceIn(2, 10)

        val luteal = config.lutealPhaseLength.coerceIn(10, 16)
        val range = if (minCycle != null && maxCycle != null) maxCycle - minCycle else 0

        val regularity = when {
            validLengths.size < 2 || stdDev == null -> RegularityStatus.CALIBRATING
            stdDev <= 1.5 && range <= 3 -> RegularityStatus.VERY_REGULAR
            stdDev <= 3.5 && range <= 7 -> RegularityStatus.REGULAR
            stdDev <= 6.0 -> RegularityStatus.MODERATELY_VARIED
            else -> RegularityStatus.IRREGULAR
        }

        val uncertaintyDays = when {
            stdDev == null -> 2
            else -> ceil(stdDev).toInt().coerceIn(1, 5)
        }

        val confidencePercent = computeConfidence(validLengths.size, stdDev)

        // Ogino-Knaus variability fertile window relative to cycle day 1
        val oginoEarliestDay = if (minCycle != null && maxCycle != null && validLengths.size >= 2) {
            (minCycle - 18).coerceAtLeast(6)
        } else null
        val oginoLatestDay = if (minCycle != null && maxCycle != null && validLengths.size >= 2) {
            (maxCycle - 11).coerceAtLeast((oginoEarliestDay ?: 6) + 4)
        } else null

        val stats = CycleStatistics(
            totalCyclesLogged = weightedRecords.size,
            validCyclesUsed = validLengths.size,
            outliersExcluded = outliersExcluded,
            simpleMeanCycleLength = simpleMeanCycle,
            medianCycleLength = medianCycle,
            weightedCycleLength = weightedCycle,
            predictedCycleLength = predictedCycleLength,
            cycleStdDev = stdDev,
            minCycleLength = minCycle,
            maxCycleLength = maxCycle,
            meanPeriodDuration = meanPeriod,
            weightedPeriodDuration = weightedPeriod,
            predictedPeriodLength = predictedPeriodLength,
            lutealPhaseLength = luteal,
            uncertaintyDays = uncertaintyDays,
            regularity = regularity,
            confidencePercent = confidencePercent,
            usedDefaultCycleFallback = validLengths.isEmpty(),
            usedDefaultPeriodFallback = completedDurations.isEmpty(),
            oginoEarliestDay = oginoEarliestDay,
            oginoLatestDay = oginoLatestDay
        )

        // Predict upcoming 6 cycles starting from latest period episode
        val currentCycleStart = episodes.lastOrNull()?.startDate
        val upcoming = mutableListOf<PredictedCycle>()
        var currentOvulation: CycleDate? = null
        var currentFertileStart: CycleDate? = null
        var currentFertileEnd: CycleDate? = null
        var currentCycleDay: Int? = null
        var currentPhase: CyclePhase = CyclePhase.UNKNOWN
        var daysUntilNext: Int? = null
        var lateDays = 0

        if (currentCycleStart != null) {
            val rawDaysElapsed = currentCycleStart.daysUntil(today)
            currentCycleDay = if (rawDaysElapsed >= 0) rawDaysElapsed + 1 else 1

            val baseNextStart = currentCycleStart.plusDays(predictedCycleLength)
            val effectiveCycle1Start = baseNextStart
            lateDays = if (today > effectiveCycle1Start) effectiveCycle1Start.daysUntil(today) else 0
            daysUntilNext = today.daysUntil(effectiveCycle1Start)

            // Consistently clamp ovulation day so short cycles don't overlap bleeding days
            val ovDayNum = (predictedCycleLength - luteal)
                .coerceIn(predictedPeriodLength + 1, (predictedCycleLength - 6).coerceAtLeast(predictedPeriodLength + 1))

            // Current cycle ovulation & fertile window
            currentOvulation = currentCycleStart.plusDays(ovDayNum - 1)
            currentFertileStart = maxOf(
                currentCycleStart.plusDays(predictedPeriodLength),
                currentOvulation.minusDays(5)
            )
            currentFertileEnd = currentOvulation.plusDays(1)

            // Generate future cycle projections
            for (i in 1..HORIZON_CYCLES) {
                val start = currentCycleStart.plusDays(predictedCycleLength * i)
                val end = start.plusDays(predictedPeriodLength - 1)
                val ov = start.plusDays(ovDayNum - 1)
                val fertStart = maxOf(
                    start.plusDays(predictedPeriodLength),
                    ov.minusDays(5)
                )
                val fertEnd = ov.plusDays(1)
                val peak = maxOf(fertStart, ov.minusDays(1))

                val adaptiveStart = if (oginoEarliestDay != null) {
                    val candidate = start.plusDays(oginoEarliestDay - 1)
                    minOf(candidate, fertStart)
                } else fertStart

                val adaptiveEnd = if (oginoLatestDay != null) {
                    val candidate = start.plusDays(oginoLatestDay - 1)
                    maxOf(candidate, fertEnd)
                } else fertEnd

                upcoming.add(
                    PredictedCycle(
                        index = i,
                        startDate = start,
                        earliestStart = start.minusDays(uncertaintyDays),
                        latestStart = start.plusDays(uncertaintyDays),
                        endDate = end,
                        ovulationDate = ov,
                        fertileStart = fertStart,
                        fertileEnd = fertEnd,
                        peakStart = peak,
                        adaptiveFertileStart = adaptiveStart,
                        adaptiveFertileEnd = adaptiveEnd
                    )
                )
            }

            // Determine today's phase
            val todayLog = logsByDate[today]
            val activePeriodToday = todayLog?.flow?.isPeriodBleeding == true
            currentPhase = when {
                activePeriodToday || currentCycleDay <= predictedPeriodLength -> CyclePhase.MENSTRUAL
                today == currentOvulation -> CyclePhase.OVULATION
                today >= currentFertileStart && today <= currentFertileEnd -> CyclePhase.FERTILE
                today < currentFertileStart -> CyclePhase.FOLLICULAR
                else -> CyclePhase.LUTEAL
            }
        }

        // Symptom and mood frequency analytics
        val symptomCounts = mutableMapOf<SymptomTag, Int>()
        val moodCounts = mutableMapOf<MoodTag, Int>()
        logs.forEach { log ->
            log.symptoms.forEach { s -> symptomCounts[s] = (symptomCounts[s] ?: 0) + 1 }
            log.moods.forEach { m -> moodCounts[m] = (moodCounts[m] ?: 0) + 1 }
        }
        val maxSymptom = symptomCounts.values.maxOrNull()?.coerceAtLeast(1) ?: 1
        val topSymptoms = symptomCounts.entries
            .sortedByDescending { it.value }
            .take(6)
            .map { FrequencyStat(it.key.label, it.value, it.value.toFloat() / maxSymptom.toFloat()) }

        val maxMood = moodCounts.values.maxOrNull()?.coerceAtLeast(1) ?: 1
        val topMoods = moodCounts.entries
            .sortedByDescending { it.value }
            .take(6)
            .map { FrequencyStat(it.key.label, it.value, it.value.toFloat() / maxMood.toFloat()) }

        // Wellness summary analytics (water, sleep, basal body temperature)
        val waterValues = logs.filter { it.waterGlasses > 0 }.map { it.waterGlasses }
        val sleepValues = logs.filter { it.sleepHours > 0f }.map { it.sleepHours.toDouble() }
        val bbtLogs = logs.filter { it.basalTempCelsius != null }.sortedBy { it.date }
        val wellness = WellnessSummary(
            avgWaterGlasses = if (waterValues.isNotEmpty()) waterValues.average() else null,
            waterDaysLogged = waterValues.size,
            avgSleepHours = if (sleepValues.isNotEmpty()) sleepValues.average() else null,
            sleepDaysLogged = sleepValues.size,
            avgBasalTempCelsius = if (bbtLogs.isNotEmpty()) {
                bbtLogs.mapNotNull { it.basalTempCelsius?.toDouble() }.average()
            } else null,
            latestBasalTempCelsius = bbtLogs.lastOrNull()?.basalTempCelsius,
            bbtDaysLogged = bbtLogs.size
        )

        return CyclePredictionResult(
            today = today,
            episodes = episodes,
            cycleRecords = weightedRecords.reversed(), // newest first for UI timeline
            upcomingCycles = upcoming,
            stats = stats,
            currentCycleStart = currentCycleStart,
            currentCycleDay = currentCycleDay,
            currentPhase = currentPhase,
            daysUntilNextPeriod = daysUntilNext,
            isPeriodLateDays = lateDays,
            currentFertileStart = currentFertileStart,
            currentFertileEnd = currentFertileEnd,
            currentOvulationDate = currentOvulation,
            topSymptoms = topSymptoms,
            topMoods = topMoods,
            wellness = wellness,
            logsByDate = logsByDate
        )
    }

    /**
     * Groups period bleeding logs (LIGHT, MEDIUM, HEAVY) into distinct period episodes,
     * allowing at most a 1-day gap inside the same bleeding episode.
     */
    fun extractPeriodEpisodes(logs: List<DailyLog>, today: CycleDate = CycleDate.today()): List<PeriodEpisode> {
        val bleedingDates = logs
            .filter { it.flow.isPeriodBleeding }
            .map { it.date }
            .distinct()
            .sorted()

        if (bleedingDates.isEmpty()) return emptyList()

        val episodes = mutableListOf<PeriodEpisode>()
        var start = bleedingDates.first()
        var end = start

        for (i in 1 until bleedingDates.size) {
            val d = bleedingDates[i]
            val gap = end.daysUntil(d)
            if (gap <= 2) {
                end = d
            } else {
                val duration = start.daysUntil(end) + 1
                episodes.add(
                    PeriodEpisode(
                        startDate = start,
                        endDate = end,
                        durationDays = duration,
                        isOngoing = end >= today.minusDays(1)
                    )
                )
                start = d
                end = d
            }
        }
        val duration = start.daysUntil(end) + 1
        episodes.add(
            PeriodEpisode(
                startDate = start,
                endDate = end,
                durationDays = duration,
                isOngoing = end >= today.minusDays(1)
            )
        )
        return episodes
    }

    private fun median(values: List<Int>): Double {
        val sorted = values.sorted()
        val n = sorted.size
        return if (n % 2 == 1) {
            sorted[n / 2].toDouble()
        } else {
            (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0
        }
    }

    private fun percentile(sorted: List<Int>, p: Double): Double {
        if (sorted.isEmpty()) return 0.0
        if (sorted.size == 1) return sorted[0].toDouble()
        val rank = (p / 100.0) * (sorted.size - 1)
        val low = rank.toInt()
        val high = minOf(low + 1, sorted.size - 1)
        val frac = rank - low
        return sorted[low] + frac * (sorted[high] - sorted[low])
    }

    private fun sampleStdDev(values: List<Int>): Double {
        if (values.size < 2) return 0.0
        val mean = values.average()
        val sumSq = values.sumOf { (it - mean) * (it - mean) }
        return sqrt(sumSq / (values.size - 1))
    }

    private fun computeConfidence(validCount: Int, stdDev: Double?): Int {
        if (validCount <= 0) return 35
        val sampleBonus = (minOf(validCount, 6) * 8) // up to +48
        val consistencyPenalty = when {
            stdDev == null -> 14
            stdDev <= 1.2 -> 0
            stdDev <= 2.5 -> 5
            stdDev <= 4.0 -> 13
            stdDev <= 6.0 -> 24
            else -> 34
        }
        return (48 + sampleBonus - consistencyPenalty).coerceIn(35, 96)
    }
}
