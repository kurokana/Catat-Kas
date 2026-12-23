package com.example.ui

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.backup.BackupPreview
import com.example.data.backup.DriveBackupFile
import com.example.data.backup.RestoreMode
import com.example.data.local.AppPreferences
import com.example.data.local.ThemeMode
import com.example.data.model.CategoryEntity
import com.example.data.model.DefaultCategories
import com.example.data.model.FinancialAppRegistry
import com.example.data.model.InputOrigin
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionType
import com.example.data.repository.DriveOperationException
import com.example.domain.NotificationParserEngine
import com.example.domain.ParsedTransactionResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

enum class AppTab {
  HOME,
  HISTORY,
  REPORT,
  BACKUP,
}

enum class TypeFilter(val label: String) {
  ALL("Semua"),
  INCOME("Pemasukan"),
  EXPENSE("Pengeluaran"),
}

enum class OriginFilter(val label: String) {
  ALL("Semua Sumber"),
  NOTIFICATION("Otomatis"),
  MANUAL("Manual/Tunai"),
}

data class CategoryBreakdownItem(
  val category: CategoryEntity,
  val amount: Long,
  val percentage: Float,
  val count: Int,
)

data class MonthlyBucketPoint(
  val label: String,
  val income: Long,
  val expense: Long,
)

data class DriveUiState(
  val accessToken: String? = null,
  val isConnected: Boolean = false,
  val isBusy: Boolean = false,
  val statusMessage: String? = null,
  val errorMessage: String? = null,
  val remoteBackups: List<DriveBackupFile> = emptyList(),
)

data class MainUiState(
  val transactions: List<TransactionEntity> = emptyList(),
  val categories: List<CategoryEntity> = DefaultCategories.all,
  val preferences: AppPreferences = AppPreferences(),
  val selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR),
  val selectedMonth: Int = Calendar.getInstance().get(Calendar.MONTH),
  val isNotificationAccessGranted: Boolean = false,
  val searchQuery: String = "",
  val typeFilter: TypeFilter = TypeFilter.ALL,
  val originFilter: OriginFilter = OriginFilter.ALL,
  val driveState: DriveUiState = DriveUiState(),
  val pendingBackupPreview: BackupPreview? = null,
  val isRestoring: Boolean = false,
  val lastParserTestResult: ParsedTransactionResult? = null,
  val parserTestAttempted: Boolean = false,
) {
  val monthTransactions: List<TransactionEntity>
    get() = transactions.filter { tx ->
      val cal = Calendar.getInstance().apply { timeInMillis = tx.timestamp }
      cal.get(Calendar.YEAR) == selectedYear && cal.get(Calendar.MONTH) == selectedMonth
    }

  val monthIncome: Long
    get() = monthTransactions
      .filter { it.transactionType == TransactionType.INCOME }
      .sumOf { it.amount }

  val monthExpense: Long
    get() = monthTransactions
      .filter { it.transactionType == TransactionType.EXPENSE }
      .sumOf { it.amount }

  val monthBalance: Long
    get() = monthIncome - monthExpense

  val todayAutoCount: Int
    get() {
      val today = Calendar.getInstance()
      return transactions.count { tx ->
        if (tx.origin != InputOrigin.NOTIFICATION) return@count false
        val cal = Calendar.getInstance().apply { timeInMillis = tx.timestamp }
        cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
          cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
      }
    }

  val filteredHistory: List<TransactionEntity>
    get() {
      val q = searchQuery.trim().lowercase()
      return transactions.filter { tx ->
        val matchesType = when (typeFilter) {
          TypeFilter.ALL -> true
          TypeFilter.INCOME -> tx.transactionType == TransactionType.INCOME
          TypeFilter.EXPENSE -> tx.transactionType == TransactionType.EXPENSE
        }
        val matchesOrigin = when (originFilter) {
          OriginFilter.ALL -> true
          OriginFilter.NOTIFICATION -> tx.origin == InputOrigin.NOTIFICATION
          OriginFilter.MANUAL -> tx.origin == InputOrigin.MANUAL
        }
        val matchesQuery = q.isEmpty() ||
          tx.title.lowercase().contains(q) ||
          tx.note.lowercase().contains(q) ||
          tx.sourceApp.lowercase().contains(q) ||
          categoryById(tx.categoryId).name.lowercase().contains(q)
        matchesType && matchesOrigin && matchesQuery
      }
    }

  val expenseBreakdown: List<CategoryBreakdownItem>
    get() {
      val expenses = monthTransactions.filter { it.transactionType == TransactionType.EXPENSE }
      val total = expenses.sumOf { it.amount }
      if (total <= 0L) return emptyList()
      return expenses.groupBy { it.categoryId }
        .map { (catId, list) ->
          val sum = list.sumOf { it.amount }
          CategoryBreakdownItem(
            category = categoryById(catId),
            amount = sum,
            percentage = sum.toFloat() / total.toFloat(),
            count = list.size,
          )
        }
        .sortedByDescending { it.amount }
    }

  val incomeBreakdown: List<CategoryBreakdownItem>
    get() {
      val incomes = monthTransactions.filter { it.transactionType == TransactionType.INCOME }
      val total = incomes.sumOf { it.amount }
      if (total <= 0L) return emptyList()
      return incomes.groupBy { it.categoryId }
        .map { (catId, list) ->
          val sum = list.sumOf { it.amount }
          CategoryBreakdownItem(
            category = categoryById(catId),
            amount = sum,
            percentage = sum.toFloat() / total.toFloat(),
            count = list.size,
          )
        }
        .sortedByDescending { it.amount }
    }

  val weeklyCashflowBuckets: List<MonthlyBucketPoint>
    get() {
      val buckets = (1..4).map { week ->
        val matching = monthTransactions.filter { tx ->
          val day = Calendar.getInstance().apply { timeInMillis = tx.timestamp }.get(Calendar.DAY_OF_MONTH)
          when (week) {
            1 -> day in 1..7
            2 -> day in 8..14
            3 -> day in 15..21
            else -> day >= 22
          }
        }
        MonthlyBucketPoint(
          label = "M$week",
          income = matching.filter { it.transactionType == TransactionType.INCOME }.sumOf { it.amount },
          expense = matching.filter { it.transactionType == TransactionType.EXPENSE }.sumOf { it.amount },
        )
      }
      return buckets
    }

  fun categoryById(id: String): CategoryEntity {
    return categories.firstOrNull { it.id == id } ?: DefaultCategories.findById(id)
  }
}

sealed interface SnackbarMessage {
  data class Simple(val text: String) : SnackbarMessage
  data class DeletedWithUndo(val transaction: TransactionEntity) : SnackbarMessage
}

private data class LocalTransientState(
  val selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR),
  val selectedMonth: Int = Calendar.getInstance().get(Calendar.MONTH),
  val isNotificationAccessGranted: Boolean = false,
  val searchQuery: String = "",
  val typeFilter: TypeFilter = TypeFilter.ALL,
  val originFilter: OriginFilter = OriginFilter.ALL,
  val driveState: DriveUiState = DriveUiState(),
  val pendingBackupPreview: BackupPreview? = null,
  val isRestoring: Boolean = false,
  val lastParserTestResult: ParsedTransactionResult? = null,
  val parserTestAttempted: Boolean = false,
)

class CatatKasViewModel(
  private val container: AppContainer,
) : ViewModel() {

  private val txRepo = container.transactionRepository
  private val prefsStore = container.preferencesDataStore
  private val backupRepo = container.backupRepository

  private val transientState = MutableStateFlow(LocalTransientState())
  private val _events = MutableSharedFlow<SnackbarMessage>()
  val events = _events.asSharedFlow()

  val uiState: StateFlow<MainUiState> = combine(
    txRepo.transactionsFlow,
    txRepo.categoriesFlow,
    prefsStore.preferencesFlow,
    transientState,
  ) { transactions, categories, prefs, local ->
    MainUiState(
      transactions = transactions,
      categories = if (categories.isEmpty()) DefaultCategories.all else categories,
      preferences = prefs,
      selectedYear = local.selectedYear,
      selectedMonth = local.selectedMonth,
      isNotificationAccessGranted = local.isNotificationAccessGranted,
      searchQuery = local.searchQuery,
      typeFilter = local.typeFilter,
      originFilter = local.originFilter,
      driveState = local.driveState,
      pendingBackupPreview = local.pendingBackupPreview,
      isRestoring = local.isRestoring,
      lastParserTestResult = local.lastParserTestResult,
      parserTestAttempted = local.parserTestAttempted,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = MainUiState(),
  )

  fun refreshNotificationPermission(context: Context) {
    val enabled = NotificationManagerCompat
      .getEnabledListenerPackages(context)
      .contains(context.packageName)
    transientState.update { it.copy(isNotificationAccessGranted = enabled) }
  }

  fun changeMonth(delta: Int) {
    transientState.update { state ->
      val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, state.selectedYear)
        set(Calendar.MONTH, state.selectedMonth)
        set(Calendar.DAY_OF_MONTH, 1)
        add(Calendar.MONTH, delta)
      }
      state.copy(
        selectedYear = cal.get(Calendar.YEAR),
        selectedMonth = cal.get(Calendar.MONTH),
      )
    }
  }

  fun updateSearchQuery(query: String) {
    transientState.update { it.copy(searchQuery = query) }
  }

  fun updateTypeFilter(filter: TypeFilter) {
    transientState.update { it.copy(typeFilter = filter) }
  }

  fun updateOriginFilter(filter: OriginFilter) {
    transientState.update { it.copy(originFilter = filter) }
  }

  fun toggleHideBalance() {
    viewModelScope.launch {
      val current = uiState.value.preferences.hideBalance
      prefsStore.setHideBalance(!current)
    }
  }

  fun setAutoSaveEnabled(enabled: Boolean) {
    viewModelScope.launch {
      prefsStore.setAutoSaveEnabled(enabled)
      _events.emit(
        SnackbarMessage.Simple(
          if (enabled) "Simpan otomatis notifikasi diaktifkan" else "Simpan otomatis dijeda sementara",
        ),
      )
    }
  }

  fun setAppEnabled(appId: String, enabled: Boolean) {
    viewModelScope.launch {
      prefsStore.setAppEnabled(appId, enabled)
    }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch {
      prefsStore.setThemeMode(mode)
    }
  }

  fun saveManualTransaction(
    existing: TransactionEntity?,
    type: TransactionType,
    amount: Long,
    title: String,
    note: String,
    categoryId: String,
    sourceApp: String,
    timestamp: Long,
  ) {
    viewModelScope.launch {
      if (existing == null) {
        txRepo.insert(
          TransactionEntity(
            type = type.name,
            amount = amount,
            title = title.trim(),
            note = note.trim(),
            categoryId = categoryId,
            sourceApp = sourceApp,
            inputOrigin = InputOrigin.MANUAL.name,
            timestamp = timestamp,
          ),
        )
        _events.emit(SnackbarMessage.Simple("Transaksi \"$title\" berhasil dicatat"))
      } else {
        txRepo.update(
          existing.copy(
            type = type.name,
            amount = amount,
            title = title.trim(),
            note = note.trim(),
            categoryId = categoryId,
            sourceApp = sourceApp,
            timestamp = timestamp,
          ),
        )
        _events.emit(SnackbarMessage.Simple("Perubahan transaksi disimpan"))
      }
    }
  }

  fun deleteTransaction(transaction: TransactionEntity) {
    viewModelScope.launch {
      txRepo.deleteById(transaction.id)
      _events.emit(SnackbarMessage.DeletedWithUndo(transaction))
    }
  }

  fun restoreDeletedTransaction(transaction: TransactionEntity) {
    viewModelScope.launch {
      txRepo.insert(transaction)
    }
  }

  // --- Notification Parser Simulator ---

  fun runParserSimulation(appId: String, title: String, text: String) {
    val app = FinancialAppRegistry.findById(appId)
    val pkg = app?.packageNames?.firstOrNull() ?: "com.example.simulator"
    val label = app?.shortCode ?: "BANK"
    val result = NotificationParserEngine.parse(
      packageName = pkg,
      sourceAppLabel = label,
      title = title,
      text = text,
      skipNoiseFilter = true,
    )
    transientState.update {
      it.copy(lastParserTestResult = result, parserTestAttempted = true)
    }
  }

  fun clearParserSimulation() {
    transientState.update {
      it.copy(lastParserTestResult = null, parserTestAttempted = false)
    }
  }

  fun saveSimulatedTransaction(parsed: ParsedTransactionResult) {
    viewModelScope.launch {
      val inserted = txRepo.insertFromNotificationIfUnique(parsed.toEntity())
      if (inserted) {
        _events.emit(SnackbarMessage.Simple("Hasil uji \"${parsed.title}\" disimpan ke catatan"))
      } else {
        _events.emit(SnackbarMessage.Simple("Transaksi serupa baru saja tercatat (anti-duplikat)"))
      }
    }
  }

  // --- Google Drive API v3 Actions ---

  fun onDriveAuthorized(accessToken: String) {
    transientState.update {
      it.copy(
        driveState = it.driveState.copy(
          accessToken = accessToken,
          isConnected = true,
          errorMessage = null,
          statusMessage = "Terhubung ke Google Drive",
        ),
      )
    }
    refreshDriveBackups()
  }

  fun onDriveAuthError(message: String) {
    transientState.update {
      it.copy(
        driveState = it.driveState.copy(
          isBusy = false,
          errorMessage = message,
        ),
      )
    }
  }

  fun disconnectDrive() {
    viewModelScope.launch {
      prefsStore.setDriveConnectedEmail(null)
      transientState.update {
        it.copy(driveState = DriveUiState())
      }
      _events.emit(SnackbarMessage.Simple("Koneksi Google Drive diputus"))
    }
  }

  fun refreshDriveBackups() {
    val token = uiState.value.driveState.accessToken ?: return
    viewModelScope.launch {
      transientState.update {
        it.copy(driveState = it.driveState.copy(isBusy = true, errorMessage = null))
      }
      val result = backupRepo.listDriveBackups(token)
      result.fold(
        onSuccess = { files ->
          transientState.update {
            it.copy(
              driveState = it.driveState.copy(
                isBusy = false,
                remoteBackups = files,
                statusMessage = if (files.isEmpty()) {
                  "Folder siap. Belum ada backup di Drive."
                } else {
                  "${files.size} file backup ditemukan di Drive"
                },
              ),
            )
          }
        },
        onFailure = { error -> handleDriveError(error) },
      )
    }
  }

  fun uploadBackupToDrive() {
    val token = uiState.value.driveState.accessToken ?: return
    viewModelScope.launch {
      transientState.update {
        it.copy(
          driveState = it.driveState.copy(
            isBusy = true,
            errorMessage = null,
            statusMessage = "Mengunggah backup JSON ke Google Drive...",
          ),
        )
      }
      val result = backupRepo.uploadBackupToDrive(token)
      result.fold(
        onSuccess = { uploaded ->
          _events.emit(SnackbarMessage.Simple("Backup berhasil diunggah: ${uploaded.name}"))
          val refreshed = backupRepo.listDriveBackups(token).getOrDefault(
            listOf(uploaded) + uiState.value.driveState.remoteBackups,
          )
          transientState.update {
            it.copy(
              driveState = it.driveState.copy(
                isBusy = false,
                remoteBackups = refreshed,
                statusMessage = "Upload berhasil",
              ),
            )
          }
        },
        onFailure = { error -> handleDriveError(error) },
      )
    }
  }

  fun previewDriveBackup(file: DriveBackupFile) {
    val token = uiState.value.driveState.accessToken ?: return
    viewModelScope.launch {
      transientState.update {
        it.copy(
          driveState = it.driveState.copy(
            isBusy = true,
            errorMessage = null,
            statusMessage = "Mengunduh preview ${file.name}...",
          ),
        )
      }
      val result = backupRepo.downloadAndPreviewDriveBackup(token, file)
      result.fold(
        onSuccess = { preview ->
          transientState.update {
            it.copy(
              driveState = it.driveState.copy(isBusy = false, statusMessage = null),
              pendingBackupPreview = preview,
            )
          }
        },
        onFailure = { error -> handleDriveError(error) },
      )
    }
  }

  fun deleteDriveBackup(file: DriveBackupFile) {
    val token = uiState.value.driveState.accessToken ?: return
    viewModelScope.launch {
      transientState.update {
        it.copy(driveState = it.driveState.copy(isBusy = true, errorMessage = null))
      }
      val result = backupRepo.deleteDriveBackup(token, file.id)
      result.fold(
        onSuccess = {
          _events.emit(SnackbarMessage.Simple("Backup \"${file.name}\" dihapus dari Drive"))
          refreshDriveBackups()
        },
        onFailure = { error -> handleDriveError(error) },
      )
    }
  }

  private fun handleDriveError(error: Throwable) {
    val isUnauthorized = error is DriveOperationException.UnauthorizedException
    transientState.update {
      it.copy(
        driveState = it.driveState.copy(
          accessToken = if (isUnauthorized) null else it.driveState.accessToken,
          isConnected = if (isUnauthorized) false else it.driveState.isConnected,
          isBusy = false,
          errorMessage = error.localizedMessage ?: "Terjadi kendala saat mengakses Google Drive.",
        ),
      )
    }
  }

  // --- Local SAF JSON Export/Import ---

  fun exportBackupToLocalUri(context: Context, uri: Uri) {
    viewModelScope.launch {
      val result = backupRepo.writeBackupToLocalUri(context, uri)
      result.fold(
        onSuccess = { fileName ->
          _events.emit(SnackbarMessage.Simple("Backup lokal disimpan ($fileName)"))
        },
        onFailure = { error ->
          _events.emit(SnackbarMessage.Simple(error.localizedMessage ?: "Gagal export file lokal"))
        },
      )
    }
  }

  fun previewLocalBackupUri(context: Context, uri: Uri) {
    viewModelScope.launch {
      val displayName = resolveFileName(context, uri) ?: "backup_catatkas.json"
      val result = backupRepo.readAndPreviewLocalUri(context, uri, displayName)
      result.fold(
        onSuccess = { preview ->
          transientState.update { it.copy(pendingBackupPreview = preview) }
        },
        onFailure = { error ->
          _events.emit(
            SnackbarMessage.Simple(
              error.localizedMessage ?: "File backup JSON tidak valid",
            ),
          )
        },
      )
    }
  }

  fun confirmRestore(mode: RestoreMode) {
    val preview = uiState.value.pendingBackupPreview ?: return
    viewModelScope.launch {
      transientState.update { it.copy(isRestoring = true) }
      val count = backupRepo.applyRestore(preview, mode)
      transientState.update {
        it.copy(isRestoring = false, pendingBackupPreview = null)
      }
      val label = if (mode == RestoreMode.MERGE) {
        "$count transaksi baru berhasil digabungkan"
      } else {
        "Database dipulihkan penuh ($count transaksi)"
      }
      _events.emit(SnackbarMessage.Simple(label))
    }
  }

  fun dismissBackupPreview() {
    transientState.update { it.copy(pendingBackupPreview = null) }
  }

  private fun resolveFileName(context: Context, uri: Uri): String? {
    return runCatching {
      context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { cursor ->
          if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull()
  }

  class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return CatatKasViewModel(container) as T
    }
  }
}
