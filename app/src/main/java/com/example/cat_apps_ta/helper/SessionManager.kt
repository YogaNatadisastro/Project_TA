package com.example.cat_apps_ta.helper

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.cat_apps_ta.di.model.sigunp.RoleId

class SessionManager (context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "cat_apps_prefs"
        private const val USER_TOKEN = "user_token"
        private const val USER_ROLE = "user_role"
    }

    fun saveAuthToken(token: String) {
        val editor = prefs.edit()
        editor.putString(USER_TOKEN, token)
        editor.apply()
    }

    fun saveUserRole(role: Int) {
        prefs.edit().putInt(USER_ROLE, role).apply()
    }

    fun getUserRole(): Int? {
        return prefs.getInt(USER_ROLE, -1)
    }

    fun fetchAuthToken(): String? {
        return prefs.getString(USER_TOKEN, null)
    }

    fun clearToken() {
        prefs.edit().remove(USER_TOKEN).apply()
    }

}