// ScanObjectUseCase.kt
package com.alexaded.easylang.domain.usecase
import com.alexaded.easylang.data.repo.ScanRepository
class ScanObjectUseCase(private val repo: ScanRepository) {
    suspend operator fun invoke(jpeg: ByteArray, lang: String) = repo.scan(jpeg, lang)
}
