package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
  @PrimaryKey val id: String,
  val name: String,
  val type: String, // INCOME, EXPENSE, or BOTH
  val iconKey: String,
  val colorLong: Long,
  val isCustom: Boolean = false,
)

object DefaultCategories {
  val all: List<CategoryEntity> = listOf(
    CategoryEntity(
      id = "food",
      name = "Makanan & Minuman",
      type = "EXPENSE",
      iconKey = "restaurant",
      colorLong = 0xFFF97316L,
    ),
    CategoryEntity(
      id = "transport",
      name = "Transportasi",
      type = "EXPENSE",
      iconKey = "directions_car",
      colorLong = 0xFF0284C7L,
    ),
    CategoryEntity(
      id = "shopping",
      name = "Belanja",
      type = "EXPENSE",
      iconKey = "shopping_bag",
      colorLong = 0xFF9333EAL,
    ),
    CategoryEntity(
      id = "bills",
      name = "Tagihan & Utilitas",
      type = "EXPENSE",
      iconKey = "receipt_long",
      colorLong = 0xFFE11D48L,
    ),
    CategoryEntity(
      id = "entertainment",
      name = "Hiburan",
      type = "EXPENSE",
      iconKey = "movie",
      colorLong = 0xFF6366F1L,
    ),
    CategoryEntity(
      id = "health",
      name = "Kesehatan",
      type = "EXPENSE",
      iconKey = "favorite",
      colorLong = 0xFFEC4899L,
    ),
    CategoryEntity(
      id = "transfer",
      name = "Transfer",
      type = "BOTH",
      iconKey = "swap_horiz",
      colorLong = 0xFF0F766EL,
    ),
    CategoryEntity(
      id = "salary",
      name = "Gaji",
      type = "INCOME",
      iconKey = "payments",
      colorLong = 0xFF059669L,
    ),
    CategoryEntity(
      id = "bonus",
      name = "Bonus & Cashback",
      type = "INCOME",
      iconKey = "card_giftcard",
      colorLong = 0xFFD97706L,
    ),
    CategoryEntity(
      id = "business",
      name = "Penjualan & Usaha",
      type = "INCOME",
      iconKey = "storefront",
      colorLong = 0xFF0D9488L,
    ),
    CategoryEntity(
      id = "other_expense",
      name = "Lainnya",
      type = "EXPENSE",
      iconKey = "category",
      colorLong = 0xFF64748BL,
    ),
    CategoryEntity(
      id = "other_income",
      name = "Pemasukan Lain",
      type = "INCOME",
      iconKey = "savings",
      colorLong = 0xFF10B981L,
    ),
  )

  fun findById(id: String): CategoryEntity {
    return all.firstOrNull { it.id == id } ?: all.first { it.id == "other_expense" }
  }
}
