package com.example.ledgerapp.data.repository

import androidx.room.withTransaction
import com.example.ledgerapp.data.local.dao.AutoImportRecordDao
import com.example.ledgerapp.data.local.db.AppDatabase
import com.example.ledgerapp.data.local.entity.AutoImportRecordEntity
import com.example.ledgerapp.data.local.model.AutoImportFailureLogItem
import com.example.ledgerapp.data.local.model.AutoImportReviewItem
import com.example.ledgerapp.notification.ParsedAutoRecord
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class AutoImportReviewRepository @Inject constructor(
    private val autoImportFailureLogRepository: AutoImportFailureLogRepository,
    private val autoImportRecordDao: AutoImportRecordDao,
    private val database: AppDatabase,
    private val transactionRepository: TransactionRepository,
) {
    fun observeReviewItems(status: String?, sourceApp: String?): Flow<List<AutoImportReviewItem>> {
        return autoImportRecordDao.observeReviewItems(status, sourceApp)
    }

    fun observeRecentFailureLogs(sourceApp: String?): Flow<List<AutoImportFailureLogItem>> {
        return autoImportFailureLogRepository.observeRecentLogs(sourceApp)
    }

    suspend fun hasFingerprint(fingerprint: String): Boolean {
        return autoImportRecordDao.hasFingerprint(fingerprint)
    }

    suspend fun importRecord(parsedRecord: ParsedAutoRecord, categoryId: Long): Long {
        return database.withTransaction {
            val transactionId = transactionRepository.addTransaction(
                type = parsedRecord.type,
                amountInCents = parsedRecord.amountInCents,
                categoryId = categoryId,
                note = parsedRecord.note,
                occurredAt = parsedRecord.occurredAt,
            )

            autoImportRecordDao.insert(
                AutoImportRecordEntity(
                    sourceApp = parsedRecord.sourceApp,
                    transactionId = transactionId,
                    status = AutoImportReviewStatus.PENDING,
                    type = parsedRecord.type,
                    categoryName = parsedRecord.categoryName,
                    amountInCents = parsedRecord.amountInCents,
                    note = parsedRecord.note,
                    rawSummary = parsedRecord.rawSummary,
                    occurredAt = parsedRecord.occurredAt,
                    fingerprint = parsedRecord.fingerprint,
                    createdAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    suspend fun confirm(recordId: Long) {
        autoImportRecordDao.updateStatus(recordId, AutoImportReviewStatus.CONFIRMED, System.currentTimeMillis())
    }

    suspend fun confirmAll(recordIds: List<Long>) {
        if (recordIds.isEmpty()) return
        autoImportRecordDao.updateStatuses(recordIds, AutoImportReviewStatus.CONFIRMED, System.currentTimeMillis())
    }

    suspend fun revoke(recordId: Long) {
        val record = autoImportRecordDao.getById(recordId) ?: return
        transactionRepository.deleteTransaction(record.transactionId)
        autoImportRecordDao.updateStatus(recordId, AutoImportReviewStatus.REVOKED, System.currentTimeMillis())
    }

    suspend fun revokeAll(recordIds: List<Long>) {
        if (recordIds.isEmpty()) return
        val records = autoImportRecordDao.getByIds(recordIds)
        records.forEach { record ->
            transactionRepository.deleteTransaction(record.transactionId)
        }
        autoImportRecordDao.updateStatuses(recordIds, AutoImportReviewStatus.REVOKED, System.currentTimeMillis())
    }

    suspend fun logFailure(sourceApp: String, reason: String, title: String, summary: String) {
        autoImportFailureLogRepository.addLog(sourceApp, reason, title, summary)
    }
}

object AutoImportReviewStatus {
    const val PENDING = "PENDING"
    const val CONFIRMED = "CONFIRMED"
    const val REVOKED = "REVOKED"
}

object AutoImportFailureReason {
    const val UNSUPPORTED = "UNSUPPORTED"
    const val EMPTY_CONTENT = "EMPTY_CONTENT"
    const val UNKNOWN_DIRECTION = "UNKNOWN_DIRECTION"
    const val AMOUNT_NOT_FOUND = "AMOUNT_NOT_FOUND"
    const val DUPLICATE = "DUPLICATE"
    const val CATEGORY_NOT_FOUND = "CATEGORY_NOT_FOUND"
}