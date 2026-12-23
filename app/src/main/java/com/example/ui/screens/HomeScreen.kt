package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.TransactionEntity
import com.example.domain.CurrencyFormatter
import com.example.ui.MainUiState
import com.example.ui.components.PeriodSelectorBar
import com.example.ui.components.TransactionRowItem
import com.example.ui.theme.CurrencyTextStyle
import com.example.ui.theme.LocalSemanticColors

@Composable
fun HomeScreen(
  uiState: MainUiState,
  onPrevMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onToggleHideBalance: () -> Unit,
  onOpenNotificationAccess: () -> Unit,
  onOpenParserSimulator: () -> Unit,
  onOpenBackupTab: () -> Unit,
  onOpenHistoryTab: () -> Unit,
  onAddCashClick: () -> Unit,
  onTransactionClick: (TransactionEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val semantic = LocalSemanticColors.current
  val hideBalance = uiState.preferences.hideBalance
  val recentGrouped = remember(uiState.monthTransactions) {
    uiState.monthTransactions
      .take(15)
      .groupBy { CurrencyFormatter.formatRelativeDayLabel(it.timestamp) }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 680.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top Greeting Header + Month Picker
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "CatatKas",
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "Arus kas otomatis & tunai",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          PeriodSelectorBar(
            year = uiState.selectedYear,
            monthZeroIndexed = uiState.selectedMonth,
            onPrevMonth = onPrevMonth,
            onNextMonth = onNextMonth,
          )
        }
      }

      // Hero Balance Card
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
              brush = Brush.linearGradient(
                colors = listOf(semantic.heroStart, semantic.heroEnd),
                start = Offset(0f, 0f),
                end = Offset(900f, 600f),
              ),
            )
            .drawBehind {
              drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = size.maxDimension * 0.42f,
                center = Offset(size.width * 0.92f, size.height * 0.1f),
              )
              drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = size.maxDimension * 0.28f,
                center = Offset(size.width * 0.08f, size.height * 0.98f),
              )
            }
            .padding(20.dp),
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Saldo Bersih Bulan Ini",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.88f),
              )
              IconButton(
                onClick = onToggleHideBalance,
                modifier = Modifier.testTag("toggle_hide_balance_button"),
              ) {
                Icon(
                  imageVector = if (hideBalance) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                  contentDescription = if (hideBalance) "Tampilkan nominal" else "Sembunyikan nominal",
                  tint = Color.White,
                )
              }
            }

            Text(
              text = if (hideBalance) "Rp ••••••••" else CurrencyFormatter.formatRupiah(uiState.monthBalance),
              style = CurrencyTextStyle.copy(fontSize = 32.sp, lineHeight = 38.sp),
              color = Color.White,
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              HeroCashPill(
                label = "Pemasukan",
                amount = if (hideBalance) "Rp ••••••" else CurrencyFormatter.formatRupiah(uiState.monthIncome),
                isIncome = true,
                modifier = Modifier.weight(1f),
              )
              HeroCashPill(
                label = "Pengeluaran",
                amount = if (hideBalance) "Rp ••••••" else CurrencyFormatter.formatRupiah(uiState.monthExpense),
                isIncome = false,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // Notification Listener Status Card
      item {
        val granted = uiState.isNotificationAccessGranted
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onOpenNotificationAccess() }
            .testTag("notification_status_banner"),
          shape = RoundedCornerShape(18.dp),
          color = if (granted) semantic.incomeContainer else semantic.warningContainer,
          border = BorderStroke(
            1.dp,
            if (granted) semantic.income.copy(alpha = 0.25f) else semantic.warning.copy(alpha = 0.35f),
          ),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                  if (granted) semantic.income.copy(alpha = 0.16f) else semantic.warning.copy(alpha = 0.18f),
                ),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = if (granted) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                contentDescription = null,
                tint = if (granted) semantic.onIncomeContainer else semantic.warning,
                modifier = Modifier.size(20.dp),
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (granted) "Pembaca Notifikasi Aktif" else "Aktifkan Akses Notifikasi",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = if (granted) {
                  "${uiState.todayAutoCount} transaksi tercatat otomatis hari ini"
                } else {
                  "Ketuk untuk mengizinkan baca otomatis bank & e-wallet"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      // Quick Actions Strip: Uji Parser + Backup Drive
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          QuickActionTile(
            title = "Uji Notifikasi",
            subtitle = "Tes parser bank",
            icon = Icons.Rounded.AutoAwesome,
            containerColor = MaterialTheme.colorScheme.surface,
            accentColor = MaterialTheme.colorScheme.primary,
            onClick = onOpenParserSimulator,
            modifier = Modifier
              .weight(1f)
              .testTag("home_test_parser_button"),
          )
          val hasBackup = uiState.preferences.lastBackupTimestamp != null
          QuickActionTile(
            title = if (hasBackup) "Drive Terbackup" else "Backup Drive",
            subtitle = uiState.preferences.lastBackupTimestamp?.let {
              CurrencyFormatter.formatShortDate(it)
            } ?: "Export JSON",
            icon = if (hasBackup) Icons.Rounded.CloudDone else Icons.Rounded.CloudUpload,
            containerColor = MaterialTheme.colorScheme.surface,
            accentColor = MaterialTheme.colorScheme.secondary,
            onClick = onOpenBackupTab,
            modifier = Modifier
              .weight(1f)
              .testTag("home_backup_drive_button"),
          )
        }
      }

      // Top Expense Categories Snapshot
      if (uiState.expenseBreakdown.isNotEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, semantic.subtleBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "Pengeluaran Teratas Bulan Ini",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              uiState.expenseBreakdown.take(3).forEach { item ->
                val catColor = Color(item.category.colorLong.toInt())
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Text(
                      text = item.category.name,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = if (hideBalance) "Rp ••••" else CurrencyFormatter.formatRupiah(item.amount),
                      style = CurrencyTextStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                  LinearProgressIndicator(
                    progress = { item.percentage.coerceIn(0f, 1f) },
                    color = catColor,
                    trackColor = catColor.copy(alpha = 0.14f),
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(7.dp)
                      .clip(RoundedCornerShape(8.dp)),
                  )
                }
              }
            }
          }
        }
      }

      // Recent Transactions Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Transaksi Terbaru",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          if (uiState.monthTransactions.isNotEmpty()) {
            TextButton(
              onClick = onOpenHistoryTab,
              modifier = Modifier.testTag("home_see_all_history_button"),
            ) {
              Text("Lihat Semua")
            }
          }
        }
      }

      if (recentGrouped.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, semantic.subtleBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_empty_wallet),
                contentDescription = "Belum ada transaksi",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                  .size(148.dp)
                  .clip(RoundedCornerShape(16.dp)),
              )
              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = "Belum ada transaksi bulan ini",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Aktifkan pembaca notifikasi agar transaksi bank & e-wallet otomatis tercatat, atau catat transaksi tunai manual.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(16.dp))
              Button(
                onClick = onAddCashClick,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .height(48.dp)
                  .testTag("empty_state_add_button"),
              ) {
                Text("Catat Transaksi Tunai")
              }
            }
          }
        }
      } else {
        recentGrouped.forEach { (dateLabel, itemsForDay) ->
          item(key = "header_$dateLabel") {
            Text(
              text = dateLabel,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(top = 4.dp, start = 2.dp),
            )
          }
          items(itemsForDay, key = { it.id }) { tx ->
            TransactionRowItem(
              transaction = tx,
              category = uiState.categoryById(tx.categoryId),
              hideAmount = hideBalance,
              onClick = { onTransactionClick(tx) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HeroCashPill(
  label: String,
  amount: String,
  isIncome: Boolean,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .background(Color.White.copy(alpha = 0.14f))
      .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier
        .size(28.dp)
        .clip(CircleShape)
        .background(Color.White.copy(alpha = 0.22f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = if (isIncome) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
        contentDescription = null,
        tint = Color.White,
        modifier = Modifier.size(16.dp),
      )
    }
    Spacer(modifier = Modifier.width(8.dp))
    Column {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = Color.White.copy(alpha = 0.85f),
      )
      Text(
        text = amount,
        style = CurrencyTextStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
        color = Color.White,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun QuickActionTile(
  title: String,
  subtitle: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  containerColor: Color,
  accentColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(18.dp),
    color = containerColor,
    border = BorderStroke(1.dp, LocalSemanticColors.current.subtleBorder),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(36.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(accentColor.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
      }
      Spacer(modifier = Modifier.width(10.dp))
      Column {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
      }
    }
  }
}
