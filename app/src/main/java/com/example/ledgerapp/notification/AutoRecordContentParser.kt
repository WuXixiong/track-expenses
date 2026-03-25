package com.example.ledgerapp.notification

import com.example.ledgerapp.common.TransactionType
import com.example.ledgerapp.data.repository.AutoImportFailureReason
import java.math.BigDecimal
import java.math.RoundingMode
import java.security.MessageDigest

object AutoRecordContentParser {
    private val supportedRules = listOf(
        AppRule(
            packageName = "com.tencent.mm",
            appName = "微信",
            incomeKeywords = listOf("微信收款", "微信支付收款", "收款到账", "收到转账", "零钱到账", "收钱到账"),
            expenseKeywords = listOf("微信支付", "支付成功", "付款成功", "向商家付款", "转账给", "已支付"),
        ),
        AppRule(
            packageName = "com.eg.android.AlipayGphone",
            appName = "支付宝",
            incomeKeywords = listOf("收钱到账", "支付宝到账", "收款成功", "到账通知", "转账到账", "余额宝收益"),
            expenseKeywords = listOf("支付宝付款", "付款成功", "支付成功", "交易付款", "转账成功", "付款给"),
        ),
        AppRule(
            packageName = "com.unionpay",
            appName = "云闪付",
            incomeKeywords = listOf("收款到账", "入账通知", "到账", "转入", "收入"),
            expenseKeywords = listOf("云闪付付款", "支付成功", "付款成功", "消费", "转账成功", "已支付"),
        ),
    )

    private val amountRegexes = listOf(
        Regex("(?:支付|付款|收款|到账|收入|支出|消费|转账)[^0-9¥￥]*(?:¥|￥|人民币|RMB|CNY)?\\s*([0-9]+(?:\\.[0-9]{1,2})?)"),
        Regex("(?:¥|￥|人民币|RMB|CNY)\\s*([0-9]+(?:\\.[0-9]{1,2})?)"),
        Regex("([0-9]+(?:\\.[0-9]{1,2})?)\\s*元"),
    )

    fun inspect(
        packageName: String,
        title: String,
        text: String,
        subText: String = "",
        bigText: String = "",
        postTime: Long = System.currentTimeMillis(),
    ): AutoRecordInspectionResult {
        val rule = supportedRules.firstOrNull { it.packageName == packageName }
            ?: return AutoRecordInspectionResult.Failure("未知来源", AutoImportFailureReason.UNSUPPORTED, title, mergeText(title, text, subText, bigText))
        val mergedText = listOf(title, text, subText, bigText)
            .filter { it.isNotBlank() }
            .joinToString(" | ")

        if (mergedText.isBlank()) {
            return AutoRecordInspectionResult.Failure(rule.appName, AutoImportFailureReason.EMPTY_CONTENT, title, mergedText)
        }

        val type = detectType(rule, mergedText)
            ?: return AutoRecordInspectionResult.Failure(rule.appName, AutoImportFailureReason.UNKNOWN_DIRECTION, title, mergedText)
        val amountInCents = extractAmountInCents(mergedText)
            ?: return AutoRecordInspectionResult.Failure(rule.appName, AutoImportFailureReason.AMOUNT_NOT_FOUND, title, mergedText)
        val summary = buildSummary(title, text, bigText)
        val categoryName = AutoRecordTextClassifier.suggestCategory(type, summary)
        val note = "[${rule.appName} 自动记账] $summary"
        val fingerprint = sha256(
            listOf(
                packageName,
                type,
                categoryName,
                amountInCents.toString(),
                mergedText,
                postTime.toString(),
            ).joinToString("#"),
        )

        return AutoRecordInspectionResult.Success(
            ParsedAutoRecord(
                sourceApp = rule.appName,
                type = type,
                categoryName = categoryName,
                amountInCents = amountInCents,
                note = note.take(120),
                rawSummary = summary.take(200),
                occurredAt = postTime,
                fingerprint = fingerprint,
            ),
        )
    }

    fun parse(
        packageName: String,
        title: String,
        text: String,
        subText: String = "",
        bigText: String = "",
        postTime: Long = System.currentTimeMillis(),
    ): ParsedAutoRecord? {
        return when (
            val result = inspect(packageName, title, text, subText, bigText, postTime)
        ) {
            is AutoRecordInspectionResult.Success -> result.record
            is AutoRecordInspectionResult.Failure -> null
        }
    }

    fun supportedSourceApp(packageName: String): String? {
        return supportedRules.firstOrNull { it.packageName == packageName }?.appName
    }

    private fun detectType(rule: AppRule, text: String): String? {
        val incomeScore = rule.incomeKeywords.count { text.contains(it) }
        val expenseScore = rule.expenseKeywords.count { text.contains(it) }

        if (text.contains("退款") || text.contains("退回") || text.contains("退还")) {
            return TransactionType.INCOME
        }

        return when {
            incomeScore > expenseScore && incomeScore > 0 -> TransactionType.INCOME
            expenseScore > incomeScore && expenseScore > 0 -> TransactionType.EXPENSE
            else -> null
        }
    }

    private fun extractAmountInCents(text: String): Long? {
        amountRegexes.forEach { regex ->
            val match = regex.find(text) ?: return@forEach
            try {
                return BigDecimal(match.groupValues[1])
                    .setScale(2, RoundingMode.HALF_UP)
                    .movePointRight(2)
                    .longValueExact()
                    .takeIf { it > 0 }
            } catch (_: NumberFormatException) {
            } catch (_: ArithmeticException) {
            }
        }
        return null
    }

    private fun buildSummary(title: String, text: String, bigText: String): String {
        return listOf(title, text, bigText)
            .filter { it.isNotBlank() }
            .joinToString(" - ")
            .replace("\n", " ")
            .trim()
    }

    private fun mergeText(title: String, text: String, subText: String, bigText: String): String {
        return listOf(title, text, subText, bigText)
            .filter { it.isNotBlank() }
            .joinToString(" | ")
            .take(240)
    }

    private fun sha256(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray())
        return digest.joinToString(separator = "") { byte -> "%02x".format(byte) }
    }

    private data class AppRule(
        val packageName: String,
        val appName: String,
        val incomeKeywords: List<String>,
        val expenseKeywords: List<String>,
    )
}

sealed interface AutoRecordInspectionResult {
    data class Success(val record: ParsedAutoRecord) : AutoRecordInspectionResult

    data class Failure(
        val sourceApp: String,
        val reason: String,
        val title: String,
        val summary: String,
    ) : AutoRecordInspectionResult
}