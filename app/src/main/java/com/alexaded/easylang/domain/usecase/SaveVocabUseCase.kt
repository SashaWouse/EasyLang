// SaveVocabUseCase.kt
package com.alexaded.easylang.domain.usecase
import com.alexaded.easylang.data.repo.VocabRepository
import com.alexaded.easylang.domain.model.VocabItem
class SaveVocabUseCase(private val repo: VocabRepository) {
    suspend operator fun invoke(item: VocabItem) = repo.save(item)
}
