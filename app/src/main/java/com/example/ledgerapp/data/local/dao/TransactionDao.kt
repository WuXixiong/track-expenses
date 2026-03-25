package com.example.ledgerapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ledgerapp.data.local.entity.TransactionEntity
import com.example.ledgerapp.data.local.model.CategoryExpenseSummary
import com.example.ledgerapp.data.local.model.DailyExpenseSummary
import com.example.ledgerapp.data.local.model.RecentTransactionItem
import com.example.ledgerapp.data.local.model.TransactionListItem
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE id = :transactionId LIMIT 1")
    suspend fun getById(transactionId: Long): TransactionEntity?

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
        SELECT t.id,
               t.type,
               t.amount_in_cents,
               t.note,
               c.name AS category_name,
               t.occurred_at
        FROM transactions t
        INNER JOIN categories c ON c.id = t.category_id
        WHERE t.is_deleted = 0
        ORDER BY t.occurred_at DESC, t.id DESC
        LIMIT :limit
        """
    )
    fun observeRecentTransactionItems(limit: Int = 20): Flow<List<RecentTransactionItem>>

    @Query(
        """
        SELECT * FROM transactions
        WHERE is_deleted = 0 AND occurred_at >= :monthStart AND occurred_at < :monthEndExclusive
        ORDER BY occurred_at DESC, id DESC
        """
    )
    fun observeTransactionsForMonth(monthStart: Long, monthEndExclusive: Long): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT t.id,
               t.type,
               t.amount_in_cents,
               t.note,
               c.name AS category_name,
               t.occurred_at
        FROM transactions t
        INNER JOIN categories c ON c.id = t.category_id
        WHERE t.is_deleted = 0
          AND t.occurred_at >= :startAt AND t.occurred_at < :endAtExclusive
                    AND (:type IS NULL OR t.type = :type)
          AND (:categoryId IS NULL OR t.category_id = :categoryId)
        ORDER BY t.occurred_at DESC, t.id DESC
        """
    )
    fun observeTransactionItems(
        startAt: Long,
        endAtExclusive: Long,
                type: String?,
        categoryId: Long?,
    ): Flow<List<TransactionListItem>>

    @Query(
        """
        SELECT COALESCE(SUM(amount_in_cents), 0)
        FROM transactions
        WHERE is_deleted = 0
          AND type = :type
                    AND occurred_at >= :startAt AND occurred_at < :endAtExclusive
        """
    )
        fun observeTotalAmountByType(type: String, startAt: Long, endAtExclusive: Long): Flow<Long>

        @Query(
                """
                SELECT COALESCE(SUM(amount_in_cents), 0)
                FROM transactions
                WHERE is_deleted = 0
                    AND type = :type
                    AND occurred_at >= :startAt AND occurred_at < :endAtExclusive
                """
        )
        suspend fun getTotalAmountByType(type: String, startAt: Long, endAtExclusive: Long): Long

    @Query(
        """
        SELECT c.name AS category_name, COALESCE(SUM(t.amount_in_cents), 0) AS total_amount_in_cents
        FROM transactions t
        INNER JOIN categories c ON c.id = t.category_id
        WHERE t.is_deleted = 0
          AND t.type = 'EXPENSE'
                    AND t.occurred_at >= :monthStart AND t.occurred_at < :monthEndExclusive
        GROUP BY t.category_id
        ORDER BY total_amount_in_cents DESC
        """
    )
    fun observeExpenseSummaryByCategory(monthStart: Long, monthEndExclusive: Long): Flow<List<CategoryExpenseSummary>>

    @Query(
        """
        SELECT ((occurred_at / :dayMillis) * :dayMillis) AS day_start,
               COALESCE(SUM(amount_in_cents), 0) AS total_amount_in_cents
        FROM transactions
        WHERE is_deleted = 0
          AND type = 'EXPENSE'
                    AND occurred_at >= :monthStart AND occurred_at < :monthEndExclusive
        GROUP BY day_start
        ORDER BY day_start ASC
        """
    )
    fun observeDailyExpenseSummary(
        monthStart: Long,
        monthEndExclusive: Long,
        dayMillis: Long = 86_400_000L,
    ): Flow<List<DailyExpenseSummary>>
}
