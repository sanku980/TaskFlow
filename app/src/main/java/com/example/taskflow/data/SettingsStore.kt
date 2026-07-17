package com.example.taskflow.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsStore(private val context: Context) {

    private val darkModeKey = booleanPreferencesKey("dark_mode")
    private val accentKey = longPreferencesKey("accent_color")
    private val nameKey = stringPreferencesKey("user_name")
    private val emailKey = stringPreferencesKey("user_email")
    private val loggedInKey = booleanPreferencesKey("logged_in")
    private val seededKey = booleanPreferencesKey("has_seeded")

    // Saved account credentials (from signup).
    // NOTE: plain-text password — fine for a class project, NOT for production.
    private val savedEmailKey = stringPreferencesKey("account_email")
    private val savedPasswordKey = stringPreferencesKey("account_password")

    val isDark: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[darkModeKey] ?: true }

    val accentColor: Flow<Long> = context.dataStore.data
        .map { prefs -> prefs[accentKey] ?: 0xFF22C55E }

    val userName: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[nameKey] ?: "John Doe" }

    val userEmail: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[emailKey] ?: "john.doe@example.com" }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[loggedInKey] ?: false }

    val hasSeeded: Flow<Boolean> = context.dataStore.data
        .map { prefs -> prefs[seededKey] ?: false }

    suspend fun setDark(value: Boolean) {
        context.dataStore.edit { prefs -> prefs[darkModeKey] = value }
    }

    suspend fun setAccent(value: Long) {
        context.dataStore.edit { prefs -> prefs[accentKey] = value }
    }

    suspend fun setProfile(name: String, email: String) {
        context.dataStore.edit { prefs ->
            prefs[nameKey] = name
            prefs[emailKey] = email
        }
    }

    suspend fun setLoggedIn(value: Boolean) {
        context.dataStore.edit { prefs -> prefs[loggedInKey] = value }
    }

    suspend fun setSeeded(value: Boolean) {
        context.dataStore.edit { prefs -> prefs[seededKey] = value }
    }

    // Save the account created at signup
    suspend fun saveAccount(email: String, password: String) {
        context.dataStore.edit { prefs ->
            prefs[savedEmailKey] = email
            prefs[savedPasswordKey] = password
        }
    }

    // Read the saved account once, to check a login attempt.
    // Returns null if no account was ever saved.
    suspend fun getSavedAccount(): Pair<String, String>? {
        val prefs = context.dataStore.data.first()
        val email = prefs[savedEmailKey]
        val password = prefs[savedPasswordKey]
        return if (email != null && password != null) email to password else null
    }
}