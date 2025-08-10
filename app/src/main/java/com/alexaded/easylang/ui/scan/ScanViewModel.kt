package com.alexaded.easylang.ui.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alexaded.easylang.data.repo.ScanRepository
import com.alexaded.easylang.domain.model.VisionResult
import kotlinx.coroutines.launch

data class ScanUiState(
    val loading: Boolean = false,
    val result: VisionResult? = null,
    val error: String? = null
)

class ScanViewModel(private val repo: ScanRepository) : ViewModel() {
    var state = androidx.compose.runtime.mutableStateOf(ScanUiState())
        private set

    fun analyze(jpeg: ByteArray, targetLang: String) {
        viewModelScope.launch {
            state.value = state.value.copy(loading = true, error = null)
            val r = repo.scan(jpeg, targetLang)
            state.value = r.fold(
                onSuccess = { ScanUiState(result = it) },
                onFailure = { ScanUiState(error = it.message ?: "Failed") }
            )
        }
    }

    fun clearResult() { state.value = ScanUiState() }
}
