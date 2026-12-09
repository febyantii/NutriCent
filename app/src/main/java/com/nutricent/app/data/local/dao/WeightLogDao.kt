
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

    // INSERT MULTIPLE WEIGHT LOGS
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightLogs(
        logs: List<WeightLogEntity>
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
        AND userId = :userId
    """)
    suspend fun softDeleteWeightLog(
        id: String,
        userId: String,
        updatedAt: Long
    )

    // GET PENDING SYNC
    @Query("""
        SELECT * FROM weight_logs
        WHERE userId = :userId
        AND syncStatus IN ('PENDING', 'FAILED')
    """)
    suspend fun getPendingSync(
        userId: String
    ): List<WeightLogEntity>

    @Query("""
        SELECT COUNT(*) FROM weight_logs
        WHERE userId = :userId AND syncStatus IN ('PENDING', 'FAILED')
    """)
    fun observePendingSyncCount(userId: String): Flow<Int>

    // MARK AS SYNCED
    @Query("""
        UPDATE weight_logs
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
        UPDATE weight_logs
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
        DELETE FROM weight_logs
        WHERE userId = :userId
        AND isDeleted = 1
        AND syncStatus = 'SYNCED'
    """)
    suspend fun deleteSyncedDeletedLogs(
        userId: String
    )

    @Query("""
    SELECT * FROM weight_logs
    WHERE id = :id AND userId = :userId
    LIMIT 1
""")
    suspend fun getWeightLogForSync(
        id: String,
        userId: String
    ): WeightLogEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWeightLogIfNotExists(log: WeightLogEntity)
}
