package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AnimationSpeed
import com.example.data.model.LauncherSettings
import com.example.data.model.WallpaperMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.launcherSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lumia_start_settings"
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val ACCENT_COLOR_ARGB = longPreferencesKey("accent_color_argb")
        val COLUMNS_COUNT = intPreferencesKey("columns_count")
        val TILE_OPACITY = floatPreferencesKey("tile_opacity")
        val WALLPAPER_MODE = stringPreferencesKey("wallpaper_mode")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val PARALLAX_ENABLED = booleanPreferencesKey("parallax_enabled")
        val LIVE_TILES_ENABLED = booleanPreferencesKey("live_tiles_enabled")
        val TILT_PRESS_ENABLED = booleanPreferencesKey("tilt_press_enabled")
        val ANIMATION_SPEED = intPreferencesKey("animation_speed")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val LOWERCASE_HEADERS = booleanPreferencesKey("lowercase_headers")
    }

    val settingsFlow: Flow<LauncherSettings> = context.launcherSettingsDataStore.data.map { prefs ->
        LauncherSettings(
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: true,
            accentColorArgb = prefs[Keys.ACCENT_COLOR_ARGB] ?: 0xFF0078D7L,
            columnsCount = prefs[Keys.COLUMNS_COUNT] ?: 6,
            tileOpacity = (prefs[Keys.TILE_OPACITY] ?: 0.86f).coerceIn(0.30f, 1.0f),
            wallpaperMode = WallpaperMode.fromKey(prefs[Keys.WALLPAPER_MODE] ?: WallpaperMode.COBALT.key),
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
            parallaxEnabled = prefs[Keys.PARALLAX_ENABLED] ?: true,
            liveTilesEnabled = prefs[Keys.LIVE_TILES_ENABLED] ?: true,
            tiltPressEnabled = prefs[Keys.TILT_PRESS_ENABLED] ?: true,
            animationSpeed = AnimationSpeed.fromValue(prefs[Keys.ANIMATION_SPEED] ?: AnimationSpeed.CLASSIC.value),
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.18f),
            lowercaseHeaders = prefs[Keys.LOWERCASE_HEADERS] ?: true
        )
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.launcherSettingsDataStore.edit { it[Keys.IS_DARK_THEME] = isDark }
    }

    suspend fun setAccentColor(argb: Long) {
        context.launcherSettingsDataStore.edit { it[Keys.ACCENT_COLOR_ARGB] = argb }
    }

    suspend fun setColumnsCount(columns: Int) {
        context.launcherSettingsDataStore.edit {
            it[Keys.COLUMNS_COUNT] = if (columns == 4) 4 else 6
        }
    }

    suspend fun setTileOpacity(opacity: Float) {
        context.launcherSettingsDataStore.edit {
            it[Keys.TILE_OPACITY] = opacity.coerceIn(0.30f, 1.0f)
        }
    }

    suspend fun setWallpaperMode(mode: WallpaperMode, customUri: String? = null) {
        context.launcherSettingsDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER_MODE] = mode.key
            if (customUri != null) {
                prefs[Keys.CUSTOM_WALLPAPER_URI] = customUri
            }
        }
    }

    suspend fun setParallaxEnabled(enabled: Boolean) {
        context.launcherSettingsDataStore.edit { it[Keys.PARALLAX_ENABLED] = enabled }
    }

    suspend fun setLiveTilesEnabled(enabled: Boolean) {
        context.launcherSettingsDataStore.edit { it[Keys.LIVE_TILES_ENABLED] = enabled }
    }

    suspend fun setTiltPressEnabled(enabled: Boolean) {
        context.launcherSettingsDataStore.edit { it[Keys.TILT_PRESS_ENABLED] = enabled }
    }

    suspend fun setAnimationSpeed(speed: AnimationSpeed) {
        context.launcherSettingsDataStore.edit { it[Keys.ANIMATION_SPEED] = speed.value }
    }

    suspend fun setFontScale(scale: Float) {
        context.launcherSettingsDataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.18f) }
    }

    suspend fun setLowercaseHeaders(enabled: Boolean) {
        context.launcherSettingsDataStore.edit { it[Keys.LOWERCASE_HEADERS] = enabled }
    }
}
