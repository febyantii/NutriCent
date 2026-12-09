
package com.nutricent.app.data.workers

import android.content.Context
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import androidx.core.content.ContextCompat
import java.util.concurrent.TimeUnit

object SyncScheduler {

    private const val TAG = "NutriCentSync"

    private fun periodicWorkName(userId: String) =
        "nutricent_periodic_sync_$userId"

    private fun oneTimeWorkName(userId: String) =
        "nutricent_one_time_sync_$userId"

    private fun networkConstraints() =
        Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

    fun schedulePeriodicSync(context: Context, userId: String) {
        val request = PeriodicWorkRequestBuilder<SyncWorker>(
            15, TimeUnit.MINUTES
        )
            .setConstraints(networkConstraints())
            .setInputData(workDataOf(SyncWorker.KEY_USER_ID to userId))
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            periodicWorkName(userId),
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )

        Log.i(TAG, "PERIODIC_SYNC_ENQUEUED id=${request.id}")
    }

    fun scheduleOneTimeSync(context: Context, userId: String) {
        val workManager = WorkManager.getInstance(context)

        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(networkConstraints())
            .setInputData(workDataOf(SyncWorker.KEY_USER_ID to userId))
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                30,
                TimeUnit.SECONDS
            )
            .build()

        Log.i(
            TAG,
            "SYNC_REQUEST_CREATED id=${request.id} userId=$userId"
        )

        workManager.enqueueUniqueWork(
            oneTimeWorkName(userId),
            ExistingWorkPolicy.REPLACE,
            request
        ).result.addListener(
            {
                try {
                    val info = workManager
                        .getWorkInfoById(request.id)
                        .get()

                    Log.i(
                        TAG,
                        "SYNC_REQUEST_STATUS id=${request.id} " +
                                "state=${info?.state} " +
                                "stopped=${info?.stopReason}"
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "SYNC_STATUS_QUERY_FAILED", e)
                }
            },
            ContextCompat.getMainExecutor(context)
        )
    }

    fun cancelSync(context: Context, userId: String) {
        WorkManager.getInstance(context).cancelUniqueWork(
            oneTimeWorkName(userId)
        )

        WorkManager.getInstance(context).cancelUniqueWork(
            periodicWorkName(userId)
        )

        Log.i(TAG, "SYNC_CANCELLED userId=$userId")
    }
}
