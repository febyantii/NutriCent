
package com.nutricent.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeightRemoteDto(
    val id: String,
    @SerialName("user_id")
    val userId: String,
    val weight: Double,
    val bmi: Double? = null,
    @SerialName("recorded_at")
    val recordedAt: String? = null,
    val notes: String = "",
    @SerialName("updated_at")
    val updatedAt: String,
    @SerialName("is_deleted")
    val isDeleted: Boolean = false
)
