
package com.nutricent.app.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "food_logs",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["userId", "consumedAt"])
    ]
)
data class FoodLogEntity(

    @PrimaryKey
    val id: String,

    val userId: String,
    val foodName: String,
    val mealType: String,

    val calories: Int,
    val carbs: Double,
    val protein: Double,
    val fat: Double,
    val price: Int,

    val imageUrl: String? = null,
    val notes: String = "",
    val isHomemade: Boolean = false,

    val consumedAt: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long,

    val isDeleted: Boolean = false,
    val syncStatus: String = "PENDING"
)
