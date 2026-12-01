package com.nutricent.app.model

import kotlinx.serialization.Serializable

@Serializable
data class NutritionResult(
    val foodName: String,
    val calories: Int,
    val carbs: Int,
    val protein: Int,
    val fat: Int
)