package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.preferences.AppThemeStyle
import com.example.ui.navigation.AppRoutes
import com.example.ui.navigation.TopLevelDestination
import com.example.ui.screens.AudioScreen
import com.example.ui.screens.CreditsScreen
import com.example.ui.screens.DuaAndTafsirScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OfflineDownloadsScreen
import com.example.ui.screens.QuranBrowserScreen
import com.example.ui.screens.QuranReaderScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.academy.ui.AcademyDashboardScreen
import com.example.academy.ui.AcademyProgressScreen
import com.example.academy.ui.AcademyQuizScreen
import com.example.academy.ui.ArabicLetterDetailScreen
import com.example.academy.ui.ArabicLettersGridScreen
import com.example.academy.ui.ConfusedPairsScreen
import com.example.academy.ui.LessonDetailScreen
import com.example.academy.ui.LetterFormsScreen
import com.example.academy.ui.MakharijScreen
import com.example.academy.ui.SifaatScreen
import com.example.academy.ui.TajweedHubScreen
import com.example.utilities.ui.IslamicCalendarScreen
import com.example.utilities.ui.PrayerTimesScreen
import com.example.utilities.ui.QiblaCompassScreen
import com.example.utilities.ui.UtilitiesViewModel
import com.example.ui.state.MainViewModel
import com.example.ui.theme.AlQuranDigitalTheme
import com.example.ui.theme.LocalBrandTokens

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as AlQuranApplication
        setContent {
            val viewModel: MainViewModel = viewModel(
                factory = MainViewModel.Factory(
                    repository = app.container.quranRepository,
                    preferencesRepository = app.container.preferencesRepository,
                    academyRepository = app.container.academyRepository
                )
            )
            val utilitiesViewModel: UtilitiesViewModel = viewModel(
                factory = UtilitiesViewModel.Factory(
                    repository = app.container.utilitiesRepository
                )
            )
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()

            AlQuranDigitalTheme(
                themeStyle = preferences.themeStyle,
                appearanceMode = preferences.appearanceMode,
                arabicFont = preferences.arabicFont
            ) {
                var showSplash by rememberSaveable { mutableStateOf(true) }
                Crossfade(
                    targetState = showSplash,
                    animationSpec = tween(durationMillis = 420),
                    label = "splashTransition"
                ) { displayingSplash ->
                    if (displayingSplash) {
                        SplashScreen(onFinished = { showSplash = false })
                    } else {
                        AlQuranAppShell(
                            viewModel = viewModel,
                            utilitiesViewModel = utilitiesViewModel
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlQuranAppShell(
    viewModel: MainViewModel,
    utilitiesViewModel: UtilitiesViewModel
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val surahs by viewModel.surahs.collectAsStateWithLifecycle()
    val juzList by viewModel.juzList.collectAsStateWithLifecycle()
    val pages by viewModel.pages.collectAsStateWithLifecycle()
    val totalAyahsInstalled by viewModel.totalAyahsInstalled.collectAsStateWithLifecycle()
    val languages by viewModel.languages.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val progress by viewModel.readingProgress.collectAsStateWithLifecycle()
    val qaris by viewModel.qaris.collectAsStateWithLifecycle()
    val duas by viewModel.duas.collectAsStateWithLifecycle()
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()
    val tasbihCounters by viewModel.tasbihCounters.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()
    val isImporting by viewModel.isImporting.collectAsStateWithLifecycle()
    val datasetProgress by viewModel.datasetProgress.collectAsStateWithLifecycle()
    val auditReport by viewModel.auditReport.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val academyProgress by viewModel.academyProgress.collectAsStateWithLifecycle()
    val academyAttempts by viewModel.academyAttempts.collectAsStateWithLifecycle()
    val academyStats by viewModel.academyStats.collectAsStateWithLifecycle()

    val utilityLocations by utilitiesViewModel.locations.collectAsStateWithLifecycle()
    val selectedLocation by utilitiesViewModel.selectedLocation.collectAsStateWithLifecycle()
    val calcPrefs by utilitiesViewModel.calcPrefs.collectAsStateWithLifecycle()
    val notificationPrefs by utilitiesViewModel.notificationPrefs.collectAsStateWithLifecycle()
    val hijriOverrides by utilitiesViewModel.hijriOverrides.collectAsStateWithLifecycle()
    val monthTimetable by utilitiesViewModel.monthTimetable.collectAsStateWithLifecycle()
    val isUtilitiesSyncing by utilitiesViewModel.isSyncing.collectAsStateWithLifecycle()
    val utilitiesStatus by utilitiesViewModel.statusMessage.collectAsStateWithLifecycle()

    var quranInitialTab by rememberSaveable { mutableIntStateOf(0) }
    var duaInitialTab by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(statusBanner) {
        val message = statusBanner ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearStatusBanner()
    }

    LaunchedEffect(utilitiesStatus) {
        val message = utilitiesStatus ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        utilitiesViewModel.clearStatus()
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showChrome = currentRoute in TopLevelDestination.entries.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp
        val tokens = LocalBrandTokens.current

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = if (showChrome) WindowInsets.safeDrawing else WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showChrome && !useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        TopLevelDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(TopLevelDestination.HOME.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary,
                                    selectedTextColor = if (tokens.isPremiumIslamic) tokens.goldAccent else MaterialTheme.colorScheme.primary,
                                    indicatorColor = tokens.goldSoftContainer
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        TopLevelDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(TopLevelDestination.HOME.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = TopLevelDestination.HOME.route
                    ) {
                        composable(TopLevelDestination.HOME.route) {
                            HomeScreen(
                                preferences = preferences,
                                surahs = surahs,
                                juzList = juzList,
                                duas = duas,
                                progress = progress,
                                totalAyahsInstalled = totalAyahsInstalled,
                                datasetProgress = datasetProgress,
                                bookmarkCount = bookmarks.size,
                                onOpenReader = { mode, id, ayah ->
                                    navController.navigate(AppRoutes.reader(mode, id, ayah))
                                },
                                onOpenSearch = { navController.navigate(AppRoutes.SEARCH) },
                                onOpenQuranTab = { tab ->
                                    quranInitialTab = tab
                                    navController.navigate(TopLevelDestination.QURAN.route) {
                                        popUpTo(TopLevelDestination.HOME.route) { saveState = true }
                                        launchSingleTop = true
                                    }
                                },
                                onOpenAudioTab = {
                                    navController.navigate(TopLevelDestination.AUDIO.route) {
                                        popUpTo(TopLevelDestination.HOME.route) { saveState = true }
                                        launchSingleTop = true
                                    }
                                },
                                onOpenDuaTab = { tab ->
                                    duaInitialTab = tab
                                    navController.navigate(TopLevelDestination.DUA.route) {
                                        popUpTo(TopLevelDestination.HOME.route) { saveState = true }
                                        launchSingleTop = true
                                    }
                                },
                                onOpenDownloads = { navController.navigate(AppRoutes.DOWNLOADS) },
                                onOpenAcademy = { navController.navigate(AppRoutes.ACADEMY) },
                                onOpenCalendar = { navController.navigate(AppRoutes.CALENDAR) },
                                onOpenPrayerTimes = { navController.navigate(AppRoutes.PRAYER_TIMES) },
                                onOpenQibla = { navController.navigate(AppRoutes.QIBLA) },
                                onToggleThemeStyle = {
                                    val next = if (preferences.themeStyle == AppThemeStyle.PREMIUM_ISLAMIC) {
                                        AppThemeStyle.SIMPLE_CLEAN
                                    } else {
                                        AppThemeStyle.PREMIUM_ISLAMIC
                                    }
                                    viewModel.setThemeStyle(next)
                                }
                            )
                        }

                        composable(TopLevelDestination.QURAN.route) {
                            QuranBrowserScreen(
                                initialTab = quranInitialTab,
                                surahs = surahs,
                                juzList = juzList,
                                pages = pages,
                                bookmarks = bookmarks,
                                onOpenReader = { mode, id, ayah ->
                                    navController.navigate(AppRoutes.reader(mode, id, ayah))
                                },
                                onOpenSearch = { navController.navigate(AppRoutes.SEARCH) },
                                onRemoveBookmark = { viewModel.removeBookmark(it) }
                            )
                        }

                        composable(TopLevelDestination.AUDIO.route) {
                            AudioScreen(
                                preferences = preferences,
                                audioState = audioState,
                                surahs = surahs,
                                qaris = qaris,
                                onSelectQari = viewModel::setPreferredQari,
                                onSelectSurah = viewModel::selectAudioSurah,
                                onStepSurah = viewModel::stepAudioSurah,
                                onTogglePlayback = viewModel::attemptTogglePlayback,
                                onCycleRepeat = viewModel::cycleRepeatMode,
                                onSelectSpeed = viewModel::setPlaybackSpeed,
                                onOpenDownloads = { navController.navigate(AppRoutes.DOWNLOADS) }
                            )
                        }

                        composable(TopLevelDestination.DUA.route) {
                            DuaAndTafsirScreen(
                                initialTab = duaInitialTab,
                                preferences = preferences,
                                duas = duas,
                                surahs = surahs,
                                tasbihCounters = tasbihCounters,
                                onToggleDuaBookmark = viewModel::toggleDuaBookmark,
                                onIncrementTasbih = viewModel::incrementTasbih,
                                onResetTasbih = viewModel::resetTasbih,
                                onAddCustomTasbih = viewModel::addCustomTasbih,
                                onDeleteCustomTasbih = viewModel::deleteCustomTasbih,
                                onOpenDownloads = { navController.navigate(AppRoutes.DOWNLOADS) }
                            )
                        }

                        composable(TopLevelDestination.SETTINGS.route) {
                            SettingsScreen(
                                preferences = preferences,
                                languages = languages,
                                onSetThemeStyle = viewModel::setThemeStyle,
                                onSetAppearanceMode = viewModel::setAppearanceMode,
                                onSetArabicFont = viewModel::setArabicFont,
                                onSetArabicFontSize = viewModel::setArabicFontSize,
                                onSetTranslationFontSize = viewModel::setTranslationFontSize,
                                onSetPrimaryLanguage = viewModel::setPrimaryLanguage,
                                onSetSecondaryLanguage = viewModel::setSecondaryLanguage,
                                onSetShowDualTranslation = viewModel::setShowDualTranslation,
                                onSetDailyGoal = viewModel::setDailyGoal,
                                onSetTasbihHaptics = viewModel::setTasbihHaptics,
                                onSetRemindersEnabled = viewModel::setRemindersEnabled,
                                onOpenDownloads = { navController.navigate(AppRoutes.DOWNLOADS) },
                                onOpenCredits = { navController.navigate(AppRoutes.CREDITS) }
                            )
                        }

                        composable(
                            route = AppRoutes.READER,
                            arguments = listOf(
                                navArgument("mode") { type = NavType.StringType },
                                navArgument("id") { type = NavType.IntType },
                                navArgument("targetAyah") { type = NavType.IntType }
                            )
                        ) { entry ->
                            val mode = entry.arguments?.getString("mode") ?: "surah"
                            val id = entry.arguments?.getInt("id") ?: 1
                            val targetAyah = entry.arguments?.getInt("targetAyah") ?: 1
                            QuranReaderScreen(
                                mode = mode,
                                id = id,
                                targetAyah = targetAyah,
                                preferences = preferences,
                                surahs = surahs,
                                bookmarks = bookmarks,
                                viewModel = viewModel,
                                onNavigate = { nextMode, nextId, nextAyah ->
                                    navController.navigate(AppRoutes.reader(nextMode, nextId, nextAyah)) {
                                        popUpTo(AppRoutes.READER) { inclusive = true }
                                    }
                                },
                                onOpenDownloads = { navController.navigate(AppRoutes.DOWNLOADS) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoutes.SEARCH) {
                            SearchScreen(
                                query = searchQuery,
                                isSearching = isSearching,
                                results = searchResults,
                                history = searchHistory,
                                onQueryChange = viewModel::updateSearchQuery,
                                onSubmitQuery = viewModel::submitSearchQuery,
                                onDeleteHistory = viewModel::deleteSearchHistory,
                                onClearHistory = viewModel::clearSearchHistory,
                                onOpenVerse = { surahNum, ayahNum ->
                                    navController.navigate(AppRoutes.reader("surah", surahNum, ayahNum))
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoutes.DOWNLOADS) {
                            OfflineDownloadsScreen(
                                downloads = downloads,
                                totalAyahsInstalled = totalAyahsInstalled,
                                datasetProgress = datasetProgress,
                                auditReport = auditReport,
                                isImporting = isImporting,
                                onRefreshAudit = viewModel::refreshIntegrityAudit,
                                onImportJson = viewModel::importDatasetJson,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoutes.CREDITS) {
                            CreditsScreen(onBack = { navController.popBackStack() })
                        }

                        // Quran Learning Academy (কুরআন শিক্ষা)
                        composable(AppRoutes.ACADEMY) {
                            AcademyDashboardScreen(
                                progressList = academyProgress,
                                stats = academyStats,
                                onNavigateRoute = { route -> navController.navigate(route) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoutes.ACADEMY_LETTERS) {
                            ArabicLettersGridScreen(
                                progressList = academyProgress,
                                onOpenLetter = { code -> navController.navigate(AppRoutes.academyLetter(code)) },
                                onOpenConfused = { navController.navigate(AppRoutes.ACADEMY_CONFUSED) },
                                onOpenForms = { navController.navigate(AppRoutes.ACADEMY_FORMS) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = AppRoutes.ACADEMY_LETTER_DETAIL,
                            arguments = listOf(navArgument("code") { type = NavType.StringType })
                        ) { entry ->
                            val code = entry.arguments?.getString("code") ?: "alif"
                            ArabicLetterDetailScreen(
                                letterCode = code,
                                progressList = academyProgress,
                                onMarkVisited = viewModel::markLessonVisited,
                                onToggleComplete = viewModel::setLessonCompleted,
                                onOpenLetter = { nextCode ->
                                    navController.navigate(AppRoutes.academyLetter(nextCode)) {
                                        popUpTo(AppRoutes.ACADEMY_LETTER_DETAIL) { inclusive = true }
                                    }
                                },
                                onOpenQuranVerse = { s, a -> navController.navigate(AppRoutes.reader("surah", s, a)) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoutes.ACADEMY_CONFUSED) {
                            ConfusedPairsScreen(onBack = { navController.popBackStack() })
                        }

                        composable(AppRoutes.ACADEMY_FORMS) {
                            LetterFormsScreen(
                                onOpenLetter = { code -> navController.navigate(AppRoutes.academyLetter(code)) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoutes.ACADEMY_MAKHARIJ) {
                            MakharijScreen(
                                progressList = academyProgress,
                                onMarkVisited = viewModel::markLessonVisited,
                                onToggleComplete = viewModel::setLessonCompleted,
                                onOpenQuiz = { navController.navigate(AppRoutes.academyQuiz("makharij")) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoutes.ACADEMY_SIFAAT) {
                            SifaatScreen(
                                onOpenQuranVerse = { s, a -> navController.navigate(AppRoutes.reader("surah", s, a)) },
                                onOpenQuiz = { navController.navigate(AppRoutes.academyQuiz("sifaat")) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoutes.ACADEMY_TAJWEED) {
                            TajweedHubScreen(
                                progressList = academyProgress,
                                onOpenLesson = { id -> navController.navigate(AppRoutes.academyLesson(id)) },
                                onOpenQuiz = { mod -> navController.navigate(AppRoutes.academyQuiz(mod)) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = AppRoutes.ACADEMY_LESSON,
                            arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                        ) { entry ->
                            val lessonId = entry.arguments?.getString("lessonId") ?: "intro_start"
                            LessonDetailScreen(
                                lessonId = lessonId,
                                progressList = academyProgress,
                                onMarkVisited = viewModel::markLessonVisited,
                                onToggleComplete = viewModel::setLessonCompleted,
                                onOpenLesson = { nextId ->
                                    navController.navigate(AppRoutes.academyLesson(nextId)) {
                                        popUpTo(AppRoutes.ACADEMY_LESSON) { inclusive = true }
                                    }
                                },
                                onOpenQuiz = { mod -> navController.navigate(AppRoutes.academyQuiz(mod)) },
                                onOpenQuranVerse = { s, a -> navController.navigate(AppRoutes.reader("surah", s, a)) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = AppRoutes.ACADEMY_QUIZ,
                            arguments = listOf(navArgument("moduleId") { type = NavType.StringType })
                        ) { entry ->
                            val moduleId = entry.arguments?.getString("moduleId") ?: "all"
                            AcademyQuizScreen(
                                moduleId = moduleId,
                                onSubmitScore = viewModel::submitQuizResult,
                                onOpenProgress = { navController.navigate(AppRoutes.ACADEMY_PROGRESS) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoutes.ACADEMY_PROGRESS) {
                            AcademyProgressScreen(
                                progressList = academyProgress,
                                attempts = academyAttempts,
                                stats = academyStats,
                                onOpenRoute = { route -> navController.navigate(route) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // Islamic Utilities (Stage 2.7)
                        composable(AppRoutes.CALENDAR) {
                            IslamicCalendarScreen(
                                location = selectedLocation,
                                calcPrefs = calcPrefs,
                                overrides = hijriOverrides,
                                onUpdateCalcPrefs = utilitiesViewModel::updateCalcPrefs,
                                onSaveOverride = utilitiesViewModel::saveHijriOverride,
                                onDeleteOverride = utilitiesViewModel::removeHijriOverride,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoutes.PRAYER_TIMES) {
                            val context = androidx.compose.ui.platform.LocalContext.current
                            PrayerTimesScreen(
                                locations = utilityLocations,
                                selectedLocation = selectedLocation,
                                calcPrefs = calcPrefs,
                                notificationPrefs = notificationPrefs,
                                hijriOverrides = hijriOverrides,
                                monthTimetable = monthTimetable,
                                isSyncing = isUtilitiesSyncing,
                                onSelectLocation = utilitiesViewModel::selectLocation,
                                onRequestGpsFix = { utilitiesViewModel.captureSingleGpsFix(context) },
                                onAddCustomCity = utilitiesViewModel::addCustomLocation,
                                onUpdateCalcPrefs = utilitiesViewModel::updateCalcPrefs,
                                onUpdateNotificationPrefs = { prefs ->
                                    utilitiesViewModel.updateNotificationPrefs(context, prefs)
                                },
                                onSyncRemote = { utilitiesViewModel.ensureCurrentMonthCached(tryRemoteApi = true) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(AppRoutes.QIBLA) {
                            val context = androidx.compose.ui.platform.LocalContext.current
                            QiblaCompassScreen(
                                locations = utilityLocations,
                                selectedLocation = selectedLocation,
                                onSelectLocation = utilitiesViewModel::selectLocation,
                                onRequestGpsFix = { utilitiesViewModel.captureSingleGpsFix(context) },
                                onAddCustomCity = utilitiesViewModel::addCustomLocation,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
