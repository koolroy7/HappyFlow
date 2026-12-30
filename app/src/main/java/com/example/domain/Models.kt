package com.example.domain

import androidx.compose.runtime.Immutable
import kotlin.math.abs

enum class FlowLevel(val label: String, val intensity: Int) {
    NONE("None", 0),
    SPOTTING("Spotting", 1),
    LIGHT("Light", 2),
    MEDIUM("Medium", 3),
    HEAVY("Heavy", 4);

    val isPeriodBleeding: Boolean get() = this == LIGHT || this == MEDIUM || this == HEAVY

    companion object {
        fun fromName(name: String?): FlowLevel =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: NONE
    }
}

enum class MoodTag(val label: String) {
    CALM("Calm"),
    HAPPY("Happy"),
    ENERGIZED("Energized"),
    REFLECTIVE("Reflective"),
    SENSITIVE("Sensitive"),
    TIRED("Tired"),
    ANXIOUS("Anxious"),
    IRRITABLE("Irritable");

    companion object {
        fun fromNames(names: List<String>): Set<MoodTag> =
            names.mapNotNull { n -> entries.firstOrNull { it.name.equals(n, true) } }.toSet()
    }
}

enum class SymptomTag(val label: String) {
    CRAMPS("Cramps"),
    HEADACHE("Headache"),
    BLOATING("Bloating"),
    TENDER_BREASTS("Tender Breasts"),
    FATIGUE("Fatigue"),
    BACKACHE("Backache"),
    CRAVINGS("Cravings"),
    GLOWING_SKIN("Clear Skin"),
    INSOMNIA("Light Sleep"),
    NAUSEA("Nausea");

    companion object {
        fun fromNames(names: List<String>): Set<SymptomTag> =
            names.mapNotNull { n -> entries.firstOrNull { it.name.equals(n, true) } }.toSet()
    }
}

enum class CyclePhase(
    val title: String,
    val shortTitle: String,
    val tagline: String,
    val bodyNote: String,
    val selfCareTip: String,
    val nutritionFocus: String
) {
    MENSTRUAL(
        title = "Menstrual Phase",
        shortTitle = "Period",
        tagline = "Time to curl up & nap",
        bodyNote = "Your hormones are resting at their lowest. Take it slow and let yourself enjoy quiet cat-nap energy.",
        selfCareTip = "Trade intense workouts for gentle stretching, warm blankets, and earlier sleep.",
        nutritionFocus = "Iron-rich greens, lentils, warm ginger tea, and cozy dark cocoa."
    ),
    FOLLICULAR(
        title = "Follicular Phase",
        shortTitle = "Follicular",
        tagline = "Curious & bright whiskers",
        bodyNote = "Rising energy brings clearer focus, lighter moods, and a playful itch to explore new things.",
        selfCareTip = "A lovely window for starting fresh projects, sunny walks, and fun movement.",
        nutritionFocus = "Crisp leafy greens, fermented foods, flax seeds, and bright citrus."
    ),
    FERTILE(
        title = "Fertile Window",
        shortTitle = "Fertile",
        tagline = "Playful, sunny energy",
        bodyNote = "Energy, confidence, and fertility climb toward their monthly high right around now.",
        selfCareTip = "Lean into social plans, creative play, and time outdoors in the sun.",
        nutritionFocus = "Berries, avocado, quinoa, and plenty of refreshing water."
    ),
    OVULATION(
        title = "Ovulation Day",
        shortTitle = "Ovulation",
        tagline = "Golden moon-cat glow",
        bodyNote = "You are likely near peak fertility today and yesterday—often paired with bright energy.",
        selfCareTip = "Notice subtle mid-cycle cues and keep sipping water through the day.",
        nutritionFocus = "Colorful bowls, leafy greens, citrus, and omega-3 fats."
    ),
    LUTEAL(
        title = "Luteal Phase",
        shortTitle = "Luteal",
        tagline = "Soft blankets & cozy purrs",
        bodyNote = "A calmer, nesting rhythm settles in—cravings, bloating, or tender feelings can visit near the end.",
        selfCareTip = "Protect your evening wind-down, ease up on late caffeine, and keep things gentle.",
        nutritionFocus = "Sweet potato, oats, pumpkin seeds, and warm chamomile tea."
    ),
    UNKNOWN(
        title = "Getting Started",
        shortTitle = "Setup",
        tagline = "Ready for your first paw-print",
        bodyNote = "Add a period start date so MoonPhase can sketch your monthly rhythm and upcoming dates.",
        selfCareTip = "Even one past period lets MoonPhase gently map your calendar.",
        nutritionFocus = "Stay cozy, hydrated, and jot down how you feel today."
    )
}

@Immutable
data class DailyLog(
    val date: CycleDate,
    val flow: FlowLevel = FlowLevel.NONE,
    val moods: Set<MoodTag> = emptySet(),
    val symptoms: Set<SymptomTag> = emptySet(),
    val waterGlasses: Int = 0,
    val sleepHours: Float = 0f,
    val basalTempCelsius: Float? = null,
    val notes: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val hasContent: Boolean
        get() = flow != FlowLevel.NONE ||
            moods.isNotEmpty() ||
            symptoms.isNotEmpty() ||
            waterGlasses > 0 ||
            sleepHours > 0f ||
            basalTempCelsius != null ||
            notes.isNotBlank()
}

@Immutable
data class CycleConfig(
    val defaultCycleLength: Int = 28,
    val defaultPeriodLength: Int = 5,
    val lutealPhaseLength: Int = 14
)

@Immutable
data class MoonPhaseInfo(
    val name: String,
    val illuminationPercent: Int,
    val ageDays: Double
)

/**
 * Pure astronomical approximation of the real lunar synodic phase (29.53058867 days).
 * Reference new moon: 2000-01-06 18:14 UTC (epochDay 10962.76).
 */
object LunarCalculator {
    private const val SYNODIC_MONTH = 29.53058867
    private const val REF_NEW_MOON_DAY = 10962.76

    fun phaseFor(date: CycleDate): MoonPhaseInfo {
        val raw = ((date.toEpochDay() - REF_NEW_MOON_DAY) % SYNODIC_MONTH + SYNODIC_MONTH) % SYNODIC_MONTH
        val fraction = raw / SYNODIC_MONTH
        val illumination = ((1.0 - kotlin.math.cos(fraction * 2.0 * Math.PI)) * 50.0).toInt().coerceIn(0, 100)
        val name = when {
            raw < 1.85 -> "New Moon"
            raw < 7.38 -> "Waxing Crescent"
            raw < 9.23 -> "First Quarter"
            raw < 14.77 -> "Waxing Gibbous"
            raw < 16.61 -> "Full Moon"
            raw < 22.15 -> "Waning Gibbous"
            raw < 24.0 -> "Last Quarter"
            raw < 27.68 -> "Waning Crescent"
            else -> "New Moon"
        }
        return MoonPhaseInfo(name = name, illuminationPercent = illumination, ageDays = raw)
    }

    fun isWaning(info: MoonPhaseInfo): Boolean = info.ageDays > SYNODIC_MONTH / 2.0
    fun illuminationFraction(info: MoonPhaseInfo): Float = (abs(info.illuminationPercent) / 100f).coerceIn(0f, 1f)
}
