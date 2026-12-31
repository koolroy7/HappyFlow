package com.example.domain

/**
 * Coarse climate zones across India used to tune seasonal transitions
 * (e.g., earlier monsoon on the West Coast/South, longer winter in the North Hills).
 * Raw GPS coordinates are never stored or transmitted.
 */
enum class IndiaRegion(val label: String) {
    ALL_INDIA("India"),
    HIMALAYAN("North Hills"),
    NORTH("North India"),
    WEST("West India"),
    CENTRAL("Central India"),
    EAST_NORTHEAST("East & Northeast"),
    WEST_COAST("West Coast"),
    SOUTH("South India");

    companion object {
        fun fromName(name: String?): IndiaRegion =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: ALL_INDIA
    }
}

/**
 * The six traditional Indian seasons (Ritus), each paired with a distinct
 * Light & Dark palette, gradient aura, and ambient seasonal particle overlay.
 */
enum class IndianSeason(
    val label: String,
    val rituName: String,
    val tagline: String
) {
    SPRING("Spring", "Basant", "Blossoms & fresh breeze"),
    SUMMER("Summer", "Grishma", "Golden sunshine & warmth"),
    MONSOON("Monsoon", "Varsha", "Gentle rain & cool mist"),
    AUTUMN("Autumn", "Sharad", "Warm amber & clear skies"),
    PRE_WINTER("Pre-Winter", "Hemant", "Soft mist & cozy evenings"),
    WINTER("Winter", "Shishir", "Snow & red muffler");

    companion object {
        fun fromName(name: String?): IndianSeason? =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) }
    }
}

enum class SeasonPreference(val label: String) {
    AUTO("Auto"),
    SPRING("Spring"),
    SUMMER("Summer"),
    MONSOON("Monsoon"),
    AUTUMN("Autumn"),
    PRE_WINTER("Pre-Winter"),
    WINTER("Winter");

    fun toFixedSeason(): IndianSeason? = when (this) {
        AUTO -> null
        SPRING -> IndianSeason.SPRING
        SUMMER -> IndianSeason.SUMMER
        MONSOON -> IndianSeason.MONSOON
        AUTUMN -> IndianSeason.AUTUMN
        PRE_WINTER -> IndianSeason.PRE_WINTER
        WINTER -> IndianSeason.WINTER
    }

    companion object {
        fun fromName(name: String?): SeasonPreference =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: AUTO

        fun fromSeason(season: IndianSeason): SeasonPreference = when (season) {
            IndianSeason.SPRING -> SPRING
            IndianSeason.SUMMER -> SUMMER
            IndianSeason.MONSOON -> MONSOON
            IndianSeason.AUTUMN -> AUTUMN
            IndianSeason.PRE_WINTER -> PRE_WINTER
            IndianSeason.WINTER -> WINTER
        }
    }
}

object IndianSeasonEngine {

    fun classifyRegion(latitude: Double, longitude: Double): IndiaRegion {
        // Outside India's broad bounding box -> keep standard India calendar fallback
        if (latitude !in 6.0..38.0 || longitude !in 68.0..98.0) {
            return IndiaRegion.ALL_INDIA
        }
        return when {
            latitude >= 30.0 -> IndiaRegion.HIMALAYAN
            longitude >= 84.5 && latitude >= 19.0 -> IndiaRegion.EAST_NORTHEAST
            latitude < 17.5 && longitude < 75.5 -> IndiaRegion.WEST_COAST
            latitude < 19.5 && longitude < 74.2 -> IndiaRegion.WEST_COAST
            latitude < 17.5 -> IndiaRegion.SOUTH
            latitude >= 24.0 -> IndiaRegion.NORTH
            longitude < 74.5 -> IndiaRegion.WEST
            else -> IndiaRegion.CENTRAL
        }
    }

    fun detectSeason(month: Int, region: IndiaRegion = IndiaRegion.ALL_INDIA): IndianSeason {
        val m = month.coerceIn(1, 12)
        return when (region) {
            IndiaRegion.HIMALAYAN -> when (m) {
                1, 2, 12 -> IndianSeason.WINTER
                3, 4 -> IndianSeason.SPRING
                5 -> IndianSeason.SUMMER
                6, 7, 8 -> IndianSeason.MONSOON
                9, 10 -> IndianSeason.AUTUMN
                else -> IndianSeason.PRE_WINTER
            }

            IndiaRegion.WEST_COAST, IndiaRegion.SOUTH -> when (m) {
                1 -> IndianSeason.WINTER
                2, 3 -> IndianSeason.SPRING
                4, 5 -> IndianSeason.SUMMER
                6, 7, 8, 9 -> IndianSeason.MONSOON
                10, 11 -> IndianSeason.AUTUMN
                else -> IndianSeason.PRE_WINTER
            }

            IndiaRegion.EAST_NORTHEAST -> when (m) {
                1, 12 -> IndianSeason.WINTER
                2, 3 -> IndianSeason.SPRING
                4, 5 -> IndianSeason.SUMMER
                6, 7, 8, 9 -> IndianSeason.MONSOON
                10 -> IndianSeason.AUTUMN
                else -> IndianSeason.PRE_WINTER
            }

            IndiaRegion.NORTH,
            IndiaRegion.WEST,
            IndiaRegion.CENTRAL,
            IndiaRegion.ALL_INDIA -> when (m) {
                1, 2, 12 -> IndianSeason.WINTER
                3, 4 -> IndianSeason.SPRING
                5, 6 -> IndianSeason.SUMMER
                7, 8, 9 -> IndianSeason.MONSOON
                10 -> IndianSeason.AUTUMN
                else -> IndianSeason.PRE_WINTER
            }
        }
    }

    fun resolveSeason(
        date: CycleDate,
        region: IndiaRegion,
        preference: SeasonPreference
    ): IndianSeason = preference.toFixedSeason() ?: detectSeason(date.month, region)
}
