package com.example.data.backup

import com.example.data.local.AppPreferences
import com.example.data.model.CategoryEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class BackupSerializer {
  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val adapter = moshi.adapter(BackupPayload::class.java).indent("  ")

  fun encode(
    transactions: List<TransactionEntity>,
    categories: List<CategoryEntity>,
    preferences: AppPreferences,
    exportedAt: Long = System.currentTimeMillis(),
  ): String {
    val payload = BackupPayload(
      schemaVersion = BackupPayload.CURRENT_SCHEMA_VERSION,
      appName = "CatatKas",
      exportedAt = exportedAt,
      autoSaveEnabled = preferences.autoSaveEnabled,
      enabledAppIds = preferences.enabledAppIds.toList().sorted(),
      categories = categories.map { BackupCategoryDto.fromEntity(it) },
      transactions = transactions.map { BackupTransactionDto.fromEntity(it) },
    )
    return adapter.toJson(payload)
  }

  fun decodeAndValidate(json: String, sourceLabel: String, fileName: String): Result<BackupPreview> {
    return runCatching {
      val trimmed = json.trim()
      require(trimmed.startsWith("{")) { "Format file bukan JSON yang valid." }

      val payload = adapter.fromJson(trimmed)
        ?: throw IllegalArgumentException("File JSON tidak dapat dibaca.")

      require(payload.schemaVersion in 1..BackupPayload.CURRENT_SCHEMA_VERSION) {
        "Versi backup (${payload.schemaVersion}) belum didukung aplikasi ini."
      }

      val validTransactions = payload.transactions.filter { tx ->
        tx.amount > 0L && tx.title.isNotBlank() && tx.remoteSyncKey.isNotBlank()
      }

      val sanitizedPayload = payload.copy(transactions = validTransactions)

      val totalIncome = validTransactions
        .filter { it.type == TransactionType.INCOME.name }
        .sumOf { it.amount }
      val totalExpense = validTransactions
        .filter { it.type == TransactionType.EXPENSE.name }
        .sumOf { it.amount }

      BackupPreview(
        sourceLabel = sourceLabel,
        fileName = fileName,
        payload = sanitizedPayload,
        transactionCount = validTransactions.size,
        categoryCount = payload.categories.size,
        totalIncome = totalIncome,
        totalExpense = totalExpense,
        earliestTimestamp = validTransactions.minOfOrNull { it.timestamp },
        latestTimestamp = validTransactions.maxOfOrNull { it.timestamp },
      )
    }
  }
}
