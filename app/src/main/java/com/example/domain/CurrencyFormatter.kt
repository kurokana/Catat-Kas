package com.example.domain

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object CurrencyFormatter {
  private val idLocale = Locale.forLanguageTag("id-ID")

  fun formatRupiah(amount: Long, showPlusSign: Boolean = false): String {
    val formatter = NumberFormat.getNumberInstance(idLocale)
    val absFormatted = formatter.format(abs(amount))
    val sign = when {
      amount < 0 -> "-"
      showPlusSign && amount > 0 -> "+"
      else -> ""
    }
    return "${sign}Rp $absFormatted"
  }

  fun formatCompactRupiah(amount: Long): String {
    val absVal = abs(amount)
    val sign = if (amount < 0) "-" else ""
    return when {
      absVal >= 1_000_000_000L -> {
        val value = absVal / 1_000_000_000.0
        "${sign}Rp ${String.format(idLocale, "%.1f", value)} M"
      }
      absVal >= 1_000_000L -> {
        val value = absVal / 1_000_000.0
        "${sign}Rp ${String.format(idLocale, "%.1f", value)} jt"
      }
      absVal >= 1_000L -> {
        val value = absVal / 1_000.0
        "${sign}Rp ${String.format(idLocale, "%.0f", value)} rb"
      }
      else -> formatRupiah(amount)
    }
  }

  fun formatThousandsInput(rawDigits: String): String {
    val clean = rawDigits.filter { it.isDigit() }.trimStart('0')
    if (clean.isEmpty()) return ""
    val value = clean.toLongOrNull() ?: return ""
    return NumberFormat.getNumberInstance(idLocale).format(value)
  }

  fun parseAmountInput(formatted: String): Long {
    val clean = formatted.filter { it.isDigit() }
    return clean.toLongOrNull() ?: 0L
  }

  fun formatMonthYear(year: Int, monthZeroIndexed: Int): String {
    val cal = Calendar.getInstance().apply {
      set(Calendar.YEAR, year)
      set(Calendar.MONTH, monthZeroIndexed)
      set(Calendar.DAY_OF_MONTH, 1)
    }
    return SimpleDateFormat("MMMM yyyy", idLocale).format(cal.time)
  }

  fun formatShortDate(timestamp: Long): String {
    return SimpleDateFormat("d MMM yyyy", idLocale).format(Date(timestamp))
  }

  fun formatDateTime(timestamp: Long): String {
    return SimpleDateFormat("d MMM yyyy, HH:mm", idLocale).format(Date(timestamp))
  }

  fun formatTimeOnly(timestamp: Long): String {
    return SimpleDateFormat("HH:mm", idLocale).format(Date(timestamp))
  }

  fun formatBackupFileTimestamp(timestamp: Long): String {
    return SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(timestamp))
  }

  fun formatRelativeDayLabel(timestamp: Long, nowMillis: Long = System.currentTimeMillis()): String {
    val target = Calendar.getInstance().apply { timeInMillis = timestamp }
    val today = Calendar.getInstance().apply { timeInMillis = nowMillis }

    fun sameDay(a: Calendar, b: Calendar): Boolean {
      return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
        a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }

    if (sameDay(target, today)) return "Hari Ini"

    val yesterday = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
    if (sameDay(target, yesterday)) return "Kemarin"

    return SimpleDateFormat("EEEE, d MMM yyyy", idLocale).format(Date(timestamp))
  }

  fun formatFileSize(bytes: Long?): String {
    if (bytes == null || bytes <= 0L) return "-"
    return when {
      bytes >= 1024L * 1024L -> String.format(idLocale, "%.2f MB", bytes / (1024.0 * 1024.0))
      bytes >= 1024L -> String.format(idLocale, "%.1f KB", bytes / 1024.0)
      else -> "$bytes B"
    }
  }
}
