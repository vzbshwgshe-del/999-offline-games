package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ArcadeUiState
import com.example.R
import com.example.data.AppLanguage
import com.example.data.FrameRateOption
import com.example.data.GraphicsQuality
import com.example.ui.components.NeonPanel
import com.example.ui.theme.AcidMint
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NightIndigo
import com.example.ui.theme.TextOnNeon
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    state: ArcadeUiState,
    availableFrameRates: List<FrameRateOption>,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onFrameRateChange: (FrameRateOption) -> Unit,
    onGraphicsQualityChange: (GraphicsQuality) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onResetProgress: () -> Unit
) {
    var confirmReset by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(stringResource(R.string.settings_subtitle), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }

        item {
            ToggleCard(
                title = stringResource(R.string.sound_effects),
                subtitle = stringResource(R.string.sound_effects_description),
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                accent = NeonCyan,
                checked = state.settings.soundEnabled,
                tag = "settings_sound_switch",
                onToggle = onToggleSound
            )
        }

        item {
            ToggleCard(
                title = stringResource(R.string.haptic_feedback),
                subtitle = stringResource(R.string.haptic_feedback_description),
                icon = Icons.Default.Vibration,
                accent = AcidMint,
                checked = state.settings.hapticsEnabled,
                tag = "settings_haptics_switch",
                onToggle = onToggleHaptics
            )
        }

        item {
            SliderChoiceCard(
                title = stringResource(R.string.frame_rate_title),
                subtitle = stringResource(R.string.frame_rate_description),
                selected = state.settings.frameRate.takeIf { it in availableFrameRates }
                    ?: availableFrameRates.last(),
                choices = availableFrameRates.map { option ->
                    option to when (option) {
                        FrameRateOption.AUTO -> R.string.frame_rate_auto
                        FrameRateOption.FPS_30 -> R.string.frame_rate_30
                        FrameRateOption.FPS_60 -> R.string.frame_rate_60
                        FrameRateOption.FPS_90 -> R.string.frame_rate_90
                    }
                },
                tag = "settings_fps_slider",
                onSelected = onFrameRateChange
            )
        }

        item {
            SliderChoiceCard(
                title = stringResource(R.string.graphics_quality_title),
                subtitle = stringResource(R.string.graphics_quality_description),
                selected = state.settings.graphicsQuality,
                choices = listOf(
                    GraphicsQuality.LOW to R.string.quality_low,
                    GraphicsQuality.BALANCED to R.string.quality_balanced,
                    GraphicsQuality.HIGH to R.string.quality_high
                ),
                tag = "settings_quality_slider",
                onSelected = onGraphicsQualityChange
            )
        }

        item {
            LanguageDropdownCard(
                title = stringResource(R.string.language_title),
                subtitle = stringResource(R.string.language_description),
                selected = state.settings.language,
                onSelected = onLanguageChange
            )
        }

        item {
            NeonPanel(accent = AcidMint, borderAlpha = 0.45f, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(AcidMint.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AirplanemodeActive, contentDescription = null, tint = AcidMint)
                        }
                        Column {
                            Text(stringResource(R.string.offline_guarantee), style = MaterialTheme.typography.titleMedium, color = AcidMint)
                            Text(stringResource(R.string.no_internet_permission), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(ElevatedSlate).padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Storage, contentDescription = null, tint = CyberGold, modifier = Modifier.size(18.dp))
                            Text(stringResource(R.string.games_footprint), style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                        Text(stringResource(R.string.storage_size), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = CyberGold)
                    }
                    Text(
                        stringResource(R.string.offline_details),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        item {
            NeonPanel(accent = CoralAlert, borderAlpha = 0.35f, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(stringResource(R.string.reset_progress), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(stringResource(R.string.reset_progress_description), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Button(
                        onClick = { confirmReset = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralAlert.copy(alpha = 0.2f), contentColor = CoralAlert),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(44.dp).testTag("settings_reset_button")
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(4.dp))
                        Text(stringResource(R.string.reset))
                    }
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = NightIndigo,
            title = { Text(stringResource(R.string.reset_confirmation_title), color = TextPrimary) },
            text = { Text(stringResource(R.string.reset_confirmation_body), color = TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmReset = false
                        onResetProgress()
                    },
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text(stringResource(R.string.reset), color = CoralAlert)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text(stringResource(R.string.cancel), color = NeonCyan)
                }
            }
        )
    }
}

@Composable
private fun <T> SliderChoiceCard(
    title: String,
    subtitle: String,
    selected: T,
    choices: List<Pair<T, Int>>,
    tag: String,
    onSelected: (T) -> Unit
) {
    val selectedIndex = choices.indexOfFirst { it.first == selected }.coerceAtLeast(0)
    var sliderValue by remember(choices, selected) { mutableFloatStateOf(selectedIndex.toFloat()) }

    NeonPanel(accent = NeonCyan, borderAlpha = 0.35f, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(
                    stringResource(choices[selectedIndex].second),
                    style = MaterialTheme.typography.titleSmall,
                    color = NeonCyan,
                    modifier = Modifier.testTag("${tag}_value")
                )
            }
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Slider(
                value = sliderValue,
                onValueChange = { value ->
                    sliderValue = value
                    val choice = choices[value.toInt().coerceIn(choices.indices)].first
                    if (choice != selected) onSelected(choice)
                },
                valueRange = 0f..(choices.lastIndex).toFloat(),
                steps = (choices.size - 2).coerceAtLeast(0),
                colors = SliderDefaults.colors(
                    thumbColor = NeonCyan,
                    activeTrackColor = NeonCyan,
                    inactiveTrackColor = ElevatedSlate,
                    activeTickColor = TextOnNeon,
                    inactiveTickColor = TextSecondary
                ),
                modifier = Modifier.fillMaxWidth().testTag(tag)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                choices.forEachIndexed { index, (_, labelResource) ->
                    Text(
                        text = stringResource(labelResource),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (index == selectedIndex) NeonCyan else TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguageDropdownCard(
    title: String,
    subtitle: String,
    selected: AppLanguage,
    onSelected: (AppLanguage) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val choices = listOf(
        AppLanguage.SYSTEM to R.string.language_system,
        AppLanguage.ENGLISH to R.string.language_english,
        AppLanguage.HINDI to R.string.language_hindi
    )
    val selectedLabel = choices.first { it.first == selected }.second

    NeonPanel(accent = NeonCyan, borderAlpha = 0.35f, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Box {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("settings_language_dropdown")
                ) {
                    Text(
                        text = stringResource(selectedLabel),
                        style = MaterialTheme.typography.bodyLarge,
                        color = NeonCyan
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        tint = NeonCyan
                    )
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(NightIndigo)
                ) {
                    choices.forEach { (language, labelResource) ->
                        DropdownMenuItem(
                            text = { Text(stringResource(labelResource), color = TextPrimary) },
                            onClick = {
                                expanded = false
                                onSelected(language)
                            },
                            modifier = Modifier.testTag("settings_language_${language.name.lowercase()}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    checked: Boolean,
    tag: String,
    onToggle: () -> Unit
) {
    NeonPanel(accent = accent, borderAlpha = if (checked) 0.5f else 0.25f, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f).padding(end = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                }
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = { onToggle() },
                modifier = Modifier.testTag(tag),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = TextOnNeon,
                    checkedTrackColor = accent,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = ElevatedSlate
                )
            )
        }
    }
}
