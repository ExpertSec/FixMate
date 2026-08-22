package com.electrofix.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.electrofix.data.model.DeviceCategory
import com.electrofix.data.model.Order
import com.electrofix.data.model.OrderStatus
import com.electrofix.data.model.User
import com.electrofix.data.repository.ApiResult
import com.electrofix.data.repository.OrderRepository
import kotlinx.coroutines.launch

/**
 * Dipakai oleh Customer (lihat pesanan sendiri, terima/tolak pengajuan) maupun
 * Technician (buat pengajuan servis untuk pelanggan, kelola status pesanan).
 */
class OrderViewModel(private val repository: OrderRepository) : ViewModel() {

    var isLoading by mutableStateOf(false); private set
    var errorMessage by mutableStateOf<String?>(null); private set

    val myOrders = mutableStateListOf<Order>()
    val approvedCustomers = mutableStateListOf<User>()
    var selectedOrder by mutableStateOf<Order?>(null); private set

    fun clearError() { errorMessage = null }

    fun loadMyOrders() {
        viewModelScope.launch {
            isLoading = true; errorMessage = null
            when (val result = repository.getMyOrders()) {
                is ApiResult.Success -> { myOrders.clear(); myOrders.addAll(result.data) }
                is ApiResult.Error -> errorMessage = result.message
            }
            isLoading = false
        }
    }

    fun loadApprovedCustomers() {
        viewModelScope.launch {
            when (val result = repository.getApprovedCustomers()) {
                is ApiResult.Success -> { approvedCustomers.clear(); approvedCustomers.addAll(result.data) }
                is ApiResult.Error -> errorMessage = result.message
            }
        }
    }

    fun loadOrderDetail(orderId: String, onDone: (() -> Unit)? = null) {
        viewModelScope.launch {
            isLoading = true; errorMessage = null
            when (val result = repository.getOrderDetail(orderId)) {
                is ApiResult.Success -> selectedOrder = result.data
                is ApiResult.Error -> errorMessage = result.message
            }
            isLoading = false
            onDone?.invoke()
        }
    }

    /** Teknisi mengajukan servis untuk pelanggan tertentu, harga ditetapkan langsung. */
    fun createOrderForCustomer(
        customerId: String, deviceName: String, category: DeviceCategory, complaint: String, price: Long,
        onSuccess: (Order) -> Unit
    ) {
        viewModelScope.launch {
            isLoading = true; errorMessage = null
            when (val result = repository.createOrderForCustomer(customerId, deviceName, category, complaint, price)) {
                is ApiResult.Success -> onSuccess(result.data)
                is ApiResult.Error -> errorMessage = result.message
            }
            isLoading = false
        }
    }

    /** Pelanggan menerima/menolak pengajuan servis dari teknisi. */
    fun respondToOrder(orderId: String, accept: Boolean, onSuccess: () -> Unit) {
        viewModelScope.launch {
            when (val result = repository.respondToOrder(orderId, accept)) {
                is ApiResult.Success -> onSuccess()
                is ApiResult.Error -> errorMessage = result.message
            }
        }
    }

    fun updateStatus(orderId: String, status: OrderStatus, note: String = "", onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            when (val result = repository.updateStatus(orderId, status, note)) {
                is ApiResult.Success -> {
                    loadOrderDetail(orderId)
                    onSuccess()
                }
                is ApiResult.Error -> errorMessage = result.message
            }
        }
    }

    fun setFinalPrice(orderId: String, amount: Long, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            when (val result = repository.setFinalPrice(orderId, amount)) {
                is ApiResult.Success -> { loadOrderDetail(orderId); onSuccess() }
                is ApiResult.Error -> errorMessage = result.message
            }
        }
    }

    fun addProofImage(orderId: String, url: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            when (val result = repository.addProofImage(orderId, url)) {
                is ApiResult.Success -> { loadOrderDetail(orderId); onSuccess() }
                is ApiResult.Error -> errorMessage = result.message
            }
        }
    }
}
