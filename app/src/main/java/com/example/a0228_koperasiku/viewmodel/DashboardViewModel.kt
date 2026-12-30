package com.example.a0228_koperasiku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0228_koperasiku.data.remote.ApiResult
import com.example.a0228_koperasiku.data.remote.KoperasiApiService
import com.example.a0228_koperasiku.data.remote.dto.RekapSimpananDto
import com.example.a0228_koperasiku.data.remote.toApiResult
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DashboardUiState(val isLoading: Boolean = false, val rekap: RekapSimpananDto? = null, val error: String? = null)

class DashboardViewModel(private val api: KoperasiApiService) : ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    fun loadRekap() {
        viewModelScope.launch {
            _uiState.value = DashboardUiState(isLoading = true)
            try {
                when (val r = api.getRekapSimpanan().toApiResult()) {
                    is ApiResult.Success -> _uiState.value = DashboardUiState(rekap = r.data)
                    is ApiResult.Error -> _uiState.value = DashboardUiState(error = r.message)
                }
            } catch (e: Exception) { _uiState.value = DashboardUiState(error = e.message ?: "Gagal memuat rekap") }
        }
    }
}
