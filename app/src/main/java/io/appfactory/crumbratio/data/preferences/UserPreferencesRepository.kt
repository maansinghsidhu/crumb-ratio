package io.appfactory.crumbratio.data.preferences

import android.content.Context
import androidx.annotation.StringRes
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.appfactory.crumbratio.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.crumbPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "crumb_ratio_prefs",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                SYSTEM -> R.string.theme_system
                LIGHT -> R.string.theme_light
                DARK -> R.string.theme_dark
            }
}

data class UserPreferences(
    val useCelsius: Boolean = true,
    val dynamicColor: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val onboardingDismissed: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val selectedFormulaId: String = "country-sourdough-boule",
)

class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {
    constructor(context: Context) : this(context.applicationContext.crumbPrefsDataStore)

    private object Keys {
        val useCelsius = booleanPreferencesKey("use_celsius")
        val dynamicColor = booleanPreferencesKey("dynamic_color")
        val themeMode = stringPreferencesKey("theme_mode")
        val onboardingDismissed = booleanPreferencesKey("onboarding_dismissed")
        val notificationsEnabled = booleanPreferencesKey("notifications_enabled")
        val hapticsEnabled = booleanPreferencesKey("haptics_enabled")
        val selectedFormulaId = stringPreferencesKey("selected_formula_id")
    }

    val preferences: Flow<UserPreferences> =
        dataStore.data.map { prefs ->
            UserPreferences(
                useCelsius = prefs[Keys.useCelsius] ?: true,
                dynamicColor = prefs[Keys.dynamicColor] ?: false,
                themeMode =
                runCatching {
                    ThemeMode.valueOf(prefs[Keys.themeMode] ?: ThemeMode.SYSTEM.name)
                }.getOrDefault(ThemeMode.SYSTEM),
                onboardingDismissed = prefs[Keys.onboardingDismissed] ?: false,
                notificationsEnabled = prefs[Keys.notificationsEnabled] ?: true,
                hapticsEnabled = prefs[Keys.hapticsEnabled] ?: true,
                selectedFormulaId = prefs[Keys.selectedFormulaId] ?: "country-sourdough-boule",
            )
        }

    suspend fun setUseCelsius(useCelsius: Boolean) {
        dataStore.edit { it[Keys.useCelsius] = useCelsius }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        dataStore.edit { it[Keys.dynamicColor] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.themeMode] = mode.name }
    }

    suspend fun setOnboardingDismissed(dismissed: Boolean) {
        dataStore.edit { it[Keys.onboardingDismissed] = dismissed }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.notificationsEnabled] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.hapticsEnabled] = enabled }
    }

    suspend fun setSelectedFormulaId(formulaId: String) {
        dataStore.edit { it[Keys.selectedFormulaId] = formulaId }
    }
}
