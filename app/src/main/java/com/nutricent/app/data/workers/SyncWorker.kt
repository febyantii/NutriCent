
package com.nutricent.app.data.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.nutricent.app.data.di.DatabaseModule
import kotlinx.coroutines.CancellationException

class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val userId = inputData.getString(KEY_USER_ID)
            ?: return Result.failure()

        return try {
            val syncRepository =
                DatabaseModule.provideSyncRepository(applicationContext)

            val result = syncRepository.syncAll(userId)

            if (result.failed > 0) {
                Result.retry()
            } else {
                Result.success()
            }

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val KEY_USER_ID = "user_id"
    }
}
