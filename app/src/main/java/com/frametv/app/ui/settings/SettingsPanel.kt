package com.frametv.app.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import com.frametv.app.data.model.BackgroundColor
import com.frametv.app.data.model.DisplaySettings
import com.frametv.app.data.model.MatColor
import com.frametv.app.data.model.MatThickness
import com.frametv.app.data.model.ScalingMode

@Composable
fun SettingsPanel(
    visible: Boolean,
    settings: DisplaySettings,
    onSettingsChanged: (DisplaySettings) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInHorizontally { it },
        exit = fadeOut() + slideOutHorizontally { it },
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Dim scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
            )

            // Settings panel from the right
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(480.dp)
                    .align(Alignment.CenterEnd)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF1A1A1C),
                                Color(0xFF222224)
                            )
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(32.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Display Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Mat Color
                    SettingSection(title = "Mat Color") {
                        OptionRow(
                            options = MatColor.entries.map { it.displayName },
                            selectedIndex = MatColor.entries.indexOf(settings.matColor),
                            onSelect = { index ->
                                onSettingsChanged(settings.copy(matColor = MatColor.entries[index]))
                            },
                            focusRequester = focusRequester
                        )
                    }

                    // Mat Thickness
                    SettingSection(title = "Mat Thickness") {
                        OptionRow(
                            options = MatThickness.entries.map { it.displayName },
                            selectedIndex = MatThickness.entries.indexOf(settings.matThickness),
                            onSelect = { index ->
                                onSettingsChanged(settings.copy(matThickness = MatThickness.entries[index]))
                            }
                        )
                    }

                    // Background Color
                    SettingSection(title = "Background") {
                        OptionRow(
                            options = BackgroundColor.entries.map { it.displayName },
                            selectedIndex = BackgroundColor.entries.indexOf(settings.backgroundColor),
                            onSelect = { index ->
                                onSettingsChanged(settings.copy(backgroundColor = BackgroundColor.entries[index]))
                            }
                        )
                    }

                    // Scaling Mode
                    SettingSection(title = "Scaling") {
                        OptionRow(
                            options = ScalingMode.entries.map { it.displayName },
                            selectedIndex = ScalingMode.entries.indexOf(settings.scalingMode),
                            onSelect = { index ->
                                onSettingsChanged(settings.copy(scalingMode = ScalingMode.entries[index]))
                            }
                        )
                    }

                    SettingDivider()

                    // Shadow
                    SettingSection(title = "Shadow") {
                        ToggleRow(
                            enabled = settings.shadowEnabled,
                            onToggle = {
                                onSettingsChanged(settings.copy(shadowEnabled = !settings.shadowEnabled))
                            }
                        )
                    }

                    SettingDivider()

                    // Slideshow
                    SettingSection(title = "Slideshow") {
                        ToggleRow(
                            enabled = settings.slideshowEnabled,
                            onToggle = {
                                onSettingsChanged(settings.copy(slideshowEnabled = !settings.slideshowEnabled))
                            }
                        )
                    }

                    if (settings.slideshowEnabled) {
                        SettingSection(title = "Interval") {
                            OptionRow(
                                options = listOf("30s", "1 min", "2 min", "5 min", "10 min", "30 min"),
                                selectedIndex = INTERVAL_OPTIONS.indexOf(settings.slideshowIntervalSeconds)
                                    .coerceAtLeast(0),
                                onSelect = { index ->
                                    onSettingsChanged(
                                        settings.copy(slideshowIntervalSeconds = INTERVAL_OPTIONS[index])
                                    )
                                }
                            )
                        }

                        SettingSection(title = "Transition Speed") {
                            OptionRow(
                                options = listOf("Fast", "Normal", "Slow", "Very Slow"),
                                selectedIndex = TRANSITION_OPTIONS.indexOf(settings.transitionDurationMs)
                                    .coerceAtLeast(0),
                                onSelect = { index ->
                                    onSettingsChanged(
                                        settings.copy(transitionDurationMs = TRANSITION_OPTIONS[index])
                                    )
                                }
                            )
                        }
                    }

                    SettingDivider()

                    // Burn-in protection
                    SettingSection(title = "Burn-in Protection") {
                        ToggleRow(
                            enabled = settings.burnInProtectionEnabled,
                            onToggle = {
                                onSettingsChanged(
                                    settings.copy(burnInProtectionEnabled = !settings.burnInProtectionEnabled)
                                )
                            }
                        )
                    }

                    SettingDivider()

                    // Overlays
                    SettingSection(title = "Show Artwork Info") {
                        ToggleRow(
                            enabled = settings.artworkInfoOverlayEnabled,
                            onToggle = {
                                onSettingsChanged(
                                    settings.copy(artworkInfoOverlayEnabled = !settings.artworkInfoOverlayEnabled)
                                )
                            }
                        )
                    }

                    SettingSection(title = "Show Clock") {
                        ToggleRow(
                            enabled = settings.clockOverlayEnabled,
                            onToggle = {
                                onSettingsChanged(
                                    settings.copy(clockOverlayEnabled = !settings.clockOverlayEnabled)
                                )
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }

        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }
    }
}

@Composable
private fun SettingSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.5f),
            modifier = Modifier.padding(bottom = 6.dp)
        )
        content()
    }
}

@Composable
private fun SettingDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 8.dp),
        color = Color.White.copy(alpha = 0.08f)
    )
}

@Composable
private fun OptionRow(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    focusRequester: FocusRequester? = null
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        options.forEachIndexed { index, label ->
            val isSelected = index == selectedIndex
            val chipModifier = if (index == 0 && focusRequester != null) {
                Modifier.focusRequester(focusRequester)
            } else {
                Modifier
            }

            Button(
                onClick = { onSelect(index) },
                modifier = chipModifier,
                colors = ButtonDefaults.colors(
                    containerColor = if (isSelected) Color.White.copy(alpha = 0.2f)
                    else Color.White.copy(alpha = 0.05f),
                    contentColor = if (isSelected) Color.White
                    else Color.White.copy(alpha = 0.5f),
                    focusedContainerColor = Color.White.copy(alpha = 0.35f),
                    focusedContentColor = Color.White
                ),
                shape = ButtonDefaults.shape(
                    shape = RoundedCornerShape(6.dp)
                )
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun ToggleRow(
    enabled: Boolean,
    onToggle: () -> Unit
) {
    Button(
        onClick = onToggle,
        colors = ButtonDefaults.colors(
            containerColor = if (enabled) Color(0xFF2D5A3D).copy(alpha = 0.8f)
            else Color.White.copy(alpha = 0.08f),
            contentColor = if (enabled) Color(0xFF90EE90)
            else Color.White.copy(alpha = 0.5f),
            focusedContainerColor = if (enabled) Color(0xFF2D5A3D)
            else Color.White.copy(alpha = 0.15f),
            focusedContentColor = Color.White
        ),
        shape = ButtonDefaults.shape(
            shape = RoundedCornerShape(6.dp)
        )
    ) {
        Text(
            text = if (enabled) "On" else "Off",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

private val INTERVAL_OPTIONS = listOf(30, 60, 120, 300, 600, 1800)
private val TRANSITION_OPTIONS = listOf(800, 2000, 3500, 5000)
