package com.zoltex.dexlicious.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class Layout { GRID, LIST }

enum class CardSize { SMALL, MEDIUM, LARGE }

enum class AccentColor(val dark: Long, val light: Long) {
    APRICOT(0xFFFFAE7A, 0xFFD9713A),
    MINT(0xFF6FE0B2, 0xFF1F9E70),
    RASPBERRY(0xFFFF85A8, 0xFFD23F6C),
    BLUEBERRY(0xFF9DB0FF, 0xFF4A62D9),
}

enum class ThemeMode { DARK, LIGHT, SYSTEM }

data class Settings(
    val layout: Layout = Layout.GRID,
    val cardSize: CardSize = CardSize.MEDIUM,
    val vibration: Boolean = true,
    val sound: Boolean = false,
    val openOnCamera: Boolean = true,
    val accent: AccentColor = AccentColor.APRICOT,
    val themeMode: ThemeMode = ThemeMode.DARK,
)

private val Context.dataStore by preferencesDataStore(name = "settings")

private val NEXT_DEX = intPreferencesKey("nextDex")
private val LAYOUT = stringPreferencesKey("layout")
private val CARD_SIZE = stringPreferencesKey("cardSize")
private val VIBRATION = booleanPreferencesKey("vibration")
private val SOUND = booleanPreferencesKey("sound")
private val OPEN_ON_CAMERA = booleanPreferencesKey("openOnCamera")
private val ACCENT = stringPreferencesKey("accent")
private val THEME_MODE = stringPreferencesKey("themeMode")

class SettingsStore(context: Context) {
    private val store = context.applicationContext.dataStore

    val settings: Flow<Settings> = store.data.map { it.toSettings() }

    suspend fun allocateDex(): Int {
        var number = 1
        store.edit { prefs ->
            val (allocated, next) = Dex.allocate(prefs[NEXT_DEX] ?: 1)
            number = allocated
            prefs[NEXT_DEX] = next
        }
        return number
    }

    suspend fun releaseDex(number: Int) {
        store.edit { prefs -> prefs[NEXT_DEX] = Dex.release(prefs[NEXT_DEX] ?: 1, number) }
    }

    val nextDex: Flow<Int> = store.data.map { it[NEXT_DEX] ?: 1 }

    suspend fun resetDex() {
        store.edit { it[NEXT_DEX] = 1 }
    }

    suspend fun setLayout(layout: Layout) = store.edit { it[LAYOUT] = layout.name }

    suspend fun setCardSize(size: CardSize) = store.edit { it[CARD_SIZE] = size.name }

    suspend fun setVibration(enabled: Boolean) = store.edit { it[VIBRATION] = enabled }

    suspend fun setSound(enabled: Boolean) = store.edit { it[SOUND] = enabled }

    suspend fun setOpenOnCamera(enabled: Boolean) = store.edit { it[OPEN_ON_CAMERA] = enabled }

    suspend fun setAccent(accent: AccentColor) = store.edit { it[ACCENT] = accent.name }

    suspend fun setThemeMode(mode: ThemeMode) = store.edit { it[THEME_MODE] = mode.name }
}

internal fun Preferences.toSettings(): Settings {
    val defaults = Settings()
    return Settings(
        layout = this[LAYOUT].toEnum(defaults.layout),
        cardSize = this[CARD_SIZE].toEnum(defaults.cardSize),
        vibration = this[VIBRATION] ?: defaults.vibration,
        sound = this[SOUND] ?: defaults.sound,
        openOnCamera = this[OPEN_ON_CAMERA] ?: defaults.openOnCamera,
        accent = this[ACCENT].toEnum(defaults.accent),
        themeMode = this[THEME_MODE].toEnum(defaults.themeMode),
    )
}

private inline fun <reified T : Enum<T>> String?.toEnum(default: T): T =
    enumValues<T>().firstOrNull { it.name == this } ?: default
