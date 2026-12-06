package com.example.data.local.db.user

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    // Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY created_at DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE surah_number = :surahNumber AND ayah_number = :ayahNumber")
    suspend fun deleteBookmark(surahNumber: Int, ayahNumber: Int)

    @Query("DELETE FROM bookmarks")
    suspend fun clearBookmarks()

    // Reading Progress
    @Query("SELECT * FROM reading_progress WHERE id = 1 LIMIT 1")
    fun observeReadingProgress(): Flow<ReadingProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadingProgress(progress: ReadingProgressEntity)

    // Tasbih History
    @Query("SELECT * FROM tasbih_history ORDER BY timestamp DESC LIMIT 50")
    fun observeTasbihHistory(): Flow<List<TasbihHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasbihRecord(record: TasbihHistoryEntity)

    @Query("DELETE FROM tasbih_history")
    suspend fun clearTasbihHistory()

    // Prayer Tracker Logs
    @Query("SELECT * FROM prayer_logs WHERE date_iso = :dateIso LIMIT 1")
    fun observePrayerLog(dateIso: String): Flow<PrayerLogEntity?>

    @Query("SELECT * FROM prayer_logs WHERE date_iso IN (:dateIsos) ORDER BY date_iso ASC")
    fun observePrayerLogsForDates(dateIsos: List<String>): Flow<List<PrayerLogEntity>>

    @Query("SELECT * FROM prayer_logs ORDER BY date_iso DESC")
    fun observeAllPrayerLogs(): Flow<List<PrayerLogEntity>>

    @Query("SELECT * FROM prayer_logs ORDER BY date_iso DESC")
    suspend fun getAllPrayerLogsOnce(): List<PrayerLogEntity>

    @Query("SELECT * FROM bookmarks ORDER BY created_at DESC")
    suspend fun getAllBookmarksOnce(): List<BookmarkEntity>

    @Query("SELECT * FROM tasbih_history ORDER BY timestamp DESC")
    suspend fun getAllTasbihOnce(): List<TasbihHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrayerLog(log: PrayerLogEntity)

    // Quran Memorizer (Hifz)
    @Query("SELECT * FROM memorized_ayahs ORDER BY surah_number ASC, ayah_number ASC")
    fun observeAllMemorizedAyahs(): Flow<List<MemorizedAyahEntity>>

    @Query("SELECT * FROM memorized_ayahs WHERE surah_number = :surahNumber ORDER BY ayah_number ASC")
    fun observeMemorizedForSurah(surahNumber: Int): Flow<List<MemorizedAyahEntity>>

    @Query("SELECT * FROM memorized_ayahs ORDER BY surah_number ASC, ayah_number ASC")
    suspend fun getAllMemorizedOnce(): List<MemorizedAyahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMemorizedAyah(item: MemorizedAyahEntity)

    @Query("DELETE FROM memorized_ayahs WHERE surah_number = :surahNumber AND ayah_number = :ayahNumber")
    suspend fun deleteMemorizedAyah(surahNumber: Int, ayahNumber: Int)

    @Query("DELETE FROM memorized_ayahs WHERE surah_number = :surahNumber")
    suspend fun deleteMemorizedForSurah(surahNumber: Int)
}
