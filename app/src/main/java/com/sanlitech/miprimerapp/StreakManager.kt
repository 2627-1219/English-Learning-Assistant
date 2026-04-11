package com.sanlitech.miprimerapp

import android.content.Context
import java.time.LocalDate

object StreakManager {

    private const val PREFS          = "streak_prefs"
    private const val KEY_LAST       = "last_session_date"
    private const val KEY_STREAK     = "current_streak"
    private const val KEY_BEST       = "best_streak"
    private const val KEY_TOTAL_SESS = "total_sessions"
    private const val KEY_WEEK       = "week_activity"   // JSON array of 7 booleans

    /** Llama esto al terminar cualquier sesión de práctica */
    fun recordSession(context: Context) {
        val prefs    = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val today    = LocalDate.now().toString()
        val last     = prefs.getString(KEY_LAST, "") ?: ""
        var streak   = prefs.getInt(KEY_STREAK, 0)
        var best     = prefs.getInt(KEY_BEST, 0)
        var total    = prefs.getInt(KEY_TOTAL_SESS, 0)

        if (last == today) return   // ya registrado hoy

        val yesterday = LocalDate.now().minusDays(1).toString()
        streak = if (last == yesterday) streak + 1 else 1

        if (streak > best) best = streak
        total++

        // Actualiza actividad semanal (7 bits, índice 0 = hoy, 6 = hace 6 días)
        val weekBits = loadWeekBits(prefs).toMutableList()
        weekBits[0] = true

        prefs.edit()
            .putString(KEY_LAST, today)
            .putInt(KEY_STREAK, streak)
            .putInt(KEY_BEST, best)
            .putInt(KEY_TOTAL_SESS, total)
            .putString(KEY_WEEK, weekBits.joinToString(",") { if (it) "1" else "0" })
            .apply()
    }

    fun currentStreak(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        // Invalidate streak if missed yesterday
        val last    = prefs.getString(KEY_LAST, "") ?: ""
        val today   = LocalDate.now().toString()
        val yest    = LocalDate.now().minusDays(1).toString()
        if (last != today && last != yest && last.isNotEmpty()) {
            prefs.edit().putInt(KEY_STREAK, 0).apply()
            return 0
        }
        return prefs.getInt(KEY_STREAK, 0)
    }

    fun bestStreak(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_BEST, 0)

    fun totalSessions(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_TOTAL_SESS, 0)

    /** Returns list of 7 booleans: index 0 = today, 6 = 6 days ago */
    fun weekActivity(context: Context): List<Boolean> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return loadWeekBits(prefs)
    }

    /** Advance week bits — call once a day (from daily notification or app open) */
    fun advanceDay(context: Context) {
        val prefs    = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val lastAdv  = prefs.getString("last_advance", "") ?: ""
        val today    = LocalDate.now().toString()
        if (lastAdv == today) return

        val bits = loadWeekBits(prefs).toMutableList()
        // Shift right (older)
        for (i in 6 downTo 1) bits[i] = bits[i - 1]
        bits[0] = false

        prefs.edit()
            .putString(KEY_WEEK, bits.joinToString(",") { if (it) "1" else "0" })
            .putString("last_advance", today)
            .apply()
    }

    private fun loadWeekBits(prefs: android.content.SharedPreferences): List<Boolean> {
        val raw = prefs.getString(KEY_WEEK, "0,0,0,0,0,0,0") ?: "0,0,0,0,0,0,0"
        return raw.split(",").map { it.trim() == "1" }.let {
            if (it.size == 7) it else List(7) { false }
        }
    }
}