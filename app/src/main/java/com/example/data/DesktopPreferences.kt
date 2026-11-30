package com.example.data

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.nexusUiDataStore by preferencesDataStore(name = "nexus_ui_prefs")

enum class DisplayLayoutMode(val key: String, val label: String) {
    AUTO("auto", "Auto (Responsive)"),
    DESKTOP("desktop", "Desktop Mode"),
    MOBILE("mobile", "Mobile Mode");

    companion object {
        fun fromKey(key: String?): DisplayLayoutMode =
            entries.firstOrNull { it.key == key } ?: AUTO
    }
}

object DesktopPreferences {
    private val KEY_LAYOUT_MODE = stringPreferencesKey("display_layout_mode")

    fun layoutModeFlow(context: Context): Flow<DisplayLayoutMode> =
        context.applicationContext.nexusUiDataStore.data
            .map { prefs -> DisplayLayoutMode.fromKey(prefs[KEY_LAYOUT_MODE]) }
            .catch { emit(DisplayLayoutMode.AUTO) }

    suspend fun setLayoutMode(context: Context, mode: DisplayLayoutMode) {
        runCatching {
            context.applicationContext.nexusUiDataStore.edit { prefs ->
                prefs[KEY_LAYOUT_MODE] = mode.key
            }
        }
    }
}

/**
 * Exposes whether the app is currently rendering in Desktop Workspace Mode
 * (either automatically on wide/ChromeOS/DeX displays or manually toggled by the user).
 */
val LocalDesktopMode = compositionLocalOf { false }
