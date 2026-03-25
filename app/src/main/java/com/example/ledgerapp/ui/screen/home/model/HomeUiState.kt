package com.example.ledgerapp.ui.screen.home.model

import com.example.ledgerapp.data.local.model.RecentTransactionItem

data class HomeUiState(
    val monthlyExpenseInCents: Long = 0,
    val monthlyIncomeInCents: Long = 0,
    val recentTransactions: List<RecentTransactionItem> = emptyList(),
)
