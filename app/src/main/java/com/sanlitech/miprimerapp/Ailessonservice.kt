package com.sanlitech.miprimerapp

// AILessonService.kt
// - Límite de 5 generaciones POR NIVEL POR DÍA (no global)
// - Primera generación del nivel: GRATIS
// - Generaciones 2–5 del mismo nivel: requieren ver un anuncio
// - Caché local 24h por nivel en SharedPreferences
// - getLessonsByTopic: genera lecciones sobre el tema que el usuario practica
// - Groq Key1 → Key2 → frases estáticas como fallback

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class AILesson(
    val question:      String,
    val modelAnswer:   String,
    val translation:   String,
    val tip:           String  = "",
    val cefrLevel:     String  = "Beginner",
    val isAIGenerated: Boolean = true
)

sealed class AIResult<out T> {
    data class Success<T>(val data: T) : AIResult<T>()
    data class Fallback<T>(val data: T, val reason: String) : AIResult<T>()
    data class NeedsAd<T>(val data: T, val usedToday: Int) : AIResult<T>()
}

object AILessonService {

    private const val MAX_PER_LEVEL_PER_DAY = 5
    private const val LESSONS_PER_BLOCK     = 10
    private const val CACHE_TTL_MS          = 24L * 60 * 60 * 1000
    private const val GROQ_MODEL            = "llama-3.1-8b-instant"

    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val today: String
        get() = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())

    // ════════════════════════════════════════════════════════════════════════
    //  getLessons
    // ════════════════════════════════════════════════════════════════════════
    suspend fun getLessons(
        context:      Context,
        cefrLevel:    String,
        forceRefresh: Boolean = false
    ): AIResult<List<AILesson>> {

        if (!forceRefresh) {
            val cached = loadCache(context, cefrLevel)
            if (cached.isNotEmpty()) return AIResult.Success(cached)
        }

        val used = getUsedToday(context, cefrLevel)

        if (used >= MAX_PER_LEVEL_PER_DAY) {
            return AIResult.Fallback(
                staticFallback(context, cefrLevel),
                "Límite diario de $MAX_PER_LEVEL_PER_DAY generaciones para $cefrLevel alcanzado"
            )
        }

        if (used >= 1 && !forceRefresh) {
            return AIResult.NeedsAd(
                loadCache(context, cefrLevel).ifEmpty { staticFallback(context, cefrLevel) },
                used
            )
        }

        val prompt  = buildPrompt(cefrLevel, LESSONS_PER_BLOCK)
        val keys    = listOf(BuildConfig.GROQ_API_KEY, BuildConfig.GROQ_API_KEY_2)
        var lessons: List<AILesson>? = null
        var lastError = ""

        for ((i, key) in keys.withIndex()) {
            try {
                lessons = callGroqJSON(key, prompt, cefrLevel)
                if (lessons.isNotEmpty()) break
            } catch (e: Exception) {
                lastError = e.message ?: "error"
                android.util.Log.w("AILesson", "Key ${i + 1} falló [$cefrLevel]: $lastError")
            }
        }

        if (lessons.isNullOrEmpty()) {
            return AIResult.Fallback(staticFallback(context, cefrLevel), lastError)
        }

        saveCache(context, cefrLevel, lessons)
        incrementUsed(context, cefrLevel)
        return AIResult.Success(lessons)
    }

    // ════════════════════════════════════════════════════════════════════════
    //  getLessonsByTopic
    // ════════════════════════════════════════════════════════════════════════
    suspend fun getLessonsByTopic(
        context:      Context,
        cefrLevel:    String,
        topicHint:    String,
        batchSize:    Int  = 5,
        forceRefresh: Boolean = true
    ): AIResult<List<AILesson>> {

        val remaining = remainingToday(context, cefrLevel)
        if (remaining <= 0) {
            return AIResult.NeedsAd(
                data      = staticFallback(context, cefrLevel),
                usedToday = getUsedToday(context, cefrLevel)
            )
        }

        val prompt = buildTopicPrompt(cefrLevel, topicHint, batchSize)
        val keys   = listOf(BuildConfig.GROQ_API_KEY, BuildConfig.GROQ_API_KEY_2)

        for ((i, key) in keys.withIndex()) {
            try {
                val raw   = callGroqRaw(key, prompt, maxTokens = 2000)
                val clean = raw.replace(Regex("```json\\s*"), "").replace(Regex("```\\s*"), "").trim()
                val jsonStr = Regex("\\[[\\s\\S]*]").find(clean)?.value ?: continue
                val array   = JSONArray(jsonStr)
                val lessons = parseLessons(array, cefrLevel)

                if (lessons.isNotEmpty()) {
                    android.util.Log.d("AILesson", "✅ Key ${i+1}: ${lessons.size} lecciones de '$topicHint' para $cefrLevel")
                    incrementUsed(context, cefrLevel)
                    return AIResult.Success(lessons)
                }

            } catch (e: Exception) {
                android.util.Log.w("AILesson", "Key ${i+1} falló [topic=$topicHint, level=$cefrLevel]: ${e.message}")
            }
        }

        android.util.Log.w("AILesson", "Fallback topic=$topicHint nivel=$cefrLevel")
        return AIResult.Fallback(
            data   = staticFallback(context, cefrLevel).shuffled().take(batchSize),
            reason = "No se pudieron generar lecciones IA para el tema $topicHint"
        )
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Prompt temático
    // ════════════════════════════════════════════════════════════════════════
    private fun buildTopicPrompt(cefrLevel: String, topicHint: String, batchSize: Int): String {
        val desc  = levelDescription(cefrLevel)
        val rules = levelRules(cefrLevel)

        return """
Eres un profesor experto de inglés para hispanohablantes.
Nivel CEFR ESTRICTO: $cefrLevel ($desc)
Tema OBLIGATORIO: $topicHint

REGLAS DE NIVEL — MUY IMPORTANTE:
$rules
Todas las preguntas y respuestas deben ser apropiadas SOLO para nivel $cefrLevel.

Genera exactamente $batchSize lecciones de práctica oral variadas sobre "$topicHint".
Varía los tipos de ejercicio: preguntas directas, completar oraciones, situaciones de conversación,
describir imágenes, dar opiniones (siempre adaptado al nivel).

FORMATO — responde SOLO con el array JSON, sin markdown ni texto adicional:
[
  {
    "question": "Pregunta o situación en español (o bilingüe)",
    "modelAnswer": "Respuesta correcta en inglés",
    "translation": "Traducción al español de la respuesta",
    "tip": "Consejo breve en español (máx 15 palabras)"
  }
]

IMPORTANTE:
- "question": puede estar en español o ser bilingüe
- "modelAnswer": SIEMPRE en inglés, con vocabulario de nivel $cefrLevel
- "translation": SIEMPRE en español
- "tip": en español, muy corto, útil para pronunciación o gramática
- Genera exactamente $batchSize objetos
- TODAS deben ser sobre el tema: $topicHint
        """.trimIndent()
    }

    // ════════════════════════════════════════════════════════════════════════
    //  getFeedback — prompt corregido para no confundir palabras alternativas
    //  ni señalar mayúsculas/puntuación como errores
    // ════════════════════════════════════════════════════════════════════════
    suspend fun getFeedback(
        context:     Context,
        cefrLevel:   String,
        modelAnswer: String,
        userSaid:    String
    ): String {
        val prompt = """
Eres un coach de inglés amigable para hispanohablantes. Nivel del estudiante: $cefrLevel.

Respuesta modelo: "$modelAnswer"
Lo que dijo el estudiante: "$userSaid"

REGLAS ESTRICTAS para tu evaluación:
1. Si la respuesta modelo tiene varias opciones separadas por "/" o "!" o "o" (ej: "Hello! Hi!"), 
   el estudiante está CORRECTO con solo decir UNA de esas opciones.
2. NUNCA señales mayúsculas ni minúsculas como errores (hello = Hello = HELLO, todos son correctos).
3. NUNCA señales signos de puntuación como errores (!, ., ? no importan).
4. NUNCA confundas palabras distintas de la respuesta modelo como si fueran "letras que faltan".
   Ejemplo: si la respuesta es "Hello! Hi!", "Hi" es una palabra alternativa, NO una "i" que le falta a "hello".
5. Solo señala errores reales de pronunciación o vocabulario incorrecto.
6. Si estuvo bien o casi bien: solo felicítalo en máximo 1 oración.
7. Si hubo error real: explica en máximo 2 oraciones qué mejorar.
8. Responde SIEMPRE en español. Tono positivo y motivador. Sin listas ni viñetas.
        """.trimIndent()

        for (key in listOf(BuildConfig.GROQ_API_KEY, BuildConfig.GROQ_API_KEY_2)) {
            try {
                val fb = callGroqRaw(key, prompt, maxTokens = 120).trim()
                if (fb.isNotBlank()) return fb
            } catch (_: Exception) { }
        }
        return localFeedback(userSaid, modelAnswer)
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Contadores por nivel por día
    // ════════════════════════════════════════════════════════════════════════

    fun getUsedToday(context: Context, cefrLevel: String): Int {
        val p   = ratePrefs(context)
        val key = levelKey(cefrLevel)
        if (p.getString("${key}_day", "") != today) return 0
        return p.getInt("${key}_count", 0)
    }

    fun remainingToday(context: Context, cefrLevel: String): Int =
        (MAX_PER_LEVEL_PER_DAY - getUsedToday(context, cefrLevel)).coerceAtLeast(0)

    fun nextNeedsAd(context: Context, cefrLevel: String): Boolean =
        getUsedToday(context, cefrLevel) >= 1

    private fun incrementUsed(context: Context, cefrLevel: String) {
        val p     = ratePrefs(context)
        val key   = levelKey(cefrLevel)
        val count = if (p.getString("${key}_day", "") == today) p.getInt("${key}_count", 0) else 0
        p.edit().putString("${key}_day", today).putInt("${key}_count", count + 1).apply()
    }

    private fun levelKey(cefrLevel: String) =
        cefrLevel.lowercase().replace("-", "_").replace(" ", "_")

    private fun ratePrefs(context: Context) =
        context.getSharedPreferences("ai_rate_limit", Context.MODE_PRIVATE)

    // ════════════════════════════════════════════════════════════════════════
    //  Caché local 24h por nivel
    // ════════════════════════════════════════════════════════════════════════

    private fun loadCache(context: Context, cefrLevel: String): List<AILesson> {
        return try {
            val p  = cachePrefs(context)
            val ts = p.getLong("ts_$cefrLevel", 0L)
            if (System.currentTimeMillis() - ts > CACHE_TTL_MS) return emptyList()
            val json = p.getString("data_$cefrLevel", null) ?: return emptyList()
            parseLessons(JSONArray(json), cefrLevel)
        } catch (_: Exception) { emptyList() }
    }

    private fun saveCache(context: Context, cefrLevel: String, lessons: List<AILesson>) {
        try {
            val array = JSONArray().apply {
                lessons.forEach { l ->
                    put(JSONObject().apply {
                        put("question",    l.question)
                        put("modelAnswer", l.modelAnswer)
                        put("translation", l.translation)
                        put("tip",         l.tip)
                    })
                }
            }
            cachePrefs(context).edit()
                .putString("data_$cefrLevel", array.toString())
                .putLong("ts_$cefrLevel", System.currentTimeMillis())
                .apply()
        } catch (_: Exception) { }
    }

    fun clearCache(context: Context, cefrLevel: String) {
        cachePrefs(context).edit()
            .remove("data_$cefrLevel")
            .remove("ts_$cefrLevel")
            .apply()
    }

    private fun cachePrefs(context: Context) =
        context.getSharedPreferences("ai_lesson_cache", Context.MODE_PRIVATE)

    // ════════════════════════════════════════════════════════════════════════
    //  HTTP a Groq
    // ════════════════════════════════════════════════════════════════════════

    suspend fun callGroqRaw(
        apiKey:    String,
        prompt:    String,
        maxTokens: Int = 2048
    ): String = withContext(Dispatchers.IO) {
        val body = JSONObject().apply {
            put("model",       GROQ_MODEL)
            put("max_tokens",  maxTokens)
            put("temperature", 0.7)
            put("messages", JSONArray().apply {
                put(JSONObject().apply { put("role", "user"); put("content", prompt) })
            })
        }
        val req = Request.Builder()
            .url("https://api.groq.com/openai/v1/chat/completions")
            .header("Authorization", "Bearer $apiKey")
            .header("Content-Type", "application/json")
            .post(body.toString().toRequestBody("application/json".toMediaType()))
            .build()

        val resp     = http.newCall(req).execute()
        val respBody = resp.body?.string() ?: throw Exception("Respuesta vacía")
        if (resp.code == 429) throw Exception("RATE_LIMIT_429")
        if (!resp.isSuccessful)  throw Exception("HTTP ${resp.code}")

        JSONObject(respBody)
            .getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
            .getString("content")
            .trim()
    }

    private suspend fun callGroqJSON(
        apiKey:    String,
        prompt:    String,
        cefrLevel: String
    ): List<AILesson> {
        val raw   = callGroqRaw(apiKey, prompt)
        val clean = raw.replace(Regex("```json\\s*"), "").replace(Regex("```\\s*"), "").trim()
        val json  = Regex("\\[[\\s\\S]*]").find(clean)?.value
            ?: throw Exception("JSON no encontrado")
        return parseLessons(JSONArray(json), cefrLevel)
    }

    private fun parseLessons(array: JSONArray, cefrLevel: String): List<AILesson> {
        val list = mutableListOf<AILesson>()
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            val q = o.optString("question",    "").trim()
            val a = o.optString("modelAnswer", "").trim()
            if (q.isEmpty() || a.isEmpty()) continue
            list.add(AILesson(
                question      = q,
                modelAnswer   = a,
                translation   = o.optString("translation", "").trim(),
                tip           = o.optString("tip", "").trim(),
                cefrLevel     = cefrLevel,
                isAIGenerated = true
            ))
        }
        return list
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Prompts y reglas por nivel
    // ════════════════════════════════════════════════════════════════════════

    private fun buildPrompt(cefrLevel: String, count: Int): String {
        val desc  = levelDescription(cefrLevel)
        val rules = levelRules(cefrLevel)

        return """
Eres un profesor experto de inglés para hispanohablantes.
Nivel CEFR estricto: $cefrLevel — $desc

Genera exactamente $count ejercicios de speaking SOLO apropiados para este nivel.
Temas variados: saludos, comida, viajes, trabajo, familia, compras, salud.

REGLAS DE NIVEL:
$rules

FORMATO — responde SOLO con el array JSON, sin markdown ni texto extra:
[{"question":"...","modelAnswer":"...","translation":"...","tip":"..."}]
- "question": instrucción en ESPAÑOL diciendo qué decir en inglés
- "modelAnswer": respuesta ideal en INGLÉS para este nivel exacto
- "translation": traducción ESPAÑOLA del modelAnswer
- "tip": consejo de gramática/pronunciación en ESPAÑOL (máx 10 palabras)
        """.trimIndent()
    }

    fun levelDescription(cefrLevel: String) = when (cefrLevel) {
        "Beginner"           -> "A1 principiante absoluto"
        "Elementary"         -> "A2 elemental"
        "Pre-Intermediate"   -> "B1 pre-intermedio"
        "Intermediate"       -> "B1/B2 intermedio"
        "Upper-Intermediate" -> "B2 intermedio-alto"
        "Advanced"           -> "C1/C2 avanzado"
        "A1"                 -> "A1 principiante"
        "A2"                 -> "A2 elemental"
        "B1"                 -> "B1 intermedio bajo"
        "B2"                 -> "B2 intermedio alto"
        "C1"                 -> "C1 avanzado"
        else                 -> cefrLevel
    }

    private fun levelRules(cefrLevel: String) = when (cefrLevel) {
        "Beginner", "A1" -> """
- Respuestas de 1 a 3 palabras MÁXIMO en inglés
- Solo vocabulario básico: colores, números, animales, saludos, familia
- Ejemplo válido: "Hello!", "I'm fine.", "Red", "Thank you"
- NO uses contracciones complejas ni verbos irregulares""".trimIndent()

        "Elementary", "A2" -> """
- Frases simples de 4 a 8 palabras en inglés
- Presente simple, pasado simple de verbos regulares
- Ejemplo válido: "I go to school every day.", "She likes coffee."
- NO uses condicionales ni phrasal verbs complejos""".trimIndent()

        "Pre-Intermediate", "B1" -> """
- Oraciones completas de 8 a 15 palabras
- Presente perfecto, pasado continuo, futuro con will/going to
- Ejemplo válido: "I have been studying English for two years."
- Phrasal verbs básicos permitidos""".trimIndent()

        "Intermediate", "B2", "Upper-Intermediate" -> """
- Oraciones complejas con conectores (although, however, despite)
- Condicionales 1 y 2, voz pasiva, reported speech
- Ejemplo válido: "If I had more time, I would travel more often."
- Phrasal verbs y expresiones idiomáticas comunes""".trimIndent()

        "Advanced", "C1" -> """
- Lenguaje sofisticado con modismos, ironía y matices
- Condicional 3, subjuntivo, estructuras inversas
- Ejemplo válido: "Had I known about the meeting, I would have prepared accordingly."
- Jerga culta, referencias culturales, vocabulario técnico""".trimIndent()

        else -> "- Frases apropiadas para el nivel $cefrLevel"
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Fallbacks locales
    // ════════════════════════════════════════════════════════════════════════

    fun staticFallback(context: Context, cefrLevel: String): List<AILesson> =
        SPOKEN_PHRASES
            .filter { it.cefrLevel == cefrLevel }
            .map { AILesson(it.question, it.modelAnswer, it.translation, cefrLevel = cefrLevel, isAIGenerated = false) }

    private fun localFeedback(userSaid: String, modelAnswer: String): String {
        val score = SpeechUtils.similarity(userSaid, modelAnswer)
        return when {
            score >= 85 -> "¡Excelente! Sonó muy natural en inglés. 🎉"
            score >= 60 -> "¡Bien! Practica decir \"$modelAnswer\" un poco más claro."
            score >= 35 -> "Casi. Escucha la respuesta modelo e intenta imitarla."
            else        -> "Sigue practicando. ¡Escucha, repite y mejoras con cada intento!"
        }
    }
}