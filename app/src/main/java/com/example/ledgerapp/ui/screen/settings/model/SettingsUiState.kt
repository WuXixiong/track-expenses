package com.example.ledgerapp.ui.screen.settings.model

import com.example.ledgerapp.common.TransactionType

data class SettingsUiState(
    val monthTitle: String = "本月预算",
    val budgetAmountInput: String = "",
    val warningThresholdPercent: Int = 80,
    val thresholdOptions: List<Int> = listOf(50, 70, 80, 90, 100),
    val budgetReminderEnabled: Boolean = true,
    val autoRecordEnabled: Boolean = false,
    val selectedCategoryType: String = TransactionType.EXPENSE,
    val categoryNameInput: String = "",
    val editingCategoryId: Long? = null,
    val categories: List<ManagedCategoryItem> = emptyList(),
    val isSavingCategory: Boolean = false,
    val isSaving: Boolean = false,
    val message: String? = null,
)

data class ManagedCategoryItem(
    val id: Long,
    val name: String,
    val isDefault: Boolean,
)
