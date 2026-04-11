package com.sanlitech.miprimerapp

import android.content.Context

object ExamAttemptManager {

    private const val PREFS        = "exam_attempts"
    private const val MAX_ATTEMPTS = 2
    private const val DOS_HORAS_MS = 2 * 60 * 60 * 1000L // 2 horas en milisegundos

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // ── Reinicia si han pasado más de 2 horas desde el último reset ───────
    private fun resetIfExpired(prefs: android.content.SharedPreferences, level: String) {
        val lastReset = prefs.getLong("reset_time_$level", 0L)
        val ahora     = System.currentTimeMillis()

        if (ahora - lastReset >= DOS_HORAS_MS) {
            prefs.edit()
                .putLong("reset_time_$level", ahora)
                .putInt("used_$level", 0)
                .putBoolean("video_watched_$level", false)
                .apply()
        }
    }

    // ── ¿Cuántos minutos faltan para el próximo reset? ────────────────────
    fun minutosParaReset(context: Context, level: String): Long {
        val p         = prefs(context)
        val lastReset = p.getLong("reset_time_$level", 0L)
        val ahora     = System.currentTimeMillis()
        val transcurrido = ahora - lastReset
        val falta = DOS_HORAS_MS - transcurrido
        return if (falta <= 0) 0L else falta / 60000L
    }

    // ── ¿Ya vio el video en este período de 2 horas? ─────────────────────
    fun hasWatchedVideoToday(context: Context, level: String): Boolean {
        val p = prefs(context)
        resetIfExpired(p, level)
        return p.getBoolean("video_watched_$level", false)
    }

    // ── Registra que vio el video y desbloquea los 2 intentos ─────────────
    fun markVideoWatched(context: Context, level: String) {
        prefs(context).edit()
            .putBoolean("video_watched_$level", true)
            .putInt("used_$level", 0)
            .apply()
    }

    // ── Intentos restantes ────────────────────────────────────────────────
    fun getRemainingAttempts(context: Context, level: String): Int {
        val p = prefs(context)
        resetIfExpired(p, level)
        if (!p.getBoolean("video_watched_$level", false)) return 0
        val used = p.getInt("used_$level", 0)
        return (MAX_ATTEMPTS - used).coerceAtLeast(0)
    }

    // ── Consume 1 intento ─────────────────────────────────────────────────
    fun consumeAttempt(context: Context, level: String) {
        val p    = prefs(context)
        val used = p.getInt("used_$level", 0)
        p.edit().putInt("used_$level", used + 1).apply()
    }

    fun hasAttempts(context: Context, level: String) =
        getRemainingAttempts(context, level) > 0
}