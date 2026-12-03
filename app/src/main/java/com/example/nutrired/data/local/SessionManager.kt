package com.example.nutrired.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
private val Context.dataStore by preferencesDataStore(name = "session")
class SessionManager(private val context: Context) {
    private val keyUser = stringPreferencesKey("user")
    private val keyRole = stringPreferencesKey("role")
    // Pair(usuario, rol) o null si no hay sesión guardada
    val session: Flow<Pair<String, String>?> = context.dataStore.data.map {
            prefs ->
        val user = prefs[keyUser]
        val role = prefs[keyRole]
        if (user != null && role != null) user to role else null
    }
    suspend fun save(user: String, role: String) {
        context.dataStore.edit { it[keyUser] = user; it[keyRole] = role }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}