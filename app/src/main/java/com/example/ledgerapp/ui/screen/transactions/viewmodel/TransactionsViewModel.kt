package com.example.ledgerapp.ui.screen.transactions.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ledgerapp.common.TransactionType
import com.example.ledgerapp.common.monthWindow
import com.example.ledgerapp.data.repository.CategoryRepository
import com.example.ledgerapp.data.repository.TransactionRepository
import com.example.ledgerapp.notification.BudgetReminderScheduler
import com.example.ledgerapp.ui.screen.transactions.model.CategoryFilterOption
import com.example.ledgerapp.ui.screen.transactions.model.TransactionsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    categoryRepository: CategoryRepository,
    private val budgetReminderScheduler: BudgetReminderScheduler,
    private val transactionRepository: TransactionRepository,
) : ViewModel() {
    private val monthOffset = MutableStateFlow(0)
    private val selectedCategoryId = MutableStateFlow<Long?>(null)

    val uiState = combine(
        monthOffset,
        selectedCategoryId,
        categoryRepository.observeAllCategories(),
    ) { offset, categoryId, categories ->
        Triple(offset, categoryId, categories)
    }.flatMapLatest { (offset, categoryId, categories) ->
        val window = monthWindow(offset)
        transactionRepository.observeTransactions(
            startAt = window.startAt,
            endAtExclusive = window.endAtExclusive,
            categoryId = categoryId,
        ).combine(kotlinx.coroutines.flow.flowOf(categories)) { transactions, allCategories ->
            val categoryOptions = buildList {
                add(CategoryFilterOption(id = null, label = "全部分类"))
                allCategories.forEach { category ->
                    add(
                        CategoryFilterOption(
                            id = category.id,
                            label = category.name + if (category.type == TransactionType.EXPENSE) " · 支出" else " · 收入",
                        ),
                    )
                }
            }

            TransactionsUiState(
                monthTitle = "${window.monthKey} 交易明细",
                selectedCategoryId = categoryId,
                categoryOptions = categoryOptions,
                transactions = transactions,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionsUiState(monthTitle = "${monthWindow(0).monthKey} 交易明细"),
    )

    fun showPreviousMonth() {
        monthOffset.update { it - 1 }
    }

    fun showNextMonth() {
        monthOffset.update { it + 1 }
    }

    fun onCategorySelected(categoryId: Long?) {
        selectedCategoryId.value = categoryId
    }

    fun deleteTransaction(transactionId: Long) {
        viewModelScope.launch {
            transactionRepository.deleteTransaction(transactionId)
            budgetReminderScheduler.enqueueImmediateCheck()
        }
    }
}