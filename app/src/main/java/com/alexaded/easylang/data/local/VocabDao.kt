package com.alexaded.easylang.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface VocabDao {
    @Query("SELECT * FROM vocab ORDER BY createdAt DESC")
    fun all(): Flow<List<VocabEntity>>

    @Query("SELECT * FROM vocab WHERE nextReviewAt <= :now ORDER BY nextReviewAt ASC")
    fun due(now: Long): Flow<List<VocabEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(e: VocabEntity): Long

    @Update
    suspend fun update(e: VocabEntity)

    @Delete
    suspend fun delete(e: VocabEntity)
}
