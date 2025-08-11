package com.alexaded.easylang.ui.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alexaded.easylang.data.repo.VocabRepository
import com.alexaded.easylang.domain.model.VocabItem
import com.alexaded.easylang.domain.model.scheduleNext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class ReviewState(
    val queue: List<VocabItem> = emptyList(),
    val current: VocabItem? = null
)

class ReviewViewModel(private val repo: VocabRepository) : ViewModel() {

    private val _state = MutableStateFlow(ReviewState())
    val state: StateFlow<ReviewState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repo.due(System.currentTimeMillis()).collectLatest { due: List<VocabItem> ->
                _state.value = _state.value.copy(
                    queue = due,
                    current = due.firstOrNull()
                )
            }
        }
    }

    fun grade(grade: Int) = viewModelScope.launch {
        val cur = _state.value.current ?: return@launch
        val updated = cur.scheduleNext(grade)  // your extension from before
        repo.update(updated)                   // persist changes
        val newQueue = _state.value.queue.drop(1)
        _state.value = _state.value.copy(
            queue = newQueue,
            current = newQueue.firstOrNull()
        )
    }
}

