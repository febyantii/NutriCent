
package com.nutricent.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileRemoteDto(
    val id: String,
    @SerialName("full_name")
    val fullName: String = "",
    val email: String? = null,
    val height: Double? = null,
    @SerialName("current_weight")
    val currentWeight: Double? = null,
    @SerialName("target_weight")
    val targetWeight: Double? = null,
    val age: Int? = null,
    val sex: String? = null,
    @SerialName("activity_level")
    val activityLevel: String? = null,
    @SerialName("daily_calorie_target")
    val dailyCalorieTarget: Int? = null,
    @SerialName("monthly_budget")
    val monthlyBudget: Long? = null,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null
)
