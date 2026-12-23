package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

enum class TransactionType {
  INCOME,
  EXPENSE,
}

enum class InputOrigin {
  MANUAL,
  NOTIFICATION,
}

@Entity(
  tableName = "transactions",
  indices = [
    Index(value = ["remoteSyncKey"], unique = true),
    Index(value = ["dedupFingerprint"]),
    Index(value = ["timestamp"]),
  ],
)
data class TransactionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val remoteSyncKey: String = UUID.randomUUID().toString(),
  val type: String, // TransactionType.name
  val amount: Long,
  val title: String,
  val note: String = "",
  val categoryId: String,
  val sourceApp: String,
  val inputOrigin: String, // InputOrigin.name
  val timestamp: Long = System.currentTimeMillis(),
  val rawNotificationSnippet: String? = null,
  val dedupFingerprint: String? = null,
) {
  val transactionType: TransactionType
    get() = runCatching { TransactionType.valueOf(type) }.getOrDefault(TransactionType.EXPENSE)

  val origin: InputOrigin
    get() = runCatching { InputOrigin.valueOf(inputOrigin) }.getOrDefault(InputOrigin.MANUAL)
}
