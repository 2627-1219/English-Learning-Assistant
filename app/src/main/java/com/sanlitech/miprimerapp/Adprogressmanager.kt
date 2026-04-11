package com.sanlitech.miprimerapp

import android.content.Context

/**
 * Manager central para controlar todos los triggers de anuncios.
 *
 * Reglas implementadas:
 *
 * SHADOWING (desde A2):
 *   - Cada 10 palabras aprendidas → Rewarded Interstitial
 *   - Completar nivel A1 → desbloquear A2 con video (Rewarded)
 *
 * PHONETIC (sumatoria de las 4 secciones):
 *   - Primera vez que explora cada tab → Rewarded Interstitial
 *   - Cambio de tab si lleva +6h sin aprender en esa sección → Rewarded Interstitial
 *   - Cada 100 frases aprendidas en total (suma de las 4 secciones) → Rewarded Interstitial
 *
 * WRITING (desde A2):
 *   - Cada 10 frases aprendidas en Listen&Write o Word Order → Rewarded Interstitial
 *   - Primera vez que cambia entre Listen&Write y Word Order → Rewarded Interstitial
 *   - Completar ambas mini-secciones del nivel actual → desbloquear con video (Rewarded)
 */
object AdProgressManager {

    private const val PREFS = "ad_progress"

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // ══════════════════════════════════════════════════════════════════════
    //  SHADOWING
    // ══════════════════════════════════════════════════════════════════════

    /** Registra una palabra aprendida en Shadowing y retorna true si toca mostrar ad */
    fun recordShadowingWord(ctx: Context, level: String): Boolean {
        val noAds = listOf("A1") // A1 no tiene ads
        if (level in noAds) return false

        val p   = prefs(ctx)
        val key = "shadow_count_$level"
        val count = p.getInt(key, 0) + 1
        p.edit().putInt(key, count).apply()
        return count % 10 == 0
    }

    /** Retorna true si el nivel de shadowing está completo y el siguiente bloqueado */
    fun shadowingLevelCompleted(ctx: Context, currentLevel: String): Boolean {
        val p   = prefs(ctx)
        return p.getBoolean("shadow_level_done_$currentLevel", false)
    }

    fun markShadowingLevelDone(ctx: Context, level: String) {
        prefs(ctx).edit().putBoolean("shadow_level_done_$level", true).apply()
    }

    // ══════════════════════════════════════════════════════════════════════
    //  PHONETIC
    // ══════════════════════════════════════════════════════════════════════

    /** Retorna true si es la primera vez que el usuario entra a este tab */
    fun isFirstTimePhoneticTab(ctx: Context, tabName: String): Boolean {
        val p   = prefs(ctx)
        val key = "phonetic_first_$tabName"
        return if (!p.getBoolean(key, false)) {
            p.edit().putBoolean(key, true).apply()
            true
        } else false
    }

    /** Registra actividad en un tab (guarda timestamp) */
    fun recordPhoneticActivity(ctx: Context, tabName: String) {
        prefs(ctx).edit()
            .putLong("phonetic_last_activity_$tabName", System.currentTimeMillis())
            .apply()
    }

    /** Retorna true si el tab lleva más de 6 horas sin actividad */
    fun phoneticTabInactive6h(ctx: Context, tabName: String): Boolean {
        val last = prefs(ctx).getLong("phonetic_last_activity_$tabName", 0L)
        if (last == 0L) return false // nunca ha entrado → ya lo maneja isFirstTime
        val elapsed = System.currentTimeMillis() - last
        return elapsed >= 6 * 60 * 60 * 1000L
    }

    /** Registra una frase aprendida en phonetic (suma total) y retorna true cada 100 */
    fun recordPhoneticPhrase(ctx: Context): Boolean {
        val p     = prefs(ctx)
        val count = p.getInt("phonetic_total", 0) + 1
        p.edit().putInt("phonetic_total", count).apply()
        return count % 100 == 0
    }

    // ══════════════════════════════════════════════════════════════════════
    //  WRITING
    // ══════════════════════════════════════════════════════════════════════

    /** Registra frase aprendida en Writing y retorna true cada 10 (solo desde A2) */
    fun recordWritingPhrase(ctx: Context, level: String, mode: String): Boolean {
        val noAds = listOf("A1")
        if (level in noAds) return false

        val p   = prefs(ctx)
        val key = "writing_count_${level}_$mode"
        val count = p.getInt(key, 0) + 1
        p.edit().putInt(key, count).apply()
        return count % 10 == 0
    }

    /** Retorna true si es la primera vez que cambia entre Listen&Write y Word Order */
    fun isFirstWritingModeSwitch(ctx: Context, level: String): Boolean {
        val p   = prefs(ctx)
        val key = "writing_first_switch_$level"
        return if (!p.getBoolean(key, false)) {
            p.edit().putBoolean(key, true).apply()
            true
        } else false
    }

    /** Marca una mini-sección de writing como completada */
    fun markWritingModeCompleted(ctx: Context, level: String, mode: String) {
        prefs(ctx).edit().putBoolean("writing_done_${level}_$mode", true).apply()
    }

    /** Retorna true si ambas mini-secciones del nivel están completadas */
    fun areBothWritingModesCompleted(ctx: Context, level: String): Boolean {
        val p = prefs(ctx)
        return p.getBoolean("writing_done_${level}_FILL", false) &&
                p.getBoolean("writing_done_${level}_ORDER", false)
    }

    /** Retorna true si el siguiente nivel de writing ya fue desbloqueado con video */
    fun isWritingLevelUnlockedByAd(ctx: Context, level: String): Boolean =
        prefs(ctx).getBoolean("writing_ad_unlocked_$level", false)

    fun markWritingLevelUnlockedByAd(ctx: Context, level: String) {
        prefs(ctx).edit().putBoolean("writing_ad_unlocked_$level", true).apply()
    }
}