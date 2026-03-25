package com.example.ledgerapp.notification

import android.app.Notification
import android.service.notification.StatusBarNotification
import com.example.ledgerapp.common.TransactionType
import java.math.BigDecimal
import java.math.RoundingMode
import java.security.MessageDigest

data class ParsedAutoRecord(
    val type: String,
    val amountInCents: Long,
    val note: String,
    val occurredAt: Long,
    val fingerprint: String,
)

object AutoRecordNotificationParser {
    private val supportedPackages = mapOf(
        "com.tencent.mm" to "微信",
        "com.eg.android.AlipayGphone" to "支付宝",
        "com.unionpay" to "云闪付",
    )

    private val amountRegex = Regex("(?:¥|￥|人民币|RMB|CNY)?\\s*([0-9]+(?:\\.[0-9]{1,2})?)\\s*元?")
    private val incomeKeywords = listOf("收款", "收入", "到账", "收到转账", "向你转账", "入账", "收钱")
    private val expenseKeywords = listOf("支出", "付款", "支付", "消费", "转账给", "已支付", "支付成功", "付款成功")

    fun parse(notification: StatusBarNotification): ParsedAutoRecord? {
        val appName = supportedPackages[notification.packageName] ?: return null
        val extras = notification.notification.extras ?: return null
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
        val mergedText = listOf(title, text, subText, bigText)
            .filter { it.isNotBlank() }
            .joinToString(" | ")

        if (mergedText.isBlank()) {
            return null
        }

        val type = detectType(mergedText) ?: return null
        val amountInCents = extractAmountInCents(mergedText) ?: return null
        val note = "[$appName 自动记账] ${buildSummary(title, text, bigText)}"
        val fingerprint = sha256(
            listOf(
                notification.packageName,
                type,
                amountInCents.toString(),
                mergedText,
                notification.postTime.toString(),
            ).joinToString("#"),
        )

        return ParsedAutoRecord(
            type = type,
            amountInCents = amountInCents,
            note = note.take(120),
            occurredAt = notification.postTime.takeIf { it > 0 } ?: System.currentTimeMillis(),
            fingerprint = fingerprint,
        )
    }

    private fun detectType(text: String): String? {
        val incomeScore = incomeKeywords.count { text.contains(it) }
        val expenseScore = expenseKeywords.count { text.contains(it) }

        return when {
            incomeScore > expenseScore && incomeScore > 0 -> TransactionType.INCOME
            expenseScore > incomeScore && expenseScore > 0 -> TransactionType.EXPENSE
            else -> null
        }
    }

    private fun extractAmountInCents(text: String): Long? {
        val match = amountRegex.find(text) ?: return null
        return try {
            BigDecimal(match.groupValues[1])
                .setScale(2, RoundingMode.HALF_UP)
                .movePointRight(2)
                .longValueExact()
                .takeIf { it > 0 }
        } catch (_: NumberFormatException) {
            null
        } catch (_: ArithmeticException) {
            null
        }
    }

    private fun buildSummary(title: String, text: String, bigText: String): String {
        return listOf(title, text, bigText)
            .filter { it.isNotBlank() }
            .joinToString(" - ")
            .replace("\n", " ")
            .trim()
    }

    private fun sha256(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray())
        return digest.joinToString(separator = "") { byte -> "%02x".format(byte) }
    }
}