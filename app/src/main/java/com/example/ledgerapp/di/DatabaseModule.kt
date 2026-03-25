package com.example.ledgerapp.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.ledgerapp.common.DefaultCategories
import com.example.ledgerapp.data.local.dao.AutoImportFailureLogDao
import com.example.ledgerapp.data.local.dao.AutoImportRecordDao
import com.example.ledgerapp.data.local.dao.BudgetDao
import com.example.ledgerapp.data.local.dao.CategoryDao
import com.example.ledgerapp.data.local.dao.TransactionDao
import com.example.ledgerapp.data.local.db.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    private val migration1To2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS auto_import_records (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    source_app TEXT NOT NULL,
                    transaction_id INTEGER NOT NULL,
                    status TEXT NOT NULL,
                    type TEXT NOT NULL,
                    category_name TEXT NOT NULL,
                    amount_in_cents INTEGER NOT NULL,
                    note TEXT NOT NULL,
                    raw_summary TEXT NOT NULL,
                    occurred_at INTEGER NOT NULL,
                    fingerprint TEXT NOT NULL,
                    created_at INTEGER NOT NULL,
                    reviewed_at INTEGER
                )
                """.trimIndent(),
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_auto_import_records_fingerprint ON auto_import_records(fingerprint)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_auto_import_records_status ON auto_import_records(status)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_auto_import_records_transaction_id ON auto_import_records(transaction_id)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_auto_import_records_created_at ON auto_import_records(created_at)")
        }
    }

    private val migration2To3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS auto_import_failure_logs (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    source_app TEXT NOT NULL,
                    reason TEXT NOT NULL,
                    title TEXT NOT NULL,
                    summary TEXT NOT NULL,
                    created_at INTEGER NOT NULL
                )
                """.trimIndent(),
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS index_auto_import_failure_logs_source_app ON auto_import_failure_logs(source_app)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_auto_import_failure_logs_reason ON auto_import_failure_logs(reason)")
            db.execSQL("CREATE INDEX IF NOT EXISTS index_auto_import_failure_logs_created_at ON auto_import_failure_logs(created_at)")
        }
    }

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "ledger-app.db",
        )
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    val now = System.currentTimeMillis()
                    DefaultCategories.all.forEach { category ->
                        db.execSQL(
                            """
                            INSERT INTO categories (
                                name,
                                type,
                                icon,
                                color,
                                sort_order,
                                is_default,
                                is_deleted,
                                created_at,
                                updated_at
                            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                            """.trimIndent(),
                            arrayOf(
                                category.name,
                                category.type,
                                category.icon,
                                category.color,
                                category.sortOrder,
                                1,
                                0,
                                now,
                                now,
                            ),
                        )
                    }
                }
            })
            .addMigrations(migration1To2, migration2To3)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideTransactionDao(database: AppDatabase): TransactionDao = database.transactionDao()

    @Provides
    fun provideCategoryDao(database: AppDatabase): CategoryDao = database.categoryDao()

    @Provides
    fun provideBudgetDao(database: AppDatabase): BudgetDao = database.budgetDao()

    @Provides
    fun provideAutoImportRecordDao(database: AppDatabase): AutoImportRecordDao = database.autoImportRecordDao()

    @Provides
    fun provideAutoImportFailureLogDao(database: AppDatabase): AutoImportFailureLogDao = database.autoImportFailureLogDao()
}

