
package com.nutricent.app.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "weight_logs",
    indices = [
        Index(value = ["userId", "recordedAt"])
    ]
)
data class WeightLogEntity(

    @PrimaryKey
    val id: String,

    val userId: String,
    val weight: Double,
    val recordedAt: Long,

    val notes: String = "",
    val updatedAt: Long,

    val isDeleted: Boolean = false,
    val syncStatus: String = "PENDING"
)
