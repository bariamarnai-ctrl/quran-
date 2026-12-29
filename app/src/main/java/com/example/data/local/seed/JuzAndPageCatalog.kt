package com.example.data.local.seed

import com.example.data.local.entity.JuzEntity
import com.example.data.local.entity.PageEntity

/**
 * Standard 30 Juz / Para boundaries and 604-page Madinah Mushaf structural index.
 */
object JuzAndPageCatalog {
    val allJuz: List<JuzEntity> = listOf(
        JuzEntity(1, "آلم", "Alif-Lam-Mim", 1, 1, 2, 141, 1),
        JuzEntity(2, "سيقول", "Sayaqul", 2, 142, 2, 252, 22),
        JuzEntity(3, "تلك الرسل", "Tilka Ar-Rusul", 2, 253, 3, 92, 42),
        JuzEntity(4, "لن تنالوا", "Lan Tanala", 3, 93, 4, 23, 62),
        JuzEntity(5, "والمحصنات", "Wal-Muhsanat", 4, 24, 4, 147, 82),
        JuzEntity(6, "لا يحب الله", "La Yuhibbullah", 4, 148, 5, 81, 102),
        JuzEntity(7, "وإذا سمعوا", "Wa Iza Sami'u", 5, 82, 6, 110, 121),
        JuzEntity(8, "ولو أننا", "Wa Law Annana", 6, 111, 7, 87, 142),
        JuzEntity(9, "قال الملأ", "Qalal-Mala'u", 7, 88, 8, 40, 162),
        JuzEntity(10, "واعلموا", "Wa'lamu", 8, 41, 9, 92, 182),
        JuzEntity(11, "يعتذرون", "Ya'taziroon", 9, 93, 11, 5, 201),
        JuzEntity(12, "وما من دابة", "Wa Ma Min Dabbah", 11, 6, 12, 52, 222),
        JuzEntity(13, "وما أبرئ", "Wa Ma Ubarri'u", 12, 53, 14, 52, 242),
        JuzEntity(14, "ربما", "Rubama", 15, 1, 16, 128, 262),
        JuzEntity(15, "سبحان الذي", "Subhanallazi", 17, 1, 18, 74, 282),
        JuzEntity(16, "قال ألم", "Qala Alam", 18, 75, 20, 135, 302),
        JuzEntity(17, "اقترب للناس", "Iqtaraba Linnas", 21, 1, 22, 78, 322),
        JuzEntity(18, "قد أفلح", "Qad Aflaha", 23, 1, 25, 20, 342),
        JuzEntity(19, "وقال الذين", "Wa Qalallazina", 25, 21, 27, 55, 362),
        JuzEntity(20, "أمن خلق", "Amman Khalaq", 27, 56, 29, 45, 382),
        JuzEntity(21, "اتل ما أوحي", "Utlu Ma Uhiya", 29, 46, 33, 30, 402),
        JuzEntity(22, "ومن يقنت", "Wa Man Yaqnut", 33, 31, 36, 27, 422),
        JuzEntity(23, "وما لي", "Wa Mali", 36, 28, 39, 31, 442),
        JuzEntity(24, "فمن أظلم", "Faman Azlamu", 39, 32, 41, 46, 462),
        JuzEntity(25, "إليه يرد", "Ilayhi Yuraddu", 41, 47, 45, 37, 482),
        JuzEntity(26, "حم", "Ha-Mim", 46, 1, 51, 30, 502),
        JuzEntity(27, "قال فما خطبكم", "Qala Fama Khatbukum", 51, 31, 57, 29, 522),
        JuzEntity(28, "قد سمع الله", "Qad Sami'allah", 58, 1, 66, 12, 542),
        JuzEntity(29, "تبارك الذي", "Tabarakallazi", 67, 1, 77, 50, 562),
        JuzEntity(30, "عم", "'Amma", 78, 1, 114, 6, 582)
    )

    /**
     * Generates all 604 Mushaf page index rows mapped to their Juz and starting Surah anchor.
     * Precise verse-level page boundaries are overwritten whenever a verified Tanzil/QDC page
     * dataset is imported.
     */
    val allPages: List<PageEntity> by lazy {
        val surahsByStartPage = SurahCatalog.allSurahs.sortedBy { it.startPage }
        (1..604).map { page ->
            val juz = allJuz.lastOrNull { it.startPage <= page }?.number ?: 1
            val surah = surahsByStartPage.lastOrNull { it.startPage <= page } ?: SurahCatalog.allSurahs.first()
            PageEntity(
                pageNumber = page,
                juzNumber = juz,
                startSurah = surah.number,
                startAyah = 1
            )
        }
    }
}
