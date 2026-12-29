package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.ui.graphics.vector.ImageVector

enum class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    QURAN("quran", "Quran", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    AUDIO("audio", "Audio", Icons.Filled.GraphicEq, Icons.Outlined.GraphicEq),
    DUA("dua", "Dua", Icons.Filled.VolunteerActivism, Icons.Outlined.VolunteerActivism),
    SETTINGS("settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

object AppRoutes {
    const val READER = "reader/{mode}/{id}/{targetAyah}"
    const val SEARCH = "search"
    const val DOWNLOADS = "downloads"
    const val CREDITS = "credits"

    // Quran Learning Academy (কুরআন শিক্ষা)
    const val ACADEMY = "academy"
    const val ACADEMY_LETTERS = "academy/letters"
    const val ACADEMY_LETTER_DETAIL = "academy/letter/{code}"
    const val ACADEMY_CONFUSED = "academy/confused"
    const val ACADEMY_FORMS = "academy/forms"
    const val ACADEMY_MAKHARIJ = "academy/makharij"
    const val ACADEMY_SIFAAT = "academy/sifaat"
    const val ACADEMY_TAJWEED = "academy/tajweed"
    const val ACADEMY_LESSON = "academy/lesson/{lessonId}"
    const val ACADEMY_QUIZ = "academy/quiz/{moduleId}"
    const val ACADEMY_PROGRESS = "academy/progress"

    // Stage 2.7 Islamic Utilities
    const val CALENDAR = "utilities/calendar"
    const val PRAYER_TIMES = "utilities/prayer_times"
    const val QIBLA = "utilities/qibla"

    fun reader(mode: String = "surah", id: Int = 1, targetAyah: Int = 1): String =
        "reader/$mode/$id/$targetAyah"

    fun academyLetter(code: String): String = "academy/letter/$code"
    fun academyLesson(lessonId: String): String = "academy/lesson/$lessonId"
    fun academyQuiz(moduleId: String = "all"): String = "academy/quiz/$moduleId"
}
