package com.example.ledgerapp.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.ledgerapp.common.DefaultCategories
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
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideTransactionDao(database: AppDatabase): TransactionDao = database.transactionDao()

    @Provides
    fun provideCategoryDao(database: AppDatabase): CategoryDao = database.categoryDao()

    @Provides
    fun provideBudgetDao(database: AppDatabase): BudgetDao = database.budgetDao()
}

