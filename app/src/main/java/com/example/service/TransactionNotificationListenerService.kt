package com.example.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.CatatKasApp
import com.example.data.model.FinancialAppRegistry
import com.example.domain.NotificationParserEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class TransactionNotificationListenerService : NotificationListenerService() {

  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  override fun onNotificationPosted(sbn: StatusBarNotification?) {
    if (sbn == null) return
    if (sbn.packageName == packageName) return

    val matchedApp = FinancialAppRegistry.findByPackage(sbn.packageName) ?: return
    val extras = sbn.notification.extras ?: return

    val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
    val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
    val normalText = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
    val contentText = listOfNotNull(bigText, normalText)
      .firstOrNull { it.isNotBlank() }
      .orEmpty()

    if (title.isBlank() && contentText.isBlank()) return

    val app = application as? CatatKasApp ?: return
    val container = app.container
    val postedAt = sbn.postTime.takeIf { it > 0L } ?: System.currentTimeMillis()

    serviceScope.launch {
      val prefs = container.preferencesDataStore.snapshot()
      if (!prefs.autoSaveEnabled) return@launch
      if (matchedApp.id !in prefs.enabledAppIds) return@launch

      val parsed = NotificationParserEngine.parse(
        packageName = sbn.packageName,
        sourceAppLabel = matchedApp.shortCode,
        title = title,
        text = contentText,
        timestampMillis = postedAt,
      ) ?: return@launch

      container.transactionRepository.insertFromNotificationIfUnique(
        parsed.toEntity(timestamp = postedAt),
      )
    }
  }

  override fun onDestroy() {
    serviceScope.cancel()
    super.onDestroy()
  }
}
