package com.example.todolist.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.todolist.data.entity.Category
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Insert
    suspend fun insertCategory(category: Category): Long

    @Update
    suspend fun updateCategory(category: Category)

    @Delete
    suspend fun deleteCategory(category: Category)

    @Query("SELECT * FROM categories WHERE user_id = :userId ORDER BY name ASC")
    fun getCategoriesByUser(userId: Int): Flow<List<Category>>

    @Query("SELECT COUNT(*) FROM categories WHERE user_id = :userId")
    suspend fun countByUser(userId: Int): Int
}
