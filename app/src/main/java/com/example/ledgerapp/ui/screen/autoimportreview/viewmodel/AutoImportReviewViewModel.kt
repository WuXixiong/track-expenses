package com.example.ledgerapp.ui.screen.autoimportreview.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
    private val message = MutableStateFlow<String?>(null)

    val uiState = combine(
        selectedStatus,
        message,
    ) { status, toastMessage ->
        status to toastMessage
    }.flatMapLatest { (status, toastMessage) ->
        autoImportReviewRepository.observeReviewItems(status).combine(message) { items, latestMessage ->
            AutoImportReviewUiState(
                selectedStatus = status,
                items = items,
                message = latestMessage ?: toastMessage,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AutoImportReviewUiState(),
    )

    fun onStatusSelected(status: String?) {
        selectedStatus.value = status
    }

    fun confirm(recordId: Long) {
        viewModelScope.launch {
            autoImportReviewRepository.confirm(recordId)
            message.value = "已确认这条自动导入记录"
        }
    }

    fun revoke(recordId: Long) {
        viewModelScope.launch {
            autoImportReviewRepository.revoke(recordId)
            budgetReminderScheduler.enqueueImmediateCheck()
            message.value = "已撤销并删除对应记账"
        }
    }

    fun dismissMessage() {
        message.value = null
    }
}