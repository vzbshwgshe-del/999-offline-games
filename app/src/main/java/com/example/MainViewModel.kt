package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.Immutable
import com.example.audio.ArcadeFeedback
import com.example.data.AppDatabase
import com.example.data.AppLanguage
import com.example.data.AppPreferences
import com.example.data.FrameRateOption
import com.example.data.GraphicsQuality
import com.example.data.GameCategory
import com.example.data.GameRepository
import com.example.data.GameWithProgress
import com.example.data.SettingsState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    HUB("Arcade"),
    FAVORITES("Library"),
    SETTINGS("Settings")
}

@Immutable
data class ArcadeUiState(
    val allGames: List<GameWithProgress> = emptyList(),
    val filteredGames: List<GameWithProgress> = emptyList(),
    val favoriteGames: List<GameWithProgress> = emptyList(),
    val recentGames: List<GameWithProgress> = emptyList(),
    val topScoreGames: List<GameWithProgress> = emptyList(),
    val selectedCategory: GameCategory? = null,
    val searchQuery: String = "",
    val activeTab: AppTab = AppTab.HUB,
    val activeGameId: String? = null,
    val settings: SettingsState = SettingsState()
) {
    val activeGame: GameWithProgress? get() = allGames.firstOrNull { it.item.id == activeGameId }
    val playedCount: Int get() = allGames.count { it.playCount > 0 || it.lastPlayedAt > 0L }
    val totalPlays: Int get() = allGames.sumOf { it.playCount }
    val totalWins: Int get() = allGames.sumOf { it.winCount }
    val continueGame: GameWithProgress? get() = recentGames.firstOrNull() ?: allGames.firstOrNull()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repo = GameRepository(db.gameRecordDao())
    private val prefs = AppPreferences(application)
    val feedback = ArcadeFeedback(application)

    private val _selectedCategory = MutableStateFlow<GameCategory?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _activeTab = MutableStateFlow(AppTab.HUB)
    private val _activeGameId = MutableStateFlow<String?>(null)

    private val localBestCache = mutableMapOf<String, Int>()

    val uiState: StateFlow<ArcadeUiState> = combine(
        repo.gamesWithProgress,
        _selectedCategory,
        _searchQuery,
        _activeTab,
        _activeGameId,
        prefs.settings
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        val games = arr[0] as List<GameWithProgress>
        val category = arr[1] as GameCategory?
        val query = arr[2] as String
        val tab = arr[3] as AppTab
        val activeId = arr[4] as String?
        val settings = arr[5] as SettingsState

        feedback.soundEnabled = settings.soundEnabled
        feedback.hapticsEnabled = settings.hapticsEnabled
        games.forEach { localBestCache[it.item.id] = it.bestScore }

        val q = query.trim().lowercase()
        val filtered = games.filter { g ->
            val catMatch = category == null || g.item.category == category
            val textMatch = q.isEmpty() ||
                g.item.title.lowercase().contains(q) ||
                g.item.tagline.lowercase().contains(q) ||
                g.item.category.displayName.lowercase().contains(q)
            catMatch && textMatch
        }

        ArcadeUiState(
            allGames = games,
            filteredGames = filtered,
            favoriteGames = games.filter { it.isFavorite },
            recentGames = games.filter { it.lastPlayedAt > 0L }.sortedByDescending { it.lastPlayedAt }.take(10),
            topScoreGames = games.filter { it.bestScore > 0 }.sortedByDescending { it.bestScore }.take(10),
            selectedCategory = category,
            searchQuery = query,
            activeTab = tab,
            activeGameId = activeId,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ArcadeUiState()
    )

    fun selectCategory(category: GameCategory?) {
        _selectedCategory.value = category
        feedback.tap()
    }

    fun updateSearch(query: String) {
        _searchQuery.value = query
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
        feedback.tap()
    }

    fun launchGame(gameId: String) {
        _activeGameId.value = gameId
        feedback.tap()
        viewModelScope.launch { repo.markPlayed(gameId) }
    }

    fun launchRandomGame() {
        val list = uiState.value.allGames
        if (list.isNotEmpty()) {
            launchGame(list.random().item.id)
        }
    }

    fun closeGame() {
        _activeGameId.value = null
    }

    fun toggleFavorite(gameId: String) {
        feedback.flip()
        viewModelScope.launch { repo.toggleFavorite(gameId) }
    }

    fun recordResultSyncCheck(gameId: String, score: Int, won: Boolean): Boolean {
        val prevBest = localBestCache[gameId] ?: 0
        val meta = uiState.value.allGames.firstOrNull { it.item.id == gameId }?.item
        val isNewBest = when {
            score <= 0 -> false
            prevBest == 0 -> true
            meta?.lowerIsBetter == true -> score < prevBest
            else -> score > prevBest
        }
        if (isNewBest) localBestCache[gameId] = score
        viewModelScope.launch { repo.recordResult(gameId, score, won) }
        return isNewBest
    }

    fun toggleSound() {
        val next = !prefs.settings.value.soundEnabled
        prefs.setSoundEnabled(next)
        feedback.soundEnabled = next
        if (next) feedback.score()
    }

    fun toggleHaptics() {
        val next = !prefs.settings.value.hapticsEnabled
        prefs.setHapticsEnabled(next)
        feedback.hapticsEnabled = next
        if (next) feedback.vibrate(com.example.audio.HapticType.MEDIUM)
    }

    fun setFrameRate(option: FrameRateOption) {
        prefs.setFrameRate(option)
    }

    fun setGraphicsQuality(quality: GraphicsQuality) {
        prefs.setGraphicsQuality(quality)
    }

    fun setLanguage(language: AppLanguage) {
        prefs.setLanguage(language)
    }

    fun resetAllProgress() {
        localBestCache.clear()
        feedback.error()
        viewModelScope.launch { repo.resetAllProgress() }
    }
}
