package com.example

import com.example.domain.BloodGroup
import com.example.domain.BmiCalculator
import com.example.domain.BmiCategory
import com.example.domain.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileModelsTest {

    @Test
    fun bmiCalculator_classifiesAllCategoriesAccurately() {
        val underweight = BmiCalculator.calculate(heightCm = 170f, weightKg = 50f)
        assertNotNull(underweight)
        assertEquals(BmiCategory.UNDERWEIGHT, underweight?.category)

        val normal = BmiCalculator.calculate(heightCm = 165f, weightKg = 60f)
        assertNotNull(normal)
        assertEquals(22.0f, normal!!.value, 0.1f)
        assertEquals(BmiCategory.NORMAL, normal.category)
        assertTrue(normal.healthyMinKg < normal.healthyMaxKg)

        val overweight = BmiCalculator.calculate(heightCm = 165f, weightKg = 74f)
        assertEquals(BmiCategory.OVERWEIGHT, overweight?.category)

        val obese = BmiCalculator.calculate(heightCm = 165f, weightKg = 90f)
        assertEquals(BmiCategory.OBESE, obese?.category)
    }

    @Test
    fun bmiCalculator_invalidInputs_returnNull() {
        assertNull(BmiCalculator.calculate(null, 60f))
        assertNull(BmiCalculator.calculate(160f, null))
        assertNull(BmiCalculator.calculate(40f, 60f))
        assertNull(BmiCalculator.calculate(160f, 5f))
    }

    @Test
    fun userProfile_initialsAndFeetInchesFormatCleanly() {
        assertEquals("AK", UserProfile(name = "Ananya Kapoor").initials)
        assertEquals("AN", UserProfile(name = "Ananya").initials)
        assertEquals("RP", UserProfile(name = "").initials)
        assertEquals("5'4\"", BmiCalculator.formatFeetInches(162.5f))
    }

    @Test
    fun bloodGroup_parsesByNameAndLabel() {
        assertEquals(BloodGroup.O_POS, BloodGroup.fromName("O+"))
        assertEquals(BloodGroup.AB_NEG, BloodGroup.fromName("AB_NEG"))
        assertEquals(BloodGroup.UNKNOWN, BloodGroup.fromName("INVALID"))
    }
}
