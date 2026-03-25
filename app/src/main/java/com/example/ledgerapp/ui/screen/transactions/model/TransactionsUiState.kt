package com.example.ledgerapp.ui.screen.transactions.model

import com.example.ledgerapp.data.local.model.TransactionListItem

data class TransactionsUiState(
    val monthTitle: String = "",
    val monthStartAt: Long = 0L,
    val monthEndAtExclusive: Long = 0L,
    val selectedType: String? = null,
    val selectedCategoryId: Long? = null,
    val startDateMillis: Long? = null,
    val endDateMillis: Long? = null,
    val categoryOptions: List<CategoryFilterOption> = emptyList(),
    val totalCount: Int = 0,
    val transactions: List<TransactionListItem> = emptyList(),
)