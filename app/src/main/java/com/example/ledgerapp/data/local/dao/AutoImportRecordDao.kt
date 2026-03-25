package com.example.ledgerapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.ledgerapp.data.local.entity.AutoImportRecordEntity
import com.example.ledgerapp.data.local.model.AutoImportReviewItem
import kotlinx.coroutines.flow.Flow

@Dao
interface AutoImportRecordDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(record: AutoImportRecordEntity): Long

    @Query(
        """
        SELECT EXISTS(
            SELECT 1 FROM auto_import_records
            WHERE fingerprint = :fingerprint
        )
        """
    )
    suspend fun hasFingerprint(fingerprint: String): Boolean

    @Query(
        """
        SELECT r.id,
               r.source_app,
               r.status,
               r.transaction_id,
               COALESCE(t.type, r.type) AS type,
               COALESCE(c.name, r.category_name) AS category_name,
               COALESCE(t.amount_in_cents, r.amount_in_cents) AS amount_in_cents,
               COALESCE(t.note, r.note) AS note,
               r.raw_summary,
               r.occurred_at,
               r.created_at,
               r.reviewed_at,
               COALESCE(t.is_deleted, 0) AS transaction_deleted
        FROM auto_import_records r
        LEFT JOIN transactions t ON t.id = r.transaction_id
        LEFT JOIN categories c ON c.id = t.category_id
        WHERE (:status IS NULL OR r.status = :status)
          AND (:sourceApp IS NULL OR r.source_app = :sourceApp)
        ORDER BY r.created_at DESC, r.id DESC
        """
    )
    fun observeReviewItems(status: String?, sourceApp: String?): Flow<List<AutoImportReviewItem>>

    @Query("SELECT * FROM auto_import_records WHERE id = :recordId LIMIT 1")
    suspend fun getById(recordId: Long): AutoImportRecordEntity?

    @Query(
        """
        UPDATE auto_import_records
        SET status = :status, reviewed_at = :reviewedAt
        WHERE id = :recordId
        """
    )
    suspend fun updateStatus(recordId: Long, status: String, reviewedAt: Long)

    @Query(
        """
        UPDATE auto_import_records
        SET status = :status, reviewed_at = :reviewedAt
        WHERE id IN (:recordIds)
        """
    )
    suspend fun updateStatuses(recordIds: List<Long>, status: String, reviewedAt: Long)

    @Query(
        """
        SELECT * FROM auto_import_records
        WHERE id IN (:recordIds)
        """
    )
    suspend fun getByIds(recordIds: List<Long>): List<AutoImportRecordEntity>
}