// VocabRepository.kt
package com.alexaded.easylang.data.repo
import com.alexaded.easylang.data.local.*
import com.alexaded.easylang.domain.model.VocabItem
import kotlinx.coroutines.flow.map

object MapVocab {
    fun toEntity(d: VocabItem) = VocabEntity(
        d.id, d.detectedLabel, d.translated, d.languageCode, d.example, d.ipa,
        d.confidence, d.imagePath, d.createdAt, d.nextReviewAt, d.easiness,
        d.intervalDays, d.repetitions
    )
    fun toDomain(e: VocabEntity) = VocabItem(
        e.id, e.detectedLabel, e.translated, e.languageCode, e.example, e.ipa,
        e.confidence, e.imagePath, e.createdAt, e.nextReviewAt, e.easiness,
        e.intervalDays, e.repetitions
    )
}

class VocabRepository(private val dao: VocabDao) {
    fun all() = dao.all().map { it.map(MapVocab::toDomain) }
    fun due(now: Long) = dao.due(now).map { it.map(MapVocab::toDomain) }
    suspend fun save(item: VocabItem) = dao.upsert(MapVocab.toEntity(item))
}
