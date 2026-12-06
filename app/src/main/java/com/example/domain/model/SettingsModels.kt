package com.example.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class AppLanguage(val code: String) {
    BANGLA("bn"),
    ENGLISH("en"),
}

@Serializable
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

@Serializable
enum class CalculationMethodOption {
    KARACHI,
    MWL,
    UMM_AL_QURA,
    EGYPTIAN,
    ISNA,
    SINGAPORE,
    KUWAIT,
    QATAR,
}

@Serializable
enum class AsrMethodOption {
    HANAFI,
    SHAFI,
}

@Serializable
enum class PrayerNotificationMode {
    ADHAN,
    SILENT,
    OFF,
}

@Serializable
enum class AdhanSoundOption(val rawName: String) {
    MAKKAH("adhan_makkah"),
    MADINAH("adhan_madinah"),
    SOFT_CHIME("adhan_soft"),
    SYSTEM_DEFAULT("system_default"),
}

@Serializable
enum class PrayerName {
    FAJR,
    SUNRISE,
    DHUHR,
    ASR,
    MAGHRIB,
    ISHA,
}

@Serializable
data class City(
    val id: String,
    val nameBangla: String,
    val nameEnglish: String,
    val countryBangla: String,
    val countryEnglish: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
)

@Serializable
data class PrayerAdjustments(
    val fajr: Int = 0,
    val sunrise: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0,
) {
    fun forPrayer(prayer: PrayerName): Int = when (prayer) {
        PrayerName.FAJR -> fajr
        PrayerName.SUNRISE -> sunrise
        PrayerName.DHUHR -> dhuhr
        PrayerName.ASR -> asr
        PrayerName.MAGHRIB -> maghrib
        PrayerName.ISHA -> isha
    }
}

@Serializable
data class PrayerNotificationSettings(
    val fajr: PrayerNotificationMode = PrayerNotificationMode.ADHAN,
    val sunrise: PrayerNotificationMode = PrayerNotificationMode.OFF,
    val dhuhr: PrayerNotificationMode = PrayerNotificationMode.ADHAN,
    val asr: PrayerNotificationMode = PrayerNotificationMode.ADHAN,
    val maghrib: PrayerNotificationMode = PrayerNotificationMode.ADHAN,
    val isha: PrayerNotificationMode = PrayerNotificationMode.ADHAN,
) {
    fun forPrayer(prayer: PrayerName): PrayerNotificationMode = when (prayer) {
        PrayerName.FAJR -> fajr
        PrayerName.SUNRISE -> sunrise
        PrayerName.DHUHR -> dhuhr
        PrayerName.ASR -> asr
        PrayerName.MAGHRIB -> maghrib
        PrayerName.ISHA -> isha
    }
}

@Serializable
data class AppSettings(
    val language: AppLanguage = AppLanguage.BANGLA,
    val useBanglaDigits: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useAutoLocation: Boolean = true,
    val selectedCityId: String = "dhaka",
    val cachedLatitude: Double = 23.8103,
    val cachedLongitude: Double = 90.4125,
    val cachedLocationNameBn: String = "ঢাকা, বাংলাদেশ",
    val cachedLocationNameEn: String = "Dhaka, Bangladesh",
    val cachedTimeZoneId: String = "Asia/Dhaka",
    val calculationMethod: CalculationMethodOption = CalculationMethodOption.KARACHI,
    val asrMethod: AsrMethodOption = AsrMethodOption.HANAFI,
    val adjustments: PrayerAdjustments = PrayerAdjustments(),
    val notifications: PrayerNotificationSettings = PrayerNotificationSettings(),
    val adhanSound: AdhanSoundOption = AdhanSoundOption.MAKKAH,
    val silentModeReminder: Boolean = false,
    val hijriAdjustmentDays: Int = 0,
    val arabicFontSizeSp: Float = 28f,
    val translationFontSizeSp: Float = 15f,
    val showTranslation: Boolean = true,
    val showTafsir: Boolean = false,
    val quranNightMode: Boolean = false,
    val selectedReciterId: String = "ar.alafasy",
    val zakatGoldPricePerGram: Double = 12500.0,
    val zakatSilverPricePerGram: Double = 190.0,
)
