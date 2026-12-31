package com.example

import com.example.domain.CycleDate
import com.example.domain.IndiaRegion
import com.example.domain.IndianSeason
import com.example.domain.IndianSeasonEngine
import com.example.domain.SeasonPreference
import org.junit.Assert.assertEquals
import org.junit.Test

class IndianSeasonEngineTest {

    @Test
    fun classifyRegion_mapsMajorIndianCitiesAccurately() {
        assertEquals(IndiaRegion.HIMALAYAN, IndianSeasonEngine.classifyRegion(31.10, 77.17)) // Shimla
        assertEquals(IndiaRegion.NORTH, IndianSeasonEngine.classifyRegion(28.61, 77.20)) // Delhi
        assertEquals(IndiaRegion.WEST_COAST, IndianSeasonEngine.classifyRegion(19.07, 72.87)) // Mumbai
        assertEquals(IndiaRegion.WEST, IndianSeasonEngine.classifyRegion(23.02, 72.57)) // Ahmedabad
        assertEquals(IndiaRegion.CENTRAL, IndianSeasonEngine.classifyRegion(21.14, 79.08)) // Nagpur
        assertEquals(IndiaRegion.EAST_NORTHEAST, IndianSeasonEngine.classifyRegion(22.57, 88.36)) // Kolkata
        assertEquals(IndiaRegion.SOUTH, IndianSeasonEngine.classifyRegion(12.97, 77.59)) // Bengaluru
        assertEquals(IndiaRegion.ALL_INDIA, IndianSeasonEngine.classifyRegion(51.50, -0.12)) // Outside India
    }

    @Test
    fun detectSeason_coversAllSixIndianSeasons() {
        assertEquals(IndianSeason.WINTER, IndianSeasonEngine.detectSeason(12, IndiaRegion.NORTH))
        assertEquals(IndianSeason.SPRING, IndianSeasonEngine.detectSeason(3, IndiaRegion.NORTH))
        assertEquals(IndianSeason.SUMMER, IndianSeasonEngine.detectSeason(5, IndiaRegion.NORTH))
        assertEquals(IndianSeason.MONSOON, IndianSeasonEngine.detectSeason(8, IndiaRegion.NORTH))
        assertEquals(IndianSeason.AUTUMN, IndianSeasonEngine.detectSeason(10, IndiaRegion.NORTH))
        assertEquals(IndianSeason.PRE_WINTER, IndianSeasonEngine.detectSeason(11, IndiaRegion.NORTH))
    }

    @Test
    fun detectSeason_adjustsMonsoonStartByRegion() {
        // June is Monsoon on the West Coast & South, Summer in North India
        assertEquals(IndianSeason.MONSOON, IndianSeasonEngine.detectSeason(6, IndiaRegion.WEST_COAST))
        assertEquals(IndianSeason.MONSOON, IndianSeasonEngine.detectSeason(6, IndiaRegion.SOUTH))
        assertEquals(IndianSeason.SUMMER, IndianSeasonEngine.detectSeason(6, IndiaRegion.NORTH))
    }

    @Test
    fun resolveSeason_respectsManualOverrideOrAuto() {
        val dec = CycleDate(2026, 12, 30)
        assertEquals(
            IndianSeason.WINTER,
            IndianSeasonEngine.resolveSeason(dec, IndiaRegion.NORTH, SeasonPreference.AUTO)
        )
        assertEquals(
            IndianSeason.MONSOON,
            IndianSeasonEngine.resolveSeason(dec, IndiaRegion.NORTH, SeasonPreference.MONSOON)
        )
    }
}
