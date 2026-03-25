package com.example.ledgerapp.ui.screen.transactions.model

import com.example.ledgerapp.data.local.model.TransactionListItem

data class TransactionsUiState(
    val monthTitle: String = "",
    val selectedCategoryId: Long? = null,
    val categoryOptions: List<CategoryFilterOption> = emptyList(),
    val transactions: List<TransactionListItem> = emptyList(),
)