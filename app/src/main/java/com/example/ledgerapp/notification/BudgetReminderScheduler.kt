package com.example.ledgerapp.notification

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BudgetReminderScheduler @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val workManager = WorkManager.getInstance(context)

    fun schedulePeriodicChecks() {
        val workRequest = PeriodicWorkRequestBuilder<com.example.ledgerapp.worker.BudgetReminderWorker>(
            6,
            TimeUnit.HOURS,
        )
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                    .build(),
            )
            .build()

        workManager.enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest,
        )
    }

    fun enqueueImmediateCheck() {
        val request = OneTimeWorkRequestBuilder<com.example.ledgerapp.worker.BudgetReminderWorker>().build()
        workManager.enqueueUniqueWork(
            IMMEDIATE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    fun cancelPeriodicChecks() {
        workManager.cancelUniqueWork(PERIODIC_WORK_NAME)
    }

    companion object {
        private const val PERIODIC_WORK_NAME = "budget_reminder_periodic_work"
        private const val IMMEDIATE_WORK_NAME = "budget_reminder_immediate_work"
    }
}
