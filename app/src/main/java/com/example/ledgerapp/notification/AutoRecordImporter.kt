package com.example.ledgerapp.notification

import android.service.notification.StatusBarNotification
import com.example.ledgerapp.common.TransactionType
import com.example.ledgerapp.data.repository.AutoImportFailureReason
import com.example.ledgerapp.data.repository.AutoImportReviewRepository
import com.example.ledgerapp.data.repository.CategoryRepository
import com.example.ledgerapp.data.settings.SettingsRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AutoRecordImporter @Inject constructor(
    private val autoImportReviewRepository: AutoImportReviewRepository,
    private val budgetReminderScheduler: BudgetReminderScheduler,
    private val categoryRepository: CategoryRepository,
    private val settingsRepository: SettingsRepository,
) {
    suspend fun importFrom(notification: StatusBarNotification) {
        if (!settingsRepository.isAutoRecordEnabled()) {
            return
        }

        val inspectionResult = AutoRecordNotificationParser.inspect(notification)
        val parsedRecord = when (inspectionResult) {
            is AutoRecordInspectionResult.Success -> inspectionResult.record
            is AutoRecordInspectionResult.Failure -> {
                if (inspectionResult.reason != AutoImportFailureReason.UNSUPPORTED) {
                    autoImportReviewRepository.logFailure(
                        sourceApp = inspectionResult.sourceApp,
                        reason = inspectionResult.reason,
                        title = inspectionResult.title,
                        summary = inspectionResult.summary,
                    )
                }
                return
            }
        }

        if (autoImportReviewRepository.hasFingerprint(parsedRecord.fingerprint)) {
            autoImportReviewRepository.logFailure(
                sourceApp = parsedRecord.sourceApp,
                reason = AutoImportFailureReason.DUPLICATE,
                title = parsedRecord.sourceApp,
                summary = parsedRecord.rawSummary,
            )
            return
        }

        val categoryId = categoryRepository.getCategoryIdByNameAndType(
            name = parsedRecord.categoryName,
            type = parsedRecord.type,
        ) ?: categoryRepository.getCategoryIdByNameAndType(
            name = "其他",
            type = parsedRecord.type,
        ) ?: run {
            autoImportReviewRepository.logFailure(
                sourceApp = parsedRecord.sourceApp,
                reason = AutoImportFailureReason.CATEGORY_NOT_FOUND,
                title = parsedRecord.sourceApp,
                summary = parsedRecord.rawSummary,
            )
            return
        }

        autoImportReviewRepository.importRecord(parsedRecord, categoryId)

        if (parsedRecord.type == TransactionType.EXPENSE) {
            budgetReminderScheduler.enqueueImmediateCheck()
        }
    }
}