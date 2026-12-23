package com.example

import com.example.data.local.AppPreferences
import com.example.data.model.DefaultCategories
import com.example.data.model.InputOrigin
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.backup.BackupSerializer
import com.example.domain.CurrencyFormatter
import com.example.domain.NotificationParserEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatatKasCoreLogicTest {

  @Test
  fun parseBcaQrisExpense() {
    val result = NotificationParserEngine.parse(
      packageName = "com.bca.mybca.omni.android",
      sourceAppLabel = "BCA",
      title = "myBCA • QRIS",
      text = "Pembayaran QRIS berhasil sebesar Rp 42.500 di Kopi Kenangan.",
      timestampMillis = 1_760_000_000_000L,
    )
    assertNotNull(result)
    assertEquals(TransactionType.EXPENSE, result!!.type)
    assertEquals(42_500L, result.amount)
    assertEquals("Kopi Kenangan", result.title)
    assertEquals("food", result.categoryId)
  }

  @Test
  fun parseMandiriIncomingTransfer() {
    val result = NotificationParserEngine.parse(
      packageName = "id.bmri.livin",
      sourceAppLabel = "MDR",
      title = "Livin' by Mandiri",
      text = "Transfer masuk sebesar Rp 1.500.000,00 dari BUDI SANTOSO telah diterima.",
      timestampMillis = 1_760_000_000_000L,
    )
    assertNotNull(result)
    assertEquals(TransactionType.INCOME, result!!.type)
    assertEquals(1_500_000L, result.amount)
    assertEquals("BUDI SANTOSO", result.title)
    assertEquals("transfer", result.categoryId)
  }

  @Test
  fun ignoreOtpNoiseNotification() {
    val result = NotificationParserEngine.parse(
      packageName = "com.bca",
      sourceAppLabel = "BCA",
      title = "Kode OTP",
      text = "Jangan berikan kode OTP 123456 untuk transaksi Rp 50.000 kepada siapapun.",
      timestampMillis = 1_760_000_000_000L,
    )
    assertNull(result)
  }

  @Test
  fun dedupFingerprintMatchesWithinWindow() {
    val a = NotificationParserEngine.parse(
      packageName = "id.dana",
      sourceAppLabel = "DNA",
      title = "DANA",
      text = "Kamu menerima Rp 150.000 dari RINA WIJAYA.",
      timestampMillis = 1_760_000_000_000L,
    )
    val b = NotificationParserEngine.parse(
      packageName = "id.dana",
      sourceAppLabel = "DNA",
      title = "DANA",
      text = "Kamu menerima Rp 150.000 dari RINA WIJAYA.",
      timestampMillis = 1_760_000_060_000L, // 1 min later
    )
    assertNotNull(a)
    assertNotNull(b)
    assertEquals(a!!.dedupFingerprint, b!!.dedupFingerprint)
  }

  @Test
  fun backupJsonRoundTripAndValidation() {
    val serializer = BackupSerializer()
    val txList = listOf(
      TransactionEntity(
        id = 1L,
        remoteSyncKey = "sync-key-1",
        type = TransactionType.INCOME.name,
        amount = 5_000_000L,
        title = "Gaji Bulanan",
        categoryId = "salary",
        sourceApp = "BCA",
        inputOrigin = InputOrigin.NOTIFICATION.name,
        timestamp = 1_760_000_000_000L,
      ),
      TransactionEntity(
        id = 2L,
        remoteSyncKey = "sync-key-2",
        type = TransactionType.EXPENSE.name,
        amount = 35_000L,
        title = "Makan Siang Tunai",
        categoryId = "food",
        sourceApp = "Tunai",
        inputOrigin = InputOrigin.MANUAL.name,
        timestamp = 1_760_003_600_000L,
      ),
    )

    val json = serializer.encode(txList, DefaultCategories.all, AppPreferences(), exportedAt = 1_760_005_000_000L)
    val decoded = serializer.decodeAndValidate(json, "Google Drive", "catatkas_test.json")

    assertTrue(decoded.isSuccess)
    val preview = decoded.getOrThrow()
    assertEquals(2, preview.transactionCount)
    assertEquals(5_000_000L, preview.totalIncome)
    assertEquals(35_000L, preview.totalExpense)

    val invalid = serializer.decodeAndValidate("bukan json", "File Lokal", "rusak.json")
    assertTrue(invalid.isFailure)
  }

  @Test
  fun rupiahFormatting() {
    assertEquals("Rp 1.250.000", CurrencyFormatter.formatRupiah(1_250_000L))
    assertEquals("+Rp 50.000", CurrencyFormatter.formatRupiah(50_000L, showPlusSign = true))
    assertEquals("-Rp 25.000", CurrencyFormatter.formatRupiah(-25_000L))
    assertEquals(150_000L, CurrencyFormatter.parseAmountInput("150.000"))
  }
}
