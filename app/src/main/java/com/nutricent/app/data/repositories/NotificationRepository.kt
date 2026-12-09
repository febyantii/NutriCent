package com.nutricent.app.data.repositories

import com.nutricent.app.data.local.dao.NotificationDao
import com.nutricent.app.data.local.entities.NotificationEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class NotificationRepository(private val dao: NotificationDao) {
    fun observe(userId: String): Flow<List<NotificationEntity>> = dao.observeForUser(userId)

    suspend fun notifyFoodAdded(userId: String, foodName: String) {
        dao.insert(NotificationEntity(
            id = UUID.randomUUID().toString(), userId = userId,
            title = "Makanan berhasil ditambahkan",
            message = if (foodName.isBlank()) "Hidangan baru sudah disimpan ke Journal." else "$foodName sudah disimpan ke Journal.",
            type = "FOOD_ADDED"
        ))
    }

    suspend fun notifyWeightAdded(userId: String, weight: Double) {
        dao.insert(NotificationEntity(
            id = UUID.randomUUID().toString(), userId = userId,
            title = "Berat badan berhasil ditambahkan",
            message = "Catatan berat badan ${weight} kg sudah disimpan.",
            type = "WEIGHT_ADDED"
        ))
    }

    suspend fun markRead(id: String, userId: String) = dao.markRead(id, userId)
    suspend fun markAllRead(userId: String) = dao.markAllRead(userId)
    suspend fun delete(id: String, userId: String) = dao.delete(id, userId)
}
