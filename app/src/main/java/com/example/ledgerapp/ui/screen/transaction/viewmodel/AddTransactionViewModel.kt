package com.example.ledgerapp.ui.screen.transaction.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ledgerapp.notification.BudgetReminderScheduler
import com.example.ledgerapp.data.repository.CategoryRepository
import com.example.ledgerapp.data.repository.TransactionRepository
import com.example.ledgerapp.ui.screen.transaction.model.AddTransactionUiState
import com.example.ledgerapp.ui.screen.transaction.model.CategoryOption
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
class AddTransactionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val budgetReminderScheduler: BudgetReminderScheduler,
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository,
) : ViewModel() {
    private val transactionId: Long? = savedStateHandle.get<Long>("transactionId")
    private val _uiState = MutableStateFlow(
        AddTransactionUiState(
            transactionId = transactionId,
            isEditMode = transactionId != null,
            isLoading = transactionId != null,
        ),
    )
    val uiState = _uiState.asStateFlow()

    init {
        observeCategories()
        loadExistingTransaction()
    }

    fun onTypeSelected(type: String) {
        _uiState.update { it.copy(selectedType = type, message = null) }
    }

    fun onAmountChanged(value: String) {
        _uiState.update { it.copy(amountInput = value, message = null) }
    }

    fun onNoteChanged(value: String) {
        _uiState.update { it.copy(noteInput = value, message = null) }
    }

    fun onCategorySelected(categoryId: Long) {
        _uiState.update { it.copy(selectedCategoryId = categoryId, message = null) }
    }

    fun dismissMessage() {
        _uiState.update { it.copy(message = null) }
    }

    fun saveTransaction() {
        val state = _uiState.value
        val categoryId = state.selectedCategoryId
        if (categoryId == null) {
            _uiState.update { it.copy(message = "请先选择分类") }
            return
        }

        val amountInCents = parseAmountToCents(state.amountInput)
        if (amountInCents == null) {
            _uiState.update { it.copy(message = "请输入有效金额") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, message = null) }

            if (state.isEditMode && state.transactionId != null) {
                transactionRepository.updateTransaction(
                    transactionId = state.transactionId,
                    type = state.selectedType,
                    amountInCents = amountInCents,
                    categoryId = categoryId,
                    note = state.noteInput,
                )
            } else {
                transactionRepository.addTransaction(
                    type = state.selectedType,
                    amountInCents = amountInCents,
                    categoryId = categoryId,
                    note = state.noteInput,
                    occurredAt = System.currentTimeMillis(),
                )
            }

            budgetReminderScheduler.enqueueImmediateCheck()

            _uiState.update {
                it.copy(
                    amountInput = if (state.isEditMode) it.amountInput else "",
                    noteInput = if (state.isEditMode) it.noteInput else "",
                    isSaving = false,
                    message = if (state.isEditMode) "已更新" else "已保存",
                )
            }
        }
    }

    private fun loadExistingTransaction() {
        val existingTransactionId = transactionId ?: run {
            _uiState.update { it.copy(isLoading = false) }
            return
        }

        viewModelScope.launch {
            val transaction = transactionRepository.getTransactionById(existingTransactionId)
            if (transaction == null || transaction.isDeleted) {
                _uiState.update { it.copy(isLoading = false, message = "未找到这条记录") }
                return@launch
            }

            _uiState.update {
                it.copy(
                    transactionId = transaction.id,
                    isEditMode = true,
                    selectedType = transaction.type,
                    amountInput = centsToInput(transaction.amountInCents),
                    noteInput = transaction.note.orEmpty(),
                    selectedCategoryId = transaction.categoryId,
                    isLoading = false,
                )
            }
        }
    }

    private fun observeCategories() {
        viewModelScope.launch {
            _uiState
                .flatMapLatest { categoryRepository.observeCategoriesByType(it.selectedType) }
                .collect { categoryEntities ->
                    val options = categoryEntities.map { CategoryOption(id = it.id, name = it.name) }
                    _uiState.update { state ->
                        val selectedCategoryId = state.selectedCategoryId
                            ?.takeIf { selectedId -> options.any { it.id == selectedId } }
                            ?: options.firstOrNull()?.id

                        state.copy(
                            categories = options,
                            selectedCategoryId = selectedCategoryId,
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