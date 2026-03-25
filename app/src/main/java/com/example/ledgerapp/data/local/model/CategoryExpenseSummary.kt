package com.example.ledgerapp.data.local.model

import androidx.room.ColumnInfo

data class CategoryExpenseSummary(
    @ColumnInfo(name = "category_name")
    val categoryName: String,
    @ColumnInfo(name = "total_amount_in_cents")
    val totalAmountInCents: Long,
)
