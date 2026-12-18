package com.nutricent.app.data.workers

import android.content.Context
import android.util.Log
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

        Log.i(
            TAG,
            "WORKER_STARTED id=$id attempt=$runAttemptCount userId=$userId"
        )

        if (userId.isNullOrBlank()) {
            Log.e(TAG, "WORKER_FAILED reason=USER_ID_MISSING")
            return Result.failure()
        }

        return try {
            Log.i(TAG, "SYNC_REPOSITORY_INITIALIZING userId=$userId")

            val syncRepository =
                DatabaseModule.provideSyncRepository(applicationContext)

            Log.i(TAG, "SYNC_ALL_STARTED userId=$userId")

            val result = syncRepository.syncAll(userId)

            Log.i(
                TAG,
                "SYNC_ALL_COMPLETED userId=$userId " +
                        "foodSynced=${result.foodSynced} " +
                        "weightSynced=${result.weightSynced} " +
                        "profileSynced=${result.profileSynced} " +
                        "failed=${result.failed} " +
                        "retryableFailures=${result.retryableFailures} " +
                        "missingImages=${result.missingImages}"
            )

            if (result.retryableFailures > 0) {
                if (runAttemptCount < MAX_RETRY_ATTEMPTS) {
                    Log.w(TAG, "WORKER_RETRY_REQUESTED failed=${result.retryableFailures} attempt=$runAttemptCount")
                    Result.retry()
                } else {
                    Log.e(TAG, "WORKER_MAX_RETRY_REACHED failed=${result.retryableFailures} attempt=$runAttemptCount")
                    Result.failure()
                }
            } else {
                Log.i(TAG, "WORKER_SUCCESS userId=$userId")
                Result.success()
            }

        } catch (e: CancellationException) {
            Log.w(TAG, "WORKER_CANCELLED userId=$userId")
            throw e
        } catch (e: Exception) {
            Log.e(
                TAG,
                "WORKER_EXCEPTION userId=$userId message=${e.message}",
                e
            )
            if (runAttemptCount < MAX_RETRY_ATTEMPTS) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }

    companion object {
        const val KEY_USER_ID = "user_id"
        const val MAX_RETRY_ATTEMPTS = 3
        private const val TAG = "NutriCentSync"
    }
}