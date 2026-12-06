package com.example

import com.example.domain.calculator.FitrahCalculator
import com.example.domain.calculator.MirathCalculator
import com.example.domain.calculator.PrayerTimeCalculator
import com.example.domain.calculator.ZakatCalculator
import com.example.domain.model.AsrMethodOption
import com.example.domain.model.CalculationMethodOption
import com.example.domain.model.DeceasedGender
import com.example.domain.model.FitrahInput
import com.example.domain.model.FitrahStaple
import com.example.domain.model.MirathInput
import com.example.domain.model.NisabStandard
import com.example.domain.model.PrayerAdjustments
import com.example.domain.model.PrayerName
import com.example.domain.model.ZakatInput
import com.example.util.DigitFormatter
import com.example.util.HijriCalendarEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class NoorCalculatorsUnitTest {

    @Test
    fun `dhaka prayer times ordered chronologically and hanafi asr is later than shafi`() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.MARCH, 15, 4, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val hanafi = PrayerTimeCalculator.calculateSchedule(
            latitude = 23.8103,
            longitude = 90.4125,
            timeZoneId = "Asia/Dhaka",
            dateMillis = cal.timeInMillis,
            method = CalculationMethodOption.KARACHI,
            asrMethod = AsrMethodOption.HANAFI,
            adjustments = PrayerAdjustments(),
        )
        val shafi = PrayerTimeCalculator.calculateSchedule(
            latitude = 23.8103,
            longitude = 90.4125,
            timeZoneId = "Asia/Dhaka",
            dateMillis = cal.timeInMillis,
            method = CalculationMethodOption.KARACHI,
            asrMethod = AsrMethodOption.SHAFI,
            adjustments = PrayerAdjustments(),
        )

        val times = hanafi.prayers.map { it.epochMillis }
        for (i in 0 until times.lastIndex) {
            assertTrue("Prayer $i should precede ${i + 1}", times[i] < times[i + 1])
        }

        val hanafiAsr = hanafi.prayers.first { it.prayer == PrayerName.ASR }.epochMillis
        val shafiAsr = shafi.prayers.first { it.prayer == PrayerName.ASR }.epochMillis
        assertTrue("Hanafi Asr should be later than Shafi Asr", hanafiAsr > shafiAsr)

        // Dhaka Qibla is roughly 277.6 degrees (WNW)
        assertTrue("Qibla bearing should be ~277 deg", hanafi.qiblaDegrees in 275.0..280.0)
        assertTrue("Distance to Kaaba from Dhaka ~5170km", hanafi.distanceToKaabaKm in 5050.0..5300.0)
    }

    @Test
    fun `prayer minute adjustments shift times accurately`() {
        val baseMillis = 1_773_540_000_000L
        val baseline = PrayerTimeCalculator.calculateSchedule(
            23.8103, 90.4125, "Asia/Dhaka", baseMillis,
            CalculationMethodOption.KARACHI, AsrMethodOption.HANAFI, PrayerAdjustments(),
        )
        val adjusted = PrayerTimeCalculator.calculateSchedule(
            23.8103, 90.4125, "Asia/Dhaka", baseMillis,
            CalculationMethodOption.KARACHI, AsrMethodOption.HANAFI, PrayerAdjustments(fajr = 3, maghrib = -2),
        )
        val baseFajr = baseline.prayers.first { it.prayer == PrayerName.FAJR }.epochMillis
        val adjFajr = adjusted.prayers.first { it.prayer == PrayerName.FAJR }.epochMillis
        assertEquals(3 * 60_000L, adjFajr - baseFajr)
    }

    @Test
    fun `hijri conversion roundtrip and moon adjustment work accurately`() {
        val jdn = HijriCalendarEngine.gregorianToJdn(2026, 3, 20)
        val (gy, gm, gd) = HijriCalendarEngine.jdnToGregorian(jdn)
        assertEquals(2026, gy)
        assertEquals(3, gm)
        assertEquals(20, gd)

        val h0 = HijriCalendarEngine.gregorianToHijri(2026, 3, 20, adjustmentDays = 0)
        val hPlus1 = HijriCalendarEngine.gregorianToHijri(2026, 3, 20, adjustmentDays = 1)
        val back = HijriCalendarEngine.hijriToGregorian(h0.year, h0.month, h0.day, adjustmentDays = 0)
        assertEquals(Triple(2026, 3, 20), back)

        // +1 day offset moves Hijri date forward by 1 day
        val diffJdn = HijriCalendarEngine.hijriToJdn(hPlus1.year, hPlus1.month, hPlus1.day) -
            HijriCalendarEngine.hijriToJdn(h0.year, h0.month, h0.day)
        assertEquals(1, diffJdn)
    }

    @Test
    fun `zakat calculation handles eligible and below nisab cases`() {
        val silverNisabInput = ZakatInput(
            cashAndBank = 200_000.0,
            silverPricePerGram = 190.0, // Nisab = 612.36 * 190 = 116,348.4
            liabilities = 50_000.0,   // Net = 150,000 >= Nisab
            nisabStandard = NisabStandard.SILVER,
        )
        val res = ZakatCalculator.calculate(silverNisabInput)
        assertTrue(res.isEligible)
        assertEquals(150_000.0, res.netZakatableWealth, 0.01)
        assertEquals(3750.0, res.zakatPayable, 0.01)

        val belowNisab = silverNisabInput.copy(cashAndBank = 80_000.0, liabilities = 0.0)
        val res2 = ZakatCalculator.calculate(belowNisab)
        assertFalse(res2.isEligible)
        assertEquals(0.0, res2.zakatPayable, 0.01)
    }

    @Test
    fun `mirath standard wife son daughter distribution sums to 100 percent`() {
        // Husband dies leaving Wife (1/8), 1 Son, 1 Daughter (residue 7/8 in 2:1 ratio)
        val res = MirathCalculator.calculate(
            MirathInput(
                totalEstate = 800_000.0,
                deceasedGender = DeceasedGender.MALE,
                hasSpouse = true,
                wifeCount = 1,
                sons = 1,
                daughters = 1,
            )
        )
        val wife = res.shares.first { it.roleKey == "heir_wife" }
        val son = res.shares.first { it.roleKey == "heir_son" }
        val daughter = res.shares.first { it.roleKey == "heir_daughter" }

        assertEquals(100_000.0, wife.totalAmount, 0.01)
        assertEquals(466_666.67, son.totalAmount, 0.5)
        assertEquals(233_333.33, daughter.totalAmount, 0.5)
        assertEquals(800_000.0, res.shares.sumOf { it.totalAmount }, 0.01)
    }

    @Test
    fun `mirath awl and wasiyyah cap work accurately`() {
        // Wife + Mother + Father + 2 Daughters: 1/8 + 1/6 + 1/6 + 2/3 = 27/24 (Awl!)
        val res = MirathCalculator.calculate(
            MirathInput(
                totalEstate = 270_000.0,
                bequestWasiyyah = 200_000.0, // Exceeds 1/3 (90,000), should be capped at 90,000
                deceasedGender = DeceasedGender.MALE,
                hasSpouse = true,
                wifeCount = 1,
                fatherAlive = true,
                motherAlive = true,
                daughters = 2,
            )
        )
        assertTrue(res.bequestWasCapped)
        assertEquals(90_000.0, res.allowableBequest, 0.01)
        assertEquals(180_000.0, res.netDistributableEstate, 0.01)
        assertEquals("AWL", res.adjustmentApplied)
        assertEquals(180_000.0, res.shares.sumOf { it.totalAmount }, 0.05)
    }

    @Test
    fun `fitrah and bangla digit formatter calculate accurately`() {
        val fitrah = FitrahCalculator.calculate(
            FitrahInput(familyMembers = 4, staple = FitrahStaple.WHEAT_FLOUR, pricePerKgOrUnit = 70.0),
        )
        assertEquals(115.5, fitrah.perPersonAmount, 0.01)
        assertEquals(462.0, fitrah.totalAmount, 0.01)

        assertEquals("১২:৩০", DigitFormatter.formatString("12:30", useBangla = true))
        assertEquals("١٢", DigitFormatter.toArabicDigits(12))
    }
}
