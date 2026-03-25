package com.example.ledgerapp.ui.screen.stats.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ledgerapp.common.currentMonthWindow
import com.example.ledgerapp.data.repository.TransactionRepository
import com.example.ledgerapp.ui.screen.stats.model.CategoryStatsItem
import com.example.ledgerapp.ui.screen.stats.model.DailyStatsItem
import com.example.ledgerapp.ui.screen.stats.model.StatsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class StatsViewModel @Inject constructor(
    transactionRepository: TransactionRepository,
) : ViewModel() {
    private val monthWindow = currentMonthWindow()

    val uiState = combine(
        transactionRepository.observeMonthlyExpense(monthWindow.startAt, monthWindow.endAtExclusive),
        transactionRepository.observeMonthlyExpenseByCategory(monthWindow.startAt, monthWindow.endAtExclusive),
        transactionRepository.observeDailyExpenseSummary(monthWindow.startAt, monthWindow.endAtExclusive),
    ) { totalExpense, categorySummaries, dailySummaries ->
        val maxDailyAmount = dailySummaries.maxOfOrNull { it.totalAmountInCents } ?: 0

        StatsUiState(
            monthTitle = "${monthWindow.monthKey} 支出统计",
            totalExpenseInCents = totalExpense,
            categoryItems = categorySummaries.map { summary ->
                CategoryStatsItem(
                    categoryName = summary.categoryName,
                    amountInCents = summary.totalAmountInCents,
                    percent = if (totalExpense > 0) {
                        ((summary.totalAmountInCents * 100) / totalExpense).toInt()
                    } else {
                        0
                    },
                )
            },
            dailyItems = dailySummaries.map { summary ->
                DailyStatsItem(
                    label = formatDay(summary.dayStart),
                    amountInCents = summary.totalAmountInCents,
                    fraction = if (maxDailyAmount > 0) {
                        summary.totalAmountInCents.toFloat() / maxDailyAmount.toFloat()
                    } else {
                        0f
                    },
                )
            },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState(),
    )
}

private fun formatDay(timestamp: Long): String {
    return SimpleDateFormat("MM-dd", Locale.getDefault()).format(Date(timestamp))
}
