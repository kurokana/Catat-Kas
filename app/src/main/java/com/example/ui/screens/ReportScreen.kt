package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PieChartOutline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CurrencyFormatter
import com.example.ui.CategoryBreakdownItem
import com.example.ui.MainUiState
import com.example.ui.MonthlyBucketPoint
import com.example.ui.components.OriginDotLegend
import com.example.ui.components.PeriodSelectorBar
import com.example.ui.components.categoryIcon
import com.example.ui.theme.CurrencyTextStyle
import com.example.ui.theme.LocalSemanticColors
import kotlin.math.max

@Composable
fun ReportScreen(
  uiState: MainUiState,
  onPrevMonth: () -> Unit,
  onNextMonth: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val semantic = LocalSemanticColors.current
  var showExpense by remember { mutableStateOf(true) }
  val breakdown = if (showExpense) uiState.expenseBreakdown else uiState.incomeBreakdown
  val activeTotal = if (showExpense) uiState.monthExpense else uiState.monthIncome
  val hideBalance = uiState.preferences.hideBalance
  val savingsRate = if (uiState.monthIncome > 0L) {
    ((uiState.monthIncome - uiState.monthExpense).toFloat() / uiState.monthIncome.toFloat() * 100f)
      .toInt()
      .coerceIn(-100, 100)
  } else 0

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
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Laporan",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          PeriodSelectorBar(
            year = uiState.selectedYear,
            monthZeroIndexed = uiState.selectedMonth,
            onPrevMonth = onPrevMonth,
            onNextMonth = onNextMonth,
          )
        }
      }

      // Cashflow & Savings Ratio Card
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, semantic.subtleBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Arus Kas Mingguan", style = MaterialTheme.typography.titleMedium)
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (savingsRate >= 0) semantic.incomeContainer else semantic.expenseContainer,
              ) {
                Text(
                  text = if (uiState.monthIncome > 0L) "Rasio simpan $savingsRate%" else "Belum ada pemasukan",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (savingsRate >= 0) semantic.onIncomeContainer else semantic.onExpenseContainer,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }

            WeeklyCashflowBarChart(
              points = uiState.weeklyCashflowBuckets,
              incomeColor = semantic.income,
              expenseColor = semantic.expense,
              trackColor = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              OriginDotLegend(
                label = "Pemasukan: ${if (hideBalance) "•••" else CurrencyFormatter.formatCompactRupiah(uiState.monthIncome)}",
                color = semantic.income,
              )
              OriginDotLegend(
                label = "Pengeluaran: ${if (hideBalance) "•••" else CurrencyFormatter.formatCompactRupiah(uiState.monthExpense)}",
                color = semantic.expense,
              )
            }
          }
        }
      }

      // Toggle Expense / Income Donut Card
      item {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = showExpense,
            onClick = { showExpense = true },
            label = { Text("Pengeluaran") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("report_toggle_expense"),
          )
          FilterChip(
            selected = !showExpense,
            onClick = { showExpense = false },
            label = { Text("Pemasukan") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.testTag("report_toggle_income"),
          )
        }
      }

      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, semantic.subtleBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          if (breakdown.isEmpty()) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Icon(
                imageVector = Icons.Rounded.PieChartOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(48.dp),
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = "Belum ada data untuk grafik bulan ini",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Catat transaksi atau uji parser notifikasi untuk melihat ringkasan.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          } else {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Box(
                modifier = Modifier.size(190.dp),
                contentAlignment = Alignment.Center,
              ) {
                CategoryDonutChart(
                  items = breakdown,
                  modifier = Modifier.fillMaxSize(),
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(
                    text = if (showExpense) "Total Keluar" else "Total Masuk",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text = if (hideBalance) "Rp ••••" else CurrencyFormatter.formatCompactRupiah(activeTotal),
                    style = CurrencyTextStyle.copy(fontSize = 18.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }
      }

      if (breakdown.isNotEmpty()) {
        item {
          Text(
            text = "Rincian per Kategori",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }
        items(breakdown, key = { it.category.id }) { item ->
          val catColor = Color(item.category.colorLong.toInt())
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, semantic.subtleBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(catColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = categoryIcon(item.category.iconKey),
                  contentDescription = item.category.name,
                  tint = catColor,
                  modifier = Modifier.size(20.dp),
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(item.category.name, style = MaterialTheme.typography.titleSmall)
                  Text(
                    text = if (hideBalance) "Rp ••••" else CurrencyFormatter.formatRupiah(item.amount),
                    style = CurrencyTextStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                  )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                  LinearProgressIndicator(
                    progress = { item.percentage.coerceIn(0f, 1f) },
                    color = catColor,
                    trackColor = catColor.copy(alpha = 0.14f),
                    modifier = Modifier
                      .weight(1f)
                      .height(6.dp)
                      .clip(RoundedCornerShape(6.dp)),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "${(item.percentage * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Text(
                  text = "${item.count} transaksi",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CategoryDonutChart(
  items: List<CategoryBreakdownItem>,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.padding(8.dp)) {
    val strokeWidth = 28.dp.toPx()
    var startAngle = -90f
    items.forEach { entry ->
      val sweep = (entry.percentage * 360f).coerceAtLeast(3f)
      drawArc(
        color = Color(entry.category.colorLong.toInt()),
        startAngle = startAngle,
        sweepAngle = (sweep - 2f).coerceAtLeast(1f),
        useCenter = false,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
      )
      startAngle += sweep
    }
  }
}

@Composable
private fun WeeklyCashflowBarChart(
  points: List<MonthlyBucketPoint>,
  incomeColor: Color,
  expenseColor: Color,
  trackColor: Color,
  modifier: Modifier = Modifier,
) {
  val maxVal = remember(points) {
    max(1L, points.maxOfOrNull { max(it.income, it.expense) } ?: 1L)
  }

  Column(modifier = modifier) {
    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
    ) {
      val slotWidth = size.width / points.size
      val barWidth = (slotWidth * 0.24f).coerceAtMost(28.dp.toPx())
      val gap = 6.dp.toPx()
      val bottom = size.height

      points.forEachIndexed { idx, pt ->
        val centerX = slotWidth * idx + slotWidth / 2f
        val inHeight = if (pt.income > 0L) (pt.income.toFloat() / maxVal) * (bottom - 8.dp.toPx()) else 4.dp.toPx()
        val exHeight = if (pt.expense > 0L) (pt.expense.toFloat() / maxVal) * (bottom - 8.dp.toPx()) else 4.dp.toPx()

        // Track bars
        drawRoundRect(
          color = trackColor,
          topLeft = Offset(centerX - barWidth - gap / 2f, 0f),
          size = Size(barWidth, bottom),
          cornerRadius = CornerRadius(8.dp.toPx()),
        )
        drawRoundRect(
          color = trackColor,
          topLeft = Offset(centerX + gap / 2f, 0f),
          size = Size(barWidth, bottom),
          cornerRadius = CornerRadius(8.dp.toPx()),
        )

        // Active Income bar
        drawRoundRect(
          color = incomeColor,
          topLeft = Offset(centerX - barWidth - gap / 2f, bottom - inHeight),
          size = Size(barWidth, inHeight),
          cornerRadius = CornerRadius(8.dp.toPx()),
        )
        // Active Expense bar
        drawRoundRect(
          color = expenseColor,
          topLeft = Offset(centerX + gap / 2f, bottom - exHeight),
          size = Size(barWidth, exHeight),
          cornerRadius = CornerRadius(8.dp.toPx()),
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))
    Row(modifier = Modifier.fillMaxWidth()) {
      points.forEach { pt ->
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
          Text(pt.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    }
  }
}
