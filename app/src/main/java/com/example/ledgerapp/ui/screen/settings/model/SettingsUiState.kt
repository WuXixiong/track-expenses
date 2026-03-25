package com.example.ledgerapp.ui.screen.settings.model

data class SettingsUiState(
    val monthTitle: String = "本月预算",
    val budgetAmountInput: String = "",
    val warningThresholdPercent: Int = 80,
    val thresholdOptions: List<Int> = listOf(50, 70, 80, 90, 100),
    val budgetReminderEnabled: Boolean = true,
    val isSaving: Boolean = false,
    val message: String? = null,
)
