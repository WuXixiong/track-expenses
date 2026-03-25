package com.example.ledgerapp.data.local.model

import androidx.room.ColumnInfo

data class RecentTransactionItem(
    val id: Long,
    val type: String,
    @ColumnInfo(name = "amount_in_cents")
    val amountInCents: Long,
    val note: String?,
    @ColumnInfo(name = "category_name")
    val categoryName: String,
    @ColumnInfo(name = "occurred_at")
    val occurredAt: Long,
)
