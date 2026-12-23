package com.example.data.model

enum class AppGroup(val label: String) {
  MAJOR_BANK("Bank Besar"),
  DIGITAL_BANK("Bank Digital"),
  EWALLET("E-Wallet"),
}

data class SupportedFinancialApp(
  val id: String,
  val displayName: String,
  val shortCode: String,
  val group: AppGroup,
  val packageNames: Set<String>,
  val sampleNotificationTitle: String,
  val sampleNotificationText: String,
)

object FinancialAppRegistry {
  val apps: List<SupportedFinancialApp> = listOf(
    // Bank Besar
    SupportedFinancialApp(
      id = "bca",
      displayName = "BCA (myBCA / BCA mobile)",
      shortCode = "BCA",
      group = AppGroup.MAJOR_BANK,
      packageNames = setOf("com.bca", "com.bca.mybca.omni.android"),
      sampleNotificationTitle = "myBCA • QRIS",
      sampleNotificationText = "Pembayaran QRIS berhasil sebesar Rp 42.500 di Kopi Kenangan.",
    ),
    SupportedFinancialApp(
      id = "mandiri",
      displayName = "Livin' by Mandiri",
      shortCode = "MDR",
      group = AppGroup.MAJOR_BANK,
      packageNames = setOf("id.bmri.livin", "com.bankmandiri.mandirionline"),
      sampleNotificationTitle = "Livin' by Mandiri",
      sampleNotificationText = "Transfer masuk sebesar Rp 1.500.000 dari BUDI SANTOSO telah diterima.",
    ),
    SupportedFinancialApp(
      id = "bri",
      displayName = "BRImo (BRI)",
      shortCode = "BRI",
      group = AppGroup.MAJOR_BANK,
      packageNames = setOf("id.co.bri.brimo"),
      sampleNotificationTitle = "BRImo",
      sampleNotificationText = "Transaksi pembayaran listrik PLN sebesar Rp 250.000 berhasil.",
    ),
    SupportedFinancialApp(
      id = "bni",
      displayName = "BNI (wondr / BNI Mobile)",
      shortCode = "BNI",
      group = AppGroup.MAJOR_BANK,
      packageNames = setOf("src.com.bni", "id.bni.wondr"),
      sampleNotificationTitle = "wondr by BNI",
      sampleNotificationText = "Pembayaran berhasil Rp 89.000 di Alfamart Sudirman.",
    ),
    // Bank Digital
    SupportedFinancialApp(
      id = "jago",
      displayName = "Bank Jago",
      shortCode = "JGO",
      group = AppGroup.DIGITAL_BANK,
      packageNames = setOf("com.jago.digitalBanking"),
      sampleNotificationTitle = "Bank Jago",
      sampleNotificationText = "Kamu bayar Rp 38.000 ke Warung Padang Sederhana.",
    ),
    SupportedFinancialApp(
      id = "seabank",
      displayName = "SeaBank",
      shortCode = "SEA",
      group = AppGroup.DIGITAL_BANK,
      packageNames = setOf("id.co.bankbkemobile.digitalbank"),
      sampleNotificationTitle = "SeaBank",
      sampleNotificationText = "Uang masuk Rp 750.000 dari PT MAJU BERSAMA.",
    ),
    SupportedFinancialApp(
      id = "blu",
      displayName = "blu by BCA Digital",
      shortCode = "BLU",
      group = AppGroup.DIGITAL_BANK,
      packageNames = setOf("com.bcadigital.blu"),
      sampleNotificationTitle = "blu by BCA Digital",
      sampleNotificationText = "Transaksi QRIS di Indomaret sebesar Rp 54.000 berhasil.",
    ),
    SupportedFinancialApp(
      id = "jenius",
      displayName = "Jenius (SMBC)",
      shortCode = "JNS",
      group = AppGroup.DIGITAL_BANK,
      packageNames = setOf("com.btpn.dc"),
      sampleNotificationTitle = "Jenius",
      sampleNotificationText = "Pembayaran berhasil Rp 120.000 di Netflix Subscription.",
    ),
    // E-Wallet
    SupportedFinancialApp(
      id = "gopay",
      displayName = "GoPay / Gojek",
      shortCode = "GPY",
      group = AppGroup.EWALLET,
      packageNames = setOf("com.gojek.gopay", "com.gojek.app"),
      sampleNotificationTitle = "GoPay",
      sampleNotificationText = "Pembayaran GoFood Rp 47.000 berhasil.",
    ),
    SupportedFinancialApp(
      id = "ovo",
      displayName = "OVO",
      shortCode = "OVO",
      group = AppGroup.EWALLET,
      packageNames = setOf("ovo.id"),
      sampleNotificationTitle = "OVO",
      sampleNotificationText = "Kamu berhasil bayar Rp 28.000 di GrabBike.",
    ),
    SupportedFinancialApp(
      id = "dana",
      displayName = "DANA",
      shortCode = "DNA",
      group = AppGroup.EWALLET,
      packageNames = setOf("id.dana"),
      sampleNotificationTitle = "DANA",
      sampleNotificationText = "Kamu menerima Rp 150.000 dari RINA WIJAYA.",
    ),
    SupportedFinancialApp(
      id = "shopeepay",
      displayName = "ShopeePay",
      shortCode = "SPY",
      group = AppGroup.EWALLET,
      packageNames = setOf("com.shopee.id"),
      sampleNotificationTitle = "ShopeePay",
      sampleNotificationText = "Pembayaran Rp 115.000 di Shopee Marketplace berhasil.",
    ),
  )

  val defaultEnabledIds: Set<String> = apps.map { it.id }.toSet()

  fun findByPackage(packageName: String): SupportedFinancialApp? {
    return apps.firstOrNull { packageName in it.packageNames }
  }

  fun findById(id: String): SupportedFinancialApp? {
    return apps.firstOrNull { it.id == id }
  }

  val manualSourceOptions: List<String> = listOf(
    "Tunai",
    "BCA",
    "Livin' by Mandiri",
    "BRImo",
    "BNI",
    "Bank Jago",
    "SeaBank",
    "blu",
    "Jenius",
    "GoPay",
    "OVO",
    "DANA",
    "ShopeePay",
  )
}
