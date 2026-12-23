package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.FinancialAppRegistry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.catatKasDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "catatkas_prefs",
)

enum class ThemeMode {
  LIGHT,
  DARK,
  SYSTEM,
}

data class AppPreferences(
  val enabledAppIds: Set<String> = FinancialAppRegistry.defaultEnabledIds,
  val autoSaveEnabled: Boolean = true,
  val hideBalance: Boolean = false,
  val lastBackupTimestamp: Long? = null,
  val lastBackupFileName: String? = null,
  val driveFolderId: String? = null,
  val driveConnectedEmail: String? = null,
  val themeMode: ThemeMode = ThemeMode.LIGHT,
)

class AppPreferencesDataStore(private val context: Context) {
  private object Keys {
    val ENABLED_APP_IDS = stringSetPreferencesKey("enabled_app_ids")
    val AUTO_SAVE_ENABLED = booleanPreferencesKey("auto_save_enabled")
    val HIDE_BALANCE = booleanPreferencesKey("hide_balance")
    val LAST_BACKUP_TIMESTAMP = longPreferencesKey("last_backup_timestamp")
    val LAST_BACKUP_FILE_NAME = stringPreferencesKey("last_backup_file_name")
    val DRIVE_FOLDER_ID = stringPreferencesKey("drive_folder_id")
    val DRIVE_CONNECTED_EMAIL = stringPreferencesKey("drive_connected_email")
    val THEME_MODE = stringPreferencesKey("theme_mode")
  }

  val preferencesFlow: Flow<AppPreferences> = context.catatKasDataStore.data.map { prefs ->
    val savedTheme = prefs[Keys.THEME_MODE]
    AppPreferences(
      enabledAppIds = prefs[Keys.ENABLED_APP_IDS] ?: FinancialAppRegistry.defaultEnabledIds,
      autoSaveEnabled = prefs[Keys.AUTO_SAVE_ENABLED] ?: true,
      hideBalance = prefs[Keys.HIDE_BALANCE] ?: false,
      lastBackupTimestamp = prefs[Keys.LAST_BACKUP_TIMESTAMP],
      lastBackupFileName = prefs[Keys.LAST_BACKUP_FILE_NAME],
      driveFolderId = prefs[Keys.DRIVE_FOLDER_ID],
      driveConnectedEmail = prefs[Keys.DRIVE_CONNECTED_EMAIL],
      themeMode = runCatching { ThemeMode.valueOf(savedTheme ?: "") }.getOrDefault(ThemeMode.LIGHT),
    )
  }

  suspend fun snapshot(): AppPreferences = preferencesFlow.first()

  suspend fun setAppEnabled(appId: String, enabled: Boolean) {
    context.catatKasDataStore.edit { prefs ->
      val current = (prefs[Keys.ENABLED_APP_IDS] ?: FinancialAppRegistry.defaultEnabledIds).toMutableSet()
      if (enabled) current.add(appId) else current.remove(appId)
      prefs[Keys.ENABLED_APP_IDS] = current
    }
  }

  suspend fun setEnabledApps(appIds: Set<String>) {
    context.catatKasDataStore.edit { prefs ->
      prefs[Keys.ENABLED_APP_IDS] = appIds
    }
  }

  suspend fun setAutoSaveEnabled(enabled: Boolean) {
    context.catatKasDataStore.edit { prefs ->
      prefs[Keys.AUTO_SAVE_ENABLED] = enabled
    }
  }

  suspend fun setHideBalance(hidden: Boolean) {
    context.catatKasDataStore.edit { prefs ->
      prefs[Keys.HIDE_BALANCE] = hidden
    }
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.catatKasDataStore.edit { prefs ->
      prefs[Keys.THEME_MODE] = mode.name
    }
  }

  suspend fun updateDriveBackupMetadata(
    timestamp: Long,
    fileName: String,
    folderId: String?,
  ) {
    context.catatKasDataStore.edit { prefs ->
      prefs[Keys.LAST_BACKUP_TIMESTAMP] = timestamp
      prefs[Keys.LAST_BACKUP_FILE_NAME] = fileName
      if (folderId != null) {
        prefs[Keys.DRIVE_FOLDER_ID] = folderId
      }
    }
  }

  suspend fun setDriveFolderId(folderId: String?) {
    context.catatKasDataStore.edit { prefs ->
      if (folderId == null) prefs.remove(Keys.DRIVE_FOLDER_ID) else prefs[Keys.DRIVE_FOLDER_ID] = folderId
    }
  }

  suspend fun setDriveConnectedEmail(email: String?) {
    context.catatKasDataStore.edit { prefs ->
      if (email == null) prefs.remove(Keys.DRIVE_CONNECTED_EMAIL) else prefs[Keys.DRIVE_CONNECTED_EMAIL] = email
    }
  }
}
