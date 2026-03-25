package com.example.ledgerapp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "budgets",
    indices = [Index(value = ["month_key"], unique = true)],
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "month_key")
    val monthKey: String,
    @ColumnInfo(name = "amount_in_cents")
    val amountInCents: Long,
    @ColumnInfo(name = "warning_threshold_percent")
    val warningThresholdPercent: Int,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
)
