package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.MergeType
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.backup.BackupPreview
import com.example.data.backup.RestoreMode
import com.example.domain.CurrencyFormatter
import com.example.ui.theme.LocalSemanticColors

@Composable
fun BackupPreviewDialog(
  preview: BackupPreview,
  isRestoring: Boolean,
  onRestore: (RestoreMode) -> Unit,
  onDismiss: () -> Unit,
) {
  val semantic = LocalSemanticColors.current

  AlertDialog(
    onDismissRequest = { if (!isRestoring) onDismiss() },
    shape = RoundedCornerShape(24.dp),
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.CloudDownload,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Konfirmasi Import JSON", style = MaterialTheme.typography.headlineSmall)
      }
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
          border = BorderStroke(1.dp, semantic.subtleBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(preview.fileName, style = MaterialTheme.typography.titleSmall)
            Text("Sumber: ${preview.sourceLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
              "Diekspor: ${CurrencyFormatter.formatDateTime(preview.payload.exportedAt)}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text("Jumlah Transaksi: ${preview.transactionCount}", style = MaterialTheme.typography.titleSmall)
            Text("Pemasukan: ${CurrencyFormatter.formatRupiah(preview.totalIncome)}", style = MaterialTheme.typography.bodySmall, color = semantic.income)
            Text("Pengeluaran: ${CurrencyFormatter.formatRupiah(preview.totalExpense)}", style = MaterialTheme.typography.bodySmall, color = semantic.expense)
            if (preview.earliestTimestamp != null && preview.latestTimestamp != null) {
              Text(
                "Rentang: ${CurrencyFormatter.formatShortDate(preview.earliestTimestamp)} – ${CurrencyFormatter.formatShortDate(preview.latestTimestamp)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Text(
          text = "Pilih cara memulihkan data:\n• Gabung: Menambahkan transaksi baru tanpa menghapus catatan saat ini.\n• Ganti Semua: Mengganti seluruh database lokal dengan isi backup ini.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (isRestoring) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Memulihkan data...", style = MaterialTheme.typography.bodyMedium)
          }
        } else {
          Button(
            onClick = { onRestore(RestoreMode.MERGE) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("restore_merge_button"),
          ) {
            Icon(Icons.Rounded.MergeType, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Gabung Data (Aman)")
          }

          OutlinedButton(
            onClick = { onRestore(RestoreMode.REPLACE) },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, semantic.expense.copy(alpha = 0.5f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = semantic.expense),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("restore_replace_button"),
          ) {
            Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Ganti Semua Data")
          }
        }
      }
    },
    confirmButton = {},
    dismissButton = {
      TextButton(onClick = onDismiss, enabled = !isRestoring) {
        Text("Batal")
      }
    },
  )
}
