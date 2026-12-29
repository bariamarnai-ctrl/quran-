package com.example.utilities.domain

import com.example.utilities.data.SavedLocationEntity

/**
 * Editable preset cities for manual selection when GPS permission is denied or unavailable.
 * Default initial selection is Dhaka (Asia/Dhaka) — users can switch to any city or GPS anytime.
 */
object DefaultCities {
    val presets: List<SavedLocationEntity> = listOf(
        SavedLocationEntity("bd_dhaka", "Dhaka (ঢাকা)", "Bangladesh", 23.8103, 90.4125, "Asia/Dhaka", isSelected = true),
        SavedLocationEntity("bd_chattogram", "Chattogram (চট্টগ্রাম)", "Bangladesh", 22.3569, 91.7832, "Asia/Dhaka"),
        SavedLocationEntity("bd_rajshahi", "Rajshahi (রাজশাহী)", "Bangladesh", 24.3745, 88.6042, "Asia/Dhaka"),
        SavedLocationEntity("bd_khulna", "Khulna (খুলনা)", "Bangladesh", 22.8456, 89.5403, "Asia/Dhaka"),
        SavedLocationEntity("bd_sylhet", "Sylhet (সিলেট)", "Bangladesh", 24.8949, 91.8687, "Asia/Dhaka"),
        SavedLocationEntity("bd_barishal", "Barishal (বরিশাল)", "Bangladesh", 22.7010, 90.3535, "Asia/Dhaka"),
        SavedLocationEntity("bd_rangpur", "Rangpur (রংপুর)", "Bangladesh", 25.7439, 89.2752, "Asia/Dhaka"),
        SavedLocationEntity("bd_mymensingh", "Mymensingh (ময়মনসিংহ)", "Bangladesh", 24.7471, 90.4203, "Asia/Dhaka"),
        SavedLocationEntity("bd_jessore", "Jessore / Jashore (যশোর)", "Bangladesh", 23.1634, 89.2182, "Asia/Dhaka"),
        SavedLocationEntity("sa_makkah", "Makkah", "Saudi Arabia", 21.4225, 39.8262, "Asia/Riyadh"),
        SavedLocationEntity("sa_madinah", "Madinah", "Saudi Arabia", 24.4672, 39.6112, "Asia/Riyadh"),
        SavedLocationEntity("uk_london", "London", "United Kingdom", 51.5072, -0.1276, "Europe/London"),
        SavedLocationEntity("us_newyork", "New York", "United States", 40.7128, -74.0060, "America/New_York"),
        SavedLocationEntity("my_kl", "Kuala Lumpur", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
        SavedLocationEntity("ae_dubai", "Dubai", "UAE", 25.2048, 55.2708, "Asia/Dubai"),
        SavedLocationEntity("tr_istanbul", "Istanbul", "Turkey", 41.0082, 28.9784, "Europe/Istanbul")
    )
}
