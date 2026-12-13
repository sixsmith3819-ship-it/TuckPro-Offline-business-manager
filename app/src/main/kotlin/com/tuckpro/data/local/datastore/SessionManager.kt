package com.tuckpro.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Session Manager
 * Handles user session management with DataStore
 */
class SessionManager(context: Context) {
    
    private val dataStore: DataStore<Preferences> = context.dataStore
    
    companion object {
        private const val SESSION_PREFERENCES_NAME = "tuckpro_session"
        private val CURRENT_USER_ID = longPreferencesKey("current_user_id")
        private val CURRENT_USER_USERNAME = stringPreferencesKey("current_user_username")
        private val CURRENT_USER_ROLE = stringPreferencesKey("current_user_role")
        private val SESSION_START_TIME = longPreferencesKey("session_start_time")
        private val LAST_ACTIVITY_TIME = longPreferencesKey("last_activity_time")
        
        // Session timeout in milliseconds (30 minutes)
        private const val SESSION_TIMEOUT_MS = 30 * 60 * 1000L
    }
    
    /**
     * Save current session
     */
    suspend fun saveSession(userId: Long, username: String, role: String) {
        val now = System.currentTimeMillis()
        dataStore.edit { preferences ->
            preferences[CURRENT_USER_ID] = userId
            preferences[CURRENT_USER_USERNAME] = username
            preferences[CURRENT_USER_ROLE] = role
            preferences[SESSION_START_TIME] = now
            preferences[LAST_ACTIVITY_TIME] = now
        }
    }
    
    /**
     * Update last activity time
     */
    suspend fun updateLastActivity() {
        dataStore.edit { preferences ->
            preferences[LAST_ACTIVITY_TIME] = System.currentTimeMillis()
        }
    }
    
    /**
     * Get current user ID
     */
    fun getCurrentUserId(): Flow<Long?> {
        return dataStore.data.map { preferences ->
            preferences[CURRENT_USER_ID]
        }
    }
    
    /**
     * Get current user username
     */
    fun getCurrentUsername(): Flow<String?> {
        return dataStore.data.map { preferences ->
            preferences[CURRENT_USER_USERNAME]
        }
    }
    
    /**
     * Get current user role
     */
    fun getCurrentUserRole(): Flow<String?> {
        return dataStore.data.map { preferences ->
            preferences[CURRENT_USER_ROLE]
        }
    }
    
    /**
     * Get session start time
     */
    suspend fun getSessionStartTime(): Long? {
        return dataStore.data.map { preferences ->
            preferences[SESSION_START_TIME]
        }.map { it }.let { return it.map { it }.firstOrNull() ?: return null }
    }
    
    /**
     * Get last activity time
     */
    suspend fun getLastActivityTime(): Long? {
        return dataStore.data.map { preferences ->
            preferences[LAST_ACTIVITY_TIME]
        }.map { it }.let { return it.map { it }.firstOrNull() ?: return null }
    }
    
    /**
     * Check if session is valid (not expired)
     */
    suspend fun isSessionValid(): Boolean {
        val lastActivityTime = getLastActivityTime() ?: return false
        val now = System.currentTimeMillis()
        return (now - lastActivityTime) < SESSION_TIMEOUT_MS
    }
    
    /**
     * Check if user is logged in
     */
    suspend fun isUserLoggedIn(): Boolean {
        return getCurrentUserId().map { it != null }.let { 
            var result = false
            it.collect { value -> result = value }
            result
        }
    }
    
    /**
     * Clear session on logout
     */
    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(CURRENT_USER_ID)
            preferences.remove(CURRENT_USER_USERNAME)
            preferences.remove(CURRENT_USER_ROLE)
            preferences.remove(SESSION_START_TIME)
            preferences.remove(LAST_ACTIVITY_TIME)
        }
    }
}

/**
 * DataStore setup extension
 */
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tuckpro_session"
)
