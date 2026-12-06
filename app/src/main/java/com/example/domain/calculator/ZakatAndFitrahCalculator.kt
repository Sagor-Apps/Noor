package com.example.domain.calculator

import com.example.domain.model.FitrahInput
import com.example.domain.model.FitrahResult
import com.example.domain.model.NisabStandard
import com.example.domain.model.ZakatInput
import com.example.domain.model.ZakatResult

object ZakatCalculator {
    const val GOLD_NISAB_GRAMS = 87.48
    const val SILVER_NISAB_GRAMS = 612.36
    const val ZAKAT_RATE = 0.025

    fun calculate(input: ZakatInput): ZakatResult {
        val goldValue = input.goldGrams.coerceAtLeast(0.0) * input.goldPricePerGram.coerceAtLeast(0.0)
        val silverValue = input.silverGrams.coerceAtLeast(0.0) * input.silverPricePerGram.coerceAtLeast(0.0)
        val totalAssets = input.cashAndBank.coerceAtLeast(0.0) +
            goldValue +
            silverValue +
            input.investments.coerceAtLeast(0.0) +
            input.businessInventory.coerceAtLeast(0.0) +
            input.receivables.coerceAtLeast(0.0)

        val netWealth = (totalAssets - input.liabilities.coerceAtLeast(0.0)).coerceAtLeast(0.0)
        val nisabThreshold = when (input.nisabStandard) {
            NisabStandard.SILVER -> SILVER_NISAB_GRAMS * input.silverPricePerGram.coerceAtLeast(0.0)
            NisabStandard.GOLD -> GOLD_NISAB_GRAMS * input.goldPricePerGram.coerceAtLeast(0.0)
        }
        val eligible = nisabThreshold > 0.0 && netWealth >= nisabThreshold
        val zakatDue = if (eligible) netWealth * ZAKAT_RATE else 0.0

        return ZakatResult(
            totalAssets = totalAssets,
            netZakatableWealth = netWealth,
            nisabThreshold = nisabThreshold,
            isEligible = eligible,
            zakatPayable = zakatDue,
        )
    }
}

object FitrahCalculator {
    fun calculate(input: FitrahInput): FitrahResult {
        val members = input.familyMembers.coerceAtLeast(1)
        val unitPrice = input.pricePerKgOrUnit.coerceAtLeast(0.0)
        val perPerson = input.staple.weightKg * unitPrice
        return FitrahResult(
            perPersonAmount = perPerson,
            totalAmount = perPerson * members,
        )
    }
}
