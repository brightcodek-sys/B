package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DesktopOs
import com.example.model.DesktopPreferences
import com.example.model.LinuxFlavor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "deckos_prefs")

class DesktopPreferencesRepository(private val context: Context) {

    private object Keys {
        val ACTIVE_OS = stringPreferencesKey("active_os")
        val LINUX_FLAVOR = stringPreferencesKey("linux_flavor")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val PINNED_PACKAGES = stringPreferencesKey("pinned_packages")
        val DESKTOP_NOTES = stringPreferencesKey("desktop_notes")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val USE_24_HOUR_CLOCK = booleanPreferencesKey("use_24h_clock")
        val SHOW_DESKTOP_ICONS = booleanPreferencesKey("show_desktop_icons")
        val WIN11_CENTERED_TASKBAR = booleanPreferencesKey("win11_centered_taskbar")
    }

    val preferencesFlow: Flow<DesktopPreferences> = context.dataStore.data.map { prefs ->
        val osName = prefs[Keys.ACTIVE_OS] ?: DesktopOs.WINDOWS_11.name
        val os = runCatching { DesktopOs.valueOf(osName) }.getOrDefault(DesktopOs.WINDOWS_11)
        val flavorName = prefs[Keys.LINUX_FLAVOR] ?: LinuxFlavor.UBUNTU.name
        val flavor = runCatching { LinuxFlavor.valueOf(flavorName) }.getOrDefault(LinuxFlavor.UBUNTU)
        val pinnedRaw = prefs[Keys.PINNED_PACKAGES].orEmpty()
        val pinned = if (pinnedRaw.isBlank()) {
            emptyList()
        } else {
            pinnedRaw.split("|").filter { it.isNotBlank() }
        }
        DesktopPreferences(
            activeOs = os,
            linuxFlavor = flavor,
            isDarkMode = prefs[Keys.DARK_MODE] ?: true,
            pinnedPackages = pinned,
            desktopNotes = prefs[Keys.DESKTOP_NOTES]
                ?: DesktopPreferences().desktopNotes,
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI]?.takeIf { it.isNotBlank() },
            use24HourClock = prefs[Keys.USE_24_HOUR_CLOCK] ?: false,
            showDesktopIcons = prefs[Keys.SHOW_DESKTOP_ICONS] ?: true,
            win11CenteredTaskbar = prefs[Keys.WIN11_CENTERED_TASKBAR] ?: true
        )
    }

    suspend fun setActiveOs(os: DesktopOs) {
        context.dataStore.edit { it[Keys.ACTIVE_OS] = os.name }
    }

    suspend fun setLinuxFlavor(flavor: LinuxFlavor) {
        context.dataStore.edit { it[Keys.LINUX_FLAVOR] = flavor.name }
    }

    suspend fun setDarkMode(isDark: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = isDark }
    }

    suspend fun togglePinnedPackage(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.PINNED_PACKAGES]
                ?.split("|")
                ?.filter { it.isNotBlank() }
                ?.toMutableList()
                ?: mutableListOf()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                current.add(packageName)
            }
            prefs[Keys.PINNED_PACKAGES] = current.joinToString("|")
        }
    }

    suspend fun saveNotes(text: String) {
        context.dataStore.edit { it[Keys.DESKTOP_NOTES] = text }
    }

    suspend fun setCustomWallpaperUri(uri: String?) {
        context.dataStore.edit {
            if (uri.isNullOrBlank()) {
                it.remove(Keys.CUSTOM_WALLPAPER_URI)
            } else {
                it[Keys.CUSTOM_WALLPAPER_URI] = uri
            }
        }
    }

    suspend fun setUse24HourClock(use24h: Boolean) {
        context.dataStore.edit { it[Keys.USE_24_HOUR_CLOCK] = use24h }
    }

    suspend fun setShowDesktopIcons(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_DESKTOP_ICONS] = show }
    }

    suspend fun setWin11CenteredTaskbar(centered: Boolean) {
        context.dataStore.edit { it[Keys.WIN11_CENTERED_TASKBAR] = centered }
    }
}
