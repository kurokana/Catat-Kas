package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.model.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
  @Query("SELECT * FROM categories ORDER BY isCustom ASC, name ASC")
  fun observeAll(): Flow<List<CategoryEntity>>

  @Query("SELECT * FROM categories ORDER BY isCustom ASC, name ASC")
  suspend fun getAllSnapshot(): List<CategoryEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(categories: List<CategoryEntity>)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertAllIgnore(categories: List<CategoryEntity>)

  @Query("DELETE FROM categories")
  suspend fun deleteAll()

  @Transaction
  suspend fun replaceAll(categories: List<CategoryEntity>) {
    deleteAll()
    if (categories.isNotEmpty()) {
      insertAll(categories)
    }
  }
}
