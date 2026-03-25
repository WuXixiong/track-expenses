package com.example.ledgerapp.data.repository

import com.example.ledgerapp.common.TransactionType
import com.example.ledgerapp.data.local.dao.TransactionDao
import com.example.ledgerapp.data.local.entity.TransactionEntity
import com.example.ledgerapp.data.local.model.CategoryExpenseSummary
import com.example.ledgerapp.data.local.model.DailyExpenseSummary
import com.example.ledgerapp.data.local.model.RecentTransactionItem
import com.example.ledgerapp.data.local.model.TransactionListItem
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao,
) {
    suspend fun addTransaction(
        type: String,
        amountInCents: Long,
        categoryId: Long,
        note: String?,
        occurredAt: Long,
    ): Long {
        val now = System.currentTimeMillis()
        return transactionDao.insert(
            TransactionEntity(
                type = type,
                amountInCents = amountInCents,
                categoryId = categoryId,
                note = note?.takeIf { it.isNotBlank() },
                occurredAt = occurredAt,
                createdAt = now,
                updatedAt = now,
            ),
        )
    }

    suspend fun getTransactionById(transactionId: Long): TransactionEntity? {
        return transactionDao.getById(transactionId)
    }

    suspend fun updateTransaction(
        transactionId: Long,
        type: String,
        amountInCents: Long,
        categoryId: Long,
        note: String?,
    ) {
        val existing = transactionDao.getById(transactionId) ?: return
        transactionDao.update(
            existing.copy(
                type = type,
                amountInCents = amountInCents,
                categoryId = categoryId,
                note = note?.takeIf { it.isNotBlank() },
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deleteTransaction(transactionId: Long) {
        transactionDao.softDelete(transactionId, System.currentTimeMillis())
    }

    suspend fun getMonthlyExpenseTotal(startAt: Long, endAtExclusive: Long): Long {
        return transactionDao.getTotalAmountByType(TransactionType.EXPENSE, startAt, endAtExclusive)
    }

    fun observeRecentTransactions(limit: Int = 20): Flow<List<RecentTransactionItem>> {
        return transactionDao.observeRecentTransactionItems(limit)
    }

    fun observeTransactions(
        startAt: Long,
        endAtExclusive: Long,
        type: String?,
        categoryId: Long?,
    ): Flow<List<TransactionListItem>> {
        return transactionDao.observeTransactionItems(startAt, endAtExclusive, type, categoryId)
    }

    fun observeMonthlyExpense(startAt: Long, endAtExclusive: Long): Flow<Long> {
        return transactionDao.observeTotalAmountByType(TransactionType.EXPENSE, startAt, endAtExclusive)
    }

    fun observeMonthlyIncome(startAt: Long, endAtExclusive: Long): Flow<Long> {
        return transactionDao.observeTotalAmountByType(TransactionType.INCOME, startAt, endAtExclusive)
    }

    fun observeMonthlyExpenseByCategory(
        startAt: Long,
        endAtExclusive: Long,
    ): Flow<List<CategoryExpenseSummary>> {
        return transactionDao.observeExpenseSummaryByCategory(startAt, endAtExclusive)
    }

    fun observeDailyExpenseSummary(
        startAt: Long,
        endAtExclusive: Long,
    ): Flow<List<DailyExpenseSummary>> {
        return transactionDao.observeDailyExpenseSummary(startAt, endAtExclusive)
    }
}

