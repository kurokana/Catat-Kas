package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.backup.DriveBackupFile
import com.example.data.local.ThemeMode
import com.example.data.model.AppGroup
import com.example.data.model.FinancialAppRegistry
import com.example.domain.CurrencyFormatter
import com.example.ui.MainUiState
import com.example.ui.theme.LocalSemanticColors

@Composable
fun BackupSettingsScreen(
  uiState: MainUiState,
  onConnectDrive: () -> Unit,
  onDisconnectDrive: () -> Unit,
  onUploadDriveBackup: () -> Unit,
  onRefreshDriveBackups: () -> Unit,
  onPreviewDriveBackup: (DriveBackupFile) -> Unit,
  onDeleteDriveBackup: (DriveBackupFile) -> Unit,
  onExportLocalJson: () -> Unit,
  onImportLocalJson: () -> Unit,
  onOpenNotificationAccess: () -> Unit,
  onToggleAutoSave: (Boolean) -> Unit,
  onToggleAppEnabled: (String, Boolean) -> Unit,
  onOpenParserSimulator: () -> Unit,
  onThemeModeChange: (ThemeMode) -> Unit,
  modifier: Modifier = Modifier,
) {
  val semantic = LocalSemanticColors.current
  val drive = uiState.driveState
  val prefs = uiState.preferences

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
        Text(
          text = "Cadangan & Setelan",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      // Google Drive API v3 Card
      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, semantic.subtleBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .background(semantic.incomeContainer),
              contentAlignment = Alignment.Center,
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_drive_backup),
                contentDescription = "Ilustrasi backup Google Drive",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            }

            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Backup Google Drive (JSON)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = if (drive.isConnected) {
                      "Terhubung • Folder \"CatatKas Backups\""
                    } else {
                      "Export & import database penuh dengan aman ke Google Drive"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                if (drive.isConnected) {
                  Icon(
                    imageVector = Icons.Rounded.CloudDone,
                    contentDescription = "Terhubung",
                    tint = semantic.income,
                  )
                }
              }

              prefs.lastBackupTimestamp?.let { ts ->
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = semantic.incomeContainer.copy(alpha = 0.7f),
                ) {
                  Text(
                    text = "Backup terakhir: ${CurrencyFormatter.formatDateTime(ts)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = semantic.onIncomeContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  )
                }
              }

              drive.errorMessage?.let { err ->
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = semantic.expenseContainer,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = semantic.onExpenseContainer,
                    modifier = Modifier.padding(10.dp),
                  )
                }
              }

              if (drive.isBusy) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                ) {
                  CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = drive.statusMessage ?: "Menghubungkan Google Drive...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }

              if (!drive.isConnected) {
                Button(
                  onClick = onConnectDrive,
                  enabled = !drive.isBusy,
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("connect_drive_button"),
                ) {
                  Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text("Hubungkan Google Drive")
                }
              } else {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Button(
                    onClick = onUploadDriveBackup,
                    enabled = !drive.isBusy,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                      .weight(1f)
                      .height(48.dp)
                      .testTag("upload_drive_backup_button"),
                  ) {
                    Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Upload Backup")
                  }
                  OutlinedButton(
                    onClick = onRefreshDriveBackups,
                    enabled = !drive.isBusy,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                      .height(48.dp)
                      .testTag("refresh_drive_backups_button"),
                  ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Muat ulang daftar backup", modifier = Modifier.size(18.dp))
                  }
                }

                HorizontalDivider(color = semantic.subtleBorder)

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "File Backup di Google Drive (${drive.remoteBackups.size})",
                    style = MaterialTheme.typography.titleSmall,
                  )
                  TextButton(onClick = onDisconnectDrive) {
                    Icon(Icons.Rounded.Logout, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Putus")
                  }
                }

                if (drive.remoteBackups.isEmpty()) {
                  Text(
                    text = "Belum ada file JSON di folder CatatKas Backups. Ketuk Upload Backup untuk menyimpan salinan pertama.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                } else {
                  drive.remoteBackups.forEach { file ->
                    Surface(
                      shape = RoundedCornerShape(14.dp),
                      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                      modifier = Modifier.fillMaxWidth(),
                    ) {
                      Row(
                        modifier = Modifier
                          .fillMaxWidth()
                          .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.Description,
                          contentDescription = null,
                          tint = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                          Text(
                            text = file.name,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                          )
                          Text(
                            text = "Ukuran: ${CurrencyFormatter.formatFileSize(file.sizeBytes)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        }
                        IconButton(
                          onClick = { onPreviewDriveBackup(file) },
                          enabled = !drive.isBusy,
                          modifier = Modifier.testTag("restore_drive_file_${file.id}"),
                        ) {
                          Icon(
                            Icons.Rounded.CloudDownload,
                            contentDescription = "Import ${file.name}",
                            tint = MaterialTheme.colorScheme.primary,
                          )
                        }
                        IconButton(
                          onClick = { onDeleteDriveBackup(file) },
                          enabled = !drive.isBusy,
                        ) {
                          Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Hapus ${file.name}",
                            tint = semantic.expense,
                          )
                        }
                      }
                    }
                  }
                }
              }

              HorizontalDivider(color = semantic.subtleBorder)

              Text(
                text = "Opsi Offline (File Perangkat)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedButton(
                  onClick = onExportLocalJson,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("export_local_json_button"),
                ) {
                  Icon(Icons.Rounded.SaveAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Export Lokal")
                }
                OutlinedButton(
                  onClick = onImportLocalJson,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("import_local_json_button"),
                ) {
                  Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Import Lokal")
                }
              }
            }
          }
        }
      }

      // Notification Listener Configuration Card
      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, semantic.subtleBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = if (uiState.isNotificationAccessGranted) {
                  Icons.Rounded.NotificationsActive
                } else {
                  Icons.Rounded.NotificationsOff
                },
                contentDescription = null,
                tint = if (uiState.isNotificationAccessGranted) semantic.income else semantic.warning,
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("Pembaca Notifikasi Otomatis", style = MaterialTheme.typography.titleMedium)
                Text(
                  text = if (uiState.isNotificationAccessGranted) {
                    "Izin aktif • Semua teks diproses lokal di perangkat"
                  } else {
                    "Izin akses notifikasi belum diaktifkan"
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = onOpenNotificationAccess,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("settings_open_notification_access"),
              ) {
                Text(if (uiState.isNotificationAccessGranted) "Cek Izin" else "Aktifkan Izin")
              }
              OutlinedButton(
                onClick = onOpenParserSimulator,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("settings_open_parser_simulator"),
              ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Uji Parser")
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("Simpan Otomatis ke Catatan", style = MaterialTheme.typography.titleSmall)
                Text(
                  "Langsung catat transaksi saat notifikasi masuk (anti-duplikat aktif)",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = prefs.autoSaveEnabled,
                onCheckedChange = onToggleAutoSave,
                modifier = Modifier.testTag("auto_save_switch"),
              )
            }

            HorizontalDivider(color = semantic.subtleBorder)

            AppGroup.entries.forEach { group ->
              val groupApps = FinancialAppRegistry.apps.filter { it.group == group }
              Text(
                text = group.label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp),
              )
              groupApps.forEach { app ->
                val enabled = app.id in prefs.enabledAppIds
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                      shape = RoundedCornerShape(8.dp),
                      color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                      Text(
                        text = app.shortCode,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                      )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(app.displayName, style = MaterialTheme.typography.bodyMedium)
                  }
                  Switch(
                    checked = enabled,
                    onCheckedChange = { onToggleAppEnabled(app.id, it) },
                    modifier = Modifier.testTag("app_switch_${app.id}"),
                  )
                }
              }
            }
          }
        }
      }

      // Theme Appearance Selector
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, semantic.subtleBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Tampilan Aplikasi", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(
                ThemeMode.LIGHT to "Terang",
                ThemeMode.DARK to "Gelap",
                ThemeMode.SYSTEM to "Sistem",
              ).forEach { (mode, label) ->
                FilterChip(
                  selected = prefs.themeMode == mode,
                  onClick = { onThemeModeChange(mode) },
                  label = { Text(label) },
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.testTag("theme_chip_${mode.name.lowercase()}"),
                )
              }
            }
          }
        }
      }
    }
  }
}
