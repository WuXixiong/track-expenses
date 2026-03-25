package com.example.ledgerapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.ledgerapp.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(category: CategoryEntity): Long

    @Update
    suspend fun update(category: CategoryEntity)

    @Query(
        """
        SELECT * FROM categories
        WHERE type = :type AND is_deleted = 0
        ORDER BY sort_order ASC, id ASC
        """
    )
    fun observeCategoriesByType(type: String): Flow<List<CategoryEntity>>

    @Query(
        """
        SELECT * FROM categories
        WHERE is_deleted = 0
        ORDER BY type ASC, sort_order ASC, id ASC
        """
    )
    fun observeAllCategories(): Flow<List<CategoryEntity>>

    @Query(
        """
        SELECT COALESCE(MAX(sort_order), -1)
        FROM categories
        WHERE type = :type AND is_deleted = 0
        """
    )
    suspend fun getMaxSortOrder(type: String): Int

    @Query(
        """
        UPDATE categories
        SET is_deleted = 1, updated_at = :updatedAt
        WHERE id = :categoryId AND is_default = 0
        """
    )
    suspend fun softDelete(categoryId: Long, updatedAt: Long)

    @Query("SELECT * FROM categories WHERE id = :categoryId LIMIT 1")
    suspend fun getById(categoryId: Long): CategoryEntity?

    @Query(
        """
        SELECT id FROM categories
        WHERE name = :name AND type = :type AND is_deleted = 0
        ORDER BY is_default DESC, sort_order ASC, id ASC
        LIMIT 1
        """
    )
    suspend fun getCategoryIdByNameAndType(name: String, type: String): Long?
}
