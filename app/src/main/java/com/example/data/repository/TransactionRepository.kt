package com.example.data.repository

import com.example.data.local.CatatKasDatabase
import com.example.data.model.CategoryEntity
import com.example.data.model.DefaultCategories
import com.example.data.model.TransactionEntity
import kotlinx.coroutines.flow.Flow

class TransactionRepository(private val database: CatatKasDatabase) {
  private val transactionDao = database.transactionDao()
  private val categoryDao = database.categoryDao()

  val transactionsFlow: Flow<List<TransactionEntity>> = transactionDao.observeAll()
  val categoriesFlow: Flow<List<CategoryEntity>> = categoryDao.observeAll()

  suspend fun getTransactionsSnapshot(): List<TransactionEntity> = transactionDao.getAllSnapshot()

  suspend fun getCategoriesSnapshot(): List<CategoryEntity> {
    val existing = categoryDao.getAllSnapshot()
    return if (existing.isEmpty()) DefaultCategories.all else existing
  }

  suspend fun insert(transaction: TransactionEntity): Long {
    return transactionDao.insert(transaction)
  }

  suspend fun insertFromNotificationIfUnique(transaction: TransactionEntity): Boolean {
    val fp = transaction.dedupFingerprint
    if (fp != null && transactionDao.countByFingerprint(fp) > 0) {
      return false
    }
    transactionDao.insert(transaction)
    return true
  }

  suspend fun update(transaction: TransactionEntity) {
    transactionDao.update(transaction)
  }

  suspend fun deleteById(id: Long) {
    transactionDao.deleteById(id)
  }

  suspend fun mergeBackupData(
    transactions: List<TransactionEntity>,
    categories: List<CategoryEntity>,
  ): Int {
    if (categories.isNotEmpty()) {
      categoryDao.insertAllIgnore(categories)
    }
    val existingKeys = transactionDao.getAllSyncKeys().toSet()
    val newTransactions = transactions
      .filter { it.remoteSyncKey !in existingKeys }
      .map { it.copy(id = 0L) }
    if (newTransactions.isNotEmpty()) {
      transactionDao.insertAllIgnoreConflicts(newTransactions)
    }
    return newTransactions.size
  }

  suspend fun replaceAllBackupData(
    transactions: List<TransactionEntity>,
    categories: List<CategoryEntity>,
  ): Int {
    database.replaceAllData(transactions = transactions, categories = categories)
    return transactions.size
  }
}
