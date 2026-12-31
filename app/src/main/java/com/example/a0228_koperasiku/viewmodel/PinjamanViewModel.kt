package com.example.a0228_koperasiku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0228_koperasiku.data.remote.ApiResult
import com.example.a0228_koperasiku.data.remote.dto.PinjamanDto
import com.example.a0228_koperasiku.data.repository.PinjamanRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class PinjamanUiState(
    val isLoading: Boolean = false,
    val items: List<PinjamanDto> = emptyList(),
    val error: String? = null,
    val infoMessage: String? = null
)

class PinjamanViewModel(private val repository: PinjamanRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(PinjamanUiState())
    val uiState: StateFlow<PinjamanUiState> = _uiState.asStateFlow()

    fun consumeMessage() {
        _uiState.value = _uiState.value.copy(infoMessage = null, error = null)
    }

    fun loadPinjaman() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val r = repository.getPinjaman()) {
                is ApiResult.Success -> _uiState.value = PinjamanUiState(items = r.data)
                is ApiResult.Error -> _uiState.value = PinjamanUiState(error = r.message)
            }
        }
    }

    fun ajukan(nominalText: String, tenorText: String, keterangan: String, dokumenPath: String? = null) {
        val nominal = parseNominal(nominalText)
        val tenor = tenorText.trim().toIntOrNull()
        if (nominal == null || nominal <= 0.0 || tenor == null || tenor <= 0) {
            _uiState.value = _uiState.value.copy(error = "Nominal & tenor harus lebih dari 0")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            if (!dokumenPath.isNullOrBlank()) {
                android.util.Log.d("PINJAMAN_VM", "dokumenPath=$dokumenPath")
            }
            when (val r = repository.ajukanPinjaman(nominal, tenor, keterangan)) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(infoMessage = "Pengajuan pinjaman terkirim")
                    loadPinjaman()
                }
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = r.message)
            }
        }
    }

    fun editPinjaman(id: Int, nominalText: String, tenorText: String, keterangan: String, dokumenPath: String?) {
        val nominal = parseNominal(nominalText)
        val tenor = tenorText.trim().toIntOrNull()
        if (nominal == null || nominal <= 0.0 || tenor == null || tenor <= 0) {
            _uiState.value = _uiState.value.copy(error = "Nominal & tenor harus lebih dari 0")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val r = repository.updatePinjaman(
                id = id,
                nominal = nominal,
                tenor = tenor,
                keterangan = keterangan,
                dokumenPath = dokumenPath ?: "uploads/pengajuan.pdf"
            )) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(infoMessage = "Pinjaman #$id berhasil diperbarui")
                    loadPinjaman()
                }
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = r.message)
            }
        }
    }

    fun hapusPinjaman(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val r = repository.deletePinjaman(id)) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(infoMessage = "Pinjaman #$id berhasil dihapus")
                    loadPinjaman()
                }
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = r.message)
            }
        }
    }

    fun setujui(id: Int, bungaPersen: Double = 1.0) {
        viewModelScope.launch {
            when (val r = repository.setujuiPinjaman(id, bungaPersen)) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(infoMessage = "Pinjaman #$id disetujui")
                    loadPinjaman()
                }
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(error = r.message)
            }
        }
    }

    fun tolak(id: Int) {
        viewModelScope.launch {
            when (val r = repository.tolakPinjaman(id)) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(infoMessage = "Pinjaman #$id ditolak")
                    loadPinjaman()
                }
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(error = r.message)
            }
        }
    }

    private fun parseNominal(raw: String): Double? =
        raw.replace("Rp", "", ignoreCase = true)
            .replace(".", "")
            .replace(",", "")
            .trim()
            .toDoubleOrNull()
}