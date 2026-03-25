package com.example.ledgerapp.ui.screen.autoimportreview.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ledgerapp.data.repository.AutoImportReviewStatus
import com.example.ledgerapp.notification.BudgetReminderScheduler
import com.example.ledgerapp.data.repository.AutoImportReviewRepository
import com.example.ledgerapp.ui.screen.autoimportreview.model.AutoImportReviewUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AutoImportReviewViewModel @Inject constructor(
    private val autoImportReviewRepository: AutoImportReviewRepository,
    private val budgetReminderScheduler: BudgetReminderScheduler,
) : ViewModel() {
    private val selectedStatus = MutableStateFlow<String?>(null)
    private val selectedSourceApp = MutableStateFlow<String?>(null)
    private val selectedRecordIds = MutableStateFlow<Set<Long>>(emptySet())
    private val message = MutableStateFlow<String?>(null)

    val uiState = combine(
        selectedStatus,
        selectedSourceApp,
        selectedRecordIds,
        message,
    ) { status, sourceApp, recordIds, toastMessage ->
        UiFilters(status, sourceApp, recordIds, toastMessage)
    }.flatMapLatest { filters ->
        combine(
            autoImportReviewRepository.observeReviewItems(filters.status, filters.sourceApp),
            autoImportReviewRepository.observeRecentFailureLogs(filters.sourceApp),
            message,
        ) { items, failureLogs, latestMessage ->
            val visiblePendingIds = items
                .filter { it.status == AutoImportReviewStatus.PENDING && !it.transactionDeleted }
                .map { it.id }
                .toSet()
            AutoImportReviewUiState(
                selectedStatus = filters.status,
                selectedSourceApp = filters.sourceApp,
                selectedRecordIds = filters.selectedRecordIds.intersect(visiblePendingIds),
                items = items,
                failureLogs = failureLogs,
                message = latestMessage ?: filters.toastMessage,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AutoImportReviewUiState(),
    )

    fun onStatusSelected(status: String?) {
        selectedStatus.value = status
        selectedRecordIds.value = emptySet()
    }

    fun onSourceSelected(sourceApp: String?) {
        selectedSourceApp.value = sourceApp
        selectedRecordIds.value = emptySet()
    }

    fun toggleRecordSelection(recordId: Long) {
        selectedRecordIds.update { currentIds ->
            if (recordId in currentIds) currentIds - recordId else currentIds + recordId
        }
    }

    fun selectAllPendingVisible() {
        val pendingIds = uiState.value.items
            .filter { it.status == AutoImportReviewStatus.PENDING && !it.transactionDeleted }
            .map { it.id }
            .toSet()
        selectedRecordIds.value = pendingIds
    }

    fun clearSelection() {
        selectedRecordIds.value = emptySet()
    }

    fun confirm(recordId: Long) {
        viewModelScope.launch {
            autoImportReviewRepository.confirm(recordId)
            message.value = "已确认这条自动导入记录"
        }
    }

    fun confirmSelected() {
        viewModelScope.launch {
            autoImportReviewRepository.confirmAll(selectedRecordIds.value.toList())
            val count = selectedRecordIds.value.size
            selectedRecordIds.value = emptySet()
            message.value = "已批量确认 $count 条记录"
        }
    }

    fun revoke(recordId: Long) {
        viewModelScope.launch {
            autoImportReviewRepository.revoke(recordId)
            budgetReminderScheduler.enqueueImmediateCheck()
            message.value = "已撤销并删除对应记账"
        }
    }

    fun revokeSelected() {
        viewModelScope.launch {
            val recordIds = selectedRecordIds.value.toList()
            autoImportReviewRepository.revokeAll(recordIds)
            budgetReminderScheduler.enqueueImmediateCheck()
            val count = recordIds.size
            selectedRecordIds.value = emptySet()
            message.value = "已批量撤销 $count 条记录"
        }
    }

    fun dismissMessage() {
        message.value = null
    }

    private data class UiFilters(
        val status: String?,
        val sourceApp: String?,
        val selectedRecordIds: Set<Long>,
        val toastMessage: String?,
    )
}