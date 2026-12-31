package com.example.domain

import androidx.compose.runtime.Immutable
import kotlin.math.roundToInt

enum class BloodGroup(val label: String) {
    UNKNOWN("Not set"),
    A_POS("A+"),
    A_NEG("A-"),
    B_POS("B+"),
    B_NEG("B-"),
    AB_POS("AB+"),
    AB_NEG("AB-"),
    O_POS("O+"),
    O_NEG("O-");

    companion object {
        fun fromName(name: String?): BloodGroup =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) || it.label.equals(name, ignoreCase = true) }
                ?: UNKNOWN
    }
}

enum class BmiCategory(val label: String, val guidance: String) {
    UNDERWEIGHT("Underweight", "Below 18.5 — focus on nourishing, nutrient-dense meals."),
    NORMAL("Normal", "18.5–24.9 — within the standard healthy adult range."),
    OVERWEIGHT("Overweight", "25.0–29.9 — balanced movement and steady habits help."),
    OBESE("Obese", "30.0 or higher — consider discussing personal goals with a doctor.")
}

@Immutable
data class BmiResult(
    val value: Float,
    val category: BmiCategory,
    val healthyMinKg: Float,
    val healthyMaxKg: Float
)

@Immutable
data class UserProfile(
    val name: String = "",
    val ageYears: Int? = null,
    val dateOfBirthIso: String = "",
    val heightCm: Float? = null,
    val weightKg: Float? = null,
    val bloodGroup: BloodGroup = BloodGroup.UNKNOWN,
    val dailyWaterGoal: Int = 8,
    val medicalNotes: String = "",
    val useGooglePhoto: Boolean = false,
    val googlePhotoUrl: String = "",
    val customPhotoUpdatedAt: Long = 0L,
    val googlePhotoUpdatedAt: Long = 0L
) {
    val hasName: Boolean get() = name.isNotBlank()

    val initials: String
        get() {
            val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            return when {
                parts.isEmpty() -> "HF"
                parts.size == 1 -> parts[0].take(2).uppercase()
                else -> "${parts.first().first()}${parts.last().first()}".uppercase()
            }
        }

    val bmi: BmiResult?
        get() = BmiCalculator.calculate(heightCm, weightKg)

    val effectiveAgeYears: Int?
        get() {
            val dob = CycleDate.parseIso(dateOfBirthIso)
            if (dob != null) {
                val today = CycleDate.today()
                var years = today.year - dob.year
                if (today.month < dob.month || (today.month == dob.month && today.day < dob.day)) {
                    years -= 1
                }
                if (years in 10..120) return years
            }
            return ageYears?.takeIf { it in 10..120 }
        }
}

object BmiCalculator {
    fun calculate(heightCm: Float?, weightKg: Float?): BmiResult? {
        if (heightCm == null || weightKg == null) return null
        if (heightCm !in 80f..250f || weightKg !in 20f..300f) return null
        val heightM = heightCm / 100f
        val bmiRaw = weightKg / (heightM * heightM)
        val bmiRounded = (bmiRaw * 10f).roundToInt() / 10f
        val category = when {
            bmiRounded < 18.5f -> BmiCategory.UNDERWEIGHT
            bmiRounded < 25.0f -> BmiCategory.NORMAL
            bmiRounded < 30.0f -> BmiCategory.OVERWEIGHT
            else -> BmiCategory.OBESE
        }
        val minKg = ((18.5f * heightM * heightM) * 10f).roundToInt() / 10f
        val maxKg = ((24.9f * heightM * heightM) * 10f).roundToInt() / 10f
        return BmiResult(
            value = bmiRounded,
            category = category,
            healthyMinKg = minKg,
            healthyMaxKg = maxKg
        )
    }

    fun formatFeetInches(heightCm: Float): String {
        val totalInches = (heightCm / 2.54f).roundToInt()
        val feet = totalInches / 12
        val inches = totalInches % 12
        return "$feet'$inches\""
    }
}
