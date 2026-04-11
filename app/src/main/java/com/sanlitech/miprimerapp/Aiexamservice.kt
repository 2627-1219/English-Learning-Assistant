package com.sanlitech.miprimerapp

// AIExamService.kt
// Genera preguntas de examen con IA específicas del nivel CEFR que está tomando el usuario.
// Tipos: MULTIPLE_CHOICE, ORAL, TRANSLATION, DICTATION
// Fallback: preguntas estáticas de SPOKEN_PHRASES del nivel correspondiente

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object AIExamService {

    private const val GROQ_MODEL = "llama-3.1-8b-instant"

    // ════════════════════════════════════════════════════════════════════════
    //  generateExamQuestions
    //  Genera preguntas de examen IA para el nivel exacto del usuario.
    //  Distribución por nivel (igual que el examen estático):
    //    Beginner → 3 MC + 2 ORAL + 2 TRANSLATION + 1 EMOJI_MATCH (8 total)
    //    A1/A2    → 3 MC + 3 ORAL + 2 TRANSLATION + 2 DICTATION   (10 total)
    //    B1–C1    → 2 MC + 3 ORAL + 3 TRANSLATION + 2 DICTATION   (10 total)
    // ════════════════════════════════════════════════════════════════════════
    suspend fun generateExamQuestions(
        context:   Context,
        cefrLevel: String
    ): List<ExamQuestion> {
        val prompt = buildExamPrompt(cefrLevel)
        val keys   = listOf(BuildConfig.GROQ_API_KEY, BuildConfig.GROQ_API_KEY_2)

        for ((i, key) in keys.withIndex()) {
            try {
                val raw     = AILessonService.callGroqRaw(key, prompt, maxTokens = 2500)
                val clean   = raw.replace(Regex("```json\\s*"), "").replace(Regex("```\\s*"), "").trim()
                val jsonStr = Regex("\\[[\\s\\S]*]").find(clean)?.value ?: continue
                val parsed  = parseExamQuestions(JSONArray(jsonStr), cefrLevel)
                if (parsed.isNotEmpty()) {
                    android.util.Log.d("AIExam", "✅ Key ${i+1} generó ${parsed.size} preguntas para $cefrLevel")
                    return parsed
                }
            } catch (e: Exception) {
                android.util.Log.w("AIExam", "Key ${i+1} falló [$cefrLevel]: ${e.message}")
            }
        }

        // Fallback: construir preguntas desde SPOKEN_PHRASES del nivel
        android.util.Log.w("AIExam", "Usando fallback estático para $cefrLevel")
        return buildStaticExamQuestions(cefrLevel)
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Prompt — genera JSON de preguntas de examen por nivel
    // ════════════════════════════════════════════════════════════════════════
    private fun buildExamPrompt(cefrLevel: String): String {
        val count       = if (cefrLevel == "Beginner") 8 else 10
        val desc        = AILessonService.levelDescription(cefrLevel)
        val distribution = when (cefrLevel) {
            "Beginner"           -> "3 multiple_choice, 2 oral, 2 translation, 1 emoji_match"
            "A1", "Elementary"   -> "3 multiple_choice, 3 oral, 2 translation, 2 dictation"
            "A2"                 -> "3 multiple_choice, 2 oral, 3 translation, 2 dictation"
            else                 -> "2 multiple_choice, 3 oral, 3 translation, 2 dictation"
        }
        val levelRules = when (cefrLevel) {
            "Beginner", "A1", "Elementary" ->
                "Solo vocabulario básico. Respuestas de 1-3 palabras en inglés. Nada complejo."
            "A2" ->
                "Frases simples de vida cotidiana. Presente y pasado simple. 4-8 palabras."
            "Pre-Intermediate", "B1" ->
                "Situaciones cotidianas. Presente perfecto, pasado continuo. 8-15 palabras."
            "Intermediate", "B2", "Upper-Intermediate" ->
                "Oraciones complejas, condicionales, phrasal verbs, voz pasiva."
            else ->
                "Lenguaje avanzado, modismos, estructuras complejas, vocabulario sofisticado."
        }

        return """
Eres un profesor experto de inglés creando un examen oral/escrito para hispanohablantes.
Nivel CEFR ESTRICTO: $cefrLevel ($desc)
Genera exactamente $count preguntas de examen con esta distribución: $distribution

REGLAS DE NIVEL — MUY IMPORTANTE:
$levelRules
Todas las preguntas y respuestas deben ser apropiadas SOLO para nivel $cefrLevel.
Un estudiante de $cefrLevel NO conoce vocabulario de niveles superiores.

TIPOS DE PREGUNTA:
- "multiple_choice": da 4 opciones en inglés, una correcta
- "oral": el estudiante escucha y debe responder en inglés hablando
- "translation": muestra texto en español, el estudiante escribe en inglés
- "dictation": el estudiante escucha y escribe lo que oyó
- "emoji_match": muestra emoji y descripción en español, elige la palabra en inglés (solo Beginner)

FORMATO — responde SOLO con el array JSON, sin markdown ni texto adicional:
[
  {
    "type": "multiple_choice",
    "prompt": "¿Cómo se saluda en inglés en la mañana?",
    "audioText": "¿Cómo se saluda en inglés en la mañana?",
    "correctAnswer": "good morning",
    "options": ["Good morning", "Good night", "Good afternoon", "Goodbye"],
    "emoji": ""
  },
  {
    "type": "oral",
    "prompt": "🎤 Escucha y responde en inglés:",
    "audioText": "How are you today?",
    "correctAnswer": "i'm fine thank you",
    "options": [],
    "emoji": ""
  },
  {
    "type": "translation",
    "prompt": "✍️ Traduce al inglés:\n\n\"Tengo hambre\"",
    "audioText": "Tengo hambre",
    "correctAnswer": "i'm hungry",
    "options": [],
    "emoji": ""
  }
]

IMPORTANTE:
- "correctAnswer" siempre en MINÚSCULAS
- "options" solo se llena para multiple_choice y emoji_match (4 elementos)
- "audioText" es lo que se leerá en voz alta (EN para oral/dictation/mc, ES para translation)
- Varía los temas: saludos, comida, números, colores, familia, trabajo (según el nivel)
        """.trimIndent()
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Parser JSON → List<ExamQuestion>
    // ════════════════════════════════════════════════════════════════════════
    private fun parseExamQuestions(array: JSONArray, cefrLevel: String): List<ExamQuestion> {
        val list = mutableListOf<ExamQuestion>()
        for (i in 0 until array.length()) {
            try {
                val o    = array.getJSONObject(i)
                val type = when (o.optString("type", "").lowercase()) {
                    "multiple_choice" -> ExamQuestionType.MULTIPLE_CHOICE
                    "oral"            -> ExamQuestionType.ORAL
                    "translation"     -> ExamQuestionType.TRANSLATION
                    "dictation"       -> ExamQuestionType.DICTATION
                    "emoji_match"     -> ExamQuestionType.EMOJI_MATCH
                    else              -> ExamQuestionType.MULTIPLE_CHOICE
                }
                val prompt  = o.optString("prompt",        "").trim()
                val audio   = o.optString("audioText",     "").trim()
                val correct = o.optString("correctAnswer", "").trim().lowercase()
                val emoji   = o.optString("emoji",         "").trim()

                if (prompt.isEmpty() || correct.isEmpty()) continue

                val optionsArray = o.optJSONArray("options")
                val options = mutableListOf<String>()
                if (optionsArray != null) {
                    for (j in 0 until optionsArray.length()) {
                        options.add(optionsArray.getString(j).trim())
                    }
                }

                list.add(ExamQuestion(
                    type          = type,
                    prompt        = prompt,
                    audioText     = audio.ifEmpty { prompt },
                    correctAnswer = correct,
                    options       = options,
                    emoji         = emoji
                ))
            } catch (_: Exception) { }
        }
        return list
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Fallback estático — construye preguntas desde SPOKEN_PHRASES del nivel
    //  (exactamente igual que el LevelExamFragment original)
    // ════════════════════════════════════════════════════════════════════════
    private fun buildStaticExamQuestions(cefrLevel: String): List<ExamQuestion> {
        val pool       = SPOKEN_PHRASES.filter { it.cefrLevel == cefrLevel }.shuffled()
        val allAnswers = SPOKEN_PHRASES.map { firstOption(it.modelAnswer) }.distinct()

        if (pool.isEmpty()) return emptyList()

        val result = mutableListOf<ExamQuestion>()

        val (mcCount, oralCount, transCount, dictCount) = when (cefrLevel) {
            "Beginner"           -> listOf(3, 2, 2, 0)
            "A1", "Elementary"   -> listOf(3, 3, 2, 2)
            "A2"                 -> listOf(3, 2, 3, 2)
            else                 -> listOf(2, 3, 3, 2)
        }
        val total = mcCount + oralCount + transCount + dictCount
        val safe  = pool.take(total + 5)

        // Multiple choice
        safe.take(mcCount).forEach { phrase ->
            val correct     = firstOption(phrase.modelAnswer)
            val distractors = allAnswers
                .filter { it.lowercase() != correct.lowercase() && it.isNotBlank() }
                .shuffled().take(3)
            result.add(ExamQuestion(
                type          = ExamQuestionType.MULTIPLE_CHOICE,
                prompt        = phrase.question,
                audioText     = phrase.question,
                correctAnswer = correct.lowercase(),
                options       = (listOf(correct) + distractors).shuffled()
            ))
        }

        // Oral
        safe.drop(mcCount).take(oralCount).forEach { phrase ->
            result.add(ExamQuestion(
                type          = ExamQuestionType.ORAL,
                prompt        = "🎤 Escucha y responde en inglés:",
                audioText     = phrase.question,
                correctAnswer = firstOption(phrase.modelAnswer).lowercase()
            ))
        }

        // Translation
        safe.drop(mcCount + oralCount).take(transCount).forEach { phrase ->
            result.add(ExamQuestion(
                type          = ExamQuestionType.TRANSLATION,
                prompt        = "✍️ Traduce al inglés:\n\n\"${phrase.translation}\"",
                audioText     = phrase.translation,
                correctAnswer = firstOption(phrase.modelAnswer).lowercase()
            ))
        }

        // Dictation
        safe.drop(mcCount + oralCount + transCount).take(dictCount).forEach { phrase ->
            val answer = firstOption(phrase.modelAnswer)
            result.add(ExamQuestion(
                type          = ExamQuestionType.DICTATION,
                prompt        = "👂 Escucha y escribe lo que oyes:",
                audioText     = answer,
                correctAnswer = answer.lowercase()
            ))
        }

        return result.shuffled().take(if (cefrLevel == "Beginner") 8 else 10)
    }

    private fun firstOption(text: String): String =
        text.split(Regex("[!./,;]+")).map { it.trim() }.filter { it.isNotEmpty() }.firstOrNull() ?: text
}