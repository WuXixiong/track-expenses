package com.example.ledgerapp.data.local.model

import androidx.room.ColumnInfo

data class DailyExpenseSummary(
    @ColumnInfo(name = "day_start")
    val dayStart: Long,
    @ColumnInfo(name = "total_amount_in_cents")
    val totalAmountInCents: Long,
)
