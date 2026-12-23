package com.example.data.backup

import com.example.data.model.CategoryEntity
import com.example.data.model.TransactionEntity
import com.squareup.moshi.JsonClass

enum class RestoreMode {
  MERGE,
  REPLACE,
}

@JsonClass(generateAdapter = true)
data class BackupTransactionDto(
  val remoteSyncKey: String,
  val type: String,
  val amount: Long,
  val title: String,
  val note: String = "",
  val categoryId: String,
  val sourceApp: String,
  val inputOrigin: String,
  val timestamp: Long,
  val rawNotificationSnippet: String? = null,
  val dedupFingerprint: String? = null,
) {
  fun toEntity(): TransactionEntity {
    return TransactionEntity(
      id = 0L,
      remoteSyncKey = remoteSyncKey,
      type = type,
      amount = amount,
      title = title,
      note = note,
      categoryId = categoryId,
      sourceApp = sourceApp,
      inputOrigin = inputOrigin,
      timestamp = timestamp,
      rawNotificationSnippet = rawNotificationSnippet,
      dedupFingerprint = dedupFingerprint,
    )
  }

  companion object {
    fun fromEntity(entity: TransactionEntity): BackupTransactionDto {
      return BackupTransactionDto(
        remoteSyncKey = entity.remoteSyncKey,
        type = entity.type,
        amount = entity.amount,
        title = entity.title,
        note = entity.note,
        categoryId = entity.categoryId,
        sourceApp = entity.sourceApp,
        inputOrigin = entity.inputOrigin,
        timestamp = entity.timestamp,
        rawNotificationSnippet = entity.rawNotificationSnippet,
        dedupFingerprint = entity.dedupFingerprint,
      )
    }
  }
}

@JsonClass(generateAdapter = true)
data class BackupCategoryDto(
  val id: String,
  val name: String,
  val type: String,
  val iconKey: String,
  val colorLong: Long,
  val isCustom: Boolean = false,
) {
  fun toEntity(): CategoryEntity {
    return CategoryEntity(
      id = id,
      name = name,
      type = type,
      iconKey = iconKey,
      colorLong = colorLong,
      isCustom = isCustom,
    )
  }

  companion object {
    fun fromEntity(entity: CategoryEntity): BackupCategoryDto {
      return BackupCategoryDto(
        id = entity.id,
        name = entity.name,
        type = entity.type,
        iconKey = entity.iconKey,
        colorLong = entity.colorLong,
        isCustom = entity.isCustom,
      )
    }
  }
}

@JsonClass(generateAdapter = true)
data class BackupPayload(
  val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
  val appName: String = "CatatKas",
  val exportedAt: Long,
  val autoSaveEnabled: Boolean = true,
  val enabledAppIds: List<String> = emptyList(),
  val categories: List<BackupCategoryDto> = emptyList(),
  val transactions: List<BackupTransactionDto> = emptyList(),
) {
  companion object {
    const val CURRENT_SCHEMA_VERSION = 1
  }
}

data class DriveBackupFile(
  val id: String,
  val name: String,
  val modifiedTime: String?,
  val sizeBytes: Long?,
)

data class BackupPreview(
  val sourceLabel: String,
  val fileName: String,
  val payload: BackupPayload,
  val transactionCount: Int,
  val categoryCount: Int,
  val totalIncome: Long,
  val totalExpense: Long,
  val earliestTimestamp: Long?,
  val latestTimestamp: Long?,
)
