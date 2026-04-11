package com.sanlitech.miprimerapp.data

import android.content.Context
import android.content.SharedPreferences

object UserPreferences {

    private const val PREFS_NAME = "user_preferences"
    private const val KEY_CURRENT_LEVEL = "current_level"
    private const val KEY_TARGET_ACCENT = "target_accent"
    private const val KEY_DAILY_GOAL_MINUTES = "daily_goal_minutes"
    private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getCurrentLevel(context: Context): String {
        return getPrefs(context).getString(KEY_CURRENT_LEVEL, "A1") ?: "A1"
    }

    fun setCurrentLevel(context: Context, level: String) {
        getPrefs(context).edit().putString(KEY_CURRENT_LEVEL, level).apply()
    }

    fun getTargetAccent(context: Context): String {
        return getPrefs(context).getString(KEY_TARGET_ACCENT, "US") ?: "US"
    }

    fun setTargetAccent(context: Context, accent: String) {
        getPrefs(context).edit().putString(KEY_TARGET_ACCENT, accent).apply()
    }

    fun getDailyGoalMinutes(context: Context): Int {
        return getPrefs(context).getInt(KEY_DAILY_GOAL_MINUTES, 10)
    }

    fun setDailyGoalMinutes(context: Context, minutes: Int) {
        getPrefs(context).edit().putInt(KEY_DAILY_GOAL_MINUTES, minutes).apply()
    }

    fun isOnboardingCompleted(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_ONBOARDING_COMPLETED, false)
    }

    fun setOnboardingCompleted(context: Context, completed: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_ONBOARDING_COMPLETED, completed).apply()
    }
}