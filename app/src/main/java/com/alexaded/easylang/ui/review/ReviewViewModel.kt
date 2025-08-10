package com.alexaded.easylang.ui.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alexaded.easylang.core.util.scheduleNext
import com.alexaded.easylang.data.repo.VocabRepository
import com.alexaded.easylang.domain.model.VocabItem
import kotlinx.coroutines.flow.*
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
            repo.due(System.currentTimeMillis()).collect { due ->
                _state.value = _state.value.copy(
                    queue = due,
                    current = due.firstOrNull()
                )
            }
        }
    }

    fun grade(grade: Int) = viewModelScope.launch {
        val cur = _state.value.current ?: return@launch
        val nextItem = scheduleNext(cur, grade)
        repo.save(nextItem)                 // обновили карточку в БД
        val newQueue = _state.value.queue.drop(1)
        _state.value = _state.value.copy(
            queue = newQueue,
            current = newQueue.firstOrNull()
        )
    }
}
