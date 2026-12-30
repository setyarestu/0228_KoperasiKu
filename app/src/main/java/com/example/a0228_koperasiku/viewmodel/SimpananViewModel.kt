package com.example.a0228_koperasiku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0228_koperasiku.data.remote.ApiResult
import com.example.a0228_koperasiku.data.remote.dto.*
import com.example.a0228_koperasiku.data.repository.SimpananRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SimpananUiState(val isLoading: Boolean = false, val items: List<SimpananDto> = emptyList(), val jenisList: List<JenisSimpananDto> = emptyList(), val error: String? = null, val infoMessage: String? = null)

class SimpananViewModel(private val repository: SimpananRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(SimpananUiState())
    val uiState: StateFlow<SimpananUiState> = _uiState.asStateFlow()

    fun loadAll() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val jenis = (repository.getJenisSimpanan() as? ApiResult.Success)?.data.orEmpty()
            when (val r = repository.getSimpanan()) {
                is ApiResult.Success -> _uiState.value = SimpananUiState(items = r.data, jenisList = jenis)
                is ApiResult.Error -> _uiState.value = SimpananUiState(jenisList = jenis, error = r.message)
            }
        }
    }

    fun submitTransaksi(jenisId: Int, tipe: String, nominalText: String, keterangan: String) {
        val nominal = nominalText.replace(".", "").replace(",", "").toDoubleOrNull()
        if (jenisId <= 0 || nominal == null || nominal <= 0.0) { _uiState.value = _uiState.value.copy(error = "Nominal tidak valid"); return }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val r = repository.createTransaksi(SimpananRequest(null, jenisId, tipe, nominal, keterangan.takeIf { it.isNotBlank() }))) {
                is ApiResult.Success -> { _uiState.value = _uiState.value.copy(infoMessage = "Transaksi tersimpan"); loadAll() }
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = r.message)
            }
        }
    }

    fun addJenisSimpanan(nama: String, keterangan: String, nominalDefaultText: String) {
        if (nama.isBlank()) { _uiState.value = _uiState.value.copy(error = "Nama wajib diisi"); return }
        val def = nominalDefaultText.takeIf { it.isNotBlank() }?.toDoubleOrNull()
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val r = repository.createJenisSimpanan(nama, keterangan, def)) {
                is ApiResult.Success -> { _uiState.value = _uiState.value.copy(infoMessage = "Jenis ditambahkan"); loadAll() }
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = r.message)
            }
        }
    }
}
