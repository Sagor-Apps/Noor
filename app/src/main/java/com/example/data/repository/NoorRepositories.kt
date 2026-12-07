package com.example.data.repository

import com.example.data.local.cities.OfflineCitiesRepository
import com.example.data.local.datastore.SettingsDataStore
import com.example.data.local.db.quran.AyahEntity
import com.example.data.local.db.quran.AyahJuzMapping
import com.example.data.local.db.quran.DuaDao
import com.example.data.local.db.quran.DuaEntity
import com.example.data.local.db.quran.JuzSummaryRow
import com.example.data.local.db.quran.QuranDao
import com.example.data.local.db.quran.SurahEntity
import com.example.data.local.db.user.BookmarkEntity
import com.example.data.local.db.user.MemorizedAyahEntity
import com.example.data.local.db.user.PrayerLogEntity
import com.example.data.local.db.user.ReadingProgressEntity
import com.example.data.local.db.user.TasbihHistoryEntity
import com.example.data.local.db.user.UserDao
import com.example.data.location.LocationProvider
import com.example.domain.calculator.PrayerTimeCalculator
import com.example.domain.model.AppSettings
import com.example.domain.model.City
import com.example.domain.model.DailyPrayerSchedule
import com.example.domain.model.PrayerName
import com.example.domain.model.ReciterOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PrayerRepository @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
    private val citiesRepository: OfflineCitiesRepository,
    private val locationProvider: LocationProvider,
) {
    fun getScheduleForSettings(
        settings: AppSettings,
        dateMillis: Long = System.currentTimeMillis(),
    ): DailyPrayerSchedule {
        return PrayerTimeCalculator.calculateSchedule(
            latitude = settings.cachedLatitude,
            longitude = settings.cachedLongitude,
            timeZoneId = settings.cachedTimeZoneId,
            dateMillis = dateMillis,
            method = settings.calculationMethod,
            asrMethod = settings.asrMethod,
            adjustments = settings.adjustments,
        )
    }

    suspend fun refreshAutoLocation(): Boolean {
        val resolved = locationProvider.fetchCurrentLocation() ?: return false
        settingsDataStore.updateCachedLocation(
            cityId = "gps_auto",
            lat = resolved.latitude,
            lng = resolved.longitude,
            nameBn = resolved.displayNameBn,
            nameEn = resolved.displayNameEn,
            tzId = resolved.timeZoneId,
            useAuto = true,
        )
        return true
    }

    suspend fun selectManualCity(city: City) {
        settingsDataStore.updateCachedLocation(
            cityId = city.id,
            lat = city.latitude,
            lng = city.longitude,
            nameBn = "${city.nameBangla}, ${city.countryBangla}",
            nameEn = "${city.nameEnglish}, ${city.countryEnglish}",
            tzId = city.timeZoneId,
            useAuto = false,
        )
    }

    fun getAllCities(): List<City> = citiesRepository.cities
    fun searchCities(query: String): List<City> = citiesRepository.search(query)
}

@Singleton
class QuranRepository @Inject constructor(
    private val quranDao: QuranDao,
    private val userDao: UserDao,
) {
    val availableReciters: List<ReciterOption> = listOf(
        ReciterOption(
            id = "ar.alafasy",
            nameBangla = "মিশারি রাশিদ আল-আফাসি",
            nameEnglish = "Mishary Rashid Alafasy",
            baseAudioUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy",
        ),
        ReciterOption(
            id = "ar.husary",
            nameBangla = "মাহমুদ খলিল আল-হুসারি",
            nameEnglish = "Mahmoud Khalil Al-Husary",
            baseAudioUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.husary",
        ),
    )

    fun observeSurahs(): Flow<List<SurahEntity>> = quranDao.observeAllSurahs()
    fun observeJuzSummaries(): Flow<List<JuzSummaryRow>> = quranDao.observeJuzSummaries()
    fun observeAyahsBySurah(surahNumber: Int): Flow<List<AyahEntity>> = quranDao.observeAyahsBySurah(surahNumber)
    fun observeAyahsByJuz(juzNumber: Int): Flow<List<AyahEntity>> = quranDao.observeAyahsByJuz(juzNumber)
    suspend fun getAyahJuzMappings(): List<AyahJuzMapping> = quranDao.getAyahJuzMappings()
    suspend fun getSurah(surahNumber: Int): SurahEntity? = quranDao.getSurah(surahNumber)
    suspend fun searchAyahs(query: String): List<AyahEntity> = quranDao.searchAyahs(query.trim())

    fun observeBookmarks(): Flow<List<BookmarkEntity>> = userDao.observeBookmarks()
    fun observeReadingProgress(): Flow<ReadingProgressEntity?> = userDao.observeReadingProgress()

    suspend fun toggleBookmark(surahNumber: Int, ayahNumber: Int, surahName: String, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            userDao.deleteBookmark(surahNumber, ayahNumber)
        } else {
            userDao.insertBookmark(
                BookmarkEntity(
                    surahNumber = surahNumber,
                    ayahNumber = ayahNumber,
                    surahName = surahName,
                )
            )
        }
    }

    suspend fun saveReadingProgress(
        surahNumber: Int,
        ayahNumber: Int,
        surahNameBangla: String,
        surahNameEnglish: String,
    ) {
        userDao.upsertReadingProgress(
            ReadingProgressEntity(
                id = 1,
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                surahNameBangla = surahNameBangla,
                surahNameEnglish = surahNameEnglish,
                updatedAt = System.currentTimeMillis(),
            )
        )
    }

    // Quran Memorizer (Hifz)
    fun observeAllMemorizedAyahs(): Flow<List<MemorizedAyahEntity>> = userDao.observeAllMemorizedAyahs()

    fun observeMemorizedForSurah(surahNumber: Int): Flow<List<MemorizedAyahEntity>> =
        userDao.observeMemorizedForSurah(surahNumber)

    suspend fun setAyahMemorizationStatus(
        surahNumber: Int,
        ayahNumber: Int,
        status: Int,
        repetitions: Int = 1,
    ) {
        userDao.upsertMemorizedAyah(
            MemorizedAyahEntity(
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                status = status,
                repetitions = repetitions.coerceAtLeast(1),
                updatedAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun clearAyahMemorization(surahNumber: Int, ayahNumber: Int) {
        userDao.deleteMemorizedAyah(surahNumber, ayahNumber)
    }

    suspend fun resetSurahMemorization(surahNumber: Int) {
        userDao.deleteMemorizedForSurah(surahNumber)
    }
}

@Singleton
class ToolsRepository @Inject constructor(
    private val duaDao: DuaDao,
    private val userDao: UserDao,
) {
    fun observeAllDuas(): Flow<List<DuaEntity>> = duaDao.observeAllDuas()
    fun observeDuasByCategory(category: String): Flow<List<DuaEntity>> = duaDao.observeDuasByCategory(category)

    fun observeTasbihHistory(): Flow<List<TasbihHistoryEntity>> = userDao.observeTasbihHistory()
    suspend fun saveTasbihSession(label: String, count: Int, target: Int) {
        if (count <= 0) return
        userDao.insertTasbihRecord(
            TasbihHistoryEntity(
                dhikrLabel = label,
                count = count,
                target = target,
                timestamp = System.currentTimeMillis(),
            )
        )
    }

    suspend fun clearTasbihHistory() = userDao.clearTasbihHistory()

    fun observePrayerLog(dateIso: String): Flow<PrayerLogEntity> =
        userDao.observePrayerLog(dateIso).map { it ?: PrayerLogEntity(dateIso = dateIso) }

    fun observeAllPrayerLogs(): Flow<List<PrayerLogEntity>> = userDao.observeAllPrayerLogs()

    fun observeWeeklyPrayerLogs(dateIsos: List<String>): Flow<Map<String, PrayerLogEntity>> =
        userDao.observePrayerLogsForDates(dateIsos).map { list ->
            list.associateBy { it.dateIso }
        }

    suspend fun togglePrayerTracked(dateIso: String, prayer: PrayerName, current: PrayerLogEntity) {
        val updated = when (prayer) {
            PrayerName.FAJR -> current.copy(fajr = !current.fajr)
            PrayerName.DHUHR -> current.copy(dhuhr = !current.dhuhr)
            PrayerName.ASR -> current.copy(asr = !current.asr)
            PrayerName.MAGHRIB -> current.copy(maghrib = !current.maghrib)
            PrayerName.ISHA -> current.copy(isha = !current.isha)
            PrayerName.SUNRISE -> current
        }
        userDao.upsertPrayerLog(updated)
    }

    suspend fun markAllPrayersForDate(dateIso: String) {
        userDao.upsertPrayerLog(
            PrayerLogEntity(
                dateIso = dateIso,
                fajr = true,
                dhuhr = true,
                asr = true,
                maghrib = true,
                isha = true,
            )
        )
    }

    fun computePrayerStreak(logs: List<PrayerLogEntity>, todayIso: String): Int {
        if (logs.isEmpty() || todayIso.isBlank()) return 0
        val activeDates = logs.filter {
            it.fajr || it.dhuhr || it.asr || it.maghrib || it.isha
        }.map { it.dateIso }.toHashSet()
        if (activeDates.isEmpty()) return 0

        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
        val cal = Calendar.getInstance()
        val parsedToday = runCatching { fmt.parse(todayIso) }.getOrNull() ?: return 0
        cal.time = parsedToday

        // Allow streak from yesterday if today hasn't been logged yet
        if (!activeDates.contains(todayIso)) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }

        var streak = 0
        while (activeDates.contains(fmt.format(cal.time))) {
            streak++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    fun computeLongestPrayerStreak(logs: List<PrayerLogEntity>): Int {
        val activeDates = logs.filter {
            it.fajr || it.dhuhr || it.asr || it.maghrib || it.isha
        }.map { it.dateIso }.sorted()
        if (activeDates.isEmpty()) return 0

        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
        var best = 1
        var current = 1
        for (i in 1 until activeDates.size) {
            val prev = runCatching { fmt.parse(activeDates[i - 1]) }.getOrNull()
            val curr = runCatching { fmt.parse(activeDates[i]) }.getOrNull()
            val isConsecutive = if (prev != null && curr != null) {
                val cal = Calendar.getInstance().apply {
                    time = prev
                    add(Calendar.DAY_OF_YEAR, 1)
                }
                fmt.format(cal.time) == activeDates[i]
            } else {
                false
            }
            if (isConsecutive) {
                current++
                if (current > best) best = current
            } else {
                current = 1
            }
        }
        return best
    }
}

@Serializable
data class LocalBackupPayload(
    val version: Int = 2,
    val settings: AppSettings,
    val bookmarks: List<BackupBookmark> = emptyList(),
    val prayerLogs: List<BackupPrayerLog> = emptyList(),
    val tasbihHistory: List<BackupTasbih> = emptyList(),
    val memorizedAyahs: List<BackupMemorizedAyah> = emptyList(),
)

@Serializable
data class BackupBookmark(
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahName: String,
    val note: String,
    val createdAt: Long,
)

@Serializable
data class BackupPrayerLog(
    val dateIso: String,
    val fajr: Boolean,
    val dhuhr: Boolean,
    val asr: Boolean,
    val maghrib: Boolean,
    val isha: Boolean,
)

@Serializable
data class BackupTasbih(
    val dhikrLabel: String,
    val count: Int,
    val target: Int,
    val timestamp: Long,
)

@Serializable
data class BackupMemorizedAyah(
    val surahNumber: Int,
    val ayahNumber: Int,
    val status: Int,
    val repetitions: Int,
    val updatedAt: Long,
)

@Singleton
class BackupRepository @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
    private val userDao: UserDao,
) {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    suspend fun exportBackupJson(): String {
        val settings = settingsDataStore.getCurrent()
        val bookmarks = userDao.getAllBookmarksOnce().map {
            BackupBookmark(it.surahNumber, it.ayahNumber, it.surahName, it.note, it.createdAt)
        }
        val logs = userDao.getAllPrayerLogsOnce().map {
            BackupPrayerLog(it.dateIso, it.fajr, it.dhuhr, it.asr, it.maghrib, it.isha)
        }
        val tasbih = userDao.getAllTasbihOnce().map {
            BackupTasbih(it.dhikrLabel, it.count, it.target, it.timestamp)
        }
        val memorized = userDao.getAllMemorizedOnce().map {
            BackupMemorizedAyah(it.surahNumber, it.ayahNumber, it.status, it.repetitions, it.updatedAt)
        }
        return json.encodeToString(
            LocalBackupPayload.serializer(),
            LocalBackupPayload(2, settings, bookmarks, logs, tasbih, memorized),
        )
    }

    suspend fun importBackupJson(rawJson: String): Result<Unit> = runCatching {
        val payload = json.decodeFromString(LocalBackupPayload.serializer(), rawJson)
        settingsDataStore.restoreFromSettings(payload.settings)
        payload.bookmarks.forEach {
            userDao.insertBookmark(
                BookmarkEntity(
                    surahNumber = it.surahNumber,
                    ayahNumber = it.ayahNumber,
                    surahName = it.surahName,
                    note = it.note,
                    createdAt = it.createdAt,
                )
            )
        }
        payload.prayerLogs.forEach {
            userDao.upsertPrayerLog(
                PrayerLogEntity(it.dateIso, it.fajr, it.dhuhr, it.asr, it.maghrib, it.isha)
            )
        }
        payload.tasbihHistory.forEach {
            userDao.insertTasbihRecord(
                TasbihHistoryEntity(
                    dhikrLabel = it.dhikrLabel,
                    count = it.count,
                    target = it.target,
                    timestamp = it.timestamp,
                )
            )
        }
        payload.memorizedAyahs.forEach {
            userDao.upsertMemorizedAyah(
                MemorizedAyahEntity(
                    surahNumber = it.surahNumber,
                    ayahNumber = it.ayahNumber,
                    status = it.status,
                    repetitions = it.repetitions,
                    updatedAt = it.updatedAt,
                )
            )
        }
    }
}
