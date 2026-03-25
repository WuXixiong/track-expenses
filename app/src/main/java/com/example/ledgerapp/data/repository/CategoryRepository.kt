package com.example.ledgerapp.data.repository

import com.example.ledgerapp.data.local.dao.CategoryDao
import com.example.ledgerapp.data.local.entity.CategoryEntity
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class CategoryRepository @Inject constructor(
    private val categoryDao: CategoryDao,
) {
    suspend fun getCategoryIdByNameAndType(name: String, type: String): Long? {
        return categoryDao.getCategoryIdByNameAndType(name, type)
    }

    fun observeAllCategories(): Flow<List<CategoryEntity>> {
        return categoryDao.observeAllCategories()
    }

    fun observeCategoriesByType(type: String): Flow<List<CategoryEntity>> {
        return categoryDao.observeCategoriesByType(type)
    }

    suspend fun saveCategory(
        categoryId: Long?,
        name: String,
        type: String,
    ) {
        val trimmedName = name.trim()
        val now = System.currentTimeMillis()

        if (categoryId == null) {
            val nextSortOrder = categoryDao.getMaxSortOrder(type) + 1
            categoryDao.insert(
                CategoryEntity(
                    name = trimmedName,
                    type = type,
                    icon = if (type == "EXPENSE") "custom_expense" else "custom_income",
                    color = if (type == "EXPENSE") "#5C7AEA" else "#2E9B6C",
                    sortOrder = nextSortOrder,
                    isDefault = false,
                    createdAt = now,
                    updatedAt = now,
                ),
            )
            return
        }

        val existing = categoryDao.getById(categoryId) ?: return
        categoryDao.update(
            existing.copy(
                name = trimmedName,
                updatedAt = now,
            ),
        )
    }

    suspend fun hideCategory(categoryId: Long) {
        categoryDao.softDelete(categoryId, System.currentTimeMillis())
    }
}
