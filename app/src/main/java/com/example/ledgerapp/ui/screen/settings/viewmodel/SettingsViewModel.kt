package com.example.ledgerapp.ui.screen.settings.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ledgerapp.common.currentMonthWindow
import com.example.ledgerapp.data.repository.BudgetRepository
import com.example.ledgerapp.data.settings.SettingsRepository
import com.example.ledgerapp.ui.screen.settings.model.SettingsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {
    private val monthWindow = currentMonthWindow()
    private val _uiState = MutableStateFlow(
        SettingsUiState(monthTitle = "${monthWindow.monthKey} 预算设置"),
    )
    val uiState = _uiState.asStateFlow()

    private var hasLoadedBudget = false

    init {
        observeBudget()
        observeReminderSetting()
    }

    fun onBudgetAmountChanged(value: String) {
        _uiState.update { it.copy(budgetAmountInput = value, message = null) }
    }

    fun onWarningThresholdChanged(value: Int) {
        _uiState.update { it.copy(warningThresholdPercent = value, message = null) }
    }

    fun onBudgetReminderChanged(enabled: Boolean) {
        _uiState.update { it.copy(budgetReminderEnabled = enabled, message = null) }
        viewModelScope.launch {
            settingsRepository.setBudgetReminderEnabled(enabled)
        }
    }

    fun dismissMessage() {
        _uiState.update { it.copy(message = null) }
    }

    fun saveBudget() {
        val amountInCents = parseAmountToCents(_uiState.value.budgetAmountInput)
        if (amountInCents == null) {
            _uiState.update { it.copy(message = "请输入有效预算金额") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, message = null) }
            budgetRepository.saveBudget(
                monthKey = monthWindow.monthKey,
                amountInCents = amountInCents,
                warningThresholdPercent = _uiState.value.warningThresholdPercent,
            )
            _uiState.update { it.copy(isSaving = false, message = "预算已保存") }
        }
    }

    private fun observeBudget() {
        viewModelScope.launch {
            budgetRepository.observeBudgetForMonth(monthWindow.monthKey).collect { budget ->
                if (budget != null && !hasLoadedBudget) {
                    hasLoadedBudget = true
                    _uiState.update {
                        it.copy(
                            budgetAmountInput = centsToInput(budget.amountInCents),
                            warningThresholdPercent = budget.warningThresholdPercent,
                        )
                    }
                }
            }
        }
    }

    private fun observeReminderSetting() {
        viewModelScope.launch {
            settingsRepository.observeBudgetReminderEnabled().collect { enabled ->
                _uiState.update { it.copy(budgetReminderEnabled = enabled) }
            }
        }
    }

    private fun parseAmountToCents(input: String): Long? {
        return try {
            val normalized = input.trim()
            if (normalized.isEmpty()) {
                null
            } else {
                BigDecimal(normalized)
                    .setScale(2, RoundingMode.HALF_UP)
                    .movePointRight(2)
                    .longValueExact()
                    .takeIf { it > 0 }
            }
        } catch (_: NumberFormatException) {
            null
        } catch (_: ArithmeticException) {
            null
        }
    }

    private fun centsToInput(amountInCents: Long): String {
        return BigDecimal.valueOf(amountInCents, 2)
            .stripTrailingZeros()
            .toPlainString()
    }
}