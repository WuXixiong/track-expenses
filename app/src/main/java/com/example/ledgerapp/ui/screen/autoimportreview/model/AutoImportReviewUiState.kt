package com.example.ledgerapp.ui.screen.autoimportreview.model

import com.example.ledgerapp.data.local.model.AutoImportReviewItem
import com.example.ledgerapp.data.repository.AutoImportReviewStatus

data class AutoImportReviewUiState(
    val selectedStatus: String? = null,
    val statusOptions: List<ReviewStatusOption> = listOf(
        ReviewStatusOption(null, "全部"),
        ReviewStatusOption(AutoImportReviewStatus.PENDING, "待确认"),
        ReviewStatusOption(AutoImportReviewStatus.CONFIRMED, "已确认"),
        ReviewStatusOption(AutoImportReviewStatus.REVOKED, "已撤销"),
    ),
    val items: List<AutoImportReviewItem> = emptyList(),
    val message: String? = null,
)

data class ReviewStatusOption(
    val value: String?,
    val label: String,
)