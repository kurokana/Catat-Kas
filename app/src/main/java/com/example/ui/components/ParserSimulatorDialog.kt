package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.DefaultCategories
import com.example.data.model.FinancialAppRegistry
import com.example.data.model.TransactionType
import com.example.domain.CurrencyFormatter
import com.example.domain.ParsedTransactionResult
import com.example.ui.theme.LocalSemanticColors

@Composable
fun ParserSimulatorDialog(
  lastResult: ParsedTransactionResult?,
  attempted: Boolean,
  onTest: (appId: String, title: String, text: String) -> Unit,
  onSaveResult: (ParsedTransactionResult) -> Unit,
  onDismiss: () -> Unit,
) {
  val semantic = LocalSemanticColors.current
  var selectedAppId by remember { mutableStateOf(FinancialAppRegistry.apps.first().id) }
  val selectedApp = remember(selectedAppId) {
    FinancialAppRegistry.findById(selectedAppId) ?: FinancialAppRegistry.apps.first()
  }
  var titleInput by remember(selectedAppId) { mutableStateOf(selectedApp.sampleNotificationTitle) }
  var textInput by remember(selectedAppId) { mutableStateOf(selectedApp.sampleNotificationText) }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(24.dp),
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Uji Pembaca Notifikasi", style = MaterialTheme.typography.headlineSmall)
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Pilih bank/e-wallet atau tempel contoh notifikasi untuk melihat hasil ekstraksi otomatis.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          FinancialAppRegistry.apps.forEach { app ->
            FilterChip(
              selected = selectedAppId == app.id,
              onClick = { selectedAppId = app.id },
              label = { Text(app.shortCode, style = MaterialTheme.typography.labelSmall) },
              shape = RoundedCornerShape(10.dp),
            )
          }
        }

        OutlinedTextField(
          value = titleInput,
          onValueChange = { titleInput = it },
          label = { Text("Judul Notifikasi") },
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
          value = textInput,
          onValueChange = { textInput = it },
          label = { Text("Isi Teks Notifikasi") },
          minLines = 2,
          maxLines = 4,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("parser_simulator_input"),
        )

        OutlinedButton(
          onClick = { onTest(selectedAppId, titleInput, textInput) },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("parser_run_test_button"),
        ) {
          Text("Jalankan Ekstraksi")
        }

        if (attempted) {
          if (lastResult != null) {
            val isIncome = lastResult.type == TransactionType.INCOME
            val categoryName = DefaultCategories.findById(lastResult.categoryId).name
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (isIncome) semantic.incomeContainer else semantic.expenseContainer,
              border = BorderStroke(
                1.dp,
                if (isIncome) semantic.income.copy(alpha = 0.35f) else semantic.expense.copy(alpha = 0.35f),
              ),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = if (isIncome) semantic.income else semantic.expense,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = if (isIncome) "Terdeteksi: PEMASUKAN" else "Terdeteksi: PENGELUARAN",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isIncome) semantic.onIncomeContainer else semantic.onExpenseContainer,
                  )
                }
                Text("Nominal: ${CurrencyFormatter.formatRupiah(lastResult.amount)}", style = MaterialTheme.typography.titleSmall)
                Text("Merchant/Judul: ${lastResult.title}", style = MaterialTheme.typography.bodySmall)
                Text("Kategori otomatis: $categoryName", style = MaterialTheme.typography.bodySmall)
                Text("Sumber: ${lastResult.sourceApp}", style = MaterialTheme.typography.bodySmall)
              }
            }
          } else {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = semantic.warningContainer,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = semantic.warning, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Belum menemukan nominal Rupiah atau kata kunci transaksi yang jelas.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      if (lastResult != null) {
        Button(
          onClick = {
            onSaveResult(lastResult)
            onDismiss()
          },
          modifier = Modifier.testTag("parser_save_result_button"),
        ) {
          Text("Simpan ke Catatan")
        }
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Tutup")
      }
    },
  )
}
