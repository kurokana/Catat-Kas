package com.example

import android.content.Context
import com.example.data.backup.BackupSerializer
import com.example.data.drive.GoogleDriveApiService
import com.example.data.local.AppPreferencesDataStore
import com.example.data.local.CatatKasDatabase
import com.example.data.repository.BackupRepository
import com.example.data.repository.TransactionRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {
  private val appContext = context.applicationContext

  val database: CatatKasDatabase by lazy {
    CatatKasDatabase.getInstance(appContext)
  }

  val preferencesDataStore: AppPreferencesDataStore by lazy {
    AppPreferencesDataStore(appContext)
  }

  val transactionRepository: TransactionRepository by lazy {
    TransactionRepository(database)
  }

  private val moshi: Moshi by lazy {
    Moshi.Builder()
      .addLast(KotlinJsonAdapterFactory())
      .build()
  }

  private val okHttpClient: OkHttpClient by lazy {
    val logging = HttpLoggingInterceptor().apply {
      level = HttpLoggingInterceptor.Level.BASIC
    }
    OkHttpClient.Builder()
      .addInterceptor(logging)
      .connectTimeout(20, TimeUnit.SECONDS)
      .readTimeout(30, TimeUnit.SECONDS)
      .writeTimeout(30, TimeUnit.SECONDS)
      .build()
  }

  private val driveApiService: GoogleDriveApiService by lazy {
    Retrofit.Builder()
      .baseUrl("https://www.googleapis.com/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(GoogleDriveApiService::class.java)
  }

  val backupSerializer: BackupSerializer by lazy {
    BackupSerializer()
  }

  val backupRepository: BackupRepository by lazy {
    BackupRepository(
      transactionRepository = transactionRepository,
      preferencesDataStore = preferencesDataStore,
      driveApiService = driveApiService,
      serializer = backupSerializer,
    )
  }
}
