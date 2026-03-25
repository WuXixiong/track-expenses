package com.example.ledgerapp

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.example.ledgerapp.notification.BudgetReminderNotifier
import com.example.ledgerapp.notification.BudgetReminderScheduler
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class LedgerApplication : Application(), Configuration.Provider {
	@Inject
	lateinit var workerFactory: HiltWorkerFactory

	@Inject
	lateinit var budgetReminderNotifier: BudgetReminderNotifier

	@Inject
	lateinit var budgetReminderScheduler: BudgetReminderScheduler

	override val workManagerConfiguration: Configuration
		get() = Configuration.Builder()
			.setWorkerFactory(workerFactory)
			.build()

	override fun onCreate() {
		super.onCreate()
		budgetReminderNotifier.createNotificationChannel()
		budgetReminderScheduler.schedulePeriodicChecks()
	}
}
