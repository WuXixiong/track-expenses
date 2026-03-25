package com.example.ledgerapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.ledgerapp.data.local.entity.AutoImportFailureLogEntity
import com.example.ledgerapp.data.local.model.AutoImportFailureLogItem
import kotlinx.coroutines.flow.Flow

@Dao
interface AutoImportFailureLogDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(log: AutoImportFailureLogEntity): Long

    @Query(
        """
        SELECT id, source_app, reason, title, summary, created_at
        FROM auto_import_failure_logs
        WHERE (:sourceApp IS NULL OR source_app = :sourceApp)
        ORDER BY created_at DESC, id DESC
        LIMIT :limit
        """
    )
    fun observeRecentLogs(sourceApp: String?, limit: Int = 30): Flow<List<AutoImportFailureLogItem>>
}