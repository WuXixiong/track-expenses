package com.example.ledgerapp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "auto_import_records",
    indices = [
        Index(value = ["fingerprint"], unique = true),
        Index(value = ["status"]),
        Index(value = ["transaction_id"]),
        Index(value = ["created_at"]),
    ],
)
data class AutoImportRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "source_app")
    val sourceApp: String,
    @ColumnInfo(name = "transaction_id")
    val transactionId: Long,
    val status: String,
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
    val fingerprint: String,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "reviewed_at")
    val reviewedAt: Long? = null,
)