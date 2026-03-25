package com.example.ledgerapp.data.repository

import com.example.ledgerapp.data.local.dao.BudgetDao
import com.example.ledgerapp.data.local.entity.BudgetEntity
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class BudgetRepository @Inject constructor(
    private val budgetDao: BudgetDao,
) {
    fun observeBudgetForMonth(monthKey: String): Flow<BudgetEntity?> {
        return budgetDao.observeBudgetForMonth(monthKey)
    }

    suspend fun getBudgetForMonth(monthKey: String): BudgetEntity? {
        return budgetDao.getBudgetForMonth(monthKey)
    }

    suspend fun saveBudget(
        monthKey: String,
        amountInCents: Long,
        warningThresholdPercent: Int,
    ) {
        val now = System.currentTimeMillis()
        val existingBudget = budgetDao.getBudgetForMonth(monthKey)
        budgetDao.upsert(
            BudgetEntity(
                id = existingBudget?.id ?: 0,
                monthKey = monthKey,
                amountInCents = amountInCents,
                warningThresholdPercent = warningThresholdPercent,
                createdAt = existingBudget?.createdAt ?: now,
                updatedAt = now,
            ),
        )
    }
}
