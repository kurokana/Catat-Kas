package com.example.data.drive

import com.squareup.moshi.JsonClass
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class DriveFileMetadataRequest(
  val name: String,
  val mimeType: String,
  val parents: List<String>? = null,
)

@JsonClass(generateAdapter = true)
data class DriveFileItemDto(
  val id: String,
  val name: String,
  val mimeType: String? = null,
  val modifiedTime: String? = null,
  val size: String? = null,
)

@JsonClass(generateAdapter = true)
data class DriveFileListResponse(
  val files: List<DriveFileItemDto> = emptyList(),
)

interface GoogleDriveApiService {

  @GET("drive/v3/files")
  suspend fun listFiles(
    @Header("Authorization") bearerToken: String,
    @Query("q") query: String,
    @Query("spaces") spaces: String = "drive",
    @Query("fields") fields: String = "files(id,name,mimeType,modifiedTime,size)",
    @Query("orderBy") orderBy: String = "modifiedTime desc",
    @Query("pageSize") pageSize: Int = 50,
  ): Response<DriveFileListResponse>

  @POST("drive/v3/files")
  suspend fun createFolder(
    @Header("Authorization") bearerToken: String,
    @Body metadata: DriveFileMetadataRequest,
  ): Response<DriveFileItemDto>

  @Multipart
  @POST("upload/drive/v3/files?uploadType=multipart&fields=id,name,mimeType,modifiedTime,size")
  suspend fun uploadBackupMultipart(
    @Header("Authorization") bearerToken: String,
    @Part("metadata") metadata: RequestBody,
    @Part file: MultipartBody.Part,
  ): Response<DriveFileItemDto>

  @GET("drive/v3/files/{fileId}?alt=media")
  suspend fun downloadFileContent(
    @Header("Authorization") bearerToken: String,
    @Path("fileId") fileId: String,
  ): Response<ResponseBody>

  @DELETE("drive/v3/files/{fileId}")
  suspend fun deleteFile(
    @Header("Authorization") bearerToken: String,
    @Path("fileId") fileId: String,
  ): Response<ResponseBody>
}
