package com.example.ui

import android.app.Activity
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.drive.DriveAuthOutcome
import com.example.data.drive.GoogleDriveAuthHelper
import com.example.data.model.TransactionEntity
import com.example.domain.CurrencyFormatter
import com.example.ui.components.BackupPreviewDialog
import com.example.ui.components.ParserSimulatorDialog
import com.example.ui.components.TransactionDetailSheet
import com.example.ui.components.TransactionEditorSheet
import com.example.ui.screens.BackupSettingsScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReportScreen
import kotlinx.coroutines.launch

private data class NavTabItem(
  val tab: AppTab,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val navItems = listOf(
  NavTabItem(AppTab.HOME, "Beranda", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
  NavTabItem(AppTab.HISTORY, "Riwayat", Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_history"),
  NavTabItem(AppTab.REPORT, "Laporan", Icons.Rounded.BarChart, Icons.Outlined.BarChart, "nav_report"),
  NavTabItem(AppTab.BACKUP, "Cadangan", Icons.Rounded.CloudSync, Icons.Outlined.CloudSync, "nav_backup"),
)

@Composable
fun CatatKasRoot(viewModel: CatatKasViewModel) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val scope = rememberCoroutineScope()
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  var currentTab by remember { mutableStateOf(AppTab.HOME) }
  var showEditorSheet by remember { mutableStateOf(false) }
  var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
  var selectedDetailTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
  var showParserDialog by remember { mutableStateOf(false) }

  val snackbarHostState = remember { SnackbarHostState() }

  // Return to Home tab on system Back when on secondary tabs
  BackHandler(enabled = currentTab != AppTab.HOME) {
    currentTab = AppTab.HOME
  }

  // Refresh Notification Listener permission whenever user returns from Settings
  DisposableEffect(lifecycleOwner, context) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refreshNotificationPermission(context)
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    viewModel.refreshNotificationPermission(context)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  // Collect snackbar events including Undo Delete
  LaunchedEffect(Unit) {
    viewModel.events.collect { event ->
      when (event) {
        is SnackbarMessage.Simple -> {
          snackbarHostState.showSnackbar(
            message = event.text,
            duration = SnackbarDuration.Short,
          )
        }
        is SnackbarMessage.DeletedWithUndo -> {
          val result = snackbarHostState.showSnackbar(
            message = "Transaksi \"${event.transaction.title}\" dihapus",
            actionLabel = "Urungkan",
            duration = SnackbarDuration.Long,
          )
          if (result == SnackbarResult.ActionPerformed) {
            viewModel.restoreDeletedTransaction(event.transaction)
          }
        }
      }
    }
  }

  // Google Drive OAuth Consent Launcher (AuthorizationClient PendingIntent)
  val driveAuthConsentLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartIntentSenderForResult(),
  ) { activityResult ->
    val act = context as? Activity ?: return@rememberLauncherForActivityResult
    when (val outcome = GoogleDriveAuthHelper.extractTokenFromIntent(act, activityResult.data)) {
      is DriveAuthOutcome.Authorized -> viewModel.onDriveAuthorized(outcome.accessToken)
      is DriveAuthOutcome.Failed -> viewModel.onDriveAuthError(outcome.message)
      is DriveAuthOutcome.NeedsConsent -> viewModel.onDriveAuthError("Persetujuan ulang diperlukan.")
    }
  }

  val startDriveConnect: () -> Unit = {
    val act = context as? Activity
    if (act != null) {
      scope.launch {
        when (val outcome = GoogleDriveAuthHelper.requestAuthorization(act)) {
          is DriveAuthOutcome.Authorized -> viewModel.onDriveAuthorized(outcome.accessToken)
          is DriveAuthOutcome.NeedsConsent -> {
            driveAuthConsentLauncher.launch(IntentSenderRequest.Builder(outcome.intentSender).build())
          }
          is DriveAuthOutcome.Failed -> viewModel.onDriveAuthError(outcome.message)
        }
      }
    }
  }

  // Local SAF JSON Export & Import Launchers (zero broad storage permission)
  val localExportLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json"),
  ) { uri ->
    if (uri != null) {
      viewModel.exportBackupToLocalUri(context, uri)
    }
  }

  val localImportLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) {
      viewModel.previewLocalBackupUri(context, uri)
    }
  }

  val openNotificationSettings: () -> Unit = {
    val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      floatingActionButton = {
        if (currentTab != AppTab.BACKUP) {
          ExtendedFloatingActionButton(
            onClick = {
              editingTransaction = null
              showEditorSheet = true
            },
            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
            text = { Text("Catat") },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.testTag("fab_add_transaction"),
          )
        }
      },
      bottomBar = {
        if (!useNavRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
          ) {
            navItems.forEach { item ->
              val selected = currentTab == item.tab
              NavigationBarItem(
                selected = selected,
                onClick = { currentTab = item.tab },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                  )
                },
                label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                  selectedTextColor = MaterialTheme.colorScheme.primary,
                  indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                ),
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useNavRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxHeight(),
          ) {
            navItems.forEach { item ->
              val selected = currentTab == item.tab
              NavigationRailItem(
                selected = selected,
                onClick = { currentTab = item.tab },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.label,
                  )
                },
                label = { Text(item.label) },
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
        }

        when (currentTab) {
          AppTab.HOME -> HomeScreen(
            uiState = uiState,
            onPrevMonth = { viewModel.changeMonth(-1) },
            onNextMonth = { viewModel.changeMonth(1) },
            onToggleHideBalance = viewModel::toggleHideBalance,
            onOpenNotificationAccess = openNotificationSettings,
            onOpenParserSimulator = {
              viewModel.clearParserSimulation()
              showParserDialog = true
            },
            onOpenBackupTab = { currentTab = AppTab.BACKUP },
            onOpenHistoryTab = { currentTab = AppTab.HISTORY },
            onAddCashClick = {
              editingTransaction = null
              showEditorSheet = true
            },
            onTransactionClick = { selectedDetailTransaction = it },
          )

          AppTab.HISTORY -> HistoryScreen(
            uiState = uiState,
            onSearchChange = viewModel::updateSearchQuery,
            onTypeFilterChange = viewModel::updateTypeFilter,
            onOriginFilterChange = viewModel::updateOriginFilter,
            onTransactionClick = { selectedDetailTransaction = it },
          )

          AppTab.REPORT -> ReportScreen(
            uiState = uiState,
            onPrevMonth = { viewModel.changeMonth(-1) },
            onNextMonth = { viewModel.changeMonth(1) },
          )

          AppTab.BACKUP -> BackupSettingsScreen(
            uiState = uiState,
            onConnectDrive = startDriveConnect,
            onDisconnectDrive = viewModel::disconnectDrive,
            onUploadDriveBackup = viewModel::uploadBackupToDrive,
            onRefreshDriveBackups = viewModel::refreshDriveBackups,
            onPreviewDriveBackup = viewModel::previewDriveBackup,
            onDeleteDriveBackup = viewModel::deleteDriveBackup,
            onExportLocalJson = {
              val name = "catatkas_backup_${CurrencyFormatter.formatBackupFileTimestamp(System.currentTimeMillis())}.json"
              localExportLauncher.launch(name)
            },
            onImportLocalJson = {
              localImportLauncher.launch(arrayOf("application/json", "text/plain"))
            },
            onOpenNotificationAccess = openNotificationSettings,
            onToggleAutoSave = viewModel::setAutoSaveEnabled,
            onToggleAppEnabled = viewModel::setAppEnabled,
            onOpenParserSimulator = {
              viewModel.clearParserSimulation()
              showParserDialog = true
            },
            onThemeModeChange = viewModel::setThemeMode,
          )
        }
      }
    }
  }

  // Sheets & Dialogs
  if (showEditorSheet) {
    TransactionEditorSheet(
      existing = editingTransaction,
      categories = uiState.categories,
      onDismiss = {
        showEditorSheet = false
        editingTransaction = null
      },
      onSave = { type, amount, title, note, categoryId, sourceApp, timestamp ->
        viewModel.saveManualTransaction(
          existing = editingTransaction,
          type = type,
          amount = amount,
          title = title,
          note = note,
          categoryId = categoryId,
          sourceApp = sourceApp,
          timestamp = timestamp,
        )
        showEditorSheet = false
        editingTransaction = null
      },
    )
  }

  selectedDetailTransaction?.let { tx ->
    TransactionDetailSheet(
      transaction = tx,
      category = uiState.categoryById(tx.categoryId),
      onDismiss = { selectedDetailTransaction = null },
      onEdit = {
        selectedDetailTransaction = null
        editingTransaction = tx
        showEditorSheet = true
      },
      onDelete = {
        selectedDetailTransaction = null
        viewModel.deleteTransaction(tx)
      },
    )
  }

  if (showParserDialog) {
    ParserSimulatorDialog(
      lastResult = uiState.lastParserTestResult,
      attempted = uiState.parserTestAttempted,
      onTest = viewModel::runParserSimulation,
      onSaveResult = viewModel::saveSimulatedTransaction,
      onDismiss = { showParserDialog = false },
    )
  }

  uiState.pendingBackupPreview?.let { preview ->
    BackupPreviewDialog(
      preview = preview,
      isRestoring = uiState.isRestoring,
      onRestore = viewModel::confirmRestore,
      onDismiss = viewModel::dismissBackupPreview,
    )
  }
}
