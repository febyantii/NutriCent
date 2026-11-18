
package com.nutricent.app.data.workers

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

object SyncScheduler {

    private fun periodicWorkName(userId: String) =
        "nutricent_periodic_sync_$userId"

    private fun oneTimeWorkName(userId: String) =
        "nutricent_one_time_sync_$userId"

    private fun networkConstraints(): Constraints {
        return Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
    }

    // PERIODIC SYNC
    fun schedulePeriodicSync(
        context: Context,
        userId: String
    ) {
        val request =
            PeriodicWorkRequestBuilder<SyncWorker>(
                15,
                TimeUnit.MINUTES
            )
                .setConstraints(networkConstraints())
                .setInputData(
                    workDataOf(
                        SyncWorker.KEY_USER_ID to userId
                    )
                )
                .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            periodicWorkName(userId),
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    // ONE-TIME SYNC
    fun scheduleOneTimeSync(
        context: Context,
        userId: String
    ) {
        val request =
            OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(networkConstraints())
                .setInputData(
                    workDataOf(
                        SyncWorker.KEY_USER_ID to userId
                    )
                )
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    30,
                    TimeUnit.SECONDS
                )
                .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            oneTimeWorkName(userId),
            ExistingWorkPolicy.KEEP,
            request
        )
    }

    // CANCEL SYNC FOR SPECIFIC USER
    fun cancelSync(
        context: Context,
        userId: String
    ) {
        WorkManager.getInstance(context).cancelUniqueWork(
            oneTimeWorkName(userId)
        )

        WorkManager.getInstance(context).cancelUniqueWork(
            periodicWorkName(userId)
        )
    }
}
