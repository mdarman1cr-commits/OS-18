package com.example.os.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.os.model.WallpaperStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.osDataStore: DataStore<Preferences> by preferencesDataStore(name = "os18_prefs")

data class OsSavedSettings(
    val onboardingCompleted: Boolean = false,
    val isDarkMode: Boolean = false,
    val wallpaperStyle: WallpaperStyle = WallpaperStyle.MOUNTAIN_SUNSET,
    val ownerName: String = "OS User",
    val launchNativeAppsDirectly: Boolean = false
)

class OsPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val WALLPAPER = stringPreferencesKey("wallpaper_style")
        val OWNER_NAME = stringPreferencesKey("owner_name")
        val LAUNCH_NATIVE_DIRECTLY = booleanPreferencesKey("launch_native_directly")
    }

    val settingsFlow: Flow<OsSavedSettings> = context.osDataStore.data.map { prefs ->
        val wallpaperName = prefs[Keys.WALLPAPER] ?: WallpaperStyle.MOUNTAIN_SUNSET.name
        val wallpaper = runCatching { WallpaperStyle.valueOf(wallpaperName) }
            .getOrDefault(WallpaperStyle.MOUNTAIN_SUNSET)
        OsSavedSettings(
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            isDarkMode = prefs[Keys.DARK_MODE] ?: false,
            wallpaperStyle = wallpaper,
            ownerName = prefs[Keys.OWNER_NAME] ?: "OS User",
            launchNativeAppsDirectly = prefs[Keys.LAUNCH_NATIVE_DIRECTLY] ?: false
        )
    }

    suspend fun setOnboardingCompleted(done: Boolean) {
        context.osDataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setDarkMode(dark: Boolean) {
        context.osDataStore.edit { it[Keys.DARK_MODE] = dark }
    }

    suspend fun setWallpaper(style: WallpaperStyle) {
        context.osDataStore.edit { it[Keys.WALLPAPER] = style.name }
    }

    suspend fun setOwnerName(name: String) {
        context.osDataStore.edit { it[Keys.OWNER_NAME] = name.trim().ifEmpty { "OS User" } }
    }

    suspend fun setLaunchNativeDirectly(enabled: Boolean) {
        context.osDataStore.edit { it[Keys.LAUNCH_NATIVE_DIRECTLY] = enabled }
    }
}
