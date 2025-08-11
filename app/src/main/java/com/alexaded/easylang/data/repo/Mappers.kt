package com.alexaded.easylang.data.repo

import com.alexaded.easylang.data.local.VocabEntity
import com.alexaded.easylang.domain.model.VocabItem

fun VocabItem.toEntity() = VocabEntity(
    id = id,
    detectedLabel = detectedLabel,
    translated = translated,
    languageCode = languageCode,
    example = example,
    ipa = ipa,
    confidence = confidence ?: 0f,
    imagePath = imagePath,
    createdAt = createdAt,
    nextReviewAt = nextReviewAt,
    easiness = easiness,
    intervalDays = intervalDays,
    repetitions = repetitions
)

fun VocabEntity.toDomain() = VocabItem(
    id = id,
    detectedLabel = detectedLabel,
    translated = translated,
    languageCode = languageCode,
    example = example,
    ipa = ipa,
    confidence = confidence,
    imagePath = imagePath,
    createdAt = createdAt,
    nextReviewAt = nextReviewAt,
    easiness = easiness,
    intervalDays = intervalDays,
    repetitions = repetitions
)
