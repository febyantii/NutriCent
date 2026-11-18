package com.nutricent.app.data.model

data class SignUpProfile(
    val fullName: String,
    val height: Double,
    val currentWeight: Double,
    val targetWeight: Double,
    val age: Int,
    val sex: String,
    val activityLevel: String,
    val dailyCalorieTarget: Int,
    val monthlyBudget: Long
)