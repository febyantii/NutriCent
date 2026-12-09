
package com.nutricent.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nutricent.app.data.local.entities.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    // GET USER PROFILE
    @Query("""
        SELECT * FROM users
        WHERE id = :userId
        LIMIT 1
    """)
    fun getUser(
        userId: String
    ): Flow<UserEntity?>

    // GET USER ONCE
    @Query("""
        SELECT * FROM users
        WHERE id = :userId
        LIMIT 1
    """)
    suspend fun getUserOnce(
        userId: String
    ): UserEntity?

    // INSERT USER
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(
        user: UserEntity
    )

    // UPDATE USER
    @Update
    suspend fun updateUser(
        user: UserEntity
    )

    // GET PENDING SYNC
    @Query("""
        SELECT * FROM users
        WHERE syncStatus IN ('PENDING', 'FAILED')
    """)
    suspend fun getPendingSync(): List<UserEntity>

    @Query("""
        SELECT COUNT(*) FROM users
        WHERE id = :userId AND syncStatus IN ('PENDING', 'FAILED')
    """)
    fun observePendingSyncCount(userId: String): Flow<Int>

    // MARK AS SYNCED
    @Query("""
        UPDATE users
        SET syncStatus = 'SYNCED'
        WHERE id = :userId
        AND updatedAt = :updatedAt
    """)
    suspend fun markAsSynced(
        userId: String,
        updatedAt: Long
    )

    // MARK AS FAILED
    @Query("""
        UPDATE users
        SET syncStatus = 'FAILED'
        WHERE id = :userId
        AND updatedAt = :updatedAt
        AND syncStatus IN ('PENDING', 'FAILED')
    """)
    suspend fun markAsFailed(
        userId: String,
        updatedAt: Long
    )

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUserIfNotExists(user: UserEntity)
}
