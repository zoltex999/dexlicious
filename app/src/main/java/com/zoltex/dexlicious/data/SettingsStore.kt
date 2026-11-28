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

data class Settings(
    val layout: Layout = Layout.GRID,
    val cardSize: CardSize = CardSize.MEDIUM,
    val vibration: Boolean = true,
    val sound: Boolean = false,
    val openOnCamera: Boolean = true,
)

private val Context.dataStore by preferencesDataStore(name = "settings")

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

    private fun Preferences.toSettings(): Settings {
        val defaults = Settings()
        return Settings(
            layout = this[LAYOUT]?.let { runCatching { Layout.valueOf(it) }.getOrNull() } ?: defaults.layout,
            cardSize = this[CARD_SIZE]?.let { runCatching { CardSize.valueOf(it) }.getOrNull() } ?: defaults.cardSize,
            vibration = this[VIBRATION] ?: defaults.vibration,
            sound = this[SOUND] ?: defaults.sound,
            openOnCamera = this[OPEN_ON_CAMERA] ?: defaults.openOnCamera,
        )
    }

    private companion object {
        val NEXT_DEX = intPreferencesKey("nextDex")
        val LAYOUT = stringPreferencesKey("layout")
        val CARD_SIZE = stringPreferencesKey("cardSize")
        val VIBRATION = booleanPreferencesKey("vibration")
        val SOUND = booleanPreferencesKey("sound")
        val OPEN_ON_CAMERA = booleanPreferencesKey("openOnCamera")
    }
}
