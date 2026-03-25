package com.example.ledgerapp.ui.screen.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ledgerapp.common.currentMonthWindow
import com.example.ledgerapp.common.formatCents
import com.example.ledgerapp.notification.BudgetReminderScheduler
import com.example.ledgerapp.data.repository.BudgetRepository
import com.example.ledgerapp.data.repository.TransactionRepository
import com.example.ledgerapp.data.settings.SettingsRepository
import com.example.ledgerapp.ui.screen.home.model.HomeUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class HomeViewModel @Inject constructor(
    budgetRepository: BudgetRepository,
    settingsRepository: SettingsRepository,
    private val budgetReminderScheduler: BudgetReminderScheduler,
    private val transactionRepository: TransactionRepository,
) : ViewModel() {
    private val monthWindow = currentMonthWindow()

    val uiState = combine(
        transactionRepository.observeMonthlyExpense(monthWindow.startAt, monthWindow.endAtExclusive),
        transactionRepository.observeMonthlyIncome(monthWindow.startAt, monthWindow.endAtExclusive),
        budgetRepository.observeBudgetForMonth(monthWindow.monthKey),
        settingsRepository.observeBudgetReminderEnabled(),
        transactionRepository.observeRecentTransactions(),
    ) { expense, income, budget, reminderEnabled, recentTransactions ->
        val monthlyBudgetInCents = budget?.amountInCents ?: 0
        val budgetUsagePercent = monthlyBudgetInCents
            .takeIf { it > 0 }
            ?.let { ((expense * 100) / it).toInt() }

        HomeUiState(
            monthlyExpenseInCents = expense,
            monthlyIncomeInCents = income,
            monthlyBudgetInCents = monthlyBudgetInCents,
            budgetUsagePercent = budgetUsagePercent,
            budgetMessage = buildBudgetMessage(
                expense = expense,
                budgetAmountInCents = monthlyBudgetInCents,
                warningThresholdPercent = budget?.warningThresholdPercent ?: 80,
                reminderEnabled = reminderEnabled,
            ),
            budgetReminderEnabled = reminderEnabled,
            recentTransactions = recentTransactions,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    fun deleteTransaction(transactionId: Long) {
        viewModelScope.launch {
            transactionRepository.deleteTransaction(transactionId)
            budgetReminderScheduler.enqueueImmediateCheck()
        }
    }
}

private fun buildBudgetMessage(
    expense: Long,
    budgetAmountInCents: Long,
    warningThresholdPercent: Int,
    reminderEnabled: Boolean,
): String {
    if (budgetAmountInCents <= 0) {
        return "还没有设置本月预算"
    }

    val usagePercent = ((expense * 100) / budgetAmountInCents).toInt()
    val remaining = (budgetAmountInCents - expense).coerceAtLeast(0)

    if (!reminderEnabled) {
        return "预算剩余 ${formatCents(remaining)}"
    }

    return when {
        expense >= budgetAmountInCents -> "本月预算已超支 ${formatCents(expense - budgetAmountInCents)}"
        usagePercent >= warningThresholdPercent -> "已达到预算的 $usagePercent%，请注意控制支出"
        else -> "预算剩余 ${formatCents(remaining)}"
    }
}

