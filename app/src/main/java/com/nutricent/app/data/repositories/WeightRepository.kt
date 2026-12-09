
package com.nutricent.app.data.repositories

import com.nutricent.app.data.local.dao.WeightLogDao
import com.nutricent.app.data.local.entities.WeightLogEntity
import kotlinx.coroutines.flow.Flow

class WeightRepository(
    private val weightLogDao: WeightLogDao
) {
    fun getWeightLogs(userId: String): Flow<List<WeightLogEntity>> {
        return weightLogDao.getWeightLogs(userId)
    }

    suspend fun addWeightLog(log: WeightLogEntity) {
        weightLogDao.insertWeightLog(
            log.copy(
                updatedAt = System.currentTimeMillis(),
                syncStatus = "PENDING",
                isDeleted = false
            )
        )
    }

    suspend fun updateWeightLog(log: WeightLogEntity) {
        weightLogDao.updateWeightLog(
            log.copy(
                updatedAt = System.currentTimeMillis(),
                syncStatus = "PENDING"
            )
        )
    }

    suspend fun deleteWeightLog(id: String, userId: String) {
        weightLogDao.softDeleteWeightLog(
            id = id,
            userId = userId,
            updatedAt = System.currentTimeMillis()
        )
    }

    suspend fun getPendingSync(userId: String): List<WeightLogEntity> {
        return weightLogDao.getPendingSync(userId)
    }

    suspend fun markAsSynced(
        id: String,
        userId: String,
        updatedAt: Long
    ) {
        weightLogDao.markAsSynced(id, userId, updatedAt)
    }

    suspend fun markAsFailed(id: String, userId: String, updatedAt: Long) {
        weightLogDao.markAsFailed(id, userId, updatedAt)
    }

    /**
     * Pending local edits always win over a pull.
     * For already-synced rows, the newest updatedAt wins.
     */
    suspend fun applyRemoteWeight(log: WeightLogEntity) {
        val local = weightLogDao.getWeightLogForSync(log.id, log.userId)

        when {
            local == null -> weightLogDao.insertWeightLogIfNotExists(log)
            local.syncStatus != "SYNCED" -> Unit
            log.updatedAt > local.updatedAt ->
                weightLogDao.updateWeightLog(log.copy(syncStatus = "SYNCED"))
            else -> Unit
        }
    }
}
