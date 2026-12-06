package com.example.domain.model

data class ReciterOption(
    val id: String,
    val nameBangla: String,
    val nameEnglish: String,
    val baseAudioUrl: String, // e.g. https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy
)

enum class NisabStandard {
    SILVER, // 612.36 grams (52.5 tola)
    GOLD,   // 87.48 grams (7.5 tola)
}

data class ZakatInput(
    val cashAndBank: Double = 0.0,
    val goldGrams: Double = 0.0,
    val goldPricePerGram: Double = 12500.0,
    val silverGrams: Double = 0.0,
    val silverPricePerGram: Double = 190.0,
    val investments: Double = 0.0,
    val businessInventory: Double = 0.0,
    val receivables: Double = 0.0,
    val liabilities: Double = 0.0,
    val nisabStandard: NisabStandard = NisabStandard.SILVER,
)

data class ZakatResult(
    val totalAssets: Double,
    val netZakatableWealth: Double,
    val nisabThreshold: Double,
    val isEligible: Boolean,
    val zakatPayable: Double,
)

enum class DeceasedGender {
    MALE,
    FEMALE,
}

data class MirathInput(
    val totalEstate: Double,
    val funeralExpenses: Double = 0.0,
    val debts: Double = 0.0,
    val bequestWasiyyah: Double = 0.0,
    val deceasedGender: DeceasedGender = DeceasedGender.MALE,
    val hasSpouse: Boolean = false,
    val wifeCount: Int = 1, // 1..4 if deceased is Male and hasSpouse
    val sons: Int = 0,
    val daughters: Int = 0,
    val fatherAlive: Boolean = false,
    val motherAlive: Boolean = false,
    val fullBrothers: Int = 0,
    val fullSisters: Int = 0,
)

data class HeirShare(
    val roleKey: String,
    val count: Int,
    val fractionLabel: String,
    val percentage: Double,
    val totalAmount: Double,
    val perPersonAmount: Double,
    val noteKey: String? = null,
)

data class MirathResult(
    val grossEstate: Double,
    val allowableBequest: Double,
    val bequestWasCapped: Boolean,
    val netDistributableEstate: Double,
    val shares: List<HeirShare>,
    val adjustmentApplied: String?, // "AWL", "RADD", or null
    val remainderToBaitulMal: Double,
)

enum class FitrahStaple(val weightKg: Double) {
    WHEAT_FLOUR(1.65),
    BARLEY(3.30),
    DATES(3.30),
    RAISINS(3.30),
    CUSTOM(1.0),
}

data class FitrahInput(
    val familyMembers: Int = 1,
    val staple: FitrahStaple = FitrahStaple.WHEAT_FLOUR,
    val pricePerKgOrUnit: Double = 70.0,
)

data class FitrahResult(
    val perPersonAmount: Double,
    val totalAmount: Double,
)
