package com.frametv.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.frametv.app.data.model.BackgroundColor
import com.frametv.app.data.model.DisplaySettings
import com.frametv.app.data.model.MatColor
import com.frametv.app.data.model.MatThickness
import com.frametv.app.data.model.ScalingMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "frametv_settings")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val MAT_COLOR = stringPreferencesKey("mat_color")
        val MAT_THICKNESS = stringPreferencesKey("mat_thickness")
        val BACKGROUND_COLOR = stringPreferencesKey("background_color")
        val SHADOW_ENABLED = booleanPreferencesKey("shadow_enabled")
        val SLIDESHOW_INTERVAL = intPreferencesKey("slideshow_interval")
        val TRANSITION_DURATION = intPreferencesKey("transition_duration")
        val BURN_IN_ENABLED = booleanPreferencesKey("burn_in_enabled")
        val BURN_IN_SHIFT = intPreferencesKey("burn_in_shift")
        val BURN_IN_INTERVAL = intPreferencesKey("burn_in_interval")
        val SCALING_MODE = stringPreferencesKey("scaling_mode")
        val CLOCK_OVERLAY = booleanPreferencesKey("clock_overlay")
        val ARTWORK_INFO_OVERLAY = booleanPreferencesKey("artwork_info_overlay")
        val SLIDESHOW_ENABLED = booleanPreferencesKey("slideshow_enabled")
    }

    val settings: Flow<DisplaySettings> = context.dataStore.data.map { prefs ->
        DisplaySettings(
            matColor = prefs[Keys.MAT_COLOR]?.let { enumValueOrDefault(it, MatColor.WARM_WHITE) }
                ?: MatColor.WARM_WHITE,
            matThickness = prefs[Keys.MAT_THICKNESS]?.let { enumValueOrDefault(it, MatThickness.MEDIUM) }
                ?: MatThickness.MEDIUM,
            backgroundColor = prefs[Keys.BACKGROUND_COLOR]?.let { enumValueOrDefault(it, BackgroundColor.GALLERY_WARM) }
                ?: BackgroundColor.GALLERY_WARM,
            shadowEnabled = prefs[Keys.SHADOW_ENABLED] ?: true,
            slideshowIntervalSeconds = prefs[Keys.SLIDESHOW_INTERVAL] ?: 60,
            transitionDurationMs = prefs[Keys.TRANSITION_DURATION] ?: 2000,
            burnInProtectionEnabled = prefs[Keys.BURN_IN_ENABLED] ?: true,
            burnInShiftPixels = prefs[Keys.BURN_IN_SHIFT] ?: 8,
            burnInIntervalSeconds = prefs[Keys.BURN_IN_INTERVAL] ?: 120,
            scalingMode = prefs[Keys.SCALING_MODE]?.let { enumValueOrDefault(it, ScalingMode.FIT_INSIDE_MAT) }
                ?: ScalingMode.FIT_INSIDE_MAT,
            clockOverlayEnabled = prefs[Keys.CLOCK_OVERLAY] ?: false,
            artworkInfoOverlayEnabled = prefs[Keys.ARTWORK_INFO_OVERLAY] ?: true,
            slideshowEnabled = prefs[Keys.SLIDESHOW_ENABLED] ?: true
        )
    }

    suspend fun updateSettings(settings: DisplaySettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.MAT_COLOR] = settings.matColor.name
            prefs[Keys.MAT_THICKNESS] = settings.matThickness.name
            prefs[Keys.BACKGROUND_COLOR] = settings.backgroundColor.name
            prefs[Keys.SHADOW_ENABLED] = settings.shadowEnabled
            prefs[Keys.SLIDESHOW_INTERVAL] = settings.slideshowIntervalSeconds
            prefs[Keys.TRANSITION_DURATION] = settings.transitionDurationMs
            prefs[Keys.BURN_IN_ENABLED] = settings.burnInProtectionEnabled
            prefs[Keys.BURN_IN_SHIFT] = settings.burnInShiftPixels
            prefs[Keys.BURN_IN_INTERVAL] = settings.burnInIntervalSeconds
            prefs[Keys.SCALING_MODE] = settings.scalingMode.name
            prefs[Keys.CLOCK_OVERLAY] = settings.clockOverlayEnabled
            prefs[Keys.ARTWORK_INFO_OVERLAY] = settings.artworkInfoOverlayEnabled
            prefs[Keys.SLIDESHOW_ENABLED] = settings.slideshowEnabled
        }
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(name: String, default: T): T =
        try {
            enumValueOf<T>(name)
        } catch (_: IllegalArgumentException) {
            default
        }
}
