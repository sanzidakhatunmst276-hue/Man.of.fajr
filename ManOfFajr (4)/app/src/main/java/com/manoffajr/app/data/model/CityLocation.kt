package com.manoffajr.app.data.model

data class CityLocation(
    val id: String,
    val englishName: String,
    val bengaliName: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneId: String = "Asia/Dhaka"
) {
    fun displayName(language: AppLanguage): String =
        if (language == AppLanguage.BENGALI) bengaliName else englishName

    companion object {
        val CHAPAI_NAWABGANJ = CityLocation(
            id = "chapai_nawabganj",
            englishName = "Chapai Nawabganj, Bangladesh",
            bengaliName = "চাঁপাইনবাবগঞ্জ, বাংলাদেশ",
            latitude = 24.5965,
            longitude = 88.2775,
            timezoneId = "Asia/Dhaka"
        )

        val BANGLADESH_CITIES = listOf(
            CHAPAI_NAWABGANJ,
            CityLocation("rajshahi", "Rajshahi, Bangladesh", "রাজশাহী, বাংলাদেশ", 24.3745, 88.6042),
            CityLocation("dhaka", "Dhaka, Bangladesh", "ঢাকা, বাংলাদেশ", 23.8103, 90.4125),
            CityLocation("chattogram", "Chattogram, Bangladesh", "চট্টগ্রাম, বাংলাদেশ", 22.3569, 91.7832),
            CityLocation("sylhet", "Sylhet, Bangladesh", "সিলেট, বাংলাদেশ", 24.8949, 91.8687),
            CityLocation("khulna", "Khulna, Bangladesh", "খুলনা, বাংলাদেশ", 22.8456, 89.5403),
            CityLocation("barishal", "Barishal, Bangladesh", "বরিশাল, বাংলাদেশ", 22.7010, 90.3535),
            CityLocation("rangpur", "Rangpur, Bangladesh", "রংপুর, বাংলাদেশ", 25.7439, 89.2752),
            CityLocation("mymensingh", "Mymensingh, Bangladesh", "ময়মনসিংহ, বাংলাদেশ", 24.7471, 90.4203),
            CityLocation("bogura", "Bogura, Bangladesh", "বগুড়া, বাংলাদেশ", 24.8465, 89.3776),
            CityLocation("cumilla", "Cumilla, Bangladesh", "কুমিল্লা, বাংলাদেশ", 23.4607, 91.1809),
            CityLocation("dinajpur", "Dinajpur, Bangladesh", "দিনাজপুর, বাংলাদেশ", 25.6279, 88.6332),
            CityLocation("coxs_bazar", "Cox's Bazar, Bangladesh", "কক্সবাজার, বাংলাদেশ", 21.4272, 92.0058),
            CityLocation("naogaon", "Naogaon, Bangladesh", "নওগাঁ, বাংলাদেশ", 24.8050, 88.9488)
        )

        fun findById(id: String?): CityLocation =
            BANGLADESH_CITIES.firstOrNull { it.id == id } ?: CHAPAI_NAWABGANJ
    }
}
