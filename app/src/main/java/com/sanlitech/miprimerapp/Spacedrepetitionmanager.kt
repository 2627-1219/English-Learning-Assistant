package com.sanlitech.miprimerapp

import android.content.Context
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Spaced Repetition — algoritmo SM-2 simplificado.
 * Todo guardado en SharedPreferences. 100% offline y gratis.
 *
 * Intervalos:
 *   Fallo       → 1 día
 *   1er éxito   → 3 días
 *   2do éxito   → 7 días
 *   3er éxito   → 14 días
 *   4to+ éxito  → 30 días
 */
object SpacedRepetitionManager {

    private const val PREFS = "srs_prefs"

    private fun key(phrase: String, suffix: String): String {
        val safe = phrase.take(40).replace(" ", "_")
        return "${safe}_$suffix"
    }

    /** Registra resultado de una práctica */
    fun record(ctx: Context, phrase: String, success: Boolean) {
        val prefs     = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val streak    = prefs.getInt(key(phrase, "streak"), 0)
        val newStreak = if (success) streak + 1 else 0
        val interval  = when {
            !success        -> 1
            newStreak == 1  -> 3
            newStreak == 2  -> 7
            newStreak == 3  -> 14
            else            -> 30
        }
        val nextDate = LocalDate.now().plusDays(interval.toLong()).toString()
        prefs.edit()
            .putInt(key(phrase, "streak"), newStreak)
            .putString(key(phrase, "next"), nextDate)
            .putLong(key(phrase, "last"), System.currentTimeMillis())
            .apply()
    }

    /** ¿Esta frase debe revisarse hoy? */
    fun isDue(ctx: Context, phrase: String): Boolean {
        val prefs   = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val nextStr = prefs.getString(key(phrase, "next"), null) ?: return true
        return try {
            !LocalDate.now().isBefore(LocalDate.parse(nextStr))
        } catch (e: Exception) { true }
    }

    /** Lista de frases debidas hoy, limitada a maxCount */
    fun getDueToday(ctx: Context, phrases: List<String>, maxCount: Int = 20): List<String> =
        phrases.filter { isDue(ctx, it) }.take(maxCount)

    /** Días hasta la próxima revisión (0 = ya debida) */
    fun daysUntilDue(ctx: Context, phrase: String): Long {
        val prefs   = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val nextStr = prefs.getString(key(phrase, "next"), null) ?: return 0L
        return try {
            ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(nextStr)).coerceAtLeast(0)
        } catch (e: Exception) { 0L }
    }

    /** Racha de éxitos de una frase */
    fun getStreak(ctx: Context, phrase: String): Int =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt(key(phrase, "streak"), 0)

    /** Frases con streak ≥ 4 (consideradas dominadas) */
    fun getMasteredCount(ctx: Context): Int {
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.all.keys
            .filter { it.endsWith("_streak") }
            .count { (prefs.getInt(it, 0)) >= 4 }
    }

    /** Total de frases que han sido practicadas al menos una vez */
    fun getTotalPracticed(ctx: Context): Int {
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.all.keys.count { it.endsWith("_streak") }
    }
}