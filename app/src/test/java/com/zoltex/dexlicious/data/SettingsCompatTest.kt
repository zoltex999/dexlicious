package com.zoltex.dexlicious.data

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.preferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsCompatTest {
    @Test
    fun readsSettingsSavedByVersion12() {
        val saved = preferencesOf(
            intPreferencesKey("nextDex") to 42,
            stringPreferencesKey("layout") to "LIST",
            stringPreferencesKey("cardSize") to "LARGE",
            booleanPreferencesKey("vibration") to false,
            booleanPreferencesKey("sound") to true,
            booleanPreferencesKey("openOnCamera") to false,
            stringPreferencesKey("accent") to "MINT",
            stringPreferencesKey("themeMode") to "LIGHT",
        )
        val expected = Settings(
            layout = Layout.LIST,
            cardSize = CardSize.LARGE,
            vibration = false,
            sound = true,
            openOnCamera = false,
            accent = AccentColor.MINT,
            themeMode = ThemeMode.LIGHT,
        )
        assertEquals(expected, saved.toSettings())
    }

    @Test
    fun unknownValuesAndKeysFallBackToDefaults() {
        val saved = preferencesOf(
            stringPreferencesKey("layout") to "MOSAIC",
            stringPreferencesKey("accent") to "BANANA",
            stringPreferencesKey("themeMode") to "NEON",
            stringPreferencesKey("someFutureKey") to "x",
        )
        assertEquals(Settings(), saved.toSettings())
    }

    @Test
    fun emptyStoreGivesDefaults() {
        assertEquals(Settings(), emptyPreferences().toSettings())
    }
}
