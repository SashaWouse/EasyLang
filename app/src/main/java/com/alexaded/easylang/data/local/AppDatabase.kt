// data/local/AppDatabase.kt
package com.alexaded.easylang.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [VocabEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun vocab(): VocabDao
}
