package com.example.ledgerapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ledgerapp.data.local.entity.TransactionEntity
import com.example.ledgerapp.data.local.model.CategoryExpenseSummary
import com.example.ledgerapp.data.local.model.DailyExpenseSummary
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query(
        """
        UPDATE transactions
        SET is_deleted = 1, updated_at = :updatedAt
        WHERE id = :transactionId
        """
    )
    suspend fun softDelete(transactionId: Long, updatedAt: Long)

    @Query(
        """
        SELECT * FROM transactions
        WHERE is_deleted = 0
        ORDER BY occurred_at DESC, id DESC
        LIMIT :limit
        """
    )
    fun observeRecentTransactions(limit: Int = 20): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT * FROM transactions
        WHERE is_deleted = 0 AND occurred_at BETWEEN :monthStart AND :monthEnd
        ORDER BY occurred_at DESC, id DESC
        """
    )
    fun observeTransactionsForMonth(monthStart: Long, monthEnd: Long): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT COALESCE(SUM(amount_in_cents), 0)
        FROM transactions
        WHERE is_deleted = 0
          AND type = :type
          AND occurred_at BETWEEN :startAt AND :endAt
        """
    )
    fun observeTotalAmountByType(type: String, startAt: Long, endAt: Long): Flow<Long>

    @Query(
        """
        SELECT c.name AS category_name, COALESCE(SUM(t.amount_in_cents), 0) AS total_amount_in_cents
        FROM transactions t
        INNER JOIN categories c ON c.id = t.category_id
        WHERE t.is_deleted = 0
          AND t.type = 'EXPENSE'
          AND t.occurred_at BETWEEN :monthStart AND :monthEnd
        GROUP BY t.category_id
        ORDER BY total_amount_in_cents DESC
        """
    )
    fun observeExpenseSummaryByCategory(monthStart: Long, monthEnd: Long): Flow<List<CategoryExpenseSummary>>

    @Query(
        """
        SELECT ((occurred_at / :dayMillis) * :dayMillis) AS day_start,
               COALESCE(SUM(amount_in_cents), 0) AS total_amount_in_cents
        FROM transactions
        WHERE is_deleted = 0
          AND type = 'EXPENSE'
          AND occurred_at BETWEEN :monthStart AND :monthEnd
        GROUP BY day_start
        ORDER BY day_start ASC
        """
    )
    fun observeDailyExpenseSummary(
        monthStart: Long,
        monthEnd: Long,
        dayMillis: Long = 86_400_000L,
    ): Flow<List<DailyExpenseSummary>>
}
