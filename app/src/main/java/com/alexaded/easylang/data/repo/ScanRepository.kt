// ScanRepository.kt
package com.alexaded.easylang.data.repo
import com.alexaded.easylang.data.remote.GeminiService
import com.alexaded.easylang.domain.model.VisionResult

class ScanRepository(private val gemini: GeminiService) {
    suspend fun scan(jpeg: ByteArray, lang: String): Result<VisionResult> =
        runCatching { gemini.analyze(jpeg, lang) }
}