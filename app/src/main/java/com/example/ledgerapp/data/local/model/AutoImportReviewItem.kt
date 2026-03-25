package com.example.ledgerapp.data.local.model

import androidx.room.ColumnInfo

data class AutoImportReviewItem(
    val id: Long,
    @ColumnInfo(name = "source_app")
    val sourceApp: String,
    val status: String,
    @ColumnInfo(name = "transaction_id")
    val transactionId: Long,
    val type: String,
    @ColumnInfo(name = "category_name")
    val categoryName: String,
    @ColumnInfo(name = "amount_in_cents")
    val amountInCents: Long,
    val note: String,
    @ColumnInfo(name = "raw_summary")
    val rawSummary: String,
    @ColumnInfo(name = "occurred_at")
    val occurredAt: Long,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "reviewed_at")
    val reviewedAt: Long?,
    @ColumnInfo(name = "transaction_deleted")
    val transactionDeleted: Boolean,
)