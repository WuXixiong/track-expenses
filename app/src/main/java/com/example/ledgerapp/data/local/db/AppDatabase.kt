package com.example.ledgerapp.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.ledgerapp.data.local.dao.AutoImportRecordDao
import com.example.ledgerapp.data.local.dao.AutoImportFailureLogDao
import com.example.ledgerapp.data.local.dao.BudgetDao
import com.example.ledgerapp.data.local.dao.CategoryDao
import com.example.ledgerapp.data.local.dao.TransactionDao
import com.example.ledgerapp.data.local.entity.AutoImportFailureLogEntity
import com.example.ledgerapp.data.local.entity.AutoImportRecordEntity
import com.example.ledgerapp.data.local.entity.BudgetEntity
import com.example.ledgerapp.data.local.entity.CategoryEntity
import com.example.ledgerapp.data.local.entity.TransactionEntity

@Database(
    entities = [
        TransactionEntity::class,
        CategoryEntity::class,
        BudgetEntity::class,
        AutoImportRecordEntity::class,
        AutoImportFailureLogEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun budgetDao(): BudgetDao
    abstract fun autoImportRecordDao(): AutoImportRecordDao
    abstract fun autoImportFailureLogDao(): AutoImportFailureLogDao
}
