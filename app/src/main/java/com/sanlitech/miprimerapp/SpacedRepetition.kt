package com.sanlitech.miprimerapp

import android.content.Context
import org.json.JSONObject
import java.time.LocalDate

// ══════════════════════════════════════════════════════════════
//  SM-2 Spaced Repetition Engine
//  Cada frase tiene: interval (días), repetitions, easeFactor
//  nextReview = fecha ISO en que vuelve a aparecer
// ══════════════════════════════════════════════════════════════

data class CardProgress(
    val id: String,
    var interval: Int      = 1,      // días hasta próxima revisión
    var repetitions: Int   = 0,      // veces acertada consecutivamente
    var easeFactor: Double = 2.5,    // factor de facilidad (2.5 default)
    var nextReview: String = LocalDate.now().toString(),  // ISO date
    var totalCorrect: Int  = 0,
    var totalWrong: Int    = 0
)

// Calidad de respuesta 0-5 (usamos 0=fail, 3=hard, 4=good, 5=easy)
enum class AnswerQuality(val value: Int) {
    FAIL(0), HARD(3), GOOD(4), EASY(5)
}

object SpacedRepetition {

    private const val PREFS = "sr_prefs"
    private const val KEY   = "sr_data"

    /** Actualiza el progreso de una tarjeta según la calidad de respuesta */
    fun recordAnswer(context: Context, phraseId: String, quality: AnswerQuality) {
        val card = getCard(context, phraseId)
        val q = quality.value

        if (q >= 3) {
            // Respuesta correcta
            card.interval = when (card.repetitions) {
                0 -> 1
                1 -> 6
                else -> (card.interval * card.easeFactor).toInt()
            }
            card.repetitions++
            card.totalCorrect++
        } else {
            // Respuesta incorrecta — reinicia
            card.interval    = 1
            card.repetitions = 0
            card.totalWrong++
        }

        // Actualiza ease factor (SM-2 formula)
        card.easeFactor = (card.easeFactor + 0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))
            .coerceAtLeast(1.3)

        card.nextReview = LocalDate.now().plusDays(card.interval.toLong()).toString()
        saveCard(context, card)
    }

    /** Retorna las tarjetas que toca revisar hoy */
    fun getDueCards(context: Context, phraseIds: List<String>): List<String> {
        val today = LocalDate.now()
        return phraseIds.filter { id ->
            val card = getCard(context, id)
            val review = runCatching { LocalDate.parse(card.nextReview) }.getOrDefault(today)
            !review.isAfter(today)
        }.sortedBy { id ->
            val card = getCard(context, id)
            runCatching { LocalDate.parse(card.nextReview) }.getOrDefault(today)
        }
    }

    /** Retorna tarjetas nuevas que aún no se han visto */
    fun getNewCards(context: Context, phraseIds: List<String>, limit: Int = 5): List<String> {
        val all = loadAll(context)
        return phraseIds.filter { it !in all }.take(limit)
    }

    /** Porcentaje de frases dominadas (interval >= 21 días) */
    fun masteryPercent(context: Context, phraseIds: List<String>): Int {
        if (phraseIds.isEmpty()) return 0
        val all = loadAll(context)
        val mastered = phraseIds.count { id ->
            all[id]?.let { it.interval >= 21 } ?: false
        }
        return (mastered * 100) / phraseIds.size
    }

    /** Score de confianza 0-100 para una frase */
    fun confidenceScore(context: Context, phraseId: String): Int {
        val card = getCard(context, phraseId)
        return (card.interval.toDouble() / 30.0 * 100).toInt().coerceIn(0, 100)
    }

    /** Stats globales */
    fun globalStats(context: Context): Map<String, Int> {
        val all = loadAll(context)
        val today = LocalDate.now()
        return mapOf(
            "totalSeen"    to all.size,
            "dueToday"     to all.values.count {
                runCatching { !LocalDate.parse(it.nextReview).isAfter(today) }.getOrDefault(false)
            },
            "mastered"     to all.values.count { it.interval >= 21 },
            "totalCorrect" to all.values.sumOf { it.totalCorrect },
            "totalWrong"   to all.values.sumOf { it.totalWrong }
        )
    }

    // ── Private ───────────────────────────────────────────────

    private fun getCard(context: Context, id: String): CardProgress {
        val all = loadAll(context)
        return all[id] ?: CardProgress(id)
    }

    private fun saveCard(context: Context, card: CardProgress) {
        val all = loadAll(context).toMutableMap()
        all[card.id] = card
        saveAll(context, all)
    }

    private fun loadAll(context: Context): Map<String, CardProgress> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val json  = prefs.getString(KEY, "{}") ?: "{}"
        val obj   = runCatching { JSONObject(json) }.getOrDefault(JSONObject())
        val map   = mutableMapOf<String, CardProgress>()
        obj.keys().forEach { key ->
            val c = obj.getJSONObject(key)
            map[key] = CardProgress(
                id           = key,
                interval     = c.optInt("interval", 1),
                repetitions  = c.optInt("reps", 0),
                easeFactor   = c.optDouble("ef", 2.5),
                nextReview   = c.optString("next", LocalDate.now().toString()),
                totalCorrect = c.optInt("correct", 0),
                totalWrong   = c.optInt("wrong", 0)
            )
        }
        return map
    }

    private fun saveAll(context: Context, map: Map<String, CardProgress>) {
        val obj = JSONObject()
        map.forEach { (key, card) ->
            val c = JSONObject()
            c.put("interval", card.interval)
            c.put("reps",     card.repetitions)
            c.put("ef",       card.easeFactor)
            c.put("next",     card.nextReview)
            c.put("correct",  card.totalCorrect)
            c.put("wrong",    card.totalWrong)
            obj.put(key, c)
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, obj.toString()).apply()
    }
}