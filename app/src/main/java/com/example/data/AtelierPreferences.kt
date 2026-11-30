package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.atelierDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lousin_atelier_prefs"
)

data class AtelierPrefsState(
    val isDarkTheme: Boolean = false,
    val savedName: String = "",
    val savedPhone: String = "",
    val savedCity: String = "مراكش",
    val loyaltyPoints: Int = DEFAULT_WELCOME_POINTS
) {
    companion object {
        const val DEFAULT_WELCOME_POINTS = 50
        const val LOYALTY_TARGET_POINTS = 200
    }
}

class AtelierPreferences(private val context: Context) {
    private object Keys {
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val SAVED_NAME = stringPreferencesKey("saved_name")
        val SAVED_PHONE = stringPreferencesKey("saved_phone")
        val SAVED_CITY = stringPreferencesKey("saved_city")
        val LOYALTY_POINTS = intPreferencesKey("loyalty_points")
    }

    val prefsFlow: Flow<AtelierPrefsState> = context.atelierDataStore.data.map { prefs ->
        AtelierPrefsState(
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: false,
            savedName = prefs[Keys.SAVED_NAME] ?: "",
            savedPhone = prefs[Keys.SAVED_PHONE] ?: "",
            savedCity = prefs[Keys.SAVED_CITY] ?: "مراكش",
            loyaltyPoints = prefs[Keys.LOYALTY_POINTS] ?: AtelierPrefsState.DEFAULT_WELCOME_POINTS
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.atelierDataStore.edit { it[Keys.IS_DARK_THEME] = enabled }
    }

    suspend fun saveCustomerProfile(name: String, phone: String, city: String) {
        context.atelierDataStore.edit {
            it[Keys.SAVED_NAME] = name
            it[Keys.SAVED_PHONE] = phone
            it[Keys.SAVED_CITY] = city
        }
    }

    suspend fun updateLoyaltyPointsAfterOrder(spentPoints: Int, earnedPoints: Int) {
        context.atelierDataStore.edit { prefs ->
            val current = prefs[Keys.LOYALTY_POINTS] ?: AtelierPrefsState.DEFAULT_WELCOME_POINTS
            val updated = (current - spentPoints + earnedPoints).coerceAtLeast(0)
            prefs[Keys.LOYALTY_POINTS] = updated
        }
    }
}
