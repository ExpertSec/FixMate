package com.electrofix.data.repository

import com.google.gson.Gson
import com.electrofix.data.remote.dto.MessageResponseDto
import okhttp3.ResponseBody
import retrofit2.HttpException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
}

/** Menjalankan panggilan API, membungkus exception jadi ApiResult.Error dengan pesan yang enak dibaca. */
suspend fun <T> safeApiCall(block: suspend () -> T): ApiResult<T> {
    return try {
        ApiResult.Success(block())
    } catch (e: HttpException) {
        ApiResult.Error(extractErrorMessage(e), e.code())
    } catch (e: java.io.IOException) {
        ApiResult.Error("Tidak bisa terhubung ke server. Cek koneksi internet atau alamat server.")
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Terjadi kesalahan yang tidak diketahui")
    }
}

private fun extractErrorMessage(e: HttpException): String {
    val body: ResponseBody? = e.response()?.errorBody()
    val raw = body?.string()
    if (raw.isNullOrBlank()) return "Terjadi kesalahan (${e.code()})"
    return try {
        val parsed = Gson().fromJson(raw, MessageResponseDto::class.java)
        (parsed.message ?: parsed.detail?.toString()) ?: raw
    } catch (ex: Exception) {
        raw
    }
}
