package com.example.ledgerapp.worker

import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.ledgerapp.common.currentMonthWindow
import com.example.ledgerapp.common.formatCents
import com.example.ledgerapp.data.repository.BudgetRepository
import com.example.ledgerapp.data.repository.TransactionRepository
import com.example.ledgerapp.data.settings.SettingsRepository
import com.example.ledgerapp.notification.BudgetReminderNotifier
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class BudgetReminderWorker @AssistedInject constructor(
    @Assisted appContext: android.content.Context,
    @Assisted workerParams: WorkerParameters,
    private val budgetRepository: BudgetRepository,
    private val transactionRepository: TransactionRepository,
    private val settingsRepository: SettingsRepository,
    private val notifier: BudgetReminderNotifier,
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        if (!settingsRepository.isBudgetReminderEnabled()) {
            settingsRepository.setBudgetNotificationState(STATE_NONE)
            return Result.success()
        }

        val monthWindow = currentMonthWindow()
        val budget = budgetRepository.getBudgetForMonth(monthWindow.monthKey)
        if (budget == null || budget.amountInCents <= 0) {
            settingsRepository.setBudgetNotificationState(STATE_NONE)
            return Result.success()
        }

        val expense = transactionRepository.getMonthlyExpenseTotal(
            startAt = monthWindow.startAt,
            endAtExclusive = monthWindow.endAtExclusive,
        )
        val usagePercent = ((expense * 100) / budget.amountInCents).toInt()
        val currentState = when {
            expense >= budget.amountInCents -> STATE_OVER
            usagePercent >= budget.warningThresholdPercent -> STATE_WARN
            else -> STATE_NONE
        }

        val stateToken = "${monthWindow.monthKey}:$currentState"
        val lastStateToken = settingsRepository.getBudgetNotificationState()

        if (currentState == STATE_NONE) {
            settingsRepository.setBudgetNotificationState(stateToken)
            return Result.success()
        }

        if (stateToken == lastStateToken) {
            return Result.success()
        }

        val title: String
        val content: String
        if (currentState == STATE_OVER) {
            title = "本月预算已超支"
            content = "当前已超出预算 ${formatCents(expense - budget.amountInCents)}，建议检查近期支出。"
        } else {
            val remaining = (budget.amountInCents - expense).coerceAtLeast(0)
            title = "预算接近上限"
            content = "本月已使用 $usagePercent% 预算，剩余 ${formatCents(remaining)}。"
        }

        notifier.notifyBudgetWarning(title = title, content = content)
        settingsRepository.setBudgetNotificationState(stateToken)
        return Result.success()
    }

    companion object {
        private const val STATE_NONE = "NONE"
        private const val STATE_WARN = "WARN"
        private const val STATE_OVER = "OVER"
    }
}