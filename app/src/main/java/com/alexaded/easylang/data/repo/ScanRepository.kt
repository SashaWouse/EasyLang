package com.alexaded.easylang.data.repo

import android.content.Context
import com.alexaded.easylang.core.util.GeminiRateLimiter
import com.alexaded.easylang.data.remote.GeminiService
import com.alexaded.easylang.domain.model.VisionResult

class ScanRepository(
    private val gemini: GeminiService,
    private val context: Context
) {
    suspend fun scan(jpeg: ByteArray, lang: String): Result<VisionResult> {
        // Check if user can make a request
        if (!GeminiRateLimiter.canMakeRequest(context)) {
            return Result.failure(Exception("Request limit reached. Please wait or try later."))
        }

        // Perform the scan
        val result = runCatching { gemini.analyze(jpeg, lang) }

        // Record successful attempt only if no error
        if (result.isSuccess) {
            GeminiRateLimiter.recordRequest(context)
        }

        return result
    }
}
