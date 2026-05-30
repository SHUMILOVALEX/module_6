package com.example.module6.nobelclient.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.nobelDataStore: DataStore<Preferences> by preferencesDataStore(name = "nobel_prefs")

class NobelTokenDataStore(private val context: Context) {
    
    private val tokenKey = stringPreferencesKey("nobel_token")
    
    suspend fun saveToken(token: String) {
        context.nobelDataStore.edit { preferences ->
            preferences[tokenKey] = token
        }
    }
    
    suspend fun getToken(): String? {
        return context.nobelDataStore.data.map { preferences ->
            preferences[tokenKey]
        }.first()
    }
    
    suspend fun clearToken() {
        context.nobelDataStore.edit { preferences ->
            preferences.remove(tokenKey)
        }
    }
    
    suspend fun isLoggedIn(): Boolean {
        return getToken() != null
    }
}
