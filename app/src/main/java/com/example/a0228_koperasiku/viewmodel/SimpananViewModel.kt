package com.example.a0228_koperasiku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0228_koperasiku.data.remote.ApiResult
import com.example.a0228_koperasiku.data.remote.dto.*
import com.example.a0228_koperasiku.data.repository.SimpananRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SimpananUiState(
    val isLoading: Boolean = false,
    val items: List<SimpananDto> = emptyList(),
    val jenisList: List<JenisSimpananDto> = emptyList(),
    val error: String? = null,
    val infoMessage: String? = null
)

class SimpananViewModel(private val repository: SimpananRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(SimpananUiState())
    val uiState: StateFlow<SimpananUiState> = _uiState.asStateFlow()

    fun hapusSimpanan(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val r = repository.deleteSimpanan(id)) {
                is ApiResult.Success -> loadAll(keepMessage = "Simpanan # dihapus")
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = r.message ?: "Gagal menghapus simpanan #"
                )
            }
        }
    }
    fun consumeMessage() {
        _uiState.value = _uiState.value.copy(infoMessage = null, error = null)
    }

    fun loadAll(keepMessage: String? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val jenis = (repository.getJenisSimpanan() as? ApiResult.Success)?.data.orEmpty()
            when (val r = repository.getSimpanan()) {
                is ApiResult.Success -> _uiState.value = SimpananUiState(
                    isLoading = false,
                    items = r.data,
                    jenisList = jenis,
                    infoMessage = keepMessage
                )
                is ApiResult.Error -> _uiState.value = SimpananUiState(
                    isLoading = false,
                    jenisList = jenis,
                    error = r.message,
                    infoMessage = keepMessage
                )
            }
        }
    }

    fun submitTransaksi(jenisId: Int, tipe: String, nominalText: String, keterangan: String) {
        val normalizedTipe = tipe.trim().lowercase()
        val nominal = nominalText
            .replace("Rp", "", ignoreCase = true)
            .replace(".", "")
            .replace(",", "")
            .trim()
            .toDoubleOrNull()
        if (jenisId <= 0 || nominal == null || nominal <= 0.0) {
            _uiState.value = _uiState.value.copy(error = "Pilih jenis simpanan dan masukkan nominal valid")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val r = repository.createTransaksi(
                SimpananRequest(
                    userId = null,
                    jenisId = jenisId,
                    tipe = normalizedTipe,
                    jumlah = nominal,
                    keterangan = keterangan.takeIf { it.isNotBlank() }
                )
            )) {
                is ApiResult.Success -> {
                    val msg = r.data.message ?: "Transaksi $normalizedTipe tersimpan"
                    loadAll(keepMessage = msg)
                }
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = r.message ?: "Gagal memproses transaksi $normalizedTipe"
                )
            }
        }
    }

    fun addJenisSimpanan(nama: String, keterangan: String, nominalDefaultText: String) {
        if (nama.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Nama wajib diisi")
            return
        }
        val def = nominalDefaultText.takeIf { it.isNotBlank() }?.toDoubleOrNull()
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val r = repository.createJenisSimpanan(nama, keterangan, def)) {
                is ApiResult.Success -> loadAll(keepMessage = "Jenis ditambahkan")
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = r.message)
            }
        }
    }
}