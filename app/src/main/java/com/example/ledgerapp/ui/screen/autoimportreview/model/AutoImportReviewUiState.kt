package com.example.ledgerapp.ui.screen.autoimportreview.model

import com.example.ledgerapp.data.local.model.AutoImportFailureLogItem
import com.example.ledgerapp.data.local.model.AutoImportReviewItem
import com.example.ledgerapp.data.repository.AutoImportReviewStatus

data class AutoImportReviewUiState(
    val selectedStatus: String? = null,
    val selectedSourceApp: String? = null,
    val statusOptions: List<ReviewStatusOption> = listOf(
        ReviewStatusOption(null, "全部"),
        ReviewStatusOption(AutoImportReviewStatus.PENDING, "待确认"),
        ReviewStatusOption(AutoImportReviewStatus.CONFIRMED, "已确认"),
        ReviewStatusOption(AutoImportReviewStatus.REVOKED, "已撤销"),
    ),
    val sourceOptions: List<ReviewSourceOption> = listOf(
        ReviewSourceOption(null, "全部来源"),
        ReviewSourceOption("微信", "微信"),
        ReviewSourceOption("支付宝", "支付宝"),
        ReviewSourceOption("云闪付", "云闪付"),
    ),
    val selectedRecordIds: Set<Long> = emptySet(),
    val items: List<AutoImportReviewItem> = emptyList(),
    val failureLogs: List<AutoImportFailureLogItem> = emptyList(),
    val message: String? = null,
)

data class ReviewStatusOption(
    val value: String?,
    val label: String,
)

data class ReviewSourceOption(
    val value: String?,
    val label: String,
)