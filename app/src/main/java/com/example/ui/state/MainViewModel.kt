package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.academy.data.AcademyProgressRepository
import com.example.data.local.entity.AcademyStatsEntity
import com.example.data.local.entity.AyahEntity
import com.example.data.local.entity.BookmarkEntity
import com.example.data.local.entity.DownloadEntity
import com.example.data.local.entity.DuaEntity
import com.example.data.local.entity.JuzEntity
import com.example.data.local.entity.LessonProgressEntity
import com.example.data.local.entity.PageEntity
import com.example.data.local.entity.QuizAttemptEntity
import com.example.data.local.entity.QariEntity
import com.example.data.local.entity.ReadingProgressEntity
import com.example.data.local.entity.SearchHistoryEntity
import com.example.data.local.entity.SurahEntity
import com.example.data.local.entity.TafsirEntity
import com.example.data.local.entity.TasbihCounterEntity
import com.example.data.local.entity.TranslationEntity
import com.example.data.local.entity.TranslationLanguageEntity
import com.example.data.integrity.IntegrityAuditReport
import com.example.data.preferences.AppThemeStyle
import com.example.data.preferences.AppearanceMode
import com.example.data.preferences.ArabicFontOption
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.AlQuranRepository
import com.example.data.repository.BundledImportProgress
import com.example.data.repository.ImportResult
import com.example.data.repository.SearchResultGroup
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AudioPlayerUiState(
    val selectedSurahNumber: Int = 1,
    val selectedQariId: String = "alafasy",
    val isPlaying: Boolean = false,
    val noticeMessage: String? = null
)

class MainViewModel(
    private val repository: AlQuranRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val academyRepository: AcademyProgressRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    val surahs: StateFlow<List<SurahEntity>> = repository.allSurahs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val juzList: StateFlow<List<JuzEntity>> = repository.allJuz
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pages: StateFlow<List<PageEntity>> = repository.allPages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalAyahsInstalled: StateFlow<Int> = repository.totalAyahsInstalled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val languages: StateFlow<List<TranslationLanguageEntity>> = repository.allLanguages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val readingProgress: StateFlow<ReadingProgressEntity?> = repository.readingProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val qaris: StateFlow<List<QariEntity>> = repository.qaris
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val duas: StateFlow<List<DuaEntity>> = repository.allDuas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloads: StateFlow<List<DownloadEntity>> = repository.downloads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasbihCounters: StateFlow<List<TasbihCounterEntity>> = repository.tasbihCounters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchHistory: StateFlow<List<SearchHistoryEntity>> = repository.searchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val academyProgress: StateFlow<List<LessonProgressEntity>> = academyRepository.allProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val academyAttempts: StateFlow<List<QuizAttemptEntity>> = academyRepository.quizAttempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val academyStats: StateFlow<AcademyStatsEntity?> = academyRepository.stats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SearchResultGroup>>(emptyList())
    val searchResults: StateFlow<List<SearchResultGroup>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _audioState = MutableStateFlow(AudioPlayerUiState())
    val audioState: StateFlow<AudioPlayerUiState> = _audioState.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isImporting = MutableStateFlow(false)
    val isImporting: StateFlow<Boolean> = _isImporting.asStateFlow()

    val datasetProgress: StateFlow<BundledImportProgress> = repository.bundledLoader.progress

    private val _auditReport = MutableStateFlow<IntegrityAuditReport?>(null)
    val auditReport: StateFlow<IntegrityAuditReport?> = _auditReport.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _auditReport.value = repository.runIntegrityAudit()
        }
    }

    fun refreshIntegrityAudit() = viewModelScope.launch {
        _auditReport.value = repository.runIntegrityAudit()
        val r = _auditReport.value
        if (r != null) {
            _statusBanner.value = if (r.isComplete) {
                "Integrity verified: ${r.surahCount} Surahs, ${r.ayahCount} ayahs, ${r.juzCount} Juz, ${r.pageCount} pages, BN ${r.bengaliCount}, EN ${r.englishCount}."
            } else {
                "Dataset incomplete: ${r.ayahCount}/6236 ayahs, BN ${r.bengaliCount}, EN ${r.englishCount}."
            }
        }
    }

    // Reader streams
    fun observeAyahsBySurah(surahNumber: Int) = repository.observeAyahsBySurah(surahNumber)
    fun observeAyahsByJuz(juzNumber: Int) = repository.observeAyahsByJuz(juzNumber)
    fun observeAyahsByPage(pageNumber: Int) = repository.observeAyahsByPage(pageNumber)
    fun observeTranslations(mode: String, id: Int, langCode: String) = when (mode) {
        "juz" -> repository.observeTranslationsForJuz(id, langCode)
        "page" -> repository.observeTranslationsForPage(id, langCode)
        else -> repository.observeTranslationsForSurah(id, langCode)
    }
    fun observeTafsir(surahNumber: Int, ayahNumber: Int) =
        repository.observeTafsirForAyah(surahNumber, ayahNumber)

    // Preferences actions
    fun setThemeStyle(style: AppThemeStyle) = viewModelScope.launch {
        preferencesRepository.setThemeStyle(style)
    }

    fun setAppearanceMode(mode: AppearanceMode) = viewModelScope.launch {
        preferencesRepository.setAppearanceMode(mode)
    }

    fun setArabicFont(font: ArabicFontOption) = viewModelScope.launch {
        preferencesRepository.setArabicFont(font)
    }

    fun setArabicFontSize(sizeSp: Float) = viewModelScope.launch {
        preferencesRepository.setArabicFontSize(sizeSp)
    }

    fun setTranslationFontSize(sizeSp: Float) = viewModelScope.launch {
        preferencesRepository.setTranslationFontSize(sizeSp)
    }

    fun setPrimaryLanguage(code: String) = viewModelScope.launch {
        preferencesRepository.setPrimaryLanguage(code)
    }

    fun setSecondaryLanguage(code: String) = viewModelScope.launch {
        preferencesRepository.setSecondaryLanguage(code)
    }

    fun setShowDualTranslation(show: Boolean) = viewModelScope.launch {
        preferencesRepository.setShowDualTranslation(show)
    }

    fun setDailyGoal(goal: Int) = viewModelScope.launch {
        preferencesRepository.setDailyAyahGoal(goal)
    }

    fun setTasbihHaptics(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setTasbihHaptics(enabled)
    }

    fun setPreferredQari(qariId: String) = viewModelScope.launch {
        preferencesRepository.setPreferredQari(qariId)
        _audioState.value = _audioState.value.copy(selectedQariId = qariId)
    }

    fun setPlaybackSpeed(speed: Float) = viewModelScope.launch {
        preferencesRepository.setPlaybackSpeed(speed)
    }

    fun cycleRepeatMode() = viewModelScope.launch {
        val current = preferences.value.repeatMode
        val next = when (current) {
            "NONE" -> "VERSE"
            "VERSE" -> "SURAH"
            else -> "NONE"
        }
        preferencesRepository.setRepeatMode(next)
    }

    fun setRemindersEnabled(enabled: Boolean) = viewModelScope.launch {
        preferencesRepository.setRemindersEnabled(enabled)
    }

    // Bookmarks & Progress
    fun toggleBookmark(ayah: AyahEntity, surahName: String) = viewModelScope.launch {
        val added = repository.toggleBookmark(
            surahNumber = ayah.surahNumber,
            ayahNumber = ayah.ayahNumber,
            surahName = surahName,
            arabicSnippet = ayah.arabicText.take(80)
        )
        _statusBanner.value = if (added) "Bookmarked ${surahName} ${ayah.surahNumber}:${ayah.ayahNumber}" else "Bookmark removed"
    }

    fun removeBookmark(ayahId: String) = viewModelScope.launch {
        repository.removeBookmark(ayahId)
    }

    fun markLastRead(surahNumber: Int, ayahNumber: Int, juzNumber: Int, pageNumber: Int) = viewModelScope.launch {
        repository.updateLastRead(surahNumber, ayahNumber, juzNumber, pageNumber, incrementTodayCount = false)
    }

    // Dua & Tasbih
    fun toggleDuaBookmark(dua: DuaEntity) = viewModelScope.launch {
        repository.toggleDuaBookmark(dua.id, !dua.isBookmarked)
    }

    fun incrementTasbih(counter: TasbihCounterEntity) = viewModelScope.launch {
        repository.incrementTasbih(counter)
    }

    fun resetTasbih(counter: TasbihCounterEntity) = viewModelScope.launch {
        repository.resetTasbih(counter)
    }

    fun addCustomTasbih(arabic: String, transliteration: String, meaning: String, target: Int) = viewModelScope.launch {
        if (transliteration.isNotBlank()) {
            repository.addCustomTasbih(arabic, transliteration, meaning, target)
            _statusBanner.value = "Added custom counter: $transliteration"
        }
    }

    fun deleteCustomTasbih(id: String) = viewModelScope.launch {
        repository.deleteCustomTasbih(id)
    }

    // Search
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            _isSearching.value = true
            _searchResults.value = repository.searchOffline(query)
            _isSearching.value = false
        }
    }

    fun submitSearchQuery(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            _isSearching.value = true
            repository.saveSearchQuery(query)
            _searchResults.value = repository.searchOffline(query)
            _isSearching.value = false
        }
    }

    fun deleteSearchHistory(query: String) = viewModelScope.launch {
        repository.deleteSearchQuery(query)
    }

    fun clearSearchHistory() = viewModelScope.launch {
        repository.clearSearchHistory()
    }

    // Audio player selection (honest state — never fabricates audio playback)
    fun selectAudioSurah(surahNumber: Int) {
        _audioState.value = _audioState.value.copy(
            selectedSurahNumber = surahNumber,
            isPlaying = false,
            noticeMessage = "Audio source pending configuration. Connect a verified licensed recitation CDN (Media3 Stage 5) or import offline Surah MP3 files."
        )
    }

    fun stepAudioSurah(delta: Int) {
        val next = (_audioState.value.selectedSurahNumber + delta).coerceIn(1, 114)
        selectAudioSurah(next)
    }

    fun attemptTogglePlayback() {
        _audioState.value = _audioState.value.copy(
            isPlaying = false,
            noticeMessage = "No verified audio file downloaded yet for Surah ${_audioState.value.selectedSurahNumber}. Playback stays paused until a verified recitation source is configured."
        )
    }

    fun clearAudioNotice() {
        _audioState.value = _audioState.value.copy(noticeMessage = null)
    }

    // Dataset import via SAF JSON
    fun importDatasetJson(jsonContent: String) = viewModelScope.launch {
        _isImporting.value = true
        when (val result = repository.importDatasetJson(jsonContent)) {
            is ImportResult.Success -> {
                _statusBanner.value = result.message
                _auditReport.value = repository.runIntegrityAudit()
            }
            is ImportResult.Error -> _statusBanner.value = result.reason
        }
        _isImporting.value = false
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    // Quran Learning Academy actions
    fun markLessonVisited(lessonId: String, levelNumber: Int, moduleId: String) = viewModelScope.launch {
        academyRepository.markLessonVisited(lessonId, levelNumber, moduleId)
    }

    fun setLessonCompleted(lessonId: String, levelNumber: Int, moduleId: String, completed: Boolean) = viewModelScope.launch {
        academyRepository.setLessonCompleted(lessonId, levelNumber, moduleId, completed)
        _statusBanner.value = if (completed) "পাঠ সম্পন্ন হয়েছে (Lesson marked complete)" else "পাঠটি পুনরায় অনুশীলনে রাখা হয়েছে"
    }

    fun recordAudioReviewed(lessonId: String, levelNumber: Int, moduleId: String) = viewModelScope.launch {
        academyRepository.recordAudioReviewed(lessonId, levelNumber, moduleId)
    }

    fun submitQuizResult(moduleId: String, lessonId: String, score: Int, totalQuestions: Int) = viewModelScope.launch {
        academyRepository.recordQuizResult(moduleId, lessonId, score, totalQuestions)
    }

    class Factory(
        private val repository: AlQuranRepository,
        private val preferencesRepository: UserPreferencesRepository,
        private val academyRepository: AcademyProgressRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository, preferencesRepository, academyRepository) as T
        }
    }
}
