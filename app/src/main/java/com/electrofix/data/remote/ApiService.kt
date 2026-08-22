package com.electrofix.data.remote

import com.electrofix.data.remote.dto.*
import okhttp3.MultipartBody
import retrofit2.http.*

interface ApiService {

    // ── Auth ────────────────────────────────────────────────
    @POST("api/auth/register/")
    suspend fun register(@Body body: RegisterRequestDto): UserDto

    @POST("api/auth/login/")
    suspend fun login(@Body body: LoginRequestDto): TokenResponseDto

    @POST("api/auth/refresh/")
    suspend fun refreshToken(@Body body: RefreshRequestDto): RefreshResponseDto

    @GET("api/auth/me/")
    suspend fun me(): UserDto

    // ── Admin ───────────────────────────────────────────────
    @GET("api/admin/registrations/")
    suspend fun getPendingRegistrations(@Query("role") role: String): List<UserDto>

    @POST("api/admin/registrations/{userId}/moderate/")
    suspend fun moderateRegistration(@Path("userId") userId: String, @Body body: ModerationRequestDto): MessageResponseDto

    @GET("api/admin/technicians/")
    suspend fun getTechnicians(): List<UserDto>

    @PATCH("api/admin/technicians/{id}/active/")
    suspend fun setTechnicianActive(@Path("id") id: String, @Body body: ModerationRequestDto): MessageResponseDto

    // ── Orders ──────────────────────────────────────────────
    @POST("api/orders/")
    suspend fun createOrderForCustomer(@Body body: OrderCreateForCustomerRequestDto): OrderDto

    @GET("api/orders/")
    suspend fun getMyOrders(): List<OrderDto>

    @GET("api/orders/{id}/")
    suspend fun getOrderDetail(@Path("id") id: String): OrderDto

    @POST("api/orders/{id}/respond/")
    suspend fun respondToOrder(@Path("id") id: String, @Body body: OrderRespondRequestDto): MessageResponseDto

    @PATCH("api/orders/{id}/status/")
    suspend fun updateOrderStatus(@Path("id") id: String, @Body body: OrderStatusUpdateRequestDto): MessageResponseDto

    @PATCH("api/orders/{id}/price/")
    suspend fun setFinalPrice(@Path("id") id: String, @Query("amount") amount: Long): MessageResponseDto

    @POST("api/orders/{id}/proof-images/")
    suspend fun addProofImage(@Path("id") id: String, @Query("url") url: String): MessageResponseDto

    // ── Customers (dipakai teknisi memilih tujuan pengajuan) ─
    @GET("api/customers/")
    suspend fun getApprovedCustomers(): List<UserDto>

    // ── Chat ────────────────────────────────────────────────
    @GET("api/orders/{id}/messages/")
    suspend fun getChatHistory(@Path("id") orderId: String): List<ChatMessageDto>

    // ── Ratings ─────────────────────────────────────────────
    @POST("api/ratings/")
    suspend fun createRating(@Body body: RatingCreateRequestDto): RatingDto

    @GET("api/ratings/technician/{id}/")
    suspend fun getTechnicianRatings(@Path("id") technicianId: String): List<RatingDto>

    // ── Notifications ───────────────────────────────────────
    @GET("api/notifications/")
    suspend fun getNotifications(): List<NotificationDto>

    @PATCH("api/notifications/{id}/read/")
    suspend fun markNotificationRead(@Path("id") id: String): MessageResponseDto

    // ── Upload ──────────────────────────────────────────────
    @Multipart
    @POST("api/upload/")
    suspend fun uploadFile(@Part file: MultipartBody.Part): UploadResponseDto
}
