package com.electrofix.data

import android.content.Context
import com.electrofix.data.local.TokenManager
import com.electrofix.data.remote.ApiService
import com.electrofix.data.remote.RetrofitClient
import com.electrofix.data.repository.*

/**
 * Container dependency sederhana (tanpa Hilt/Koin). Dibuat sekali di
 * ElectroFixApp dan diteruskan lewat CompositionLocal — lihat AppContainerProvider.kt.
 */
class AppContainer(context: Context) {
    val tokenManager = TokenManager(context.applicationContext)
    val api: ApiService by lazy { RetrofitClient.getApi(tokenManager) }

    val authRepository by lazy { AuthRepository(api, tokenManager) }
    val adminRepository by lazy { AdminRepository(api) }
    val orderRepository by lazy { OrderRepository(api) }
    val chatRepository by lazy { ChatRepository(api) }
    val ratingRepository by lazy { RatingRepository(api) }
    val notificationRepository by lazy { NotificationRepository(api) }
    val uploadRepository by lazy { UploadRepository(api) }
}
