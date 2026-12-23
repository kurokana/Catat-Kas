package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.CategoryEntity
import com.example.data.model.DefaultCategories
import com.example.data.model.TransactionEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
  entities = [TransactionEntity::class, CategoryEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class CatatKasDatabase : RoomDatabase() {
  abstract fun transactionDao(): TransactionDao
  abstract fun categoryDao(): CategoryDao

  @Transaction
  open suspend fun replaceAllData(
    transactions: List<TransactionEntity>,
    categories: List<CategoryEntity>,
  ) {
    categoryDao().replaceAll(if (categories.isEmpty()) DefaultCategories.all else categories)
    transactionDao().replaceAll(transactions)
  }

  companion object {
    @Volatile
    private var INSTANCE: CatatKasDatabase? = null

    fun getInstance(context: Context): CatatKasDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
      }
    }

    private fun buildDatabase(context: Context): CatatKasDatabase {
      lateinit var db: CatatKasDatabase
      db = Room.databaseBuilder(
        context,
        CatatKasDatabase::class.java,
        "catatkas_database",
      )
        .addCallback(
          object : Callback() {
            override fun onCreate(supportDb: SupportSQLiteDatabase) {
              super.onCreate(supportDb)
              CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                db.categoryDao().insertAllIgnore(DefaultCategories.all)
              }
            }
          },
        )
        .build()
      return db
    }
  }
}
