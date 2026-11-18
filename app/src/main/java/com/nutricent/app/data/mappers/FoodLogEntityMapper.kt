package com.nutricent.app.data.mappers

import com.nutricent.app.data.local.entities.FoodLogEntity
import com.nutricent.app.model.FoodLog
import com.nutricent.app.model.MealType
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

/**
 * Konversi model UI <-> Room Entity.
 *
 * `FoodLog.id` adalah ID UI/navigation lama (Int).
 * `FoodLog.entityId` adalah primary key database (UUID String).
 * Jangan pernah mengirim FoodLog.id ke FoodRepository sebagai ID database.
 */
fun FoodLog.toEntity(
    userId: String,
    imageUrl: String? = null,
    now: Long = System.currentTimeMillis()
): FoodLogEntity {
    require(userId.isNotBlank()) { "userId tidak boleh kosong" }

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
        imageUrl = imageUrl,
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
 * `uiId` diberikan oleh pemanggil untuk menjaga kompatibilitas route Detail
 * yang saat ini masih menerima Int. `imageRes` adalah drawable placeholder;
 * URL gambar dari Entity tetap tersedia pada `imageUrl` dan perlu ditangani
 * terpisah oleh UI jika aplikasi sudah memakai image loader.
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
        entityId = id
    )
}

/** Mengubah LocalDate menjadi timestamp awal hari pada zona waktu perangkat. */
fun LocalDate.toStartOfDayMillis(
    zoneId: ZoneId = ZoneId.systemDefault()
): Long = atStartOfDay(zoneId).toInstant().toEpochMilli()
