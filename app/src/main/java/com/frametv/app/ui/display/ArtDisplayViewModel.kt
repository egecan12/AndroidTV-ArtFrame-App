package com.frametv.app.ui.display

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.frametv.app.data.model.Artwork
import com.frametv.app.data.model.DisplaySettings
import com.frametv.app.data.preferences.SettingsDataStore
import com.frametv.app.data.repository.ArtworkRepository
import com.frametv.app.engine.burnin.BurnInOffset
import com.frametv.app.engine.burnin.BurnInProtectionController
import com.frametv.app.engine.slideshow.SlideshowController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

data class ArtDisplayUiState(
    val artworks: List<Artwork> = emptyList(),
    val currentIndex: Int = 0,
    val settings: DisplaySettings = DisplaySettings(),
    val burnInOffset: BurnInOffset = BurnInOffset(),
    val isMenuVisible: Boolean = false,
    val isSettingsVisible: Boolean = false,
    val isLoading: Boolean = true
) {
    val currentArtwork: Artwork?
        get() = artworks.getOrNull(currentIndex)
}

@HiltViewModel
class ArtDisplayViewModel @Inject constructor(
    private val artworkRepository: ArtworkRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val slideshowController = SlideshowController(viewModelScope)
    private val burnInController = BurnInProtectionController(viewModelScope)

    private val _artworks = MutableStateFlow<List<Artwork>>(emptyList())
    private val _isMenuVisible = MutableStateFlow(false)
    private val _isSettingsVisible = MutableStateFlow(false)
    private val _isLoading = MutableStateFlow(true)

    val uiState: StateFlow<ArtDisplayUiState> = combine(
        combine(_artworks, slideshowController.currentIndex, settingsDataStore.settings) {
            artworks, index, settings -> Triple(artworks, index, settings)
        },
        combine(burnInController.offset, _isMenuVisible, _isSettingsVisible, _isLoading) {
            offset, menu, settings, loading -> Quadruple(offset, menu, settings, loading)
        }
    ) { (artworks, index, settings), (offset, menu, settingsVisible, loading) ->
        ArtDisplayUiState(
            artworks = artworks,
            currentIndex = index,
            settings = settings,
            burnInOffset = offset,
            isMenuVisible = menu,
            isSettingsVisible = settingsVisible,
            isLoading = loading
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ArtDisplayUiState()
    )

    init {
        loadArtworks()
    }

    private fun loadArtworks() {
        viewModelScope.launch {
            artworkRepository.getArtworks().collect { artworks ->
                _artworks.value = artworks
                _isLoading.value = false

                val settings = settingsDataStore.settings.first()
                if (settings.slideshowEnabled) {
                    slideshowController.start(artworks.size, settings.slideshowIntervalSeconds)
                }
                if (settings.burnInProtectionEnabled) {
                    burnInController.start(settings.burnInShiftPixels, settings.burnInIntervalSeconds)
                }
            }
        }
    }

    fun toggleMenu() {
        if (_isSettingsVisible.value) {
            _isSettingsVisible.value = false
        } else {
            _isMenuVisible.value = !_isMenuVisible.value
        }
    }

    fun showSettings() {
        _isMenuVisible.value = false
        _isSettingsVisible.value = true
    }

    fun hideSettings() {
        _isSettingsVisible.value = false
    }

    fun hideAllOverlays() {
        _isMenuVisible.value = false
        _isSettingsVisible.value = false
    }

    fun nextArtwork() {
        slideshowController.goToNext()
    }

    fun previousArtwork() {
        slideshowController.goToPrevious()
    }

    fun updateSettings(newSettings: DisplaySettings) {
        viewModelScope.launch {
            settingsDataStore.updateSettings(newSettings)

            val artworks = _artworks.value
            if (newSettings.slideshowEnabled) {
                slideshowController.start(artworks.size, newSettings.slideshowIntervalSeconds)
            } else {
                slideshowController.stop()
            }

            if (newSettings.burnInProtectionEnabled) {
                burnInController.start(newSettings.burnInShiftPixels, newSettings.burnInIntervalSeconds)
            } else {
                burnInController.stop()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        slideshowController.stop()
        burnInController.stop()
    }
}
