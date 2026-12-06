package com.example.domain.calculator

import com.example.domain.model.DeceasedGender
import com.example.domain.model.HeirShare
import com.example.domain.model.MirathInput
import com.example.domain.model.MirathResult
import kotlin.math.abs

/**
 * Standard Islamic Inheritance (Faraid / Mirath) Calculator.
 * Handles Zawil Furud (fixed Quranic shares), Hijab (blocking), Asabah (residuary),
 * Awl (proportional reduction), and Radd (proportional return).
 */
object MirathCalculator {

    private data class ShareEntry(
        val roleKey: String,
        val count: Int,
        var fraction: Double,
        var fractionLabel: String,
        val isSpouse: Boolean = false,
        val noteKey: String? = null,
    )

    fun calculate(input: MirathInput): MirathResult {
        val gross = input.totalEstate.coerceAtLeast(0.0)
        val afterFuneralAndDebt = (gross - input.funeralExpenses.coerceAtLeast(0.0) - input.debts.coerceAtLeast(0.0))
            .coerceAtLeast(0.0)
        val maxBequest = afterFuneralAndDebt / 3.0
        val requestedBequest = input.bequestWasiyyah.coerceAtLeast(0.0)
        val allowableBequest = requestedBequest.coerceAtMost(maxBequest)
        val bequestCapped = requestedBequest > maxBequest + 1e-6

        val netEstate = (afterFuneralAndDebt - allowableBequest).coerceAtLeast(0.0)
        if (netEstate <= 0.0) {
            return MirathResult(
                grossEstate = gross,
                allowableBequest = allowableBequest,
                bequestWasCapped = bequestCapped,
                netDistributableEstate = 0.0,
                shares = emptyList(),
                adjustmentApplied = null,
                remainderToBaitulMal = 0.0,
            )
        }

        val hasChildren = input.sons > 0 || input.daughters > 0
        val siblingCount = input.fullBrothers + input.fullSisters
        val hasMultipleSiblings = siblingCount >= 2

        val entries = mutableListOf<ShareEntry>()
        val blockedNotes = mutableListOf<ShareEntry>()

        // 1. Spouse (Zawil Furud, never blocked, never participates in Radd)
        if (input.hasSpouse) {
            if (input.deceasedGender == DeceasedGender.FEMALE) {
                val frac = if (hasChildren) 0.25 else 0.5
                val label = if (hasChildren) "1/4" else "1/2"
                entries.add(ShareEntry("heir_husband", 1, frac, label, isSpouse = true))
            } else {
                val wives = input.wifeCount.coerceIn(1, 4)
                val frac = if (hasChildren) 0.125 else 0.25
                val label = if (hasChildren) "1/8" else "1/4"
                entries.add(ShareEntry("heir_wife", wives, frac, label, isSpouse = true))
            }
        }

        // 2. Mother (never blocked)
        if (input.motherAlive) {
            val isUmariyyatan = !hasChildren && input.hasSpouse && input.fatherAlive && !hasMultipleSiblings
            if (isUmariyyatan) {
                val spouseFrac = entries.firstOrNull { it.isSpouse }?.fraction ?: 0.0
                val motherFrac = (1.0 - spouseFrac) / 3.0
                entries.add(ShareEntry("heir_mother", 1, motherFrac, "1/3 rem.", noteKey = "note_umariyyatan"))
            } else {
                val motherSixth = hasChildren || hasMultipleSiblings
                val frac = if (motherSixth) 1.0 / 6.0 else 1.0 / 3.0
                val label = if (motherSixth) "1/6" else "1/3"
                entries.add(ShareEntry("heir_mother", 1, frac, label))
            }
        }

        // 3. Father fixed share (if children exist)
        var fatherIndex = -1
        if (input.fatherAlive) {
            if (input.sons > 0) {
                entries.add(ShareEntry("heir_father", 1, 1.0 / 6.0, "1/6"))
            } else if (input.daughters > 0) {
                entries.add(ShareEntry("heir_father", 1, 1.0 / 6.0, "1/6 + Asabah"))
                fatherIndex = entries.lastIndex
            } else {
                // Father takes pure Asabah when no children exist
                entries.add(ShareEntry("heir_father", 1, 0.0, "Asabah"))
                fatherIndex = entries.lastIndex
            }
        }

        // 4. Daughters fixed share if no Sons
        if (input.daughters > 0 && input.sons == 0) {
            val frac = if (input.daughters == 1) 0.5 else 2.0 / 3.0
            val label = if (input.daughters == 1) "1/2" else "2/3"
            entries.add(ShareEntry("heir_daughter", input.daughters, frac, label))
        }

        // 5. Full Siblings (blocked if Son > 0 OR Father alive)
        val siblingsBlocked = input.sons > 0 || input.fatherAlive
        if (siblingsBlocked && (input.fullBrothers > 0 || input.fullSisters > 0)) {
            if (input.fullBrothers > 0) {
                blockedNotes.add(ShareEntry("heir_full_brother", input.fullBrothers, 0.0, "0 (Blocked)", noteKey = "note_blocked"))
            }
            if (input.fullSisters > 0) {
                blockedNotes.add(ShareEntry("heir_full_sister", input.fullSisters, 0.0, "0 (Blocked)", noteKey = "note_blocked"))
            }
        } else if (!siblingsBlocked) {
            // If no sons, no father:
            // - If fullBrothers == 0 and daughters == 0: Full sisters get fixed 1/2 (if 1) or 2/3 (if >=2)
            // - If fullBrothers == 0 and daughters > 0: Full sisters become Asabah ma'al ghayr
            // - If fullBrothers > 0: Full brothers & sisters share residue 2:1
            if (input.fullBrothers == 0 && input.fullSisters > 0 && input.daughters == 0) {
                val frac = if (input.fullSisters == 1) 0.5 else 2.0 / 3.0
                val label = if (input.fullSisters == 1) "1/2" else "2/3"
                entries.add(ShareEntry("heir_full_sister", input.fullSisters, frac, label))
            }
        }

        val fixedSum = entries.sumOf { it.fraction }
        var adjustment: String? = null
        var remainderToBaitulMal = 0.0

        // Check for Asabah (Residuary)
        val hasChildrenAsabah = input.sons > 0
        val hasFatherAsabah = fatherIndex >= 0
        val hasSisterWithDaughterAsabah = !siblingsBlocked && input.fullBrothers == 0 && input.fullSisters > 0 && input.daughters > 0
        val hasBrotherSisterAsabah = !siblingsBlocked && input.fullBrothers > 0
        val hasAnyAsabah = hasChildrenAsabah || hasFatherAsabah || hasSisterWithDaughterAsabah || hasBrotherSisterAsabah

        if (fixedSum > 1.0 + 1e-6) {
            // Awl: proportional reduction of all fixed shares
            adjustment = "AWL"
            entries.forEach { entry ->
                entry.fraction = entry.fraction / fixedSum
                entry.fractionLabel = "${entry.fractionLabel} (Awl)"
            }
        } else {
            val residue = (1.0 - fixedSum).coerceAtLeast(0.0)
            if (residue > 1e-6) {
                when {
                    hasChildrenAsabah -> {
                        // Sons and Daughters share residue in 2:1 ratio
                        val totalParts = input.sons * 2 + input.daughters
                        val sonFrac = residue * (input.sons * 2.0) / totalParts
                        entries.add(ShareEntry("heir_son", input.sons, sonFrac, "Asabah (2x)"))
                        if (input.daughters > 0) {
                            val daughterFrac = residue * input.daughters.toDouble() / totalParts
                            entries.add(ShareEntry("heir_daughter", input.daughters, daughterFrac, "Asabah (1x)"))
                        }
                    }
                    hasFatherAsabah -> {
                        val father = entries[fatherIndex]
                        father.fraction += residue
                        if (father.fractionLabel == "Asabah") {
                            father.fractionLabel = "Asabah"
                        }
                    }
                    hasBrotherSisterAsabah -> {
                        val totalParts = input.fullBrothers * 2 + input.fullSisters
                        val broFrac = residue * (input.fullBrothers * 2.0) / totalParts
                        entries.add(ShareEntry("heir_full_brother", input.fullBrothers, broFrac, "Asabah (2x)"))
                        if (input.fullSisters > 0) {
                            val sisFrac = residue * input.fullSisters.toDouble() / totalParts
                            entries.add(ShareEntry("heir_full_sister", input.fullSisters, sisFrac, "Asabah (1x)"))
                        }
                    }
                    hasSisterWithDaughterAsabah -> {
                        entries.add(ShareEntry("heir_full_sister", input.fullSisters, residue, "Asabah ma'al Ghayr"))
                    }
                    else -> {
                        // Radd: return residue proportionally to non-spouse Quranic heirs
                        val nonSpouseSum = entries.filter { !it.isSpouse }.sumOf { it.fraction }
                        if (nonSpouseSum > 1e-6) {
                            adjustment = "RADD"
                            val spouseSum = entries.filter { it.isSpouse }.sumOf { it.fraction }
                            val availableForNonSpouse = 1.0 - spouseSum
                            entries.filter { !it.isSpouse }.forEach { entry ->
                                entry.fraction = (entry.fraction / nonSpouseSum) * availableForNonSpouse
                                entry.fractionLabel = "${entry.fractionLabel} (Radd)"
                            }
                        } else {
                            // Only spouse exists: spouse keeps fixed share, remainder goes to Baitul Mal / distant relatives
                            remainderToBaitulMal = residue * netEstate
                        }
                    }
                }
            }
        }

        val allEntries = (entries + blockedNotes).filter { it.count > 0 }.map { entry ->
            val totalAmt = entry.fraction * netEstate
            val perPerson = totalAmt / entry.count
            HeirShare(
                roleKey = entry.roleKey,
                count = entry.count,
                fractionLabel = entry.fractionLabel,
                percentage = (entry.fraction * 100.0).let { if (abs(it) < 0.001) 0.0 else it },
                totalAmount = totalAmt,
                perPersonAmount = perPerson,
                noteKey = entry.noteKey,
            )
        }

        return MirathResult(
            grossEstate = gross,
            allowableBequest = allowableBequest,
            bequestWasCapped = bequestCapped,
            netDistributableEstate = netEstate,
            shares = allEntries,
            adjustmentApplied = adjustment,
            remainderToBaitulMal = remainderToBaitulMal,
        )
    }
}
