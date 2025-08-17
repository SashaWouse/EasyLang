package com.alexaded.easylang.domain.model
data class VisionResult(
    val labelEn: String,
    val labelTarget: String,
    val ipa: String?,
    val exampleTarget: String?,
    val confidence: Float,
    val exampleEn: String?,
    val notes: String?,
)