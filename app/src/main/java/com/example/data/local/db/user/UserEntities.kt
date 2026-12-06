package com.example.data.local.db.user

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bookmarks",
    indices = [
        Index(value = ["surah_number", "ayah_number"], unique = true, name = "index_bookmarks_surah_ayah"),
    ],
)
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,
    @ColumnInfo(name = "surah_number")
    val surahNumber: Int,
    @ColumnInfo(name = "ayah_number")
    val ayahNumber: Int,
    @ColumnInfo(name = "surah_name")
    val surahName: String,
    @ColumnInfo(name = "note")
    val note: String = "",
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "reading_progress")
data class ReadingProgressEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: Int = 1,
    @ColumnInfo(name = "surah_number")
    val surahNumber: Int,
    @ColumnInfo(name = "ayah_number")
    val ayahNumber: Int,
    @ColumnInfo(name = "surah_name_bangla")
    val surahNameBangla: String,
    @ColumnInfo(name = "surah_name_english")
    val surahNameEnglish: String,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "tasbih_history")
data class TasbihHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,
    @ColumnInfo(name = "dhikr_label")
    val dhikrLabel: String,
    @ColumnInfo(name = "count")
    val count: Int,
    @ColumnInfo(name = "target")
    val target: Int,
    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "prayer_logs")
data class PrayerLogEntity(
    @PrimaryKey
    @ColumnInfo(name = "date_iso")
    val dateIso: String,
    @ColumnInfo(name = "fajr")
    val fajr: Boolean = false,
    @ColumnInfo(name = "dhuhr")
    val dhuhr: Boolean = false,
    @ColumnInfo(name = "asr")
    val asr: Boolean = false,
    @ColumnInfo(name = "maghrib")
    val maghrib: Boolean = false,
    @ColumnInfo(name = "isha")
    val isha: Boolean = false,
)

@Entity(
    tableName = "memorized_ayahs",
    primaryKeys = ["surah_number", "ayah_number"],
)
data class MemorizedAyahEntity(
    @ColumnInfo(name = "surah_number")
    val surahNumber: Int,
    @ColumnInfo(name = "ayah_number")
    val ayahNumber: Int,
    @ColumnInfo(name = "status")
    val status: Int = 2, // 1 = learning, 2 = memorized
    @ColumnInfo(name = "repetitions")
    val repetitions: Int = 1,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),
)
