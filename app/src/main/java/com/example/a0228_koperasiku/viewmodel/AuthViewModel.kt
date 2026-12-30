package com.example.a0228_koperasiku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0228_koperasiku.data.remote.ApiResult
import com.example.a0228_koperasiku.data.repository.AuthRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AuthUiState(val isLoading: Boolean = false, val error: String? = null, val isLoggedIn: Boolean = false, val registerSuccess: Boolean = false)

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) { _uiState.value = AuthUiState(error = "Email dan password wajib diisi"); return }
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            when (val r = authRepository.login(email, password)) {
                is ApiResult.Success -> _uiState.value = AuthUiState(isLoggedIn = true)
                is ApiResult.Error -> _uiState.value = AuthUiState(error = r.message)
            }
        }
    }

    fun register(nama: String, email: String, password: String, noHp: String, alamat: String) {
        if (nama.isBlank() || email.isBlank() || password.length < 6) { _uiState.value = AuthUiState(error = "Nama, email wajib diisi & password min. 6 karakter"); return }
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            when (val r = authRepository.register(nama, email, password, noHp, alamat)) {
                is ApiResult.Success -> _uiState.value = AuthUiState(registerSuccess = true)
                is ApiResult.Error -> _uiState.value = AuthUiState(error = r.message)
            }
        }
    }

    fun clearMessage() { _uiState.value = _uiState.value.copy(error = null, registerSuccess = false) }
}
