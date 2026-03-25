package com.example.ledgerapp.ui.screen.transaction.model

import com.example.ledgerapp.common.TransactionType

data class AddTransactionUiState(
    val selectedType: String = TransactionType.EXPENSE,
    val amountInput: String = "",
    val noteInput: String = "",
    val categories: List<CategoryOption> = emptyList(),
    val selectedCategoryId: Long? = null,
    val isSaving: Boolean = false,
    val message: String? = null,
)
