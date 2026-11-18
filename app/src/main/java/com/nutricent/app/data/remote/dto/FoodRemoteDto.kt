
package com.nutricent.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FoodRemoteDto(
    val id: String,
    @SerialName("user_id")
    val userId: String,
    @SerialName("food_name")
    val foodName: String,
    @SerialName("meal_type")
    val mealType: String,
    val calories: Int = 0,
    val carbs: Double? = 0.0,
    val protein: Double? = 0.0,
    val fat: Double? = 0.0,
    val price: Int? = 0,
    @SerialName("image_url")
    val imageUrl: String? = null,
    val notes: String? = "",
    @SerialName("is_homemade")
    val isHomemade: Boolean? = false,
    @SerialName("consumed_at")
    val consumedAt: String,
    @SerialName("is_deleted")
    val isDeleted: Boolean = false,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null
)
