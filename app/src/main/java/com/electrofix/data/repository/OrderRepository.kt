package com.electrofix.data.repository

import com.electrofix.data.model.DeviceCategory
import com.electrofix.data.model.Order
import com.electrofix.data.model.User
import com.electrofix.data.remote.ApiService
import com.electrofix.data.remote.dto.OrderCreateForCustomerRequestDto
import com.electrofix.data.remote.dto.OrderRespondRequestDto
import com.electrofix.data.remote.dto.OrderStatusUpdateRequestDto
import com.electrofix.data.model.OrderStatus
import com.electrofix.data.remote.toBackendValue
import com.electrofix.data.remote.toDomain

class OrderRepository(private val api: ApiService) {

    /** Teknisi mengajukan servis untuk pelanggan tertentu, harga langsung ditetapkan. */
    suspend fun createOrderForCustomer(
        customerId: String, deviceName: String, category: DeviceCategory, complaint: String, price: Long
    ): ApiResult<Order> = safeApiCall {
        api.createOrderForCustomer(
            OrderCreateForCustomerRequestDto(customerId, deviceName, category.toBackendValue(), complaint, price)
        ).toDomain()
    }

    suspend fun getApprovedCustomers(): ApiResult<List<User>> = safeApiCall {
        api.getApprovedCustomers().map { it.toDomain() }
    }

    suspend fun getMyOrders(): ApiResult<List<Order>> = safeApiCall {
        api.getMyOrders().map { it.toDomain() }
    }

    suspend fun getOrderDetail(orderId: String): ApiResult<Order> = safeApiCall {
        api.getOrderDetail(orderId).toDomain()
    }

    /** Pelanggan menerima/menolak pengajuan servis dari teknisi. */
    suspend fun respondToOrder(orderId: String, accept: Boolean): ApiResult<String> = safeApiCall {
        api.respondToOrder(orderId, OrderRespondRequestDto(if (accept) "ACCEPT" else "REJECT")).message ?: "Berhasil"
    }

    suspend fun updateStatus(orderId: String, status: OrderStatus, note: String = ""): ApiResult<String> = safeApiCall {
        api.updateOrderStatus(orderId, OrderStatusUpdateRequestDto(status.name, note)).message ?: "Status diperbarui"
    }

    suspend fun setFinalPrice(orderId: String, amount: Long): ApiResult<String> = safeApiCall {
        api.setFinalPrice(orderId, amount).message ?: "Harga ditetapkan"
    }

    suspend fun addProofImage(orderId: String, url: String): ApiResult<String> = safeApiCall {
        api.addProofImage(orderId, url).message ?: "Foto ditambahkan"
    }
}
