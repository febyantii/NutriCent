
package com.nutricent.app.data.repositories

import com.nutricent.app.data.local.dao.UserDao
import com.nutricent.app.data.local.entities.UserEntity
import kotlinx.coroutines.flow.Flow

class UserRepository(
    private val userDao: UserDao
) {
    fun getUser(userId: String): Flow<UserEntity?> {
        return userDao.getUser(userId)
    }

    suspend fun getUserOnce(userId: String): UserEntity? {
        return userDao.getUserOnce(userId)
    }

    suspend fun saveUser(user: UserEntity) {
        userDao.insertUser(
            user.copy(
                updatedAt = System.currentTimeMillis(),
                syncStatus = "PENDING"
            )
        )
    }

    suspend fun updateUser(user: UserEntity) {
        userDao.updateUser(
            user.copy(
                updatedAt = System.currentTimeMillis(),
                syncStatus = "PENDING"
            )
        )
    }

    suspend fun getPendingSync(): List<UserEntity> {
        return userDao.getPendingSync()
    }

    suspend fun markAsSynced(userId: String, updatedAt: Long) {
        userDao.markAsSynced(userId, updatedAt)
    }

    suspend fun markAsFailed(userId: String, updatedAt: Long) {
        userDao.markAsFailed(userId, updatedAt)
    }

    /**
     * Do not overwrite profile edits that are waiting to be uploaded.
     * If both copies are synced, the newer updatedAt value wins.
     */
    suspend fun applyRemoteUser(user: UserEntity) {
        val local = userDao.getUserOnce(user.id)

        when {
            local == null -> userDao.insertUserIfNotExists(user)
            local.syncStatus != "SYNCED" -> Unit
            user.updatedAt > local.updatedAt ->
                userDao.updateUser(user.copy(syncStatus = "SYNCED"))
            else -> Unit
        }
    }
}
