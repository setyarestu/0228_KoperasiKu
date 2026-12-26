package id.koperasiku.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.koperasiku.app.data.remote.ApiResult
import id.koperasiku.app.data.remote.KoperasiApiService
import id.koperasiku.app.data.remote.dto.RekapSimpananDto
import id.koperasiku.app.data.remote.toApiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DashboardUiState(
    val isLoading: Boolean = false,
    val rekap: RekapSimpananDto? = null,
    val error: String? = null
)

class DashboardViewModel(private val api: KoperasiApiService) : ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    fun loadRekap() {
        viewModelScope.launch {
            _uiState.value = DashboardUiState(isLoading = true)
            try {
                when (val res = api.getRekapSimpanan().toApiResult()) {
                    is ApiResult.Success -> _uiState.value = DashboardUiState(rekap = res.data)
                    is ApiResult.Error -> _uiState.value = DashboardUiState(error = res.message)
                }
            } catch (e: Exception) {
                _uiState.value = DashboardUiState(error = e.message ?: "Gagal memuat rekap simpanan")
            }
        }
    }
}
