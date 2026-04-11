package com.sanlitech.miprimerapp

import android.content.Context
import java.time.LocalDate

data class SessionItem(
    val type: SessionItemType,
    val phraseId: String,
    val content: String,
    val translation: String,
    val cefrLevel: String = "",
    val accent: String = ""
)

enum class SessionItemType {
    SHADOWING, LEARNING, PHONETIC_LISTEN, WRITING, DICTATION
}

object DailySession {

    private const val PREFS      = "session_prefs"
    private const val KEY_DATE   = "session_date"
    private const val KEY_DONE   = "session_done"
    private const val KEY_SCORE  = "last_score"
    private const val KEY_TOTAL  = "total_xp_today"

    /**
     * Genera una sesión de ~15 min con:
     * - 3 frases SR vencidas (o nuevas si no hay)
     * - 2 shadowing
     * - 2 fonética (escuchar)
     * - 2 writing
     * - 2 dictado
     * Total: ~11 ítems
     */
    fun generateSession(context: Context, userLevel: String = "A1"): List<SessionItem> {
        val session = mutableListOf<SessionItem>()

        // 1. Frases de spaced repetition (CEFR)
        val allLearningIds = LEARNING_PHRASES.map { it.text }
        val dueIds = SpacedRepetition.getDueCards(context, allLearningIds).take(2)
        val newIds  = if (dueIds.size < 2)
            SpacedRepetition.getNewCards(context, allLearningIds, 2 - dueIds.size)
        else emptyList()

        (dueIds + newIds).forEach { id ->
            val phrase = LEARNING_PHRASES.find { it.text == id } ?: return@forEach
            session.add(SessionItem(SessionItemType.LEARNING, id, phrase.text, phrase.translation, phrase.cefrLevel))
        }

        // 2. Shadowing
        val shadowSample = SHADOW_PHRASES.shuffled().take(2)
        shadowSample.forEach {
            session.add(SessionItem(SessionItemType.SHADOWING, it.text, it.text, it.translation, accent = it.accent))
        }

        // 3. Writing (fill in the blank — frases A1-B1)
        val writingPhrases = LEARNING_PHRASES
            .filter { it.cefrLevel in listOf("A1", "A2", "B1") }
            .shuffled().take(2)
        writingPhrases.forEach {
            session.add(SessionItem(SessionItemType.WRITING, it.text, it.text, it.translation, it.cefrLevel))
        }

        // 4. Dictation
        val dictPhrases = LEARNING_PHRASES
            .filter { it.cefrLevel == userLevel || it.cefrLevel == nextLevel(userLevel) }
            .shuffled().take(2)
        dictPhrases.forEach {
            session.add(SessionItem(SessionItemType.DICTATION, it.text, it.text, it.translation, it.cefrLevel))
        }

        // 5. Phonetic (una de cada categoría)
        val phonetic = (HOMOPHONES + MINIMAL_PAIRS).shuffled().take(2)
        phonetic.forEach {
            session.add(SessionItem(
                SessionItemType.PHONETIC_LISTEN,
                it.wordA,
                "${it.wordA} vs ${it.wordB}",
                "${it.meaningA} vs ${it.meaningB}"
            ))
        }

        return session.shuffled()
    }

    fun markDone(context: Context, score: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_DATE, LocalDate.now().toString())
            .putBoolean(KEY_DONE, true)
            .putInt(KEY_SCORE, score)
            .apply()
        StreakManager.recordSession(context)
    }

    fun isDoneToday(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val date  = prefs.getString(KEY_DATE, "") ?: ""
        return date == LocalDate.now().toString() && prefs.getBoolean(KEY_DONE, false)
    }

    fun lastScore(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_SCORE, 0)

    private fun nextLevel(level: String): String = when (level) {
        "A1" -> "A2"; "A2" -> "B1"; "B1" -> "B2"; "B2" -> "C1"; else -> "C1"
    }
}