package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes

enum class PerfumeCategory(val labelAr: String, val labelEn: String) {
    ALL("الكل", "All"),
    ORIENTAL("شرقي", "Oriental"),
    FRENCH("فرنسي", "French"),
    UNISEX("للجنسين", "Unisex"),
    OCCASION("للمناسبات", "Occasion")
}

enum class FragranceFamily(val labelAr: String) {
    ALL("الكل"),
    OUD_WOODY("العود والأخشاب"),
    AMBER_ORIENTAL("العنبر والشرقي"),
    FLORAL_ROSE("الأزهار والورد"),
    MUSK_LEATHER("المسك والجلود"),
    FRESH_CITRUS("الانتعاش والحمضيات")
}

enum class AgeGroup(val labelAr: String, val rangeAr: String) {
    ALL("كل الأعمار", "جميع الفئات"),
    KIDS("الأطفال", "4 - 12 سنة"),
    YOUTH("الشباب", "13 - 25 سنة"),
    ADULTS("الكبار", "26 - 45 سنة"),
    MATURE("الكلاسيكية", "+45 سنة")
}

enum class BottleSize(val ml: Int, val label: String, val multiplier: Double) {
    ML_50(50, "50 مل", 0.72),
    ML_100(100, "100 مل", 1.0),
    ML_200(200, "200 مل", 1.65);

    companion object {
        fun fromMl(ml: Int): BottleSize = entries.firstOrNull { it.ml == ml } ?: ML_100
    }
}

enum class SortOption(val labelAr: String) {
    FEATURED("الأكثر تميزاً"),
    TOP_RATED("الأعلى تقييماً"),
    PRICE_LOW_TO_HIGH("السعر: من الأقل"),
    PRICE_HIGH_TO_LOW("السعر: من الأعلى")
}

data class Perfume(
    val id: String,
    val latinName: String,
    val arabicName: String,
    val subtitleAr: String,
    val family: FragranceFamily,
    val categories: Set<PerfumeCategory>,
    val ageGroup: AgeGroup,
    val concentration: String,
    val basePriceMad: Int,
    val rating: Double,
    val reviewCount: Int,
    val isFeatured: Boolean,
    val isNewArrival: Boolean,
    val isBestSeller: Boolean,
    @DrawableRes val imageRes: Int,
    @RawRes val videoRes: Int,
    val auraColorHex: Long,
    val storyArabic: String,
    val topNotes: List<String>,
    val heartNotes: List<String>,
    val baseNotes: List<String>,
    val longevityScore: Float,
    val sillageScore: Float,
    val seasonTag: String
) {
    fun priceForSize(size: BottleSize): Int {
        val raw = basePriceMad * size.multiplier
        return ((raw / 10.0).toInt()) * 10
    }
}
