package com.example.ledgerapp.ui.screen.transactions.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ledgerapp.common.TransactionType
import com.example.ledgerapp.common.monthWindow
import com.example.ledgerapp.data.local.entity.CategoryEntity
import com.example.ledgerapp.data.repository.CategoryRepository
import com.example.ledgerapp.data.repository.TransactionRepository
import com.example.ledgerapp.notification.BudgetReminderScheduler
import com.example.ledgerapp.ui.screen.transactions.model.CategoryFilterOption
import com.example.ledgerapp.ui.screen.transactions.model.TransactionsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TransactionsViewModel @Inject constructor(
    categoryRepository: CategoryRepository,
    private val budgetReminderScheduler: BudgetReminderScheduler,
    private val transactionRepository: TransactionRepository,
) : ViewModel() {
    private val zoneId = ZoneId.systemDefault()
    private val allCategories = categoryRepository.observeAllCategories().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )
    private val monthOffset = MutableStateFlow(0)
    private val selectedType = MutableStateFlow<String?>(null)
    private val selectedCategoryId = MutableStateFlow<Long?>(null)
    private val startDateMillis = MutableStateFlow<Long?>(null)
    private val endDateMillis = MutableStateFlow<Long?>(null)

    private val filters = combine(
        combine(monthOffset, selectedType, selectedCategoryId) { offset, type, categoryId ->
            Triple(offset, type, categoryId)
        },
        combine(startDateMillis, endDateMillis, allCategories) { startDate, endDate, categories ->
            DateAndCategorySnapshot(startDate, endDate, categories)
        },
    ) { primaryFilters, dateAndCategorySnapshot ->
        FilterSnapshot(
            offset = primaryFilters.first,
            type = primaryFilters.second,
            categoryId = primaryFilters.third,
            startDateMillis = dateAndCategorySnapshot.startDateMillis,
            endDateMillis = dateAndCategorySnapshot.endDateMillis,
            categories = dateAndCategorySnapshot.categories,
        )
    }

    val uiState = filters.flatMapLatest { filters ->
        val window = monthWindow(filters.offset, zoneId)
        val visibleCategories = filters.categories.filter { category ->
            filters.type == null || category.type == filters.type
        }
        val effectiveCategoryId = filters.categoryId?.takeIf { selectedId ->
            visibleCategories.any { category -> category.id == selectedId }
        }
        val effectiveStartAt = filters.startDateMillis ?: window.startAt
        val effectiveEndAtExclusive = filters.endDateMillis?.let(::endOfDayExclusive) ?: window.endAtExclusive

        transactionRepository.observeTransactions(
            startAt = effectiveStartAt,
            endAtExclusive = effectiveEndAtExclusive,
            type = filters.type,
            categoryId = effectiveCategoryId,
        ).map { transactions ->
            val categoryOptions = buildList {
                add(CategoryFilterOption(id = null, label = "全部分类"))
                visibleCategories.forEach { category ->
                    add(
                        CategoryFilterOption(
                            id = category.id,
                            label = if (filters.type == null) {
                                category.name + if (category.type == TransactionType.EXPENSE) " · 支出" else " · 收入"
                            } else {
                                category.name
                            },
                        ),
                    )
                }
            }

            TransactionsUiState(
                monthTitle = "${window.monthKey} 交易明细",
                monthStartAt = window.startAt,
                monthEndAtExclusive = window.endAtExclusive,
                selectedType = filters.type,
                selectedCategoryId = effectiveCategoryId,
                startDateMillis = filters.startDateMillis,
                endDateMillis = filters.endDateMillis,
                categoryOptions = categoryOptions,
                totalCount = transactions.size,
                transactions = transactions,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TransactionsUiState(
            monthTitle = "${monthWindow(0, zoneId).monthKey} 交易明细",
            monthStartAt = monthWindow(0, zoneId).startAt,
            monthEndAtExclusive = monthWindow(0, zoneId).endAtExclusive,
        ),
    )

    fun showPreviousMonth() {
        monthOffset.update { it - 1 }
        resetDateRange()
    }

    fun showNextMonth() {
        monthOffset.update { it + 1 }
        resetDateRange()
    }

    fun onTypeSelected(type: String?) {
        selectedType.value = type
        selectedCategoryId.update { currentCategoryId ->
            currentCategoryId?.takeIf { categoryId ->
                allCategories.value.any { category ->
                    category.id == categoryId && (type == null || category.type == type)
                }
            }
        }
    }

    fun onCategorySelected(categoryId: Long?) {
        selectedCategoryId.value = categoryId
    }

    fun onStartDateSelected(dateMillis: Long) {
        val window = currentWindow()
        val normalizedDate = normalizeToLocalDayStart(dateMillis)
            .coerceIn(window.startAt, window.endAtExclusive - DAY_IN_MILLIS)
        startDateMillis.value = normalizedDate
        endDateMillis.update { currentEndDate ->
            currentEndDate?.takeIf { it >= normalizedDate } ?: normalizedDate
        }
    }

    fun onEndDateSelected(dateMillis: Long) {
        val window = currentWindow()
        val normalizedDate = normalizeToLocalDayStart(dateMillis)
            .coerceIn(window.startAt, window.endAtExclusive - DAY_IN_MILLIS)
        endDateMillis.value = normalizedDate
        startDateMillis.update { currentStartDate ->
            currentStartDate?.takeIf { it <= normalizedDate } ?: normalizedDate
        }
    }

    fun resetDateRange() {
        startDateMillis.value = null
        endDateMillis.value = null
    }

    fun deleteTransaction(transactionId: Long) {
        viewModelScope.launch {
            transactionRepository.deleteTransaction(transactionId)
            budgetReminderScheduler.enqueueImmediateCheck()
        }
    }

    private fun currentWindow() = monthWindow(monthOffset.value, zoneId)

    private fun normalizeToLocalDayStart(timestamp: Long): Long {
        return Instant.ofEpochMilli(timestamp)
            .atZone(zoneId)
            .toLocalDate()
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()
    }

    private fun endOfDayExclusive(timestamp: Long): Long {
        return Instant.ofEpochMilli(timestamp)
            .atZone(zoneId)
            .toLocalDate()
            .plusDays(1)
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()
    }

    private data class FilterSnapshot(
        val offset: Int,
        val type: String?,
        val categoryId: Long?,
        val startDateMillis: Long?,
        val endDateMillis: Long?,
        val categories: List<CategoryEntity>,
    )

    private data class DateAndCategorySnapshot(
        val startDateMillis: Long?,
        val endDateMillis: Long?,
        val categories: List<CategoryEntity>,
    )

    companion object {
        private const val DAY_IN_MILLIS = 86_400_000L
    }
}