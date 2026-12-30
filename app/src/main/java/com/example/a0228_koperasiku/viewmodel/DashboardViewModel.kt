package com.example.a0228_koperasiku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0228_koperasiku.data.remote.ApiResult
import com.example.a0228_koperasiku.data.remote.KoperasiApiService
import com.example.a0228_koperasiku.data.remote.dto.RekapSimpananDto
import com.example.a0228_koperasiku.data.remote.toApiResult
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DashboardUiState(
    val isLoading: Boolean = false,
    val userName: String = "",
    val userRole: String = "Anggota",
    val rekap: RekapSimpananDto? = null,
    val error: String? = null
)

class DashboardViewModel(
    private val api: KoperasiApiService,
    private val initialUserName: String = "",
    private val initialUserRole: String = "Anggota"
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        DashboardUiState(
            userName = initialUserName,
            userRole = initialUserRole.ifBlank { "Anggota" }
        )
    )
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    fun setUserProfile(name: String?, role: String?) {
        _uiState.value = _uiState.value.copy(
            userName = name?.trim().orEmpty(),
            userRole = role?.trim()?.ifBlank { "Anggota" } ?: "Anggota"
        )
    }

    fun loadRekap() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                when (val r = api.getRekapSimpanan().toApiResult()) {
                    is ApiResult.Success -> _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        rekap = r.data,
                        error = null
                    )
                    is ApiResult.Error -> _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = r.message
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Gagal memuat rekap"
                )
            }
        }
    }
}