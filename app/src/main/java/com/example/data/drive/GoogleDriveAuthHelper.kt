package com.example.data.drive

import android.app.Activity
import android.content.Intent
import android.content.IntentSender
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

sealed interface DriveAuthOutcome {
  data class Authorized(val accessToken: String) : DriveAuthOutcome
  data class NeedsConsent(val intentSender: IntentSender) : DriveAuthOutcome
  data class Failed(val message: String) : DriveAuthOutcome
}

object GoogleDriveAuthHelper {
  const val DRIVE_FILE_SCOPE = "https://www.googleapis.com/auth/drive.file"

  suspend fun requestAuthorization(activity: Activity): DriveAuthOutcome {
    val request = AuthorizationRequest.builder()
      .setRequestedScopes(listOf(Scope(DRIVE_FILE_SCOPE)))
      .build()

    val client = Identity.getAuthorizationClient(activity)

    return suspendCancellableCoroutine { continuation ->
      client.authorize(request)
        .addOnSuccessListener { result ->
          if (!continuation.isActive) return@addOnSuccessListener
          if (result.hasResolution()) {
            val sender = result.pendingIntent?.intentSender
            if (sender != null) {
              continuation.resume(DriveAuthOutcome.NeedsConsent(sender))
            } else {
              continuation.resume(
                DriveAuthOutcome.Failed("Izin Google Drive tidak tersedia di perangkat ini."),
              )
            }
          } else {
            val token = result.accessToken
            if (!token.isNullOrBlank()) {
              continuation.resume(DriveAuthOutcome.Authorized(token))
            } else {
              continuation.resume(
                DriveAuthOutcome.Failed("Token akses Google Drive kosong. Silakan coba lagi."),
              )
            }
          }
        }
        .addOnFailureListener { error ->
          if (!continuation.isActive) return@addOnFailureListener
          val message = when (error) {
            is ApiException ->
              "Gagal menghubungkan Google Drive (kode ${error.statusCode}). Pastikan akun Google & layanan Play aktif."
            else -> error.localizedMessage ?: "Gagal meminta izin Google Drive."
          }
          continuation.resume(DriveAuthOutcome.Failed(message))
        }
    }
  }

  fun extractTokenFromIntent(activity: Activity, data: Intent?): DriveAuthOutcome {
    if (data == null) {
      return DriveAuthOutcome.Failed("Otorisasi Google Drive dibatalkan.")
    }
    return try {
      val result = Identity.getAuthorizationClient(activity).getAuthorizationResultFromIntent(data)
      val token = result.accessToken
      if (!token.isNullOrBlank()) {
        DriveAuthOutcome.Authorized(token)
      } else {
        DriveAuthOutcome.Failed("Token akses tidak diterima setelah persetujuan.")
      }
    } catch (e: ApiException) {
      DriveAuthOutcome.Failed("Persetujuan Google Drive gagal (kode ${e.statusCode}).")
    } catch (e: Exception) {
      DriveAuthOutcome.Failed(e.localizedMessage ?: "Gagal membaca hasil otorisasi Google Drive.")
    }
  }
}
