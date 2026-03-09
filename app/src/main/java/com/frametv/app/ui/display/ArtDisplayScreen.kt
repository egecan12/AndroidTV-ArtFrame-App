package com.frametv.app.ui.display

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.frametv.app.ui.components.ArtworkInfoOverlay
import com.frametv.app.ui.components.ClockOverlay
import com.frametv.app.ui.components.FramedArtwork
import com.frametv.app.ui.components.QuickMenu
import com.frametv.app.ui.settings.SettingsPanel

@Composable
fun ArtDisplayScreen(
    viewModel: ArtDisplayViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val rootFocusRequester = remember { FocusRequester() }

    BackHandler(enabled = uiState.isMenuVisible || uiState.isSettingsVisible) {
        viewModel.hideAllOverlays()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(rootFocusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    when (event.key) {
                        Key.DirectionCenter, Key.Enter -> {
                            if (!uiState.isSettingsVisible) {
                                viewModel.toggleMenu()
                            }
                            true
                        }
                        Key.DirectionRight -> {
                            if (!uiState.isMenuVisible && !uiState.isSettingsVisible) {
                                viewModel.nextArtwork()
                                true
                            } else false
                        }
                        Key.DirectionLeft -> {
                            if (!uiState.isMenuVisible && !uiState.isSettingsVisible) {
                                viewModel.previousArtwork()
                                true
                            } else false
                        }
                        else -> false
                    }
                } else false
            }
    ) {
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(uiState.settings.backgroundColor.color),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "FrameTV",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color(0xFF5D4E37).copy(alpha = 0.4f)
                )
            }
        } else {
            // Main artwork display with crossfade
            AnimatedContent(
                targetState = uiState.currentIndex,
                transitionSpec = {
                    fadeIn(
                        animationSpec = tween(uiState.settings.transitionDurationMs)
                    ) togetherWith fadeOut(
                        animationSpec = tween(uiState.settings.transitionDurationMs)
                    )
                },
                label = "artworkTransition"
            ) { index ->
                val artwork = uiState.artworks.getOrNull(index)
                if (artwork != null) {
                    FramedArtwork(
                        artwork = artwork,
                        settings = uiState.settings,
                        burnInOffset = uiState.burnInOffset
                    )
                }
            }

            // Artwork info overlay (bottom-left)
            ArtworkInfoOverlay(
                artwork = uiState.currentArtwork,
                visible = uiState.settings.artworkInfoOverlayEnabled
                        && !uiState.isMenuVisible
                        && !uiState.isSettingsVisible
            )

            // Clock overlay (bottom-right)
            ClockOverlay(
                visible = uiState.settings.clockOverlayEnabled
                        && !uiState.isMenuVisible
                        && !uiState.isSettingsVisible
            )

            // Quick menu overlay
            QuickMenu(
                visible = uiState.isMenuVisible,
                artworkTitle = uiState.currentArtwork?.title.orEmpty(),
                artworkArtist = uiState.currentArtwork?.artist.orEmpty(),
                onPrevious = viewModel::previousArtwork,
                onNext = viewModel::nextArtwork,
                onSettings = viewModel::showSettings,
                onDismiss = viewModel::hideAllOverlays
            )

            // Settings panel
            SettingsPanel(
                visible = uiState.isSettingsVisible,
                settings = uiState.settings,
                onSettingsChanged = viewModel::updateSettings,
                onDismiss = viewModel::hideSettings
            )
        }
    }

    LaunchedEffect(Unit) {
        rootFocusRequester.requestFocus()
    }
}
