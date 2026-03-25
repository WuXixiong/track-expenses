package com.example.ledgerapp.notification

import android.app.Notification
import android.service.notification.StatusBarNotification

data class ParsedAutoRecord(
    val sourceApp: String,
    val type: String,
    val categoryName: String,
    val amountInCents: Long,
    val note: String,
    val rawSummary: String,
    val occurredAt: Long,
    val fingerprint: String,
)

object AutoRecordNotificationParser {
    fun parse(notification: StatusBarNotification): ParsedAutoRecord? {
        val extras = notification.notification.extras ?: return null
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        return AutoRecordContentParser.parse(
            packageName = notification.packageName,
            title = title,
            text = text,
            subText = subText,
            bigText = bigText,
            postTime = notification.postTime.takeIf { it > 0 } ?: System.currentTimeMillis(),
        )
    }

    fun inspect(notification: StatusBarNotification): AutoRecordInspectionResult {
        val extras = notification.notification.extras
        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val subText = extras?.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString().orEmpty()
        val bigText = extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()

        return AutoRecordContentParser.inspect(
            packageName = notification.packageName,
            title = title,
            text = text,
            subText = subText,
            bigText = bigText,
            postTime = notification.postTime.takeIf { it > 0 } ?: System.currentTimeMillis(),
        )
    }
}