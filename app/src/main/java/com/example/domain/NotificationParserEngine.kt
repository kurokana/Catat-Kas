package com.example.domain

import com.example.data.model.InputOrigin
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import java.security.MessageDigest
import java.util.Locale

data class ParsedTransactionResult(
  val type: TransactionType,
  val amount: Long,
  val title: String,
  val categoryId: String,
  val sourceApp: String,
  val rawSnippet: String,
  val dedupFingerprint: String,
) {
  fun toEntity(timestamp: Long = System.currentTimeMillis()): TransactionEntity {
    return TransactionEntity(
      type = type.name,
      amount = amount,
      title = title,
      note = "Tercatat otomatis dari notifikasi $sourceApp",
      categoryId = categoryId,
      sourceApp = sourceApp,
      inputOrigin = InputOrigin.NOTIFICATION.name,
      timestamp = timestamp,
      rawNotificationSnippet = rawSnippet.take(360),
      dedupFingerprint = dedupFingerprint,
    )
  }
}

object NotificationParserEngine {

  private val amountRegex = Regex(
    pattern = """(?:rp\.?|idr)\s*([0-9][0-9.,]*[0-9]|[0-9]+)""",
    options = setOf(RegexOption.IGNORE_CASE),
  )

  private val incomeKeywords = listOf(
    "uang masuk",
    "dana masuk",
    "transfer masuk",
    "saldo masuk",
    "berhasil diterima",
    "telah diterima",
    "menerima",
    "terima transfer",
    "top up berhasil",
    "topup berhasil",
    "isi saldo berhasil",
    "cashback",
    "refund",
    "pengembalian dana",
    "gaji",
    "salary",
    "kredit",
    "credited",
    "received",
    "bunga tabungan",
    "bonus",
  )

  private val expenseKeywords = listOf(
    "pembayaran",
    "bayar",
    "berhasil dikirim",
    "transfer keluar",
    "uang keluar",
    "dana keluar",
    "transaksi berhasil",
    "transaksi qris",
    "pembelian",
    "auto debet",
    "autodebet",
    "debit",
    "debet",
    "tarik tunai",
    "saldo berkurang",
    "terpotong",
    "potongan",
    "biaya admin",
    "kamu kirim",
    "kamu bayar",
    "paid",
    "payment",
    "purchase",
    "sent",
    "charged",
    "qris",
    "belanja",
  )

  private val ignoreNoiseKeywords = listOf(
    "kode otp",
    "jangan berikan kode",
    "verification code",
    "login berhasil",
    "login baru",
    "promo",
    "diskon hingga",
    "voucher",
    "menunggu pembayaran",
    "segera bayar",
    "pengingat",
    "gagal",
    "dibatalkan",
    "expired",
    "kedaluwarsa",
  )

  private val merchantPatterns = listOf(
    Regex("""\bdi\s+([A-Za-z0-9][A-Za-z0-9\s.&'\-]{2,36}?)(?:\s+sebesar|\s+berhasil|\s+telah|\s+senilai|[.,]|$)""", RegexOption.IGNORE_CASE),
    Regex("""\bke\s+([A-Za-z0-9][A-Za-z0-9\s.&'\-]{2,36}?)(?:\s+sebesar|\s+berhasil|\s+telah|\s+senilai|[.,]|$)""", RegexOption.IGNORE_CASE),
    Regex("""\bkepada\s+([A-Za-z0-9][A-Za-z0-9\s.&'\-]{2,36}?)(?:\s+sebesar|\s+berhasil|\s+telah|\s+senilai|[.,]|$)""", RegexOption.IGNORE_CASE),
    Regex("""\bdari\s+([A-Za-z0-9][A-Za-z0-9\s.&'\-]{2,36}?)(?:\s+sebesar|\s+berhasil|\s+telah|\s+senilai|[.,]|$)""", RegexOption.IGNORE_CASE),
  )

  fun parse(
    packageName: String,
    sourceAppLabel: String,
    title: String,
    text: String,
    timestampMillis: Long = System.currentTimeMillis(),
    skipNoiseFilter: Boolean = false,
  ): ParsedTransactionResult? {
    val combined = listOf(title.trim(), text.trim())
      .filter { it.isNotEmpty() }
      .joinToString(" • ")
    if (combined.isBlank()) return null

    val lower = combined.lowercase(Locale.forLanguageTag("id-ID"))

    // Skip OTP, promos, failed or unpaid reminders unless testing manually
    if (!skipNoiseFilter && ignoreNoiseKeywords.any { lower.contains(it) }) {
      val clearlyPaid = lower.contains("pembayaran berhasil") ||
        lower.contains("uang masuk") ||
        lower.contains("transfer masuk")
      if (!clearlyPaid) return null
    }

    val amount = extractLargestRupiahAmount(combined) ?: return null
    if (amount <= 0L) return null

    val type = detectTransactionType(lower) ?: return null
    val merchantTitle = extractMerchantOrTitle(text, title, sourceAppLabel, type)
    val categoryId = inferCategoryId(lower, type)
    val fingerprint = buildFingerprint(packageName, type, amount, combined, timestampMillis)

    return ParsedTransactionResult(
      type = type,
      amount = amount,
      title = merchantTitle,
      categoryId = categoryId,
      sourceApp = sourceAppLabel,
      rawSnippet = combined,
      dedupFingerprint = fingerprint,
    )
  }

  private fun extractLargestRupiahAmount(text: String): Long? {
    val matches = amountRegex.findAll(text).mapNotNull { match ->
      parseIndonesianNumber(match.groupValues[1])
    }.filter { it >= 100L } // filter out tiny noise numbers like "Rp 0" or "Rp 1"
      .toList()
    return matches.maxOrNull()
  }

  internal fun parseIndonesianNumber(rawToken: String): Long? {
    var s = rawToken.trim().trimEnd('.', ',')
    if (s.isEmpty()) return null

    // Handle decimal cents like ",00" or ".00" at the end
    if (Regex("""[.,]\d{2}$""").containsMatchIn(s)) {
      s = s.dropLast(3)
    }

    val digitsOnly = s.replace(".", "").replace(",", "")
    return digitsOnly.toLongOrNull()
  }

  private fun detectTransactionType(lowerText: String): TransactionType? {
    val incomeScore = incomeKeywords.count { lowerText.contains(it) }
    val expenseScore = expenseKeywords.count { lowerText.contains(it) }

    return when {
      incomeScore > expenseScore -> TransactionType.INCOME
      expenseScore > incomeScore -> TransactionType.EXPENSE
      incomeScore > 0 && expenseScore > 0 -> {
        // Tie-breaker: specific Indonesian phrases override generic "transaksi berhasil"
        if (lowerText.contains("masuk") || lowerText.contains("diterima") || lowerText.contains("menerima") || lowerText.contains("cashback")) {
          TransactionType.INCOME
        } else {
          TransactionType.EXPENSE
        }
      }
      else -> null
    }
  }

  private fun extractMerchantOrTitle(
    bodyText: String,
    notifTitle: String,
    sourceAppLabel: String,
    type: TransactionType,
  ): String {
    for (pattern in merchantPatterns) {
      val match = pattern.find(bodyText)
      if (match != null) {
        val candidate = match.groupValues[1].trim()
          .replace(Regex("""\s+"""), " ")
          .trimEnd('.', ',', '-')
        if (candidate.length >= 2 && !candidate.equals("rp", ignoreCase = true)) {
          return candidate.take(42)
        }
      }
    }

    val cleanedTitle = notifTitle.trim()
      .replace(sourceAppLabel, "", ignoreCase = true)
      .trim(' ', '•', '-', ':')
    if (cleanedTitle.length >= 3) {
      return cleanedTitle.take(42)
    }

    return if (type == TransactionType.INCOME) {
      "Pemasukan $sourceAppLabel"
    } else {
      "Transaksi $sourceAppLabel"
    }
  }

  private fun inferCategoryId(lowerText: String, type: TransactionType): String {
    if (type == TransactionType.INCOME) {
      return when {
        listOf("gaji", "salary", "payroll").any { lowerText.contains(it) } -> "salary"
        listOf("cashback", "bonus", "reward", "refund", "bunga").any { lowerText.contains(it) } -> "bonus"
        listOf("penjualan", "pembayaran dari", "order").any { lowerText.contains(it) } -> "business"
        lowerText.contains("transfer") -> "transfer"
        else -> "other_income"
      }
    }

    return when {
      listOf("kopi", "coffee", "resto", "warung", "makan", "cafe", "gofood", "grabfood", "shopeefood", "mcd", "kfc", "bakmi", "padang", "bakery").any { lowerText.contains(it) } -> "food"
      listOf("grab", "gojek", "goride", "gocar", "bluebird", "taxi", "parkir", "toll", "tol", "pertamina", "shell", "bensin", "kai", "kereta", "mrt", "transjakarta").any { lowerText.contains(it) } -> "transport"
      listOf("pln", "listrik", "pdam", "air", "bpjs", "indihome", "biznet", "telkomsel", "xl", "indosat", "pulsa", "paket data", "token", "tagihan", "cicilan", "pajak").any { lowerText.contains(it) } -> "bills"
      listOf("shopee", "tokopedia", "lazada", "blibli", "alfamart", "indomaret", "superindo", "hypermart", "uniqlo", "ikea", "belanja", "marketplace").any { lowerText.contains(it) } -> "shopping"
      listOf("netflix", "spotify", "youtube", "bioskop", "cgv", "xxi", "steam", "game", "vidio", "disney").any { lowerText.contains(it) } -> "entertainment"
      listOf("apotek", "kimia farma", "rumah sakit", "klinik", "dokter", "halodoc", "alodokter", "guardian", "watson").any { lowerText.contains(it) } -> "health"
      listOf("transfer", "kirim").any { lowerText.contains(it) } -> "transfer"
      else -> "other_expense"
    }
  }

  private fun buildFingerprint(
    packageName: String,
    type: TransactionType,
    amount: Long,
    combinedText: String,
    timestampMillis: Long,
  ): String {
    // Bucket into 5-minute window to deduplicate repeated/updated notifications
    val timeBucket = timestampMillis / (5 * 60 * 1000L)
    val normalized = combinedText.lowercase(Locale.US).replace(Regex("""\s+"""), " ").trim()
    val payload = "$packageName|${type.name}|$amount|$timeBucket|$normalized"
    val digest = MessageDigest.getInstance("SHA-256").digest(payload.toByteArray())
    return digest.take(12).joinToString("") { "%02x".format(it) }
  }
}
