package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ArcadeTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                ArcadeApp(state = state, viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun ArcadeApp(state: ArcadeUiState, viewModel: MainViewModel) {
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
                            icon = { Icon(tabIcon(tab, selected), contentDescription = tab.label) },
                            label = { Text(tab.label) },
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
                    TabContent(state, gridColumns, viewModel)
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
                                icon = { Icon(tabIcon(tab, selected), contentDescription = tab.label) },
                                label = { Text(tab.label) },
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
                    TabContent(state, gridColumns, viewModel)
                }
            }
        }
    }
}

@Composable
private fun TabContent(
    state: ArcadeUiState,
    gridColumns: Int,
    viewModel: MainViewModel
) {
    Crossfade(targetState = state.activeTab, label = "tab_crossfade") { tab ->
        when (tab) {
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
                onToggleSound = viewModel::toggleSound,
                onToggleHaptics = viewModel::toggleHaptics,
                onResetProgress = viewModel::resetAllProgress
            )
        }
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.HUB -> if (selected) Icons.Filled.SportsEsports else Icons.Outlined.SportsEsports
    AppTab.FAVORITES -> if (selected) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder
    AppTab.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
}
