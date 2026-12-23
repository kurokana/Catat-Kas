package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
  @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
  fun observeAll(): Flow<List<TransactionEntity>>

  @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
  suspend fun getAllSnapshot(): List<TransactionEntity>

  @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): TransactionEntity?

  @Query("SELECT COUNT(*) FROM transactions WHERE dedupFingerprint = :fingerprint")
  suspend fun countByFingerprint(fingerprint: String): Int

  @Query("SELECT remoteSyncKey FROM transactions")
  suspend fun getAllSyncKeys(): List<String>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(transaction: TransactionEntity): Long

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertAllIgnoreConflicts(transactions: List<TransactionEntity>): List<Long>

  @Update
  suspend fun update(transaction: TransactionEntity)

  @Query("DELETE FROM transactions WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM transactions")
  suspend fun deleteAll()

  @Transaction
  suspend fun replaceAll(transactions: List<TransactionEntity>) {
    deleteAll()
    if (transactions.isNotEmpty()) {
      insertAllIgnoreConflicts(transactions.map { it.copy(id = 0L) })
    }
  }
}
