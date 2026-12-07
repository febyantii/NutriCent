
package com.nutricent.app.model

import java.time.LocalDate

enum class MealType(val label: String) {
    BREAKFAST("Sarapan"),
    LUNCH("Makan Siang"),
    DINNER("Makan Malam"),
    SNACK("Cemilan")
}

data class FoodLog(
    // ID untuk kompatibilitas navigasi/UI
    val id: Int,

    val name: String,
    val mealType: MealType,
    val calories: Int,
    val carbs: Int,
    val protein: Int,
    val fat: Int,
    val price: Int,
    val notes: String,
    val date: LocalDate,

    // Drawable placeholder
    val imageRes: Int,

    val isHomemade: Boolean,

    // UUID primary key dari Room
    val entityId: String? = null,

    // Path lokal atau URL foto Supabase
    val imageUrl: String? = null
)

data class UserProfile(
    val name: String,
    val email: String,
    val dailyCalorieTarget: Int,
    val dailyBudget: Int
)

data class DummyAccount(
    val email: String,
    val password: String
)
