package com.electrofix.data.repository

import com.electrofix.data.remote.ApiService
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class UploadRepository(private val api: ApiService) {
    suspend fun uploadImage(file: File): ApiResult<String> = safeApiCall {
        val mediaType = when (file.extension.lowercase()) {
            "png" -> "image/png"
            "webp" -> "image/webp"
            else -> "image/jpeg"
        }.toMediaTypeOrNull()
        val body = MultipartBody.Part.createFormData("file", file.name, file.asRequestBody(mediaType))
        api.uploadFile(body).url
    }
}
