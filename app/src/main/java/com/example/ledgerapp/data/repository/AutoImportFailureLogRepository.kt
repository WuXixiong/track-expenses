package com.example.ledgerapp.data.repository

import com.example.ledgerapp.data.local.dao.AutoImportFailureLogDao
import com.example.ledgerapp.data.local.entity.AutoImportFailureLogEntity
import com.example.ledgerapp.data.local.model.AutoImportFailureLogItem
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class AutoImportFailureLogRepository @Inject constructor(
    private val autoImportFailureLogDao: AutoImportFailureLogDao,
) {
    fun observeRecentLogs(sourceApp: String?): Flow<List<AutoImportFailureLogItem>> {
        return autoImportFailureLogDao.observeRecentLogs(sourceApp)
    }

    suspend fun addLog(
        sourceApp: String,
        reason: String,
        title: String,
        summary: String,
    ) {
        autoImportFailureLogDao.insert(
            AutoImportFailureLogEntity(
                sourceApp = sourceApp,
                reason = reason,
                title = title.take(120),
                summary = summary.take(240),
                createdAt = System.currentTimeMillis(),
            ),
        )
    }
}