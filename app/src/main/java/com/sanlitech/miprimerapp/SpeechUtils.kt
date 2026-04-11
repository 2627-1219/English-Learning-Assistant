package com.sanlitech.miprimerapp

import java.util.Locale

object SpeechUtils {

    fun accentLocale(isUK: Boolean): Locale {
        return if (isUK) Locale.UK else Locale.US
    }

    fun scoreToReward(score: Int): Pair<Int, String> {
        return when {
            score >= 90 -> Pair(20, "🔥 Perfect!")
            score >= 70 -> Pair(15, "⭐ Great!")
            score >= 40 -> Pair(10, "👍 Good!")
            else        -> Pair(5,  "💪 Keep trying!")
        }
    }

    /**
     * Compara lo que dijo el niño con la respuesta esperada.
     *
     * Fix para Beginner:
     *  - Si el target es 1 sola palabra (ej. "Dog", "Blue"), se hace
     *    comparación directa — cualquier resultado que CONTENGA esa
     *    palabra cuenta como correcto (score 95).
     *  - También acepta múltiples opciones separadas por "/" o "."
     *    (ej. "Dog. Perro." → acepta "dog" o "perro").
     */
    fun similarity(input: String, target: String): Int {
        val normInput  = normalize(input)
        val normTarget = normalize(target)

        if (normInput.isEmpty()) return 0
        if (normInput == normTarget) return 100

        // Extraer todas las palabras/frases válidas del target
        // (separa por punto, coma, slash, salto de línea)
        val targetTokens = target
            .split(Regex("[./,\n]+"))
            .map { normalize(it) }
            .filter { it.isNotEmpty() }

        // ── Caso especial: target de 1 sola palabra (nivel Beginner) ───────
        // Si cualquier token del target es 1 palabra y el input la contiene,
        // se acepta con score alto.
        for (token in targetTokens) {
            val tokenWords = token.split(" ").filter { it.isNotEmpty() }
            if (tokenWords.size == 1) {
                val word = tokenWords[0]
                if (normInput == word || normInput.contains(word) ||
                    word.contains(normInput)) {
                    return 95
                }
            }
        }

        // ── Caso especial: algún token completo coincide con el input ───────
        for (token in targetTokens) {
            if (token.isNotEmpty() && (normInput == token ||
                        normInput.contains(token) || token.contains(normInput))) {
                return 90
            }
        }

        // ── Comparación normal: word score + levenshtein ────────────────────
        val wordsInput  = normInput.split(" ").filter { it.isNotEmpty() }
        val wordsTarget = normTarget.split(" ").filter { it.isNotEmpty() }

        if (wordsTarget.isEmpty()) return 0

        // ¿Cuántas palabras del input aparecen en el target?
        val matched = wordsInput.count { w ->
            wordsTarget.any { t -> t == w || t.contains(w) || w.contains(t) }
        }
        val wordScore = (matched * 100) / wordsTarget.size

        val charScore = levenshteinScore(normInput, normTarget)
        return ((wordScore * 0.7) + (charScore * 0.3)).toInt().coerceIn(0, 100)
    }

    // ── Normaliza: minúsculas, sin puntuación, sin espacios dobles ──────────
    fun normalize(s: String): String =
        s.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9 ]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()

    // ── Distancia de Levenshtein → score 0-100 ──────────────────────────────
    private fun levenshteinScore(a: String, b: String): Int {
        if (a.isEmpty() || b.isEmpty()) return 0
        val la = a.length; val lb = b.length
        val dp = Array(la + 1) { IntArray(lb + 1) }
        for (i in 0..la) dp[i][0] = i
        for (j in 0..lb) dp[0][j] = j
        for (i in 1..la) for (j in 1..lb) {
            dp[i][j] = if (a[i-1] == b[j-1]) dp[i-1][j-1]
            else minOf(dp[i-1][j], dp[i][j-1], dp[i-1][j-1]) + 1
        }
        val dist = dp[la][lb]
        val maxLen = maxOf(la, lb)
        return ((maxLen - dist) * 100 / maxLen).coerceIn(0, 100)
    }
}