package com.sanlitech.miprimerapp

import android.content.Context
import android.content.SharedPreferences

class ShadowProgressRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("shadow_progress", Context.MODE_PRIVATE)

    // CAMBIO: Agregado C2 como sexto nivel
    private val levels = listOf("A1", "A2", "B1", "B2", "C1", "C2")

    // Niveles desbloqueados
    fun isLevelUnlocked(level: String): Boolean {
        // Solo A1 siempre desbloqueado
        if (level == "A1") return true

        val index = levels.indexOf(level)
        if (index <= 0) return false

        val previous = levels[index - 1]
        return prefs.getBoolean("level_completed_$previous", false)
    }

    fun completeLevel(level: String) {
        prefs.edit().putBoolean("level_completed_$level", true).apply()
    }

    // Frases completadas (usamos el índice como ID)
    fun markPhraseCompleted(phraseId: Int) {
        val set = prefs.getStringSet("completed_phrases", mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        set.add(phraseId.toString())
        prefs.edit().putStringSet("completed_phrases", set).apply()
    }

    fun isPhraseCompleted(phraseId: Int): Boolean {
        val set = prefs.getStringSet("completed_phrases", mutableSetOf()) ?: return false
        return set.contains(phraseId.toString())
    }

    // Obtener IDs de frases para un nivel y acento
    private fun getPhraseIdsForLevelAndAccent(level: String, accent: String): List<Int> {
        return SHADOW_PHRASES.indices
            .filter { SHADOW_PHRASES[it].cefrLevel == level && SHADOW_PHRASES[it].accent == accent }
            .toList()
    }

    // Contar cuántas frases de un nivel y acento han sido completadas
    fun getCompletedCount(level: String, accent: String): Int {
        val ids = getPhraseIdsForLevelAndAccent(level, accent)
        val completed = prefs.getStringSet("completed_phrases", mutableSetOf()) ?: return 0
        return ids.count { completed.contains(it.toString()) }
    }

    // Verificar si un nivel está completamente terminado (para un acento)
    fun isLevelComplete(level: String, accent: String): Boolean {
        val total = getPhraseIdsForLevelAndAccent(level, accent).size
        return total > 0 && getCompletedCount(level, accent) >= total
    }

    // Resetear progreso
    fun reset() {
        prefs.edit().clear().apply()
    }
}