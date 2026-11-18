
package com.nutricent.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(

    @PrimaryKey
    val id: String,

    val fullName: String,
    val email: String,

    val height: Double,
    val currentWeight: Double,
    val targetWeight: Double,

    val age: Int,
    val sex: String,
    val activityLevel: String,

    val dailyCalorieTarget: Int,
    val monthlyBudget: Long,

    val createdAt: Long,
    val updatedAt: Long,

    val syncStatus: String = "SYNCED"
)
