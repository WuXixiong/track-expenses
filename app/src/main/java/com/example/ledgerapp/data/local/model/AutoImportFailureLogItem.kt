package com.example.ledgerapp.data.local.model

import androidx.room.ColumnInfo

data class AutoImportFailureLogItem(
    val id: Long,
    @ColumnInfo(name = "source_app")
    val sourceApp: String,
    val reason: String,
    val title: String,
    val summary: String,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
)