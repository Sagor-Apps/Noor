package com.example.data.local.db.user

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        BookmarkEntity::class,
        ReadingProgressEntity::class,
        TasbihHistoryEntity::class,
        PrayerLogEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class UserDataDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
}
