package com.example.ledgerapp.notification

import android.service.notification.StatusBarNotification
import com.example.ledgerapp.common.TransactionType
import com.example.ledgerapp.data.repository.CategoryRepository
import com.example.ledgerapp.data.repository.TransactionRepository
import com.example.ledgerapp.data.settings.SettingsRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AutoRecordImporter @Inject constructor(
    private val budgetReminderScheduler: BudgetReminderScheduler,
    private val categoryRepository: CategoryRepository,
    private val settingsRepository: SettingsRepository,
    private val transactionRepository: TransactionRepository,
) {
    suspend fun importFrom(notification: StatusBarNotification) {
        if (!settingsRepository.isAutoRecordEnabled()) {
            return
        }

        val parsedRecord = AutoRecordNotificationParser.parse(notification) ?: return
        if (settingsRepository.hasAutoRecordFingerprint(parsedRecord.fingerprint)) {
            return
        }

        val categoryId = categoryRepository.getCategoryIdByNameAndType(
            name = parsedRecord.categoryName,
            type = parsedRecord.type,
        ) ?: categoryRepository.getCategoryIdByNameAndType(
            name = "其他",
            type = parsedRecord.type,
        ) ?: return

        transactionRepository.addTransaction(
            type = parsedRecord.type,
            amountInCents = parsedRecord.amountInCents,
            categoryId = categoryId,
            note = parsedRecord.note,
            occurredAt = parsedRecord.occurredAt,
        )
        settingsRepository.rememberAutoRecordFingerprint(parsedRecord.fingerprint)

        if (parsedRecord.type == TransactionType.EXPENSE) {
            budgetReminderScheduler.enqueueImmediateCheck()
        }
    }
}