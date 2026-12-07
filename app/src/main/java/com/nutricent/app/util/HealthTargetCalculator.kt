package com.nutricent.app.util

import kotlin.math.roundToInt

/**
 * Estimasi BMI dan kebutuhan energi harian.
 * BMI adalah alat skrining, bukan diagnosis. Untuk usia di bawah 18 tahun,
 * kategori BMI dewasa dan penyesuaian defisit/surplus tidak diterapkan.
 */
data class HealthTargetEstimate(
    val bmi: Double,
    val targetBmi: Double,
    val bmiCategory: String,
    val maintenanceCalories: Int,
    val targetCalories: Int,
    val goalDescription: String
)

object HealthTargetCalculator {
    fun calculate(
        currentWeightKg: Double,
        targetWeightKg: Double,
        heightCm: Double,
        ageYears: Int,
        sex: String,
        activityLevel: String
    ): HealthTargetEstimate {
        require(currentWeightKg > 0.0 && targetWeightKg > 0.0 && heightCm > 0.0)
        require(ageYears in 1..120)

        val heightM = heightCm / 100.0
        val bmi = currentWeightKg / (heightM * heightM)
        val targetBmi = targetWeightKg / (heightM * heightM)

        val category = when {
            ageYears < 18 -> "Perlu kurva BMI berdasarkan usia"
            bmi < 18.5 -> "Berat badan kurang"
            bmi < 23.0 -> "Rentang normal"
            bmi < 25.0 -> "Berisiko meningkat"
            else -> "Obesitas"
        }

        val sexConstant = when (sex.lowercase()) {
            "male" -> 5.0
            "female" -> -161.0
            else -> 0.0
        }
        val bmr = 10.0 * currentWeightKg + 6.25 * heightCm -
                5.0 * ageYears + sexConstant

        val activityFactor = when (activityLevel.lowercase()) {
            "sedentary" -> 1.2
            "light" -> 1.375
            "moderate" -> 1.55
            "active" -> 1.725
            "very_active", "very active" -> 1.9
            else -> 1.2
        }
        val maintenance = (bmr * activityFactor).roundToInt().coerceAtLeast(1)

        // No automatic weight-loss/gain adjustment for minors or if the
        // current/target BMI is below the adult underweight threshold.
        val canAdjustGoal = ageYears >= 18 && bmi >= 18.5 && targetBmi >= 18.5
        val adjustment = when {
            !canAdjustGoal -> 0
            targetWeightKg < currentWeightKg - 0.5 -> -300
            targetWeightKg > currentWeightKg + 0.5 -> 200
            else -> 0
        }

        val description = when {
            ageYears < 18 ->
                "Estimasi pemeliharaan. Target khusus remaja perlu penilaian berdasarkan usia."
            bmi < 18.5 || targetBmi < 18.5 ->
                "Penyesuaian otomatis tidak diterapkan karena BMI berada di bawah rentang dewasa."
            adjustment < 0 ->
                "Estimasi awal untuk penurunan berat badan secara bertahap."
            adjustment > 0 ->
                "Estimasi awal untuk peningkatan berat badan secara bertahap."
            else ->
                "Estimasi untuk mempertahankan berat badan."
        }

        return HealthTargetEstimate(
            bmi = bmi,
            targetBmi = targetBmi,
            bmiCategory = category,
            maintenanceCalories = maintenance,
            targetCalories = (maintenance + adjustment).coerceAtLeast(1),
            goalDescription = description
        )
    }
}
