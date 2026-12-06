package com.example.data.local.cities

import com.example.domain.model.City
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineCitiesRepository @Inject constructor() {

    val cities: List<City> = listOf(
        // Bangladesh Divisional & Major District Cities
        City("dhaka", "ঢাকা", "Dhaka", "বাংলাদেশ", "Bangladesh", 23.8103, 90.4125, "Asia/Dhaka"),
        City("chattogram", "চট্টগ্রাম", "Chattogram", "বাংলাদেশ", "Bangladesh", 22.3569, 91.7832, "Asia/Dhaka"),
        City("sylhet", "সিলেট", "Sylhet", "বাংলাদেশ", "Bangladesh", 24.8949, 91.8687, "Asia/Dhaka"),
        City("rajshahi", "রাজশাহী", "Rajshahi", "বাংলাদেশ", "Bangladesh", 24.3745, 88.6042, "Asia/Dhaka"),
        City("khulna", "খুলনা", "Khulna", "বাংলাদেশ", "Bangladesh", 22.8456, 89.5403, "Asia/Dhaka"),
        City("barishal", "বরিশাল", "Barishal", "বাংলাদেশ", "Bangladesh", 22.7010, 90.3535, "Asia/Dhaka"),
        City("rangpur", "রংপুর", "Rangpur", "বাংলাদেশ", "Bangladesh", 25.7439, 89.2752, "Asia/Dhaka"),
        City("mymensingh", "ময়মনসিংহ", "Mymensingh", "বাংলাদেশ", "Bangladesh", 24.7471, 90.4203, "Asia/Dhaka"),
        City("cumilla", "কুমিল্লা", "Cumilla", "বাংলাদেশ", "Bangladesh", 23.4607, 91.1809, "Asia/Dhaka"),
        City("narayanganj", "নারায়ণগঞ্জ", "Narayanganj", "বাংলাদেশ", "Bangladesh", 23.6238, 90.5000, "Asia/Dhaka"),
        City("gazipur", "গাজীপুর", "Gazipur", "বাংলাদেশ", "Bangladesh", 23.9999, 90.4203, "Asia/Dhaka"),
        City("coxs_bazar", "কক্সবাজার", "Cox's Bazar", "বাংলাদেশ", "Bangladesh", 21.4272, 92.0058, "Asia/Dhaka"),
        City("bogura", "বগুড়া", "Bogura", "বাংলাদেশ", "Bangladesh", 24.8465, 89.3773, "Asia/Dhaka"),
        City("dinajpur", "দিনাজপুর", "Dinajpur", "বাংলাদেশ", "Bangladesh", 25.6217, 88.6354, "Asia/Dhaka"),
        City("jessore", "যশোর", "Jashore", "বাংলাদেশ", "Bangladesh", 23.1664, 89.2081, "Asia/Dhaka"),
        City("kushtia", "কুষ্টিয়া", "Kushtia", "বাংলাদেশ", "Bangladesh", 23.9013, 89.1204, "Asia/Dhaka"),
        City("pabna", "পাবনা", "Pabna", "বাংলাদেশ", "Bangladesh", 24.0064, 89.2372, "Asia/Dhaka"),
        City("tangail", "টাঙ্গাইল", "Tangail", "বাংলাদেশ", "Bangladesh", 24.2513, 89.9167, "Asia/Dhaka"),
        City("faridpur", "ফরিদপুর", "Faridpur", "বাংলাদেশ", "Bangladesh", 23.6071, 89.8429, "Asia/Dhaka"),
        City("feni", "ফেনী", "Feni", "বাংলাদেশ", "Bangladesh", 23.0159, 91.3976, "Asia/Dhaka"),
        City("noakhali", "নোয়াখালী", "Noakhali", "বাংলাদেশ", "Bangladesh", 22.8696, 91.0994, "Asia/Dhaka"),
        City("brahmanbaria", "ব্রাহ্মণবাড়িয়া", "Brahmanbaria", "বাংলাদেশ", "Bangladesh", 23.9571, 91.1119, "Asia/Dhaka"),
        City("chandpur", "চাঁদপুর", "Chandpur", "বাংলাদেশ", "Bangladesh", 23.2333, 90.6713, "Asia/Dhaka"),
        City("satkhira", "সাতক্ষীরা", "Satkhira", "বাংলাদেশ", "Bangladesh", 22.7185, 89.0705, "Asia/Dhaka"),
        City("patuakhali", "পটুয়াখালী", "Patuakhali", "বাংলাদেশ", "Bangladesh", 22.3596, 90.3299, "Asia/Dhaka"),
        City("jamalpur", "জামালপুর", "Jamalpur", "বাংলাদেশ", "Bangladesh", 24.9375, 89.9378, "Asia/Dhaka"),
        City("sirajganj", "সিরাজগঞ্জ", "Sirajganj", "বাংলাদেশ", "Bangladesh", 24.4534, 89.7007, "Asia/Dhaka"),
        City("kishoreganj", "কিশোরগঞ্জ", "Kishoreganj", "বাংলাদেশ", "Bangladesh", 24.4449, 90.7766, "Asia/Dhaka"),
        City("rangamati", "রাঙ্গামাটি", "Rangamati", "বাংলাদেশ", "Bangladesh", 22.6533, 92.1789, "Asia/Dhaka"),
        City("bandarban", "বান্দরবান", "Bandarban", "বাংলাদেশ", "Bangladesh", 22.1953, 92.2184, "Asia/Dhaka"),

        // Major Islamic & Global Cities
        City("makkah", "মক্কা মুকাররামা", "Makkah", "সৌদি আরব", "Saudi Arabia", 21.3891, 39.8579, "Asia/Riyadh"),
        City("madinah", "মদিনা মুনাওয়ারা", "Madinah", "সৌদি আরব", "Saudi Arabia", 24.5247, 39.5692, "Asia/Riyadh"),
        City("riyadh", "রিয়াদ", "Riyadh", "সৌদি আরব", "Saudi Arabia", 24.7136, 46.6753, "Asia/Riyadh"),
        City("dubai", "দুবাই", "Dubai", "সংযুক্ত আরব আমিরাত", "UAE", 25.2048, 55.2708, "Asia/Dubai"),
        City("doha", "দোহা", "Doha", "কাতার", "Qatar", 25.2854, 51.5310, "Asia/Qatar"),
        City("kolkata", "কলকাতা", "Kolkata", "ভারত", "India", 22.5726, 88.3639, "Asia/Kolkata"),
        City("delhi", "নয়াদিল্লি", "New Delhi", "ভারত", "India", 28.6139, 77.2090, "Asia/Kolkata"),
        City("karachi", "করাচি", "Karachi", "পাকিস্তান", "Pakistan", 24.8607, 67.0011, "Asia/Karachi"),
        City("lahore", "লাহোর", "Lahore", "পাকিস্তান", "Pakistan", 31.5204, 74.3587, "Asia/Karachi"),
        City("kuala_lumpur", "কুয়ালালামপুর", "Kuala Lumpur", "মালয়েশিয়া", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
        City("jakarta", "জাকার্তা", "Jakarta", "ইন্দোনেশিয়া", "Indonesia", -6.2088, 106.8456, "Asia/Jakarta"),
        City("istanbul", "ইস্তাম্বুল", "Istanbul", "তুরস্ক", "Turkey", 41.0082, 28.9784, "Europe/Istanbul"),
        City("cairo", "কায়রো", "Cairo", "মিশর", "Egypt", 30.0444, 31.2357, "Africa/Cairo"),
        City("london", "লন্ডন", "London", "যুক্তরাজ্য", "United Kingdom", 51.5072, -0.1276, "Europe/London"),
        City("new_york", "নিউ ইয়র্ক", "New York", "যুক্তরাষ্ট্র", "United States", 40.7128, -74.0060, "America/New_York"),
        City("toronto", "টরন্টো", "Toronto", "কানাডা", "Canada", 43.6532, -79.3832, "America/Toronto"),
        City("sydney", "সিডনি", "Sydney", "অস্ট্রেলিয়া", "Australia", -33.8688, 151.2093, "Australia/Sydney"),
        City("singapore", "সিঙ্গাপুর", "Singapore", "সিঙ্গাপুর", "Singapore", 1.3521, 103.8198, "Asia/Singapore"),
        City("tokyo", "টোকিও", "Tokyo", "জাপান", "Japan", 35.6762, 139.6503, "Asia/Tokyo"),
    )

    fun findById(id: String): City =
        cities.firstOrNull { it.id == id } ?: cities.first()

    fun search(query: String): List<City> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return cities
        return cities.filter {
            it.nameEnglish.lowercase().contains(q) ||
                it.nameBangla.contains(q) ||
                it.countryEnglish.lowercase().contains(q) ||
                it.countryBangla.contains(q)
        }
    }
}
