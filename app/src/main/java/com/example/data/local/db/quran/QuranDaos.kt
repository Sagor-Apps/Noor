package com.example.data.local.db.quran

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {
    @Query("SELECT * FROM surahs ORDER BY number ASC")
    fun observeAllSurahs(): Flow<List<SurahEntity>>

    @Query("SELECT * FROM surahs WHERE number = :surahNumber LIMIT 1")
    suspend fun getSurah(surahNumber: Int): SurahEntity?

    @Query("SELECT * FROM ayahs WHERE surah_number = :surahNumber ORDER BY ayah_number ASC")
    fun observeAyahsBySurah(surahNumber: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE surah_number = :surahNumber ORDER BY ayah_number ASC")
    suspend fun getAyahsBySurah(surahNumber: Int): List<AyahEntity>

    @Query("SELECT * FROM ayahs WHERE juz_number = :juzNumber ORDER BY id ASC")
    fun observeAyahsByJuz(juzNumber: Int): Flow<List<AyahEntity>>

    @Query("SELECT surah_number AS surahNumber, ayah_number AS ayahNumber, juz_number AS juzNumber FROM ayahs ORDER BY id ASC")
    suspend fun getAyahJuzMappings(): List<AyahJuzMapping>

    @Query(
        """
        SELECT * FROM ayahs
        WHERE text_uthmani LIKE '%' || :query || '%'
           OR text_bangla LIKE '%' || :query || '%'
           OR text_english LIKE '%' || :query || '%'
        ORDER BY id ASC
        LIMIT 80
        """
    )
    suspend fun searchAyahs(query: String): List<AyahEntity>

    @Query(
        """
        SELECT juz_number AS juzNumber,
               MIN(surah_number) AS startSurah,
               MIN(ayah_number) AS startAyah,
               COUNT(*) AS ayahCount
        FROM ayahs
        GROUP BY juz_number
        ORDER BY juz_number ASC
        """
    )
    fun observeJuzSummaries(): Flow<List<JuzSummaryRow>>
}

data class JuzSummaryRow(
    val juzNumber: Int,
    val startSurah: Int,
    val startAyah: Int,
    val ayahCount: Int,
)

data class AyahJuzMapping(
    val surahNumber: Int,
    val ayahNumber: Int,
    val juzNumber: Int,
)

@Dao
interface DuaDao {
    @Query("SELECT * FROM duas ORDER BY id ASC")
    fun observeAllDuas(): Flow<List<DuaEntity>>

    @Query("SELECT * FROM duas WHERE category = :category ORDER BY id ASC")
    fun observeDuasByCategory(category: String): Flow<List<DuaEntity>>
}
