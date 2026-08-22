package com.electrofix.data.remote

import com.electrofix.data.local.TokenManager
import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Konfigurasi koneksi ke backend ElectroFix (Django).
 *
 * GANTI [BASE_URL] sesuai environment:
 *  - Emulator Android Studio -> backend jalan di komputer yang sama: "http://10.0.2.2:8000/"
 *  - HP fisik di WiFi yang sama dengan komputer server: "http://IP_LOKAL_KOMPUTER:8000/"
 *  - Server sudah di-deploy publik: "https://api.electrofix.id/" (contoh)
 */
object RetrofitClient {

    var BASE_URL: String = "http://10.0.2.2:8000/"
        private set

    /** Panggil ini sekali di awal (mis. di Application.onCreate) kalau BASE_URL beda dari default. */
    fun configure(baseUrl: String) {
        BASE_URL = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
    }

    val gson = GsonBuilder()
        .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
        .create()

    private var cachedRetrofit: Retrofit? = null
    private var cachedTokenManager: TokenManager? = null

    /** Retrofit tanpa auth — dipakai TokenAuthenticator supaya tidak circular dependency saat refresh token. */
    private fun bareApi(): ApiService {
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }

    fun getApi(tokenManager: TokenManager): ApiService {
        val existing = cachedRetrofit
        if (existing != null && cachedTokenManager === tokenManager) {
            return existing.create(ApiService::class.java)
        }

        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }

        val client = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(tokenManager))
            .authenticator(TokenAuthenticator(tokenManager) { bareApi() })
            .addInterceptor(logging)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

        cachedRetrofit = retrofit
        cachedTokenManager = tokenManager
        return retrofit.create(ApiService::class.java)
    }
}
