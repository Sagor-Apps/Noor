package com.example.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AdhanSoundOption
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppSettings
import com.example.domain.model.AsrMethodOption
import com.example.domain.model.CalculationMethodOption
import com.example.domain.model.PrayerAdjustments
import com.example.domain.model.PrayerName
import com.example.domain.model.PrayerNotificationMode
import com.example.domain.model.PrayerNotificationSettings
import com.example.domain.model.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.noorDataStore: DataStore<Preferences> by preferencesDataStore(name = "noor_settings")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val USE_BANGLA_DIGITS = booleanPreferencesKey("use_bangla_digits")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_AUTO_LOCATION = booleanPreferencesKey("use_auto_location")
        val SELECTED_CITY_ID = stringPreferencesKey("selected_city_id")
        val CACHED_LAT = doublePreferencesKey("cached_lat")
        val CACHED_LNG = doublePreferencesKey("cached_lng")
        val CACHED_LOC_BN = stringPreferencesKey("cached_loc_bn")
        val CACHED_LOC_EN = stringPreferencesKey("cached_loc_en")
        val CACHED_TZ = stringPreferencesKey("cached_tz")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_METHOD = stringPreferencesKey("asr_method")

        val ADJ_FAJR = intPreferencesKey("adj_fajr")
        val ADJ_SUNRISE = intPreferencesKey("adj_sunrise")
        val ADJ_DHUHR = intPreferencesKey("adj_dhuhr")
        val ADJ_ASR = intPreferencesKey("adj_asr")
        val ADJ_MAGHRIB = intPreferencesKey("adj_maghrib")
        val ADJ_ISHA = intPreferencesKey("adj_isha")

        val NOTIF_FAJR = stringPreferencesKey("notif_fajr")
        val NOTIF_SUNRISE = stringPreferencesKey("notif_sunrise")
        val NOTIF_DHUHR = stringPreferencesKey("notif_dhuhr")
        val NOTIF_ASR = stringPreferencesKey("notif_asr")
        val NOTIF_MAGHRIB = stringPreferencesKey("notif_maghrib")
        val NOTIF_ISHA = stringPreferencesKey("notif_isha")

        val ADHAN_SOUND = stringPreferencesKey("adhan_sound")
        val SILENT_MODE_REMINDER = booleanPreferencesKey("silent_mode_reminder")
        val HIJRI_ADJUSTMENT = intPreferencesKey("hijri_adjustment")
        val ARABIC_FONT_SP = floatPreferencesKey("arabic_font_sp")
        val TRANSLATION_FONT_SP = floatPreferencesKey("translation_font_sp")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
        val SHOW_TAFSIR = booleanPreferencesKey("show_tafsir")
        val QURAN_NIGHT_MODE = booleanPreferencesKey("quran_night_mode")
        val SELECTED_RECITER = stringPreferencesKey("selected_reciter")
        val ZAKAT_GOLD_PRICE = doublePreferencesKey("zakat_gold_price")
        val ZAKAT_SILVER_PRICE = doublePreferencesKey("zakat_silver_price")
        val MEMORIZER_LAST_OPENED = stringPreferencesKey("memorizer_last_opened")
    }

    val settingsFlow: Flow<AppSettings> = context.noorDataStore.data.map { prefs ->
        AppSettings(
            language = prefs[Keys.LANGUAGE]?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
                ?: AppLanguage.BANGLA,
            useBanglaDigits = prefs[Keys.USE_BANGLA_DIGITS] ?: true,
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            useAutoLocation = prefs[Keys.USE_AUTO_LOCATION] ?: true,
            selectedCityId = prefs[Keys.SELECTED_CITY_ID] ?: "dhaka",
            cachedLatitude = prefs[Keys.CACHED_LAT] ?: 23.8103,
            cachedLongitude = prefs[Keys.CACHED_LNG] ?: 90.4125,
            cachedLocationNameBn = prefs[Keys.CACHED_LOC_BN] ?: "ঢাকা, বাংলাদেশ",
            cachedLocationNameEn = prefs[Keys.CACHED_LOC_EN] ?: "Dhaka, Bangladesh",
            cachedTimeZoneId = prefs[Keys.CACHED_TZ] ?: "Asia/Dhaka",
            calculationMethod = prefs[Keys.CALC_METHOD]?.let {
                runCatching { CalculationMethodOption.valueOf(it) }.getOrNull()
            } ?: CalculationMethodOption.KARACHI,
            asrMethod = prefs[Keys.ASR_METHOD]?.let {
                runCatching { AsrMethodOption.valueOf(it) }.getOrNull()
            } ?: AsrMethodOption.HANAFI,
            adjustments = PrayerAdjustments(
                fajr = prefs[Keys.ADJ_FAJR] ?: 0,
                sunrise = prefs[Keys.ADJ_SUNRISE] ?: 0,
                dhuhr = prefs[Keys.ADJ_DHUHR] ?: 0,
                asr = prefs[Keys.ADJ_ASR] ?: 0,
                maghrib = prefs[Keys.ADJ_MAGHRIB] ?: 0,
                isha = prefs[Keys.ADJ_ISHA] ?: 0,
            ),
            notifications = PrayerNotificationSettings(
                fajr = parseNotif(prefs[Keys.NOTIF_FAJR], PrayerNotificationMode.ADHAN),
                sunrise = parseNotif(prefs[Keys.NOTIF_SUNRISE], PrayerNotificationMode.OFF),
                dhuhr = parseNotif(prefs[Keys.NOTIF_DHUHR], PrayerNotificationMode.ADHAN),
                asr = parseNotif(prefs[Keys.NOTIF_ASR], PrayerNotificationMode.ADHAN),
                maghrib = parseNotif(prefs[Keys.NOTIF_MAGHRIB], PrayerNotificationMode.ADHAN),
                isha = parseNotif(prefs[Keys.NOTIF_ISHA], PrayerNotificationMode.ADHAN),
            ),
            adhanSound = prefs[Keys.ADHAN_SOUND]?.let {
                runCatching { AdhanSoundOption.valueOf(it) }.getOrNull()
            } ?: AdhanSoundOption.MAKKAH,
            silentModeReminder = prefs[Keys.SILENT_MODE_REMINDER] ?: false,
            hijriAdjustmentDays = (prefs[Keys.HIJRI_ADJUSTMENT] ?: 0).coerceIn(-2, 2),
            arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SP] ?: 28f,
            translationFontSizeSp = prefs[Keys.TRANSLATION_FONT_SP] ?: 15f,
            showTranslation = prefs[Keys.SHOW_TRANSLATION] ?: true,
            showTafsir = prefs[Keys.SHOW_TAFSIR] ?: false,
            quranNightMode = prefs[Keys.QURAN_NIGHT_MODE] ?: false,
            selectedReciterId = prefs[Keys.SELECTED_RECITER] ?: "ar.alafasy",
            zakatGoldPricePerGram = prefs[Keys.ZAKAT_GOLD_PRICE] ?: 12500.0,
            zakatSilverPricePerGram = prefs[Keys.ZAKAT_SILVER_PRICE] ?: 190.0,
        )
    }

    val memorizerLastOpenedFlow: Flow<Map<Int, Long>> = context.noorDataStore.data.map { prefs ->
        val raw = prefs[Keys.MEMORIZER_LAST_OPENED] ?: return@map emptyMap()
        runCatching {
            Json.decodeFromString<Map<Int, Long>>(raw)
        }.getOrDefault(emptyMap())
    }

    suspend fun recordMemorizerSurahOpened(surahNumber: Int, timestampMillis: Long = System.currentTimeMillis()) {
        context.noorDataStore.edit { prefs ->
            val current = prefs[Keys.MEMORIZER_LAST_OPENED]?.let { raw ->
                runCatching { Json.decodeFromString<Map<Int, Long>>(raw) }.getOrNull()
            }.orEmpty().toMutableMap()
            current[surahNumber] = timestampMillis
            prefs[Keys.MEMORIZER_LAST_OPENED] = Json.encodeToString(current)
        }
    }

    suspend fun getCurrent(): AppSettings = settingsFlow.first()

    suspend fun setLanguage(language: AppLanguage) {
        context.noorDataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setUseBanglaDigits(enabled: Boolean) {
        context.noorDataStore.edit { it[Keys.USE_BANGLA_DIGITS] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.noorDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAutoLocation(enabled: Boolean) {
        context.noorDataStore.edit { it[Keys.USE_AUTO_LOCATION] = enabled }
    }

    suspend fun updateCachedLocation(
        cityId: String,
        lat: Double,
        lng: Double,
        nameBn: String,
        nameEn: String,
        tzId: String,
        useAuto: Boolean,
    ) {
        context.noorDataStore.edit {
            it[Keys.SELECTED_CITY_ID] = cityId
            it[Keys.CACHED_LAT] = lat
            it[Keys.CACHED_LNG] = lng
            it[Keys.CACHED_LOC_BN] = nameBn
            it[Keys.CACHED_LOC_EN] = nameEn
            it[Keys.CACHED_TZ] = tzId
            it[Keys.USE_AUTO_LOCATION] = useAuto
        }
    }

    suspend fun setCalculationMethod(method: CalculationMethodOption) {
        context.noorDataStore.edit { it[Keys.CALC_METHOD] = method.name }
    }

    suspend fun setAsrMethod(method: AsrMethodOption) {
        context.noorDataStore.edit { it[Keys.ASR_METHOD] = method.name }
    }

    suspend fun setPrayerAdjustment(prayer: PrayerName, minutes: Int) {
        val clamped = minutes.coerceIn(-30, 30)
        context.noorDataStore.edit {
            when (prayer) {
                PrayerName.FAJR -> it[Keys.ADJ_FAJR] = clamped
                PrayerName.SUNRISE -> it[Keys.ADJ_SUNRISE] = clamped
                PrayerName.DHUHR -> it[Keys.ADJ_DHUHR] = clamped
                PrayerName.ASR -> it[Keys.ADJ_ASR] = clamped
                PrayerName.MAGHRIB -> it[Keys.ADJ_MAGHRIB] = clamped
                PrayerName.ISHA -> it[Keys.ADJ_ISHA] = clamped
            }
        }
    }

    suspend fun setPrayerNotification(prayer: PrayerName, mode: PrayerNotificationMode) {
        context.noorDataStore.edit {
            when (prayer) {
                PrayerName.FAJR -> it[Keys.NOTIF_FAJR] = mode.name
                PrayerName.SUNRISE -> it[Keys.NOTIF_SUNRISE] = mode.name
                PrayerName.DHUHR -> it[Keys.NOTIF_DHUHR] = mode.name
                PrayerName.ASR -> it[Keys.NOTIF_ASR] = mode.name
                PrayerName.MAGHRIB -> it[Keys.NOTIF_MAGHRIB] = mode.name
                PrayerName.ISHA -> it[Keys.NOTIF_ISHA] = mode.name
            }
        }
    }

    suspend fun setAdhanSound(sound: AdhanSoundOption) {
        context.noorDataStore.edit { it[Keys.ADHAN_SOUND] = sound.name }
    }

    suspend fun setSilentModeReminder(enabled: Boolean) {
        context.noorDataStore.edit { it[Keys.SILENT_MODE_REMINDER] = enabled }
    }

    suspend fun setHijriAdjustment(days: Int) {
        context.noorDataStore.edit { it[Keys.HIJRI_ADJUSTMENT] = days.coerceIn(-2, 2) }
    }

    suspend fun setArabicFontSize(sp: Float) {
        context.noorDataStore.edit { it[Keys.ARABIC_FONT_SP] = sp.coerceIn(18f, 44f) }
    }

    suspend fun setTranslationFontSize(sp: Float) {
        context.noorDataStore.edit { it[Keys.TRANSLATION_FONT_SP] = sp.coerceIn(12f, 24f) }
    }

    suspend fun setShowTranslation(show: Boolean) {
        context.noorDataStore.edit { it[Keys.SHOW_TRANSLATION] = show }
    }

    suspend fun setShowTafsir(show: Boolean) {
        context.noorDataStore.edit { it[Keys.SHOW_TAFSIR] = show }
    }

    suspend fun setQuranNightMode(night: Boolean) {
        context.noorDataStore.edit { it[Keys.QURAN_NIGHT_MODE] = night }
    }

    suspend fun setSelectedReciter(reciterId: String) {
        context.noorDataStore.edit { it[Keys.SELECTED_RECITER] = reciterId }
    }

    suspend fun setMetalPrices(goldPerGram: Double, silverPerGram: Double) {
        context.noorDataStore.edit {
            it[Keys.ZAKAT_GOLD_PRICE] = goldPerGram.coerceAtLeast(0.0)
            it[Keys.ZAKAT_SILVER_PRICE] = silverPerGram.coerceAtLeast(0.0)
        }
    }

    suspend fun restoreFromSettings(settings: AppSettings) {
        context.noorDataStore.edit {
            it[Keys.LANGUAGE] = settings.language.name
            it[Keys.USE_BANGLA_DIGITS] = settings.useBanglaDigits
            it[Keys.THEME_MODE] = settings.themeMode.name
            it[Keys.USE_AUTO_LOCATION] = settings.useAutoLocation
            it[Keys.SELECTED_CITY_ID] = settings.selectedCityId
            it[Keys.CACHED_LAT] = settings.cachedLatitude
            it[Keys.CACHED_LNG] = settings.cachedLongitude
            it[Keys.CACHED_LOC_BN] = settings.cachedLocationNameBn
            it[Keys.CACHED_LOC_EN] = settings.cachedLocationNameEn
            it[Keys.CACHED_TZ] = settings.cachedTimeZoneId
            it[Keys.CALC_METHOD] = settings.calculationMethod.name
            it[Keys.ASR_METHOD] = settings.asrMethod.name
            it[Keys.ADJ_FAJR] = settings.adjustments.fajr
            it[Keys.ADJ_SUNRISE] = settings.adjustments.sunrise
            it[Keys.ADJ_DHUHR] = settings.adjustments.dhuhr
            it[Keys.ADJ_ASR] = settings.adjustments.asr
            it[Keys.ADJ_MAGHRIB] = settings.adjustments.maghrib
            it[Keys.ADJ_ISHA] = settings.adjustments.isha
            it[Keys.NOTIF_FAJR] = settings.notifications.fajr.name
            it[Keys.NOTIF_SUNRISE] = settings.notifications.sunrise.name
            it[Keys.NOTIF_DHUHR] = settings.notifications.dhuhr.name
            it[Keys.NOTIF_ASR] = settings.notifications.asr.name
            it[Keys.NOTIF_MAGHRIB] = settings.notifications.maghrib.name
            it[Keys.NOTIF_ISHA] = settings.notifications.isha.name
            it[Keys.ADHAN_SOUND] = settings.adhanSound.name
            it[Keys.SILENT_MODE_REMINDER] = settings.silentModeReminder
            it[Keys.HIJRI_ADJUSTMENT] = settings.hijriAdjustmentDays
            it[Keys.ARABIC_FONT_SP] = settings.arabicFontSizeSp
            it[Keys.TRANSLATION_FONT_SP] = settings.translationFontSizeSp
            it[Keys.SHOW_TRANSLATION] = settings.showTranslation
            it[Keys.SHOW_TAFSIR] = settings.showTafsir
            it[Keys.QURAN_NIGHT_MODE] = settings.quranNightMode
            it[Keys.SELECTED_RECITER] = settings.selectedReciterId
            it[Keys.ZAKAT_GOLD_PRICE] = settings.zakatGoldPricePerGram
            it[Keys.ZAKAT_SILVER_PRICE] = settings.zakatSilverPricePerGram
        }
    }

    private fun parseNotif(raw: String?, default: PrayerNotificationMode): PrayerNotificationMode =
        raw?.let { runCatching { PrayerNotificationMode.valueOf(it) }.getOrNull() } ?: default
}
