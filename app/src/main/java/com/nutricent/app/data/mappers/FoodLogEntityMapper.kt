
package com.nutricent.app.data.mappers

import com.nutricent.app.data.local.entities.FoodLogEntity
import com.nutricent.app.model.FoodLog
import com.nutricent.app.model.MealType
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

/**
 * Konversi FoodLog UI menjadi Room Entity.
 */
fun FoodLog.toEntity(
    userId: String,
    imageUrl: String? = null,
    now: Long = System.currentTimeMillis()
): FoodLogEntity {

    require(userId.isNotBlank()) {
        "userId tidak boleh kosong"
    }

    val databaseId = entityId ?: UUID.randomUUID().toString()

    val consumedAtMillis = date
        .atStartOfDay(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()

    return FoodLogEntity(
        id = databaseId,
        userId = userId,
        foodName = name,
        mealType = mealType.name,
        calories = calories,
        carbs = carbs.toDouble(),
        protein = protein.toDouble(),
        fat = fat.toDouble(),
        price = price,
        imageUrl = imageUrl ?: this.imageUrl,
        notes = notes,
        isHomemade = isHomemade,
        consumedAt = consumedAtMillis,
        createdAt = now,
        updatedAt = now,
        isDeleted = false,
        syncStatus = "PENDING"
    )
}

/**
 * Konversi Room Entity menjadi model UI.
 */
fun FoodLogEntity.toUiModel(
    uiId: Int,
    imageRes: Int = 0,
    zoneId: ZoneId = ZoneId.systemDefault()
): FoodLog {

    val localDate = Instant.ofEpochMilli(consumedAt)
        .atZone(zoneId)
        .toLocalDate()

    val parsedMealType = runCatching {
        MealType.valueOf(mealType.uppercase())
    }.getOrDefault(MealType.SNACK)

    return FoodLog(
        id = uiId,
        name = foodName,
        mealType = parsedMealType,
        calories = calories,
        carbs = carbs.toInt(),
        protein = protein.toInt(),
        fat = fat.toInt(),
        price = price,
        notes = notes,
        date = localDate,
        imageRes = imageRes,
        isHomemade = isHomemade,
        entityId = id,
        imageUrl = imageUrl
    )
}

/**
 * Konversi LocalDate ke timestamp awal hari.
 */
fun LocalDate.toStartOfDayMillis(
    zoneId: ZoneId = ZoneId.systemDefault()
): Long {
    return atStartOfDay(zoneId)
        .toInstant()
        .toEpochMilli()
}
