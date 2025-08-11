package com.alexaded.easylang.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vocab")
data class VocabEntity(
    @PrimaryKey val id: String,
    val detectedLabel: String,
    val translated: String,
    val languageCode: String,
    val example: String?,
    val ipa: String?,
    val confidence: Float,       // keep non-null in DB
    val imagePath: String?,
    val createdAt: Long,
    val nextReviewAt: Long,
    val easiness: Double,
    val intervalDays: Int,
    val repetitions: Int
)
