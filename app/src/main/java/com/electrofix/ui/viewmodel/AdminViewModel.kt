package com.electrofix.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.mutableStateListOf
import com.electrofix.data.model.User
import com.electrofix.data.model.UserRole
import com.electrofix.data.repository.AdminRepository
import com.electrofix.data.repository.ApiResult
import kotlinx.coroutines.launch

class AdminViewModel(private val repository: AdminRepository) : ViewModel() {

    var isLoading by mutableStateOf(false); private set
    var errorMessage by mutableStateOf<String?>(null); private set

    val pendingTechnicians = mutableStateListOf<User>()
    val pendingCustomers = mutableStateListOf<User>()
    val technicians = mutableStateListOf<User>()

    fun loadPendingRegistrations() {
        viewModelScope.launch {
            isLoading = true; errorMessage = null
            when (val result = repository.getPendingRegistrations(UserRole.TECHNICIAN)) {
                is ApiResult.Success -> { pendingTechnicians.clear(); pendingTechnicians.addAll(result.data) }
                is ApiResult.Error -> errorMessage = result.message
            }
            when (val result = repository.getPendingRegistrations(UserRole.CUSTOMER)) {
                is ApiResult.Success -> { pendingCustomers.clear(); pendingCustomers.addAll(result.data) }
                is ApiResult.Error -> errorMessage = result.message
            }
            isLoading = false
        }
    }

    fun loadTechnicians() {
        viewModelScope.launch {
            isLoading = true; errorMessage = null
            when (val result = repository.getTechnicians()) {
                is ApiResult.Success -> { technicians.clear(); technicians.addAll(result.data) }
                is ApiResult.Error -> errorMessage = result.message
            }
            isLoading = false
        }
    }

    fun approve(user: User) {
        viewModelScope.launch {
            when (repository.approveRegistration(user.uid)) {
                is ApiResult.Success -> {
                    pendingTechnicians.remove(user)
                    pendingCustomers.remove(user)
                }
                is ApiResult.Error -> {} // notifikasi kegagalan bisa ditambah di UI kalau perlu
            }
        }
    }

    fun reject(user: User) {
        viewModelScope.launch {
            when (repository.rejectRegistration(user.uid)) {
                is ApiResult.Success -> {
                    pendingTechnicians.remove(user)
                    pendingCustomers.remove(user)
                }
                is ApiResult.Error -> {}
            }
        }
    }

    fun toggleTechnicianActive(technician: User) {
        viewModelScope.launch {
            when (repository.setTechnicianActive(technician.uid, !technician.isActive)) {
                is ApiResult.Success -> {
                    val idx = technicians.indexOf(technician)
                    if (idx != -1) technicians[idx] = technician.copy(isActive = !technician.isActive)
                }
                is ApiResult.Error -> {}
            }
        }
    }
}
