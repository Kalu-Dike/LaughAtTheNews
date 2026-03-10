package com.comacomltd.laughatthenews.data.preferences

import android.content.Context
import android.content.SharedPreferences

object SessionManager {

    private const val PREF_NAME = "LaughAtTheNewsPrefs"
    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun saveUserSession(uid: String, userName: String, isController: Boolean) {
        prefs.edit().apply {
            putString("uid", uid)
            putString("userName", userName)
            putBoolean("isController", isController)
            apply()
        }
    }

    fun getUserUid(): String? = prefs.getString("uid", null)
    fun getUserName(): String? = prefs.getString("userName", null)
    fun isController(): Boolean = prefs.getBoolean("isController", false)

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}