package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.backup.BackupPreview
import com.example.data.backup.BackupSerializer
import com.example.data.backup.DriveBackupFile
import com.example.data.backup.RestoreMode
import com.example.data.drive.DriveFileMetadataRequest
import com.example.data.drive.GoogleDriveApiService
import com.example.data.local.AppPreferencesDataStore
import com.example.domain.CurrencyFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

sealed class DriveOperationException(message: String) : Exception(message) {
  class UnauthorizedException(message: String = "Sesi Google Drive berakhir. Hubungkan ulang akun Anda.") :
    DriveOperationException(message)
}

class BackupRepository(
  private val transactionRepository: TransactionRepository,
  private val preferencesDataStore: AppPreferencesDataStore,
  private val driveApiService: GoogleDriveApiService,
  private val serializer: BackupSerializer,
) {
  companion object {
    const val BACKUP_FOLDER_NAME = "CatatKas Backups"
    private const val FOLDER_MIME = "application/vnd.google-apps.folder"
    private const val JSON_MIME = "application/json"
  }

  private fun bearer(token: String) = "Bearer $token"

  suspend fun buildBackupJson(timestamp: Long = System.currentTimeMillis()): String =
    withContext(Dispatchers.IO) {
      val transactions = transactionRepository.getTransactionsSnapshot()
      val categories = transactionRepository.getCategoriesSnapshot()
      val prefs = preferencesDataStore.snapshot()
      serializer.encode(transactions, categories, prefs, timestamp)
    }

  suspend fun parseBackupJson(json: String, sourceLabel: String, fileName: String): Result<BackupPreview> =
    withContext(Dispatchers.IO) {
      serializer.decodeAndValidate(json, sourceLabel, fileName)
    }

  suspend fun applyRestore(preview: BackupPreview, mode: RestoreMode): Int =
    withContext(Dispatchers.IO) {
      val transactions = preview.payload.transactions.map { it.toEntity() }
      val categories = preview.payload.categories.map { it.toEntity() }

      val restoredCount = when (mode) {
        RestoreMode.MERGE -> transactionRepository.mergeBackupData(transactions, categories)
        RestoreMode.REPLACE -> {
          val count = transactionRepository.replaceAllBackupData(transactions, categories)
          if (preview.payload.enabledAppIds.isNotEmpty()) {
            preferencesDataStore.setEnabledApps(preview.payload.enabledAppIds.toSet())
          }
          preferencesDataStore.setAutoSaveEnabled(preview.payload.autoSaveEnabled)
          count
        }
      }
      restoredCount
    }

  // --- Google Drive API v3 Operations ---

  suspend fun ensureBackupFolder(accessToken: String): Result<String> = withContext(Dispatchers.IO) {
    runCatching {
      val cachedId = preferencesDataStore.snapshot().driveFolderId
      val query = "name = '$BACKUP_FOLDER_NAME' and mimeType = '$FOLDER_MIME' and trashed = false"
      val listResp = driveApiService.listFiles(bearerToken = bearer(accessToken), query = query)

      if (listResp.code() == 401) throw DriveOperationException.UnauthorizedException()
      if (!listResp.isSuccessful) {
        throw IllegalStateException("Gagal memeriksa folder Google Drive (HTTP ${listResp.code()}).")
      }

      val existing = listResp.body()?.files.orEmpty()
      val matchedExisting = existing.firstOrNull { it.id == cachedId } ?: existing.firstOrNull()
      if (matchedExisting != null) {
        preferencesDataStore.setDriveFolderId(matchedExisting.id)
        return@runCatching matchedExisting.id
      }

      val createResp = driveApiService.createFolder(
        bearerToken = bearer(accessToken),
        metadata = DriveFileMetadataRequest(
          name = BACKUP_FOLDER_NAME,
          mimeType = FOLDER_MIME,
        ),
      )
      if (createResp.code() == 401) throw DriveOperationException.UnauthorizedException()
      if (!createResp.isSuccessful) {
        throw IllegalStateException("Gagal membuat folder backup di Drive (HTTP ${createResp.code()}).")
      }

      val folderId = createResp.body()?.id
        ?: throw IllegalStateException("Google Drive tidak mengembalikan ID folder.")
      preferencesDataStore.setDriveFolderId(folderId)
      folderId
    }
  }

  suspend fun listDriveBackups(accessToken: String): Result<List<DriveBackupFile>> =
    withContext(Dispatchers.IO) {
      runCatching {
        val folderId = ensureBackupFolder(accessToken).getOrThrow()
        val query = "'$folderId' in parents and mimeType = '$JSON_MIME' and trashed = false"
        val resp = driveApiService.listFiles(bearerToken = bearer(accessToken), query = query)
        if (resp.code() == 401) throw DriveOperationException.UnauthorizedException()
        if (!resp.isSuccessful) {
          throw IllegalStateException("Gagal memuat daftar backup (HTTP ${resp.code()}).")
        }
        resp.body()?.files.orEmpty().map {
          DriveBackupFile(
            id = it.id,
            name = it.name,
            modifiedTime = it.modifiedTime,
            sizeBytes = it.size?.toLongOrNull(),
          )
        }
      }
    }

  suspend fun uploadBackupToDrive(accessToken: String): Result<DriveBackupFile> =
    withContext(Dispatchers.IO) {
      runCatching {
        val now = System.currentTimeMillis()
        val folderId = ensureBackupFolder(accessToken).getOrThrow()
        val fileName = "catatkas_backup_${CurrencyFormatter.formatBackupFileTimestamp(now)}.json"
        val jsonContent = buildBackupJson(timestamp = now)

        val metadataJson = """{"name":"$fileName","mimeType":"$JSON_MIME","parents":["$folderId"]}"""
        val metadataPart = metadataJson.toRequestBody("application/json; charset=utf-8".toMediaType())
        val contentBody = jsonContent.toRequestBody("application/json; charset=utf-8".toMediaType())
        val filePart = MultipartBody.Part.createFormData("file", fileName, contentBody)

        val resp = driveApiService.uploadBackupMultipart(
          bearerToken = bearer(accessToken),
          metadata = metadataPart,
          file = filePart,
        )
        if (resp.code() == 401) throw DriveOperationException.UnauthorizedException()
        if (!resp.isSuccessful) {
          throw IllegalStateException("Gagal mengunggah backup ke Google Drive (HTTP ${resp.code()}).")
        }

        val item = resp.body() ?: throw IllegalStateException("Respon upload Google Drive kosong.")
        preferencesDataStore.updateDriveBackupMetadata(
          timestamp = now,
          fileName = item.name,
          folderId = folderId,
        )
        DriveBackupFile(
          id = item.id,
          name = item.name,
          modifiedTime = item.modifiedTime,
          sizeBytes = item.size?.toLongOrNull() ?: jsonContent.toByteArray().size.toLong(),
        )
      }
    }

  suspend fun downloadAndPreviewDriveBackup(
    accessToken: String,
    file: DriveBackupFile,
  ): Result<BackupPreview> = withContext(Dispatchers.IO) {
    runCatching {
      val resp = driveApiService.downloadFileContent(
        bearerToken = bearer(accessToken),
        fileId = file.id,
      )
      if (resp.code() == 401) throw DriveOperationException.UnauthorizedException()
      if (!resp.isSuccessful) {
        throw IllegalStateException("Gagal mengunduh file dari Drive (HTTP ${resp.code()}).")
      }
      val jsonText = resp.body()?.string()
        ?: throw IllegalStateException("Isi file backup Google Drive kosong.")
      serializer.decodeAndValidate(
        json = jsonText,
        sourceLabel = "Google Drive",
        fileName = file.name,
      ).getOrThrow()
    }
  }

  suspend fun deleteDriveBackup(accessToken: String, fileId: String): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        val resp = driveApiService.deleteFile(
          bearerToken = bearer(accessToken),
          fileId = fileId,
        )
        if (resp.code() == 401) throw DriveOperationException.UnauthorizedException()
        if (!resp.isSuccessful) {
          throw IllegalStateException("Gagal menghapus file backup (HTTP ${resp.code()}).")
        }
      }
    }

  // --- Local Storage Access Framework (SAF) Operations ---

  suspend fun writeBackupToLocalUri(context: Context, uri: Uri): Result<String> =
    withContext(Dispatchers.IO) {
      runCatching {
        val now = System.currentTimeMillis()
        val jsonContent = buildBackupJson(timestamp = now)
        context.contentResolver.openOutputStream(uri)?.use { stream ->
          stream.write(jsonContent.toByteArray(Charsets.UTF_8))
          stream.flush()
        } ?: throw IllegalStateException("Tidak dapat membuka file tujuan.")

        val fileName = "catatkas_lokal_${CurrencyFormatter.formatBackupFileTimestamp(now)}.json"
        preferencesDataStore.updateDriveBackupMetadata(
          timestamp = now,
          fileName = fileName,
          folderId = null,
        )
        fileName
      }
    }

  suspend fun readAndPreviewLocalUri(
    context: Context,
    uri: Uri,
    displayName: String,
  ): Result<BackupPreview> = withContext(Dispatchers.IO) {
    runCatching {
      val jsonContent = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
        it.readText()
      } ?: throw IllegalStateException("Tidak dapat membaca isi file backup.")
      serializer.decodeAndValidate(
        json = jsonContent,
        sourceLabel = "File Lokal",
        fileName = displayName,
      ).getOrThrow()
    }
  }
}
