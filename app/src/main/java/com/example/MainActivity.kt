package com.example

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.view.Window
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppLanguage
import com.example.data.AppPreferences
import com.example.data.FrameRatePolicy
import com.example.ui.components.GameStageShell
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HubScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.ArcadeTheme
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun attachBaseContext(newBase: Context) {
        val languageTag = AppPreferences.languageFrom(newBase).languageTag
        if (languageTag == null) {
            super.attachBaseContext(newBase)
        } else {
            val configuration = Configuration(newBase.resources.configuration)
            configuration.setLocale(Locale.forLanguageTag(languageTag))
            super.attachBaseContext(newBase.createConfigurationContext(configuration))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        @Suppress("DEPRECATION")
        val displayRefreshRate = windowManager.defaultDisplay.supportedModes
            .maxOfOrNull { it.refreshRate }
            ?: windowManager.defaultDisplay.refreshRate
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            ArcadeTheme(graphicsQuality = state.settings.graphicsQuality) {
                ArcadeApp(
                    state = state,
                    viewModel = viewModel,
                    window = window,
                    displayRefreshRate = displayRefreshRate,
                    onLanguageChanged = { language ->
                        viewModel.setLanguage(language)
                        recreate()
                    }
                )
            }
        }
    }
}

@Composable
private fun ArcadeApp(
    state: ArcadeUiState,
    viewModel: MainViewModel,
    window: Window,
    displayRefreshRate: Float,
    onLanguageChanged: (AppLanguage) -> Unit
) {
    LaunchedEffect(state.settings.frameRate, displayRefreshRate) {
        val attributes = window.attributes
        attributes.preferredRefreshRate =
            FrameRatePolicy.preferredRefreshRate(state.settings.frameRate, displayRefreshRate)
        window.attributes = attributes
    }
    val saveableStateHolder = rememberSaveableStateHolder()
    val activeGame = state.activeGame
    if (activeGame != null) {
        GameStageShell(
            game = activeGame,
            soundEnabled = state.settings.soundEnabled,
            feedback = viewModel.feedback,
            onToggleSound = viewModel::toggleSound,
            onToggleFavorite = { viewModel.toggleFavorite(activeGame.item.id) },
            onRecordResult = { score, won ->
                viewModel.recordResultSyncCheck(activeGame.item.id, score, won)
            },
            onBack = viewModel::closeGame
        )
        return
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val isExpanded = maxWidth >= 600.dp
        val gridColumns = when {
            maxWidth >= 900.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }

        if (isExpanded) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                NavigationRail(containerColor = NightIndigo) {
                    AppTab.entries.forEach { tab ->
                        val selected = state.activeTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = { Icon(tabIcon(tab, selected), contentDescription = stringResource(tabLabelResource(tab))) },
                            label = { Text(stringResource(tabLabelResource(tab))) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = NeonCyan,
                                selectedTextColor = NeonCyan,
                                indicatorColor = ElevatedSlate,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    saveableStateHolder.SaveableStateProvider(state.activeTab.name) {
                        TabContent(state, gridColumns, viewModel, onLanguageChanged, displayRefreshRate)
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = ObsidianBg,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(
                        containerColor = NightIndigo,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = state.activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { Icon(tabIcon(tab, selected), contentDescription = stringResource(tabLabelResource(tab))) },
                                label = { Text(stringResource(tabLabelResource(tab))) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NeonCyan,
                                    selectedTextColor = NeonCyan,
                                    indicatorColor = ElevatedSlate,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextPrimary.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    saveableStateHolder.SaveableStateProvider(state.activeTab.name) {
                        TabContent(state, gridColumns, viewModel, onLanguageChanged, displayRefreshRate)
                    }
                }
            }
        }
    }
}

@Composable
private fun TabContent(
    state: ArcadeUiState,
    gridColumns: Int,
    viewModel: MainViewModel,
    onLanguageChanged: (AppLanguage) -> Unit,
    displayRefreshRate: Float
) {
    when (state.activeTab) {
        AppTab.HUB -> HubScreen(
            state = state,
            columns = gridColumns,
            onSelectCategory = viewModel::selectCategory,
            onSearchChange = viewModel::updateSearch,
            onLaunchGame = viewModel::launchGame,
            onLaunchRandom = viewModel::launchRandomGame,
            onToggleFavorite = viewModel::toggleFavorite
        )
        AppTab.FAVORITES -> FavoritesScreen(
            state = state,
            onLaunchGame = viewModel::launchGame,
            onToggleFavorite = viewModel::toggleFavorite
        )
        AppTab.SETTINGS -> SettingsScreen(
            state = state,
            availableFrameRates = FrameRatePolicy.supportedOptions(displayRefreshRate),
            onToggleSound = viewModel::toggleSound,
            onToggleHaptics = viewModel::toggleHaptics,
            onFrameRateChange = viewModel::setFrameRate,
            onGraphicsQualityChange = viewModel::setGraphicsQuality,
            onLanguageChange = onLanguageChanged,
            onResetProgress = viewModel::resetAllProgress
        )
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.HUB -> if (selected) Icons.Filled.SportsEsports else Icons.Outlined.SportsEsports
    AppTab.FAVORITES -> if (selected) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder
    AppTab.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
}

private fun tabLabelResource(tab: AppTab) = when (tab) {
    AppTab.HUB -> R.string.tab_arcade
    AppTab.FAVORITES -> R.string.tab_library
    AppTab.SETTINGS -> R.string.tab_settings
}
