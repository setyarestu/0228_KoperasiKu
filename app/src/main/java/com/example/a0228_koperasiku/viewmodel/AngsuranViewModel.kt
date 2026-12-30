package com.example.a0228_koperasiku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0228_koperasiku.data.remote.ApiResult
import com.example.a0228_koperasiku.data.remote.dto.AngsuranDto
import com.example.a0228_koperasiku.data.repository.AngsuranRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AngsuranUiState(val isLoading: Boolean = false, val items: List<AngsuranDto> = emptyList(), val error: String? = null, val infoMessage: String? = null)

class AngsuranViewModel(private val repository: AngsuranRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(AngsuranUiState())
    val uiState: StateFlow<AngsuranUiState> = _uiState.asStateFlow()

    fun loadAngsuran(pinjamanId: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val r = repository.getAngsuran(pinjamanId)) {
                is ApiResult.Success -> _uiState.value = AngsuranUiState(items = r.data)
                is ApiResult.Error -> _uiState.value = AngsuranUiState(error = r.message)
            }
        }
    }

    fun bayar(pinjamanId: Int, angsuranId: Int) {
        viewModelScope.launch {
            when (val r = repository.bayarAngsuran(angsuranId)) {
                is ApiResult.Success -> { _uiState.value = _uiState.value.copy(infoMessage = "Angsuran ke- lunas"); loadAngsuran(pinjamanId) }
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(error = r.message)
            }
        }
    }
}
