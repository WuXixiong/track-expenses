package com.example.ledgerapp.ui.screen.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ledgerapp.common.currentMonthWindow
import com.example.ledgerapp.data.repository.TransactionRepository
import com.example.ledgerapp.ui.screen.home.model.HomeUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class HomeViewModel @Inject constructor(
    transactionRepository: TransactionRepository,
) : ViewModel() {
    private val monthWindow = currentMonthWindow()

    val uiState = combine(
        transactionRepository.observeMonthlyExpense(monthWindow.startAt, monthWindow.endAtExclusive),
        transactionRepository.observeMonthlyIncome(monthWindow.startAt, monthWindow.endAtExclusive),
        transactionRepository.observeRecentTransactions(),
    ) { expense, income, recentTransactions ->
        HomeUiState(
            monthlyExpenseInCents = expense,
            monthlyIncomeInCents = income,
            recentTransactions = recentTransactions,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )
}
