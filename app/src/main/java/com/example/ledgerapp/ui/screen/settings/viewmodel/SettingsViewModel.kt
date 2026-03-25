package com.example.ledgerapp.ui.screen.settings.viewmodel

import com.example.ledgerapp.common.TransactionType
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ledgerapp.common.currentMonthWindow
import com.example.ledgerapp.notification.BudgetReminderScheduler
import com.example.ledgerapp.data.repository.BudgetRepository
import com.example.ledgerapp.data.repository.CategoryRepository
import com.example.ledgerapp.data.settings.SettingsRepository
import com.example.ledgerapp.ui.screen.settings.model.ManagedCategoryItem
import com.example.ledgerapp.ui.screen.settings.model.SettingsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.math.RoundingMode
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val budgetReminderScheduler: BudgetReminderScheduler,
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
        observeAutoRecordSetting()
        observeCategories()
    }

    fun onBudgetAmountChanged(value: String) {
        _uiState.update { it.copy(budgetAmountInput = value, message = null) }
    }

    fun onWarningThresholdChanged(value: Int) {
        _uiState.update { it.copy(warningThresholdPercent = value, message = null) }
    }

    fun onCategoryTypeSelected(type: String) {
        _uiState.update {
            it.copy(
                selectedCategoryType = type,
                editingCategoryId = null,
                categoryNameInput = "",
                message = null,
            )
        }
    }

    fun onCategoryNameChanged(value: String) {
        _uiState.update { it.copy(categoryNameInput = value, message = null) }
    }

    fun startEditingCategory(categoryId: Long) {
        val category = _uiState.value.categories.firstOrNull { it.id == categoryId } ?: return
        _uiState.update {
            it.copy(
                editingCategoryId = category.id,
                categoryNameInput = category.name,
                message = null,
            )
        }
    }

    fun cancelCategoryEditing() {
        _uiState.update {
            it.copy(
                editingCategoryId = null,
                categoryNameInput = "",
                message = null,
            )
        }
    }

    fun onBudgetReminderChanged(enabled: Boolean) {
        _uiState.update { it.copy(budgetReminderEnabled = enabled, message = null) }
        viewModelScope.launch {
            settingsRepository.setBudgetReminderEnabled(enabled)
            if (enabled) {
                budgetReminderScheduler.schedulePeriodicChecks()
                budgetReminderScheduler.enqueueImmediateCheck()
            } else {
                budgetReminderScheduler.cancelPeriodicChecks()
                settingsRepository.setBudgetNotificationState("")
            }
        }
    }

    fun onAutoRecordChanged(enabled: Boolean) {
        _uiState.update { it.copy(autoRecordEnabled = enabled, message = null) }
        viewModelScope.launch {
            settingsRepository.setAutoRecordEnabled(enabled)
            _uiState.update {
                it.copy(
                    message = if (enabled) {
                        "已打开自动记账，请到系统里开启通知读取权限"
                    } else {
                        "已关闭自动记账"
                    },
                )
            }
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
            budgetReminderScheduler.enqueueImmediateCheck()
            _uiState.update { it.copy(isSaving = false, message = "预算已保存") }
        }
    }

    fun saveCategory() {
        val state = _uiState.value
        if (state.categoryNameInput.trim().isEmpty()) {
            _uiState.update { it.copy(message = "请输入分类名称") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingCategory = true, message = null) }

            runCatching {
                categoryRepository.saveCategory(
                    categoryId = state.editingCategoryId,
                    name = state.categoryNameInput,
                    type = state.selectedCategoryType,
                )
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        categoryNameInput = "",
                        editingCategoryId = null,
                        isSavingCategory = false,
                        message = if (state.editingCategoryId == null) "分类已添加" else "分类已更新",
                    )
                }
            }.onFailure {
                _uiState.update {
                    it.copy(
                        isSavingCategory = false,
                        message = "保存失败，分类名称可能重复",
                    )
                }
            }
        }
    }

    fun hideCategory(categoryId: Long) {
        viewModelScope.launch {
            categoryRepository.hideCategory(categoryId)
            _uiState.update { state ->
                if (state.editingCategoryId == categoryId) {
                    state.copy(
                        editingCategoryId = null,
                        categoryNameInput = "",
                        message = "分类已隐藏",
                    )
                } else {
                    state.copy(message = "分类已隐藏")
                }
            }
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

    private fun observeAutoRecordSetting() {
        viewModelScope.launch {
            settingsRepository.observeAutoRecordEnabled().collect { enabled ->
                _uiState.update { it.copy(autoRecordEnabled = enabled) }
            }
        }
    }

    private fun observeCategories() {
        viewModelScope.launch {
            _uiState
                .flatMapLatest { state ->
                    categoryRepository.observeCategoriesByType(state.selectedCategoryType)
                }
                .collect { categories ->
                    _uiState.update { state ->
                        state.copy(
                            categories = categories.map { category ->
                                ManagedCategoryItem(
                                    id = category.id,
                                    name = category.name,
                                    isDefault = category.isDefault,
                                )
                            },
                        )
                    }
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