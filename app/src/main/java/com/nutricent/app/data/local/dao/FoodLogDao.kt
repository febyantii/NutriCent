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

    // GET ALL FOOD
    @Query("""
        SELECT * FROM food_logs
        WHERE userId = :userId
        AND isDeleted = 0
        ORDER BY consumedAt DESC
    """)
    fun getAllFoodLogs(
        userId: String
    ): Flow<List<FoodLogEntity>>


    // GET FOOD BY DATE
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
        AND isDeleted = 0
        LIMIT 1
    """)
    suspend fun getFoodLogById(
        id: String
    ): FoodLogEntity?


    // INSERT FOOD
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodLog(
        food: FoodLogEntity
    )


    // UPDATE FOOD
    @Update
    suspend fun updateFoodLog(
        food: FoodLogEntity
    )


    // SOFT DELETE
    @Query("""
        UPDATE food_logs
        SET isDeleted = 1,
            syncStatus = 'PENDING',
            updatedAt = :updatedAt
        WHERE id = :id
    """)
    suspend fun softDeleteFoodLog(
        id: String,
        updatedAt: Long
    )


    // GET PENDING DATA
    @Query("""
        SELECT * FROM food_logs
        WHERE userId = :userId
        AND syncStatus != 'SYNCED'
    """)
    suspend fun getPendingSync(
        userId: String
    ): List<FoodLogEntity>


    // MARK AS SYNCED
    @Query("""
        UPDATE food_logs
        SET syncStatus = 'SYNCED'
        WHERE id = :id
        AND updatedAt = :updatedAt
    """)
    suspend fun markAsSynced(
        id: String,
        updatedAt: Long
    )


    // PERMANENT DELETE AFTER SYNC
    @Query("""
        DELETE FROM food_logs
        WHERE isDeleted = 1
        AND syncStatus = 'SYNCED'
    """)
    suspend fun deleteSyncedDeletedLogs()
}