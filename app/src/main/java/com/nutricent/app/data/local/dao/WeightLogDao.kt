package com.nutricent.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

import com.nutricent.app.data.local.entities.WeightLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeightLogDao {

    // GET WEIGHT HISTORY
    @Query("""
        SELECT * FROM weight_logs
        WHERE userId = :userId
        AND isDeleted = 0
        ORDER BY recordedAt DESC
    """)
    fun getWeightLogs(
        userId: String
    ): Flow<List<WeightLogEntity>>


    // INSERT WEIGHT
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightLog(
        log: WeightLogEntity
    )


    // UPDATE WEIGHT
    @Update
    suspend fun updateWeightLog(
        log: WeightLogEntity
    )


    // SOFT DELETE
    @Query("""
        UPDATE weight_logs
        SET isDeleted = 1,
            syncStatus = 'PENDING',
            updatedAt = :updatedAt
        WHERE id = :id
    """)
    suspend fun softDeleteWeightLog(
        id: String,
        updatedAt: Long
    )


    // GET PENDING DATA
    @Query("""
        SELECT * FROM weight_logs
        WHERE userId = :userId
        AND syncStatus != 'SYNCED'
    """)
    suspend fun getPendingSync(
        userId: String
    ): List<WeightLogEntity>


    // MARK AS SYNCED
    @Query("""
        UPDATE weight_logs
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
        DELETE FROM weight_logs
        WHERE isDeleted = 1
        AND syncStatus = 'SYNCED'
    """)
    suspend fun deleteSyncedDeletedLogs()
}