package com.alexaded.easylang.ui.scan

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alexaded.easylang.data.repo.ScanRepository
import com.alexaded.easylang.data.repo.VocabRepository
import com.alexaded.easylang.domain.model.VisionResult
import kotlinx.coroutines.launch

data class ScanUiState(
    val loading: Boolean = false,
    val result: VisionResult? = null,
    val error: String? = null
)

class ScanViewModel(
    private val repo: ScanRepository,
    private val vocabRepo: VocabRepository // ✅ Inject this
) : ViewModel() {

    private val _state = mutableStateOf(ScanUiState())
    val state: State<ScanUiState> = _state

    fun analyze(jpeg: ByteArray, targetLang: String) {
        Log.d("ScanVM", "Analyze start bytes=${jpeg.size}, lang=$targetLang")
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            val r = repo.scan(jpeg, targetLang)
            _state.value = r.fold(
                onSuccess = {
                    Log.d("ScanVM", "Analyze success: $it")
                    ScanUiState(result = it)
                },
                onFailure = {
                    Log.e("ScanVM", "Analyze failed", it)
                    ScanUiState(error = it.message ?: "Failed")
                }
            )
        }
    }

    fun saveResult(targetLangCode: String, imagePath: String? = null) {
        val r = _state.value.result ?: return
        viewModelScope.launch {
            try {
                vocabRepo.saveFromVision(r, targetLangCode, imagePath)
                clearResult()
            } catch (t: Throwable) {
                Log.e("ScanVM", "Save failed", t)
            }
        }
    }

    fun clearResult() {
        _state.value = ScanUiState()
    }
}
