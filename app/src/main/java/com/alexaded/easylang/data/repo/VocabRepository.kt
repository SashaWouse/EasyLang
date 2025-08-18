package com.alexaded.easylang.data.repo

import com.alexaded.easylang.data.local.VocabDao
import com.alexaded.easylang.domain.model.VocabItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

import com.alexaded.easylang.domain.model.VisionResult

class VocabRepository(private val dao: VocabDao) {

    suspend fun saveFromVision(r: VisionResult, targetLangCode: String, imagePath: String? = null): Long {
        val item = VocabItem(
            detectedLabel = r.labelEn,
            translated = r.labelTarget,
            languageCode = targetLangCode,
            example = r.exampleTarget,
            ipa = r.ipa,
            confidence = r.confidence,
            imagePath = imagePath
        )
        return save(item)
    }

    // Return DOMAIN objects to the UI
    fun all(): Flow<List<VocabItem>> =
        dao.all().map { list -> list.map { it.toDomain() } }

    fun due(now: Long): Flow<List<VocabItem>> =
        dao.due(now).map { list -> list.map { it.toDomain() } }

    // Save/insert a DOMAIN object
    suspend fun insert(item: VocabItem): Long =
        dao.insert(item.toEntity())

    // Alias if you prefer save(...)
    suspend fun save(item: VocabItem): Long =
        dao.insert(item.toEntity())

    // Update an existing item (useful for review scheduling)
    suspend fun update(item: VocabItem) =
        dao.update(item.toEntity())

    // Update an existing item (useful for review scheduling)
    suspend fun delete(item: VocabItem) =
        dao.delete(item.toEntity())

}
