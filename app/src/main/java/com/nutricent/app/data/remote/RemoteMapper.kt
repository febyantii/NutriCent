
package com.nutricent.app.data.remote

import com.nutricent.app.data.local.entities.FoodLogEntity
import com.nutricent.app.data.local.entities.UserEntity
import com.nutricent.app.data.local.entities.WeightLogEntity
import com.nutricent.app.data.remote.dto.FoodRemoteDto
import com.nutricent.app.data.remote.dto.ProfileRemoteDto
import com.nutricent.app.data.remote.dto.WeightRemoteDto
import java.time.Instant

private fun String?.toMillisOrNow(): Long {
    return try {
        this?.let { Instant.parse(it).toEpochMilli() }
            ?: System.currentTimeMillis()
    } catch (_: Exception) {
        System.currentTimeMillis()
    }
}

private fun Long.toIsoString(): String {
    return Instant.ofEpochMilli(this).toString()
}

fun FoodLogEntity.toRemoteDto(): FoodRemoteDto {
    return FoodRemoteDto(
        id = id,
        userId = userId,
        foodName = foodName,
        mealType = mealType,
        calories = calories,
        carbs = carbs,
        protein = protein,
        fat = fat,
        price = price,
        imageUrl = imageUrl,
        notes = notes,
        isHomemade = isHomemade,
        consumedAt = consumedAt.toIsoString(),
        isDeleted = isDeleted,
        createdAt = createdAt.toIsoString(),
        updatedAt = updatedAt.toIsoString()
    )
}

fun FoodRemoteDto.toEntity(): FoodLogEntity {
    return FoodLogEntity(
        id = id,
        userId = userId,
        foodName = foodName,
        mealType = mealType,
        calories = calories,
        carbs = carbs ?: 0.0,
        protein = protein ?: 0.0,
        fat = fat ?: 0.0,
        price = price ?: 0,
        imageUrl = imageUrl,
        notes = notes ?: "",
        isHomemade = isHomemade ?: false,
        consumedAt = consumedAt.toMillisOrNow(),
        createdAt = createdAt.toMillisOrNow(),
        updatedAt = updatedAt.toMillisOrNow(),
        isDeleted = isDeleted,
        syncStatus = "SYNCED"
    )
}

fun UserEntity.toRemoteDto(): ProfileRemoteDto {
    return ProfileRemoteDto(
        id = id,
        fullName = fullName,
        email = email,
        height = height,
        currentWeight = currentWeight,
        targetWeight = targetWeight,
        age = age,
        sex = sex,
        activityLevel = activityLevel,
        dailyCalorieTarget = dailyCalorieTarget,
        monthlyBudget = monthlyBudget,
        createdAt = createdAt.toIsoString(),
        updatedAt = updatedAt.toIsoString()
    )
}

fun ProfileRemoteDto.toEntity(): UserEntity {
    return UserEntity(
        id = id,
        fullName = fullName,
        email = email ?: "",
        height = height ?: 0.0,
        currentWeight = currentWeight ?: 0.0,
        targetWeight = targetWeight ?: 0.0,
        age = age ?: 0,
        sex = sex ?: "",
        activityLevel = activityLevel ?: "",
        dailyCalorieTarget = dailyCalorieTarget ?: 0,
        monthlyBudget = monthlyBudget ?: 0L,
        createdAt = createdAt.toMillisOrNow(),
        updatedAt = updatedAt.toMillisOrNow(),
        syncStatus = "SYNCED"
    )
}

fun WeightLogEntity.toRemoteDto(): WeightRemoteDto {
    return WeightRemoteDto(
        id = id,
        userId = userId,
        weight = weight,
        recordedAt = recordedAt.toIsoString(),
        notes = notes,
        updatedAt = updatedAt.toIsoString(),
        isDeleted = isDeleted
    )
}

fun WeightRemoteDto.toEntity(): WeightLogEntity {
    return WeightLogEntity(
        id = id,
        userId = userId,
        weight = weight,
        recordedAt = recordedAt.toMillisOrNow(),
        notes = notes,
        updatedAt = updatedAt.toMillisOrNow(),
        isDeleted = isDeleted,
        syncStatus = "SYNCED"
    )
}
