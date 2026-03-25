package com.example.ledgerapp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "auto_import_failure_logs",
    indices = [
        Index(value = ["source_app"]),
        Index(value = ["reason"]),
        Index(value = ["created_at"]),
    ],
)
data class AutoImportFailureLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "source_app")
    val sourceApp: String,
    val reason: String,
    val title: String,
    val summary: String,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
)