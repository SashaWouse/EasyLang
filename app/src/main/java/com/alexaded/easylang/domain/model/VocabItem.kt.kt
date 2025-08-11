package com.alexaded.easylang.domain.model

import java.util.UUID

data class VocabItem(
    val id: String = UUID.randomUUID().toString(),
    val detectedLabel: String,
    val translated: String,
    val languageCode: String,
    val example: String?,
    val ipa: String?,
    val confidence: Float?,         // nullable in domain
    val imagePath: String?,
    val createdAt: Long = System.currentTimeMillis(),
    val nextReviewAt: Long = System.currentTimeMillis(),
    val easiness: Double = 2.5,
    val intervalDays: Int = 1,
    val repetitions: Int = 0
)
