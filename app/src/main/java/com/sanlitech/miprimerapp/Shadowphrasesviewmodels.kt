package com.sanlitech.miprimerapp

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// ─── DATA CLASSES DE SOPORTE ───────────────────────────────────

data class AppStatistics(
    val currentStreak: Int = 0,
    val totalPracticed: Int = 0,
    val progressByLevel: Map<String, Float> = emptyMap()
)

// ─── PRACTICE VIEW MODEL ───────────────────────────────────────

class PracticeViewModel : ViewModel() {

    private val _currentPhrase = MutableStateFlow<ShadowPhrase?>(
        ALL_SHADOW_PHRASES.firstOrNull()
    )
    val currentPhrase: StateFlow<ShadowPhrase?> = _currentPhrase

    private val _showTranslation = MutableStateFlow(false)
    val showTranslation: StateFlow<Boolean> = _showTranslation

    private val _progress = MutableStateFlow(0f)
    val progress: StateFlow<Float> = _progress

    fun playAudio() {
        // TODO: implementar reproducción de audio con TTS o MediaPlayer
    }

    fun toggleTranslation() {
        _showTranslation.value = !_showTranslation.value
    }

    fun recordPronunciation() {
        // TODO: implementar grabación con SpeechRecognizer
    }

    fun markDifficulty(quality: Int) {
        // quality: 1=difícil, 3=media, 5=fácil
        val phrases = ALL_SHADOW_PHRASES
        val currentIndex = phrases.indexOf(_currentPhrase.value)
        val nextIndex = (currentIndex + 1).coerceAtMost(phrases.size - 1)
        _currentPhrase.value = phrases.getOrNull(nextIndex)
        _progress.value = (nextIndex + 1f) / phrases.size
        _showTranslation.value = false
    }
}

// ─── PROGRESS VIEW MODEL ───────────────────────────────────────

class ProgressViewModel : ViewModel() {

    private val _userProgress = MutableStateFlow(
        UserProgress(
            userId = "user_local",
            currentLevel = "B1",
            preferredAccent = "US"
        )
    )
    val userProgress: StateFlow<UserProgress> = _userProgress

    private val _levelProgress = MutableStateFlow(0f)
    val levelProgress: StateFlow<Float> = _levelProgress

    private val _statistics = MutableStateFlow(
        AppStatistics(
            currentStreak = 0,
            totalPracticed = 0,
            progressByLevel = mapOf(
                "A1" to 0f, "A2" to 0f,
                "B1" to 0f, "B2" to 0f,
                "C1" to 0f, "C2" to 0f
            )
        )
    )
    val statistics: StateFlow<AppStatistics> = _statistics
}

// ─── SEARCH VIEW MODEL ─────────────────────────────────────────

class SearchViewModel : ViewModel() {

    private val _searchResults = MutableStateFlow<List<ShadowPhrase>>(emptyList())
    val searchResults: StateFlow<List<ShadowPhrase>> = _searchResults

    val filterLevel = MutableStateFlow<String?>(null)
    val filterCategory = MutableStateFlow<String?>(null)
    val filterAccent = MutableStateFlow<String?>(null)

    fun search(query: String) {
        _searchResults.value = if (query.isBlank()) {
            emptyList()
        } else {
            ALL_SHADOW_PHRASES.filter { phrase ->
                phrase.text.contains(query, ignoreCase = true) ||
                        phrase.translation.contains(query, ignoreCase = true)
            }.let { results ->
                filterLevel.value?.let { level -> results.filter { it.cefrLevel == level } }
                    ?: results
            }.let { results ->
                filterCategory.value?.let { cat -> results.filter { it.category == cat } }
                    ?: results
            }.let { results ->
                filterAccent.value?.let { acc -> results.filter { it.accent == acc } }
                    ?: results
            }
        }
    }
}

// ─── SETTINGS VIEW MODEL ───────────────────────────────────────

class SettingsViewModel : ViewModel() {

    private val _preferredAccent = MutableStateFlow("US")
    val preferredAccent: StateFlow<String> = _preferredAccent

    private val _currentLevel = MutableStateFlow("B1")
    val currentLevel: StateFlow<String> = _currentLevel

    private val _notificationsEnabled = MutableStateFlow(false)
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled

    fun setAccent(accent: String) {
        _preferredAccent.value = accent
    }

    fun setLevel(level: String) {
        _currentLevel.value = level
    }

    fun setNotifications(enabled: Boolean) {
        _notificationsEnabled.value = enabled
    }

    fun exportProgress() {
        // TODO: exportar progreso a JSON o CSV
    }

    fun resetProgress() {
        _currentLevel.value = "A1"
        _preferredAccent.value = "US"
        _notificationsEnabled.value = false
    }
}