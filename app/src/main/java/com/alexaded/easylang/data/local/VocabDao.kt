// VocabDao.kt
package com.alexaded.easylang.data.local
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface VocabDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(item: VocabEntity)
    @Query("SELECT * FROM vocab ORDER BY createdAt DESC") fun all(): Flow<List<VocabEntity>>
    @Query("SELECT * FROM vocab WHERE nextReviewAt <= :now ORDER BY nextReviewAt ASC")
    fun due(now: Long): Flow<List<VocabEntity>>
}