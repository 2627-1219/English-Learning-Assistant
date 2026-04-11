package com.sanlitech.miprimerapp.data

import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max

object PracticeTracker {

    private const val PREFS_NAME = "practice_tracker"
    private const val KEY_LAST_PRACTICE_DATE = "last_practice_date"
    private const val KEY_CURRENT_STREAK = "current_streak"
    private const val KEY_LONGEST_STREAK = "longest_streak"
    private const val KEY_TOTAL_PRACTICES = "total_practices"
    private const val KEY_TOTAL_MINUTES = "total_minutes"
    private const val KEY_TOTAL_PHRASES = "total_phrases"
    private const val KEY_PRACTICE_HISTORY = "practice_history"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /**
     * Registra una sesión de práctica
     */
    fun recordPracticeSession(
        context: Context,
        durationMinutes: Int = 5,
        phrasesCompleted: Int = 0
    ) {
        val prefs = getPrefs(context)
        val today = getTodayDate()
        val lastPractice = prefs.getString(KEY_LAST_PRACTICE_DATE, "")

        // Actualizar streak
        updateStreak(context, today, lastPractice)

        // Actualizar estadísticas totales
        val totalPractices = prefs.getInt(KEY_TOTAL_PRACTICES, 0)
        val totalMinutes = prefs.getInt(KEY_TOTAL_MINUTES, 0)
        val totalPhrases = prefs.getInt(KEY_TOTAL_PHRASES, 0)

        prefs.edit().apply {
            putString(KEY_LAST_PRACTICE_DATE, today)
            putInt(KEY_TOTAL_PRACTICES, totalPractices + 1)
            putInt(KEY_TOTAL_MINUTES, totalMinutes + durationMinutes)
            putInt(KEY_TOTAL_PHRASES, totalPhrases + phrasesCompleted)
            apply()
        }

        // Guardar en historial
        addToHistory(context, today, durationMinutes, phrasesCompleted)
    }

    /**
     * Actualiza el streak actual
     */
    private fun updateStreak(context: Context, today: String, lastPractice: String?) {
        val prefs = getPrefs(context)
        val currentStreak = prefs.getInt(KEY_CURRENT_STREAK, 0)
        val longestStreak = prefs.getInt(KEY_LONGEST_STREAK, 0)

        val newStreak = if (lastPractice.isNullOrEmpty()) {
            // Primera vez
            1
        } else if (lastPractice == today) {
            // Ya practicó hoy, mantener el streak
            currentStreak
        } else if (isYesterday(lastPractice)) {
            // Practicó ayer, incrementar streak
            currentStreak + 1
        } else {
            // Se rompió el streak
            1
        }

        prefs.edit().apply {
            putInt(KEY_CURRENT_STREAK, newStreak)
            putInt(KEY_LONGEST_STREAK, max(longestStreak, newStreak))
            apply()
        }
    }

    /**
     * Agrega al historial de prácticas
     */
    private fun addToHistory(context: Context, date: String, minutes: Int, phrases: Int) {
        val prefs = getPrefs(context)
        val historyJson = prefs.getString(KEY_PRACTICE_HISTORY, "{}") ?: "{}"

        try {
            val history = parseHistoryJson(historyJson).toMutableMap()
            history[date] = PracticeSession(date, minutes, phrases)

            val newHistoryJson = historyToJson(history)
            prefs.edit().putString(KEY_PRACTICE_HISTORY, newHistoryJson).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Verifica si el usuario ha practicado hoy
     */
    fun hasCompletedToday(context: Context): Boolean {
        val prefs = getPrefs(context)
        val lastPractice = prefs.getString(KEY_LAST_PRACTICE_DATE, "")
        return lastPractice == getTodayDate()
    }

    /**
     * Obtiene el streak actual
     */
    fun getCurrentStreak(context: Context): Int {
        val prefs = getPrefs(context)
        val lastPractice = prefs.getString(KEY_LAST_PRACTICE_DATE, "")
        val streak = prefs.getInt(KEY_CURRENT_STREAK, 0)

        // Verificar si el streak sigue válido
        return if (lastPractice.isNullOrEmpty()) {
            0
        } else if (lastPractice == getTodayDate() || isYesterday(lastPractice)) {
            streak
        } else {
            // El streak se rompió
            prefs.edit().putInt(KEY_CURRENT_STREAK, 0).apply()
            0
        }
    }

    /**
     * Obtiene el streak más largo
     */
    fun getLongestStreak(context: Context): Int {
        return getPrefs(context).getInt(KEY_LONGEST_STREAK, 0)
    }

    /**
     * Obtiene el total de prácticas
     */
    fun getTotalPractices(context: Context): Int {
        return getPrefs(context).getInt(KEY_TOTAL_PRACTICES, 0)
    }

    /**
     * Obtiene el total de minutos
     */
    fun getTotalMinutes(context: Context): Int {
        return getPrefs(context).getInt(KEY_TOTAL_MINUTES, 0)
    }

    /**
     * Obtiene el total de frases
     */
    fun getTotalPhrases(context: Context): Int {
        return getPrefs(context).getInt(KEY_TOTAL_PHRASES, 0)
    }

    /**
     * Obtiene el historial de los últimos 30 días
     */
    fun getLast30DaysHistory(context: Context): List<PracticeSession> {
        val prefs = getPrefs(context)
        val historyJson = prefs.getString(KEY_PRACTICE_HISTORY, "{}") ?: "{}"
        val history = parseHistoryJson(historyJson)

        val calendar = Calendar.getInstance()
        val last30Days = mutableListOf<PracticeSession>()

        for (i in 0 until 30) {
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
            last30Days.add(history[date] ?: PracticeSession(date, 0, 0))
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }

        return last30Days.reversed()
    }

    /**
     * Obtiene estadísticas de la semana actual
     */
    fun getWeeklyStats(context: Context): WeeklyStats {
        val history = getLast30DaysHistory(context).takeLast(7)
        val daysCompleted = history.count { it.minutes > 0 }
        val totalMinutes = history.sumOf { it.minutes }
        val totalPhrases = history.sumOf { it.phrases }

        return WeeklyStats(
            daysCompleted = daysCompleted,
            totalMinutes = totalMinutes,
            totalPhrases = totalPhrases,
            completionRate = (daysCompleted / 7.0 * 100).toInt()
        )
    }

    /**
     * Resetea todas las estadísticas
     */
    fun resetAllStats(context: Context) {
        getPrefs(context).edit().clear().apply()
    }

    // Funciones auxiliares
    private fun getTodayDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    private fun isYesterday(dateString: String): Boolean {
        try {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = format.parse(dateString) ?: return false

            val yesterday = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -1)
            }
            val yesterdayString = format.format(yesterday.time)

            return dateString == yesterdayString
        } catch (e: Exception) {
            return false
        }
    }

    private fun parseHistoryJson(json: String): Map<String, PracticeSession> {
        val history = mutableMapOf<String, PracticeSession>()
        try {
            // Parseo simple sin librerías externas
            val entries = json.trim('{', '}').split(",")
            for (entry in entries) {
                if (entry.contains(":")) {
                    val parts = entry.split(":")
                    val date = parts[0].trim('"')
                    val data = parts[1].trim()
                    // Formato simple: "minutos-frases"
                    val values = data.split("-")
                    if (values.size == 2) {
                        history[date] = PracticeSession(
                            date,
                            values[0].toIntOrNull() ?: 0,
                            values[1].toIntOrNull() ?: 0
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return history
    }

    private fun historyToJson(history: Map<String, PracticeSession>): String {
        val entries = history.map { (date, session) ->
            "\"$date\":\"${session.minutes}-${session.phrases}\""
        }
        return "{${entries.joinToString(",")}}"
    }

    data class PracticeSession(
        val date: String,
        val minutes: Int,
        val phrases: Int
    )

    data class WeeklyStats(
        val daysCompleted: Int,
        val totalMinutes: Int,
        val totalPhrases: Int,
        val completionRate: Int
    )
}