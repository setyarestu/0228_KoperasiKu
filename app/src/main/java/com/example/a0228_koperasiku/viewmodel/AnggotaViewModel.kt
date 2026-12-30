package com.example.a0228_koperasiku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0228_koperasiku.data.remote.ApiResult
import com.example.a0228_koperasiku.data.remote.KoperasiApiService
import com.example.a0228_koperasiku.data.remote.dto.UserDto
import com.example.a0228_koperasiku.data.remote.toApiResult
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AnggotaUiState(val isLoading: Boolean = false, val items: List<UserDto> = emptyList(), val error: String? = null)

class AnggotaViewModel(private val api: KoperasiApiService) : ViewModel() {
    private val _uiState = MutableStateFlow(AnggotaUiState())
    val uiState: StateFlow<AnggotaUiState> = _uiState.asStateFlow()

    fun loadAnggota() {
        viewModelScope.launch {
            _uiState.value = AnggotaUiState(isLoading = true)
            try {
                when (val r = api.getAnggota().toApiResult()) {
                    is ApiResult.Success -> _uiState.value = AnggotaUiState(items = r.data)
                    is ApiResult.Error -> _uiState.value = AnggotaUiState(error = r.message)
                }
            } catch (e: Exception) { _uiState.value = AnggotaUiState(error = e.message ?: "Gagal memuat anggota") }
        }
    }
}
