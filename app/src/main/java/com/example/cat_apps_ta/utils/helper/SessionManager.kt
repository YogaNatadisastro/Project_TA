package com.example.cat_apps_ta.utils.helper

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SessionManager (context: Context) {

    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val PREFS_NAME = "cat_apps_prefs"
        private const val KEY_ACCESS = "access_token"
        private const val KEY_REFRESH = "refresh_token"
        private const val KEY_EXPIRES_AT = "expires_at"
    }

    private val appContext = context.applicationContext

    private val prefs: SharedPreferences by lazy {
        try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    fun saveAuth(
        accessToken: String,
        refreshToken: String,
        expiresAtEpochMs: String
    ) {
        prefs.edit {
            putString(KEY_ACCESS, accessToken)
            putString(KEY_REFRESH, refreshToken)
            putString(KEY_EXPIRES_AT, expiresAtEpochMs)
        }
    }

    fun fetchAccessToken(): String? = prefs.getString(KEY_ACCESS, null)
    fun fetchRefreshToken(): String? = prefs.getString(KEY_REFRESH, null)
    fun getExpiry(): String? = prefs.getString(KEY_EXPIRES_AT, null)


    @SuppressLint("CommitPrefEdits")
    fun updateAccessToken(newAccess: String, expiresAtEpochMs: Long, newRefresh: String? = null) {
        prefs.edit {
            putString(KEY_ACCESS, newAccess)
            putLong(KEY_EXPIRES_AT, expiresAtEpochMs)
            newRefresh?.let { putString(KEY_REFRESH, it) }
        }
    }

    fun isLoggedIn(): Boolean {
        val token = fetchAccessToken() ?: return false
        val exp = getExpiry()
        return exp!! > System.currentTimeMillis().toString()
    }

    fun saveUserId(id: Int) {
        prefs.edit { putInt(KEY_USER_ID, id) }
    }

    fun getUserId(): Int {
        return prefs.getInt(KEY_USER_ID, -1)
    }

    fun saveUserRole(roleId: Int) {
        prefs.edit { putInt("user_role", roleId) }
    }

    fun getUserRole(): Int? {
        val id = prefs.getInt("user_role", -1)
        return if (id != -1) id else null
    }

    fun clearSession() {
        try {
            prefs.edit { clear().apply() }
        } catch (e: Exception) {
            appContext.deleteSharedPreferences(PREFS_NAME)
        }
    }

}