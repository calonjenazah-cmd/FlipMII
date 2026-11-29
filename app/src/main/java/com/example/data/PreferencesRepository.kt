package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.IconShapeStyle
import com.example.model.IconSizeOption
import com.example.model.LaunchStrategy
import com.example.model.LauncherPreferences
import com.example.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "peluncur_aplikasi_prefs"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val PINNED_ORDERED = stringPreferencesKey("pinned_packages_ordered")
        val HIDDEN_SET = stringSetPreferencesKey("hidden_packages_set")
        val RECENT_ORDERED = stringPreferencesKey("recent_packages_ordered")
        val COVER_GRID_COLUMNS = intPreferencesKey("cover_grid_columns")
        val MAIN_GRID_COLUMNS = intPreferencesKey("main_grid_columns")
        val ICON_SIZE = stringPreferencesKey("icon_size")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val SHOW_RECENTS = booleanPreferencesKey("show_recents")
        val ONLY_PINNED_COVER = booleanPreferencesKey("only_pinned_cover")
        val LAUNCH_STRATEGY = stringPreferencesKey("launch_strategy")
        val THEME_PREF = stringPreferencesKey("theme_preference")
    }

    val preferencesFlow: Flow<LauncherPreferences> = context.launcherDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                emit(emptyPreferences())
            }
        }
        .map { prefs ->
            LauncherPreferences(
                pinnedPackages = decodeOrderedList(prefs[Keys.PINNED_ORDERED]),
                hiddenPackages = prefs[Keys.HIDDEN_SET] ?: emptySet(),
                recentPackages = decodeOrderedList(prefs[Keys.RECENT_ORDERED]),
                coverGridColumns = (prefs[Keys.COVER_GRID_COLUMNS] ?: 3).coerceIn(2, 4),
                mainGridColumns = (prefs[Keys.MAIN_GRID_COLUMNS] ?: 4).coerceIn(3, 5),
                iconSize = prefs[Keys.ICON_SIZE]
                    ?.let { runCatching { IconSizeOption.valueOf(it) }.getOrNull() }
                    ?: IconSizeOption.MEDIUM,
                iconShape = prefs[Keys.ICON_SHAPE]
                    ?.let { runCatching { IconShapeStyle.valueOf(it) }.getOrNull() }
                    ?: IconShapeStyle.SQUIRCLE,
                showAppLabels = prefs[Keys.SHOW_LABELS] ?: true,
                showRecentStrip = prefs[Keys.SHOW_RECENTS] ?: true,
                onlyShowPinnedOnCover = prefs[Keys.ONLY_PINNED_COVER] ?: false,
                launchStrategy = prefs[Keys.LAUNCH_STRATEGY]
                    ?.let { runCatching { LaunchStrategy.valueOf(it) }.getOrNull() }
                    ?: LaunchStrategy.AUTO_SMART,
                themePreference = prefs[Keys.THEME_PREF]
                    ?.let { runCatching { ThemePreference.valueOf(it) }.getOrNull() }
                    ?: ThemePreference.DARK_AMOLED,
            )
        }

    suspend fun togglePin(packageName: String) {
        context.launcherDataStore.edit { prefs ->
            val current = decodeOrderedList(prefs[Keys.PINNED_ORDERED]).toMutableList()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                current.add(packageName)
                // If pinning a previously hidden app, unhide it automatically
                val hidden = (prefs[Keys.HIDDEN_SET] ?: emptySet()).toMutableSet()
                if (hidden.remove(packageName)) {
                    prefs[Keys.HIDDEN_SET] = hidden
                }
            }
            prefs[Keys.PINNED_ORDERED] = encodeOrderedList(current)
        }
    }

    suspend fun movePinned(packageName: String, direction: Int) {
        context.launcherDataStore.edit { prefs ->
            val current = decodeOrderedList(prefs[Keys.PINNED_ORDERED]).toMutableList()
            val index = current.indexOf(packageName)
            if (index == -1) return@edit
            val target = (index + direction).coerceIn(0, current.lastIndex)
            if (target != index) {
                val item = current.removeAt(index)
                current.add(target, item)
                prefs[Keys.PINNED_ORDERED] = encodeOrderedList(current)
            }
        }
    }

    suspend fun toggleHidden(packageName: String) {
        context.launcherDataStore.edit { prefs ->
            val hidden = (prefs[Keys.HIDDEN_SET] ?: emptySet()).toMutableSet()
            if (hidden.contains(packageName)) {
                hidden.remove(packageName)
            } else {
                hidden.add(packageName)
                // Also remove from pinned when hiding
                val pinned = decodeOrderedList(prefs[Keys.PINNED_ORDERED]).toMutableList()
                if (pinned.remove(packageName)) {
                    prefs[Keys.PINNED_ORDERED] = encodeOrderedList(pinned)
                }
            }
            prefs[Keys.HIDDEN_SET] = hidden
        }
    }

    suspend fun recordRecentLaunch(packageName: String) {
        context.launcherDataStore.edit { prefs ->
            val current = decodeOrderedList(prefs[Keys.RECENT_ORDERED]).toMutableList()
            current.remove(packageName)
            current.add(0, packageName)
            val trimmed = current.take(8)
            prefs[Keys.RECENT_ORDERED] = encodeOrderedList(trimmed)
        }
    }

    suspend fun clearRecents() {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.RECENT_ORDERED] = ""
        }
    }

    suspend fun setCoverGridColumns(columns: Int) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.COVER_GRID_COLUMNS] = columns.coerceIn(2, 4)
        }
    }

    suspend fun setMainGridColumns(columns: Int) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.MAIN_GRID_COLUMNS] = columns.coerceIn(3, 5)
        }
    }

    suspend fun setIconSize(size: IconSizeOption) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.ICON_SIZE] = size.name
        }
    }

    suspend fun setIconShape(shape: IconShapeStyle) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.ICON_SHAPE] = shape.name
        }
    }

    suspend fun setShowAppLabels(show: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.SHOW_LABELS] = show
        }
    }

    suspend fun setShowRecentStrip(show: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.SHOW_RECENTS] = show
        }
    }

    suspend fun setOnlyShowPinnedOnCover(onlyPinned: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.ONLY_PINNED_COVER] = onlyPinned
        }
    }

    suspend fun setLaunchStrategy(strategy: LaunchStrategy) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.LAUNCH_STRATEGY] = strategy.name
        }
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.THEME_PREF] = theme.name
        }
    }

    private fun decodeOrderedList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split("|").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
    }

    private fun encodeOrderedList(list: List<String>): String {
        return list.distinct().joinToString("|")
    }
}
