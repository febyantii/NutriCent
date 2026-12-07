package com.nutricent.app.data.repositories

import com.nutricent.app.data.local.dao.FoodLogDao
import com.nutricent.app.data.local.entities.FoodLogEntity
import kotlinx.coroutines.flow.Flow


class FoodRepository(
    private val foodLogDao: FoodLogDao
) {
    fun getAllFoodLogs(userId: String): Flow<List<FoodLogEntity>> {
        return foodLogDao.getAllFoodLogs(userId)
    }

    fun getFoodLogsByDate(
        userId: String,
        start: Long,
        end: Long
    ): Flow<List<FoodLogEntity>> {
        return foodLogDao.getFoodLogsByDate(userId, start, end)
    }

    suspend fun getFoodLogById(
        id: String,
        userId: String
    ): FoodLogEntity? {
        return foodLogDao.getFoodLogById(id, userId)
    }

    suspend fun addFood(food: FoodLogEntity) {
        foodLogDao.insertFoodLog(
            food.copy(
                updatedAt = System.currentTimeMillis(),
                syncStatus = "PENDING",
                isDeleted = false
            )
        )
    }

    suspend fun updateFood(food: FoodLogEntity) {
        foodLogDao.updateFoodLog(
            food.copy(
                updatedAt = System.currentTimeMillis(),
                syncStatus = "PENDING"
            )
        )
    }

    suspend fun deleteFood(id: String, userId: String) {
        foodLogDao.softDeleteFoodLog(
            id = id,
            userId = userId,
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun getPendingSync(userId: String): List<FoodLogEntity> {
        return foodLogDao.getPendingSync(userId)
    }

    suspend fun markAsSynced(
        id: String,
        userId: String,
        updatedAt: Long
    ) {
        foodLogDao.markAsSynced(id, userId, updatedAt)
    }

    suspend fun markAsFailed(id: String, userId: String) {
        foodLogDao.markAsFailed(id, userId)
    }

    suspend fun applyRemoteFood(food: FoodLogEntity) {
        val local = foodLogDao.getFoodLogForSync(food.id, food.userId)

        when {
            local == null -> foodLogDao.insertFoodLogIfNotExists(food)
            local.syncStatus == "SYNCED" -> foodLogDao.updateFoodLog(food)
            else -> Unit
        }
    }

    suspend fun updateFoodImageUrl(
        id: String,
        userId: String,
        imageUrl: String
    ) {
        foodLogDao.updateFoodImageUrl(
            id = id,
            userId = userId,
            imageUrl = imageUrl
        )
    }
}
