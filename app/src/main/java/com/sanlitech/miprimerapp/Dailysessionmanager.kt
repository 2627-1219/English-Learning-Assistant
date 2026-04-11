package com.sanlitech.miprimerapp

import android.content.Context
import java.time.LocalDate

/**
 * Genera la sesión diaria de práctica.
 * Mezcla: repaso SRS + frases nuevas + shadowing.
 * 100% offline — SharedPreferences.
 */
object DailySessionManager {

    private const val PREFS      = "daily_prefs"
    private const val KEY_STREAK = "day_streak"
    private const val KEY_LAST   = "last_session_date"
    private const val KEY_DONE   = "session_done"

    data class DailySession(
        val reviewPhrases: List<LearningPhrase>,
        val newPhrases:    List<LearningPhrase>,
        val shadowPhrases: List<ShadowPhrase>,
        val date: String
    ) {
        val totalItems get() = reviewPhrases.size + newPhrases.size + shadowPhrases.size
    }

    /** Genera (o reutiliza del mismo día) la sesión */
    fun getOrCreateSession(ctx: Context): DailySession {
        val today = LocalDate.now().toString()
        updateStreak(ctx, today)

        val allLearning = LEARNING_PHRASES         // ← nombre real en PhraseData.kt
        val allShadow   = SHADOW_PHRASES           // ← nombre real en PhraseData.kt

        // 1) Frases SRS debidas hoy
        val dueTexts = SpacedRepetitionManager.getDueToday(
            ctx, allLearning.map { it.text }, maxCount = 6
        )
        val duePhrases = dueTexts.mapNotNull { text ->
            allLearning.firstOrNull { it.text == text }
        }

        // 2) Frases nuevas (nunca practicadas)
        val srsPrefs = ctx.getSharedPreferences("srs_prefs", Context.MODE_PRIVATE)
        val newPhrases = allLearning
            .filter { p ->
                val key = "${p.text.take(40).replace(" ", "_")}_streak"
                !srsPrefs.contains(key)
            }
            .shuffled()
            .take((12 - duePhrases.size).coerceAtLeast(3))

        // 3) Shadowing
        val shadowPhrases = allShadow.shuffled().take(3)

        return DailySession(
            reviewPhrases = duePhrases,
            newPhrases    = newPhrases,
            shadowPhrases = shadowPhrases,
            date          = today
        )
    }

    fun markSessionDone(ctx: Context) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_DONE, LocalDate.now().toString()).apply()
    }

    fun isSessionDoneToday(ctx: Context): Boolean {
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getString(KEY_DONE, "") == LocalDate.now().toString()
    }

    fun getDayStreak(ctx: Context): Int =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_STREAK, 0)

    private fun updateStreak(ctx: Context, today: String) {
        val prefs     = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val last      = prefs.getString(KEY_LAST, "") ?: ""
        val streak    = prefs.getInt(KEY_STREAK, 0)
        val todayDate = LocalDate.parse(today)
        val lastDate  = try { LocalDate.parse(last) } catch (e: Exception) { null }

        val newStreak = when {
            lastDate == null                            -> 1
            lastDate == todayDate                       -> streak          // mismo día
            lastDate == todayDate.minusDays(1)          -> streak + 1      // consecutivo
            else                                        -> 1               // racha rota
        }

        if (lastDate != todayDate) {
            prefs.edit()
                .putInt(KEY_STREAK, newStreak)
                .putString(KEY_LAST, today)
                .apply()
        }
    }
}