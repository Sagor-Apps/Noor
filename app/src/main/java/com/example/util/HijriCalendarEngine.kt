package com.example.util

import com.example.domain.model.CalendarDayCell
import com.example.domain.model.HijriDate
import com.example.domain.model.IslamicEvent
import com.example.domain.model.IslamicEventType
import java.util.Calendar
import java.util.TimeZone

object HijriCalendarEngine {

    val hijriMonthsBangla = listOf(
        "মুহাররম",
        "সফর",
        "রবিউল আউয়াল",
        "রবিউস সানি",
        "জুমাদাল উলা",
        "জুমাদাস সানি",
        "রজব",
        "শা'বান",
        "রমজান",
        "শাওয়াল",
        "জিলকদ",
        "জিলহজ",
    )

    val hijriMonthsEnglish = listOf(
        "Muharram",
        "Safar",
        "Rabi' al-Awwal",
        "Rabi' al-Thani",
        "Jumada al-Ula",
        "Jumada al-Akhirah",
        "Rajab",
        "Sha'ban",
        "Ramadan",
        "Shawwal",
        "Dhul Qi'dah",
        "Dhul Hijjah",
    )

    val gregorianMonthsBangla = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর",
    )

    val gregorianMonthsEnglish = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December",
    )

    fun gregorianToJdn(year: Int, month: Int, day: Int): Int {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    }

    fun jdnToGregorian(jdn: Int): Triple<Int, Int, Int> {
        val a = jdn + 32044
        val b = (4 * a + 3) / 146097
        val c = a - (146097 * b) / 4
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = 100 * b + d - 4800 + m / 10
        return Triple(year, month, day)
    }

    fun jdnToHijri(jdn: Int): HijriDate {
        var l = jdn - 1948440 + 10632
        val n = (l - 1) / 10631
        l = l - 10631 * n + 354
        val j = ((10985 - l) / 5316) * ((50 * l) / 17719) +
            (l / 5670) * ((43 * l) / 15238)
        l = l - ((30 - j) / 15) * ((17719 * j) / 50) -
            (j / 16) * ((15238 * j) / 43) + 29
        val month = (24 * l) / 709
        val day = l - (709 * month) / 24
        val year = 30 * n + j - 30
        return HijriDate(year = year, month = month, day = day)
    }

    fun hijriToJdn(year: Int, month: Int, day: Int): Int {
        return ((11 * year + 3) / 30) +
            354 * year +
            30 * month -
            ((month - 1) / 2) +
            day + 1948440 - 385
    }

    fun gregorianToHijri(
        year: Int,
        month: Int,
        day: Int,
        adjustmentDays: Int = 0,
    ): HijriDate {
        val jdn = gregorianToJdn(year, month, day) + adjustmentDays.coerceIn(-2, 2)
        return jdnToHijri(jdn)
    }

    fun hijriToGregorian(
        hijriYear: Int,
        hijriMonth: Int,
        hijriDay: Int,
        adjustmentDays: Int = 0,
    ): Triple<Int, Int, Int> {
        val jdn = hijriToJdn(hijriYear, hijriMonth, hijriDay) - adjustmentDays.coerceIn(-2, 2)
        return jdnToGregorian(jdn)
    }

    fun hijriMonthLength(hijriYear: Int, hijriMonth: Int): Int {
        val start = hijriToJdn(hijriYear, hijriMonth, 1)
        val next = if (hijriMonth == 12) {
            hijriToJdn(hijriYear + 1, 1, 1)
        } else {
            hijriToJdn(hijriYear, hijriMonth + 1, 1)
        }
        return (next - start).coerceIn(29, 30)
    }

    fun todayHijri(timeZoneId: String, adjustmentDays: Int = 0): HijriDate {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId))
        return gregorianToHijri(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            adjustmentDays = adjustmentDays,
        )
    }

    fun eventsForHijriDate(hijri: HijriDate): List<IslamicEvent> {
        val all = mutableListOf<IslamicEvent>()
        val fixed = fixedAnnualEvents.filter { it.hijriMonth == hijri.month && it.hijriDay == hijri.day }
        all.addAll(fixed)
        if (hijri.day in 13..15 && !(hijri.month == 12 && hijri.day == 13)) {
            all.add(
                IslamicEvent(
                    id = "ayyamul_bid_${hijri.month}_${hijri.day}",
                    hijriMonth = hijri.month,
                    hijriDay = hijri.day,
                    titleBangla = "আইয়ামে বীজ (সুন্নাত রোজা)",
                    titleEnglish = "Ayyamul Bid (White Days)",
                    descriptionBangla = "হিজরি মাসের ১৩, ১৪ ও ১৫ তারিখে সুন্নাত রোজা রাখা উত্তম।",
                    descriptionEnglish = "Recommended Sunnah fasting on the 13th, 14th, and 15th of each Hijri month.",
                    type = IslamicEventType.SUNNAH_FASTING,
                )
            )
        }
        return all
    }

    fun upcomingEvents(
        fromMillis: Long,
        timeZoneId: String,
        adjustmentDays: Int,
        limit: Int = 15,
    ): List<IslamicEvent> {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            timeInMillis = fromMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayJdn = gregorianToJdn(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
        val todayHijri = jdnToHijri(todayJdn + adjustmentDays.coerceIn(-2, 2))
        val results = mutableListOf<IslamicEvent>()

        for (event in fixedAnnualEvents) {
            var targetYear = todayHijri.year
            var targetJdn = hijriToJdn(targetYear, event.hijriMonth, event.hijriDay) - adjustmentDays.coerceIn(-2, 2)
            if (targetJdn < todayJdn) {
                targetYear += 1
                targetJdn = hijriToJdn(targetYear, event.hijriMonth, event.hijriDay) - adjustmentDays.coerceIn(-2, 2)
            }
            val diffDays = targetJdn - todayJdn
            val (gy, gm, gd) = jdnToGregorian(targetJdn)
            val eventCal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
                set(gy, gm - 1, gd, 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }
            results.add(
                event.copy(
                    nextOccurrenceMillis = eventCal.timeInMillis,
                    daysRemaining = diffDays,
                )
            )
        }

        // Next Ayyamul Bid (13th of current or next Hijri month)
        var abMonth = todayHijri.month
        var abYear = todayHijri.year
        if (todayHijri.day > 15) {
            abMonth += 1
            if (abMonth > 12) {
                abMonth = 1
                abYear += 1
            }
        }
        val abDay = if (todayHijri.day in 13..15) todayHijri.day else 13
        val abJdn = hijriToJdn(abYear, abMonth, abDay) - adjustmentDays.coerceIn(-2, 2)
        val abDiff = (abJdn - todayJdn).coerceAtLeast(0)
        val (ay, am, ad) = jdnToGregorian(abJdn)
        val abCal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            set(ay, am - 1, ad, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        results.add(
            IslamicEvent(
                id = "ayyamul_bid_next",
                hijriMonth = abMonth,
                hijriDay = abDay,
                titleBangla = "আইয়ামে বীজ (১৩-১৫ তারিখ)",
                titleEnglish = "Ayyamul Bid (White Days)",
                descriptionBangla = "হিজরি মাসের ১৩, ১৪ ও ১৫ তারিখে সুন্নাত রোজা (সহীহ বুখারী ও মুসলিম)।",
                descriptionEnglish = "Recommended monthly Sunnah fasting on 13th, 14th, and 15th (Sahih al-Bukhari & Muslim).",
                type = IslamicEventType.SUNNAH_FASTING,
                nextOccurrenceMillis = abCal.timeInMillis,
                daysRemaining = abDiff,
            )
        )

        return results.sortedBy { it.daysRemaining }.take(limit)
    }

    fun buildGregorianMonthGrid(
        year: Int,
        month: Int, // 1..12
        timeZoneId: String,
        adjustmentDays: Int,
    ): List<CalendarDayCell> {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId))
        val todayY = cal.get(Calendar.YEAR)
        val todayM = cal.get(Calendar.MONTH) + 1
        val todayD = cal.get(Calendar.DAY_OF_MONTH)

        val firstCal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            set(year, month - 1, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        // Sunday = 1 .. Saturday = 7
        val firstDayOfWeek = firstCal.get(Calendar.DAY_OF_WEEK) - 1 // 0..6
        val firstJdn = gregorianToJdn(year, month, 1)
        val startJdn = firstJdn - firstDayOfWeek

        return (0 until 42).map { offset ->
            val jdn = startJdn + offset
            val (gy, gm, gd) = jdnToGregorian(jdn)
            val hijri = jdnToHijri(jdn + adjustmentDays.coerceIn(-2, 2))
            CalendarDayCell(
                gregorianYear = gy,
                gregorianMonth = gm,
                gregorianDay = gd,
                hijriDate = hijri,
                isCurrentMonth = (gy == year && gm == month),
                isToday = (gy == todayY && gm == todayM && gd == todayD),
                events = eventsForHijriDate(hijri),
            )
        }
    }

    fun buildHijriMonthGrid(
        hijriYear: Int,
        hijriMonth: Int, // 1..12
        timeZoneId: String,
        adjustmentDays: Int,
    ): List<CalendarDayCell> {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId))
        val todayY = cal.get(Calendar.YEAR)
        val todayM = cal.get(Calendar.MONTH) + 1
        val todayD = cal.get(Calendar.DAY_OF_MONTH)

        val firstJdn = hijriToJdn(hijriYear, hijriMonth, 1) - adjustmentDays.coerceIn(-2, 2)
        val (gy1, gm1, gd1) = jdnToGregorian(firstJdn)
        val firstCal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            set(gy1, gm1 - 1, gd1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val firstDayOfWeek = firstCal.get(Calendar.DAY_OF_WEEK) - 1
        val startJdn = firstJdn - firstDayOfWeek

        return (0 until 42).map { offset ->
            val jdn = startJdn + offset
            val (gy, gm, gd) = jdnToGregorian(jdn)
            val hijri = jdnToHijri(jdn + adjustmentDays.coerceIn(-2, 2))
            CalendarDayCell(
                gregorianYear = gy,
                gregorianMonth = gm,
                gregorianDay = gd,
                hijriDate = hijri,
                isCurrentMonth = (hijri.year == hijriYear && hijri.month == hijriMonth),
                isToday = (gy == todayY && gm == todayM && gd == todayD),
                events = eventsForHijriDate(hijri),
            )
        }
    }

    val fixedAnnualEvents: List<IslamicEvent> = listOf(
        IslamicEvent(
            id = "islamic_new_year",
            hijriMonth = 1,
            hijriDay = 1,
            titleBangla = "হিজরি নববর্ষ",
            titleEnglish = "Islamic New Year",
            descriptionBangla = "মুহাররম মাসের প্রথম দিন — হিজরি সনের সূচনা।",
            descriptionEnglish = "First day of Muharram marking the start of the Islamic Hijri year.",
            type = IslamicEventType.ISLAMIC_MILESTONE,
        ),
        IslamicEvent(
            id = "ashura",
            hijriMonth = 1,
            hijriDay = 10,
            titleBangla = "পবিত্র আশুরা",
            titleEnglish = "Day of Ashura",
            descriptionBangla = "১০ মুহাররম; ৯ ও ১০ অথবা ১০ ও ১১ তারিখে নফল রোজা রাখা সুন্নাত (সহীহ মুসলিম)।",
            descriptionEnglish = "10th of Muharram; fasting on 9th & 10th or 10th & 11th is Sunnah (Sahih Muslim).",
            type = IslamicEventType.SUNNAH_FASTING,
        ),
        IslamicEvent(
            id = "mawlid",
            hijriMonth = 3,
            hijriDay = 12,
            titleBangla = "১২ রবিউল আউয়াল (সীরাত দিবস)",
            titleEnglish = "12th Rabi' al-Awwal",
            descriptionBangla = "রাসূলুল্লাহ (সা.)-এর জন্ম ও ওফাত দিবস স্মরণে সীরাত পাঠ ও দরুদ।",
            descriptionEnglish = "Commemoration of the Seerah and life of Prophet Muhammad (peace be upon him).",
            type = IslamicEventType.ISLAMIC_MILESTONE,
        ),
        IslamicEvent(
            id = "shab_e_miraj",
            hijriMonth = 7,
            hijriDay = 27,
            titleBangla = "লাইলাতুল মিরাজ (স্মরণ)",
            titleEnglish = "Al-Isra' wal-Mi'raj",
            descriptionBangla = "২৭ রজব; ইসরা ও মিরাজ এবং পাঁচ ওয়াক্ত সালাতের বিধান স্মরণ।",
            descriptionEnglish = "27th of Rajab, commemorating the Night Journey and the gift of five daily prayers.",
            type = IslamicEventType.HISTORIC_NIGHT,
        ),
        IslamicEvent(
            id = "shab_e_barat",
            hijriMonth = 8,
            hijriDay = 15,
            titleBangla = "নিসফ শা'বান (শবে বরাত)",
            titleEnglish = "Mid-Sha'ban (Laylatul Bara'ah)",
            descriptionBangla = "১৫ শা'বান; দোয়া, ইস্তিগফার ও নেক আমলের মর্যাদাপূর্ণ রাত।",
            descriptionEnglish = "15th of Sha'ban — a blessed night for seeking forgiveness and supplication.",
            type = IslamicEventType.HISTORIC_NIGHT,
        ),
        IslamicEvent(
            id = "ramadan_start",
            hijriMonth = 9,
            hijriDay = 1,
            titleBangla = "পবিত্র রমজান শুরু",
            titleEnglish = "Start of Ramadan",
            descriptionBangla = "মাহে রমজানের সিয়াম ও কুরআন তিলাওয়াতের পবিত্র মাসের সূচনা।",
            descriptionEnglish = "Beginning of the blessed month of fasting and Al-Quran.",
            type = IslamicEventType.RAMADAN_SPECIAL,
        ),
        IslamicEvent(
            id = "qadr_21",
            hijriMonth = 9,
            hijriDay = 21,
            titleBangla = "লাইলাতুল কদর (২১তম রাত)",
            titleEnglish = "Laylatul Qadr (21st Night)",
            descriptionBangla = "রমজানের শেষ দশকের বিজোড় রাত — হাজার মাসের চেয়ে উত্তম।",
            descriptionEnglish = "Odd night of the last ten nights of Ramadan — better than a thousand months.",
            type = IslamicEventType.RAMADAN_SPECIAL,
        ),
        IslamicEvent(
            id = "qadr_23",
            hijriMonth = 9,
            hijriDay = 23,
            titleBangla = "লাইলাতুল কদর (২৩তম রাত)",
            titleEnglish = "Laylatul Qadr (23rd Night)",
            descriptionBangla = "রমজানের শেষ দশকের বিজোড় রাত।",
            descriptionEnglish = "Odd night of the last ten nights of Ramadan.",
            type = IslamicEventType.RAMADAN_SPECIAL,
        ),
        IslamicEvent(
            id = "qadr_25",
            hijriMonth = 9,
            hijriDay = 25,
            titleBangla = "লাইলাতুল কদর (২৫তম রাত)",
            titleEnglish = "Laylatul Qadr (25th Night)",
            descriptionBangla = "রমজানের শেষ দশকের বিজোড় রাত।",
            descriptionEnglish = "Odd night of the last ten nights of Ramadan.",
            type = IslamicEventType.RAMADAN_SPECIAL,
        ),
        IslamicEvent(
            id = "qadr_27",
            hijriMonth = 9,
            hijriDay = 27,
            titleBangla = "লাইলাতুল কদর (২৭তম রাত)",
            titleEnglish = "Laylatul Qadr (27th Night)",
            descriptionBangla = "রমজানের শেষ দশকের অন্যতম সম্ভাব্য শবে কদর।",
            descriptionEnglish = "27th night of Ramadan, among the most anticipated nights of Laylatul Qadr.",
            type = IslamicEventType.RAMADAN_SPECIAL,
        ),
        IslamicEvent(
            id = "qadr_29",
            hijriMonth = 9,
            hijriDay = 29,
            titleBangla = "লাইলাতুল কদর (২৯তম রাত)",
            titleEnglish = "Laylatul Qadr (29th Night)",
            descriptionBangla = "রমজানের শেষ দশকের বিজোড় রাত।",
            descriptionEnglish = "Odd night of the last ten nights of Ramadan.",
            type = IslamicEventType.RAMADAN_SPECIAL,
        ),
        IslamicEvent(
            id = "eid_ul_fitr",
            hijriMonth = 10,
            hijriDay = 1,
            titleBangla = "পবিত্র ঈদুল ফিতর",
            titleEnglish = "Eid ul-Fitr",
            descriptionBangla = "১ শাওয়াল; সাদাকাতুল ফিতর ও ঈদের সালাতের আনন্দময় দিন।",
            descriptionEnglish = "1st of Shawwal — Celebration marking the completion of Ramadan.",
            type = IslamicEventType.MAJOR_EID,
        ),
        IslamicEvent(
            id = "day_of_arafah",
            hijriMonth = 12,
            hijriDay = 9,
            titleBangla = "আরাফাহ দিবস",
            titleEnglish = "Day of Arafah",
            descriptionBangla = "৯ জিলহজ; হাজীদের আরাফায় অবস্থান এবং অ-হাজীদের জন্য সুন্নাত রোজা (সহীহ মুসলিম)।",
            descriptionEnglish = "9th of Dhul Hijjah — Day of Hajj at Arafah; fasting expiates two years of sins (Sahih Muslim).",
            type = IslamicEventType.SUNNAH_FASTING,
        ),
        IslamicEvent(
            id = "eid_ul_adha",
            hijriMonth = 12,
            hijriDay = 10,
            titleBangla = "পবিত্র ঈদুল আযহা",
            titleEnglish = "Eid ul-Adha",
            descriptionBangla = "১০ জিলহজ; ঈদের সালাত ও কুরবানির পবিত্র উৎসব।",
            descriptionEnglish = "10th of Dhul Hijjah — Festival of Sacrifice and Eid prayer.",
            type = IslamicEventType.MAJOR_EID,
        ),
    )
}
