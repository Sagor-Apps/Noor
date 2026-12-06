package com.example.data.local.db.quran

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [SurahEntity::class, AyahEntity::class, DuaEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class QuranDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao
    abstract fun duaDao(): DuaDao
}
