package com.example.ledgerapp.ui.screen.home.model

import com.example.ledgerapp.data.local.model.RecentTransactionItem

data class HomeUiState(
    val monthlyExpenseInCents: Long = 0,
    val monthlyIncomeInCents: Long = 0,
    val monthlyBudgetInCents: Long = 0,
    val budgetUsagePercent: Int? = null,
    val budgetMessage: String = "还没有设置本月预算",
    val budgetReminderEnabled: Boolean = true,
    val recentTransactions: List<RecentTransactionItem> = emptyList(),
)
