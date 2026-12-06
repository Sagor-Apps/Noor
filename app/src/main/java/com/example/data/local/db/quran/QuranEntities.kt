package com.example.data.local.db.quran

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey
    @ColumnInfo(name = "number")
    val number: Int,
    @ColumnInfo(name = "name_arabic")
    val nameArabic: String,
    @ColumnInfo(name = "name_translit")
    val nameTranslit: String,
    @ColumnInfo(name = "name_bangla")
    val nameBangla: String,
    @ColumnInfo(name = "name_english")
    val nameEnglish: String,
    @ColumnInfo(name = "revelation_type")
    val revelationType: String,
    @ColumnInfo(name = "ayah_count")
    val ayahCount: Int,
    @ColumnInfo(name = "juz_start")
    val juzStart: Int,
)

@Entity(
    tableName = "ayahs",
    indices = [
        Index(value = ["surah_number"], name = "index_ayahs_surah_number"),
        Index(value = ["juz_number"], name = "index_ayahs_juz_number"),
    ],
)
data class AyahEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: Int,
    @ColumnInfo(name = "surah_number")
    val surahNumber: Int,
    @ColumnInfo(name = "ayah_number")
    val ayahNumber: Int,
    @ColumnInfo(name = "juz_number")
    val juzNumber: Int,
    @ColumnInfo(name = "page_number")
    val pageNumber: Int,
    @ColumnInfo(name = "hizb_quarter")
    val hizbQuarter: Int,
    @ColumnInfo(name = "text_uthmani")
    val textUthmani: String,
    @ColumnInfo(name = "text_bangla")
    val textBangla: String,
    @ColumnInfo(name = "text_english")
    val textEnglish: String,
    @ColumnInfo(name = "text_tafsir_arabic")
    val textTafsirArabic: String,
    @ColumnInfo(name = "sajda")
    val sajda: Int,
)

@Entity(
    tableName = "duas",
    indices = [
        Index(value = ["category"], name = "index_duas_category"),
    ],
)
data class DuaEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: Int,
    @ColumnInfo(name = "category")
    val category: String,
    @ColumnInfo(name = "title_bangla")
    val titleBangla: String,
    @ColumnInfo(name = "title_english")
    val titleEnglish: String,
    @ColumnInfo(name = "text_arabic")
    val textArabic: String,
    @ColumnInfo(name = "transliteration")
    val transliteration: String,
    @ColumnInfo(name = "translation_bangla")
    val translationBangla: String,
    @ColumnInfo(name = "translation_english")
    val translationEnglish: String,
    @ColumnInfo(name = "reference_bangla")
    val referenceBangla: String,
    @ColumnInfo(name = "reference_english")
    val referenceEnglish: String,
    @ColumnInfo(name = "repeat_count")
    val repeatCount: Int,
)
