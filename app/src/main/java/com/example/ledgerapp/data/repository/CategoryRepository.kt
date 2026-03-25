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
    fun observeCategoriesByType(type: String): Flow<List<CategoryEntity>> {
        return categoryDao.observeCategoriesByType(type)
    }
}
