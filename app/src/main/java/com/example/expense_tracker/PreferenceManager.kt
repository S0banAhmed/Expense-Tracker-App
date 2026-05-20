package com.example.expense_tracker

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate

class PreferenceManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("expense_tracker_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_ONBOARDING_COMPLETE = "onboarding_complete"
        private const val KEY_THEME = "app_theme"
        private const val KEY_LANGUAGE = "app_language"
        private const val PREFIX_PASSWORD = "password_"
        private const val PREFIX_NAME = "name_"
    }

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        set(value) = prefs.edit().putBoolean(KEY_IS_LOGGED_IN, value).apply()

    var userName: String?
        get() = prefs.getString(KEY_USER_NAME, "User")
        set(value) = prefs.edit().putString(KEY_USER_NAME, value).apply()

    var userEmail: String?
        get() = prefs.getString(KEY_USER_EMAIL, null)
        set(value) = prefs.edit().putString(KEY_USER_EMAIL, value).apply()
        
    var isOnboardingComplete: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING_COMPLETE, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETE, value).apply()

    var theme: Int
        get() = prefs.getInt(KEY_THEME, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        set(value) = prefs.edit().putInt(KEY_THEME, value).apply()

    var language: String
        get() = prefs.getString(KEY_LANGUAGE, "en") ?: "en"
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value).apply()

    fun registerUser(email: String, password: String, name: String): Boolean {
        if (isEmailRegistered(email)) return false
        prefs.edit().apply {
            putString(PREFIX_PASSWORD + email, password)
            putString(PREFIX_NAME + email, name)
            apply()
        }
        return true
    }

    fun isEmailRegistered(email: String): Boolean {
        return prefs.contains(PREFIX_PASSWORD + email)
    }

    fun checkCredentials(email: String, password: String): Boolean {
        return prefs.getString(PREFIX_PASSWORD + email, null) == password
    }

    fun getUserNameByEmail(email: String): String? {
        return prefs.getString(PREFIX_NAME + email, null)
    }

    fun updatePassword(email: String, newPassword: String) {
        prefs.edit().putString(PREFIX_PASSWORD + email, newPassword).apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
