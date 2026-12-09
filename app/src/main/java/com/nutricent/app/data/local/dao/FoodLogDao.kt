
package com.nutricent.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nutricent.app.data.local.entities.FoodLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodLogDao {

    // GET ALL FOOD LOGS
    @Query("""
        SELECT * FROM food_logs
        WHERE userId = :userId
        AND isDeleted = 0
        ORDER BY consumedAt DESC
    """)
    fun getAllFoodLogs(
        userId: String
    ): Flow<List<FoodLogEntity>>

    // GET FOOD LOGS BY DATE RANGE
    @Query("""
        SELECT * FROM food_logs
        WHERE userId = :userId
        AND consumedAt >= :start
        AND consumedAt < :end
        AND isDeleted = 0
        ORDER BY consumedAt DESC
    """)
    fun getFoodLogsByDate(
        userId: String,
        start: Long,
        end: Long
    ): Flow<List<FoodLogEntity>>

    // GET FOOD BY ID
    @Query("""
        SELECT * FROM food_logs
        WHERE id = :id
        AND userId = :userId
        AND isDeleted = 0
        LIMIT 1
    """)
    suspend fun getFoodLogById(
        id: String,
        userId: String
    ): FoodLogEntity?

    // INSERT FOOD
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodLog(
        food: FoodLogEntity
    )

    // INSERT MULTIPLE FOODS
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodLogs(
        foods: List<FoodLogEntity>
    )

    // UPDATE FOOD
    @Update
    suspend fun updateFoodLog(
        food: FoodLogEntity
    )

    // SOFT DELETE FOOD
    @Query("""
        UPDATE food_logs
        SET isDeleted = 1,
            syncStatus = 'PENDING',
            updatedAt = :updatedAt
        WHERE id = :id
        AND userId = :userId
    """)
    suspend fun softDeleteFoodLog(
        id: String,
        userId: String,
        updatedAt: Long
    )

    // GET PENDING SYNC
    @Query("""
        SELECT * FROM food_logs
        WHERE userId = :userId
        AND syncStatus IN ('PENDING', 'FAILED')
    """)
    suspend fun getPendingSync(
        userId: String
    ): List<FoodLogEntity>

    @Query("""
        SELECT COUNT(*) FROM food_logs
        WHERE userId = :userId AND syncStatus IN ('PENDING', 'FAILED')
    """)
    fun observePendingSyncCount(userId: String): Flow<Int>

    // MARK AS SYNCED
    @Query("""
        UPDATE food_logs
        SET syncStatus = 'SYNCED'
        WHERE id = :id
        AND userId = :userId
        AND updatedAt = :updatedAt
    """)
    suspend fun markAsSynced(
        id: String,
        userId: String,
        updatedAt: Long
    )

    // MARK AS FAILED
    @Query("""
        UPDATE food_logs
        SET syncStatus = 'FAILED'
        WHERE id = :id
        AND userId = :userId
        AND updatedAt = :updatedAt
        AND syncStatus IN ('PENDING', 'FAILED')
    """)
    suspend fun markAsFailed(
        id: String,
        userId: String,
        updatedAt: Long
    )

    // CLEANUP DELETED AND SYNCED DATA
    @Query("""
        DELETE FROM food_logs
        WHERE userId = :userId
        AND isDeleted = 1
        AND syncStatus = 'SYNCED'
    """)
    suspend fun deleteSyncedDeletedLogs(
        userId: String
    )

    @Query("""
    SELECT * FROM food_logs
    WHERE id = :id AND userId = :userId
    LIMIT 1
""")
    suspend fun getFoodLogForSync(
        id: String,
        userId: String
    ): FoodLogEntity?

    @Query("""
    UPDATE food_logs
    SET imageUrl = :imageUrl
    WHERE id = :id AND userId = :userId
""")
    suspend fun updateFoodImageUrl(
        id: String,
        userId: String,
        imageUrl: String
    )

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFoodLogIfNotExists(food: FoodLogEntity)
}
