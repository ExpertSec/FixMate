package com.electrofix.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.electrofix.data.model.User
import com.electrofix.data.model.UserRole
import com.electrofix.data.repository.ApiResult
import com.electrofix.data.repository.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    var isLoading by mutableStateOf(false); private set
    var errorMessage by mutableStateOf<String?>(null); private set
    var loggedInUser by mutableStateOf<User?>(null); private set

    fun clearError() { errorMessage = null }

    private fun roleLabel(role: UserRole) = when (role) {
        UserRole.CUSTOMER -> "Pelanggan"
        UserRole.TECHNICIAN -> "Teknisi"
        UserRole.ADMIN -> "Admin"
    }

    /** Ambil profil user yang sedang login (dipanggil di layar Home/Profile untuk tampilkan nama, dsb). */
    fun loadMe() {
        viewModelScope.launch {
            when (val result = repository.me()) {
                is ApiResult.Success -> loggedInUser = result.data
                is ApiResult.Error -> errorMessage = result.message
            }
        }
    }

    fun register(
        name: String, email: String, password: String, phone: String,
        role: UserRole, specialization: String, onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            isLoading = true; errorMessage = null
            when (val result = repository.register(name, email, password, phone, role, specialization)) {
                is ApiResult.Success -> onSuccess()
                is ApiResult.Error -> errorMessage = result.message
            }
            isLoading = false
        }
    }

    fun login(email: String, password: String, expectedRole: UserRole? = null, onSuccess: (User) -> Unit) {
        viewModelScope.launch {
            isLoading = true; errorMessage = null
            when (val result = repository.login(email, password)) {
                is ApiResult.Success -> {
                    val user = result.data
                    if (expectedRole != null && user.role != expectedRole) {
                        // Login berhasil di sisi server, tapi akun ini bukan role
                        // yang sesuai halaman login yang dipakai -> tolak & hapus sesi.
                        repository.logout()
                        errorMessage = "Akun ini terdaftar sebagai ${roleLabel(user.role)}, bukan ${roleLabel(expectedRole)}. Silakan login lewat halaman ${roleLabel(user.role)}."
                    } else {
                        loggedInUser = user
                        onSuccess(user)
                    }
                }
                is ApiResult.Error -> errorMessage = result.message
            }
            isLoading = false
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            loggedInUser = null
            onDone()
        }
    }
}
