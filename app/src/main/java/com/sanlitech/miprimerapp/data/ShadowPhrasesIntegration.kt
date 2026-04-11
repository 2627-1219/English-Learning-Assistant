package com.sanlitech.miprimerapp

// =================================================================
// ARCHIVO DE INTEGRACIÓN - SHADOW PHRASES
// Código de ejemplo para usar la base de datos ampliada
// =================================================================

// ─── COMBINACIÓN DE TODAS LAS FUENTES ───────────────────────────

val ALL_SHADOW_PHRASES = SHADOW_PHRASES +
        SHADOW_PHRASES_EXTENSION +
        SHADOW_PHRASES_ACADEMIC_PROFESSIONAL +
        SHADOW_PHRASES_MODERN_CONVERSATIONAL

// Total: 1,430 frases

// ─── FUNCIONES ÚTILES DE FILTRADO ──────────────────────────────

object ShadowPhrasesManager {

    // Obtener frases por nivel CEFR
    fun getPhrasesByLevel(level: String): List<ShadowPhrase> {
        return ALL_SHADOW_PHRASES.filter { it.cefrLevel == level }
    }

    // Obtener frases por acento (US o UK)
    fun getPhrasesByAccent(accent: String): List<ShadowPhrase> {
        return ALL_SHADOW_PHRASES.filter { it.accent == accent }
    }

    // Obtener frases por nivel y acento
    fun getPhrasesByLevelAndAccent(level: String, accent: String): List<ShadowPhrase> {
        return ALL_SHADOW_PHRASES.filter {
            it.cefrLevel == level && it.accent == accent
        }
    }

    // Obtener frases por categoría
    fun getPhrasesByCategory(category: String): List<ShadowPhrase> {
        return ALL_SHADOW_PHRASES.filter { it.category == category }
    }

    // Obtener solo phrasal verbs
    fun getPhrasalVerbs(): List<ShadowPhrase> {
        return ALL_SHADOW_PHRASES.filter { it.category == "Phrasal Verb" }
    }

    // Obtener solo slang
    fun getSlangPhrases(): List<ShadowPhrase> {
        return ALL_SHADOW_PHRASES.filter { it.category == "Slang" }
    }

    // Obtener solo idioms
    fun getIdioms(): List<ShadowPhrase> {
        return ALL_SHADOW_PHRASES.filter { it.category == "Idiom" }
    }

    // Obtener expresiones comunes
    fun getCommonExpressions(): List<ShadowPhrase> {
        return ALL_SHADOW_PHRASES.filter { it.category == "Expression" }
    }

    // Obtener frases académicas (C1-C2)
    fun getAcademicPhrases(): List<ShadowPhrase> {
        return ALL_SHADOW_PHRASES.filter {
            it.cefrLevel in listOf("C1", "C2") &&
                    it.category == "Expression"
        }
    }

    // Obtener slang moderno (B1-B2)
    fun getModernSlang(): List<ShadowPhrase> {
        return ALL_SHADOW_PHRASES.filter {
            it.category == "Slang" &&
                    it.cefrLevel in listOf("B1", "B2")
        }
    }

    // Obtener frases para principiantes (A1-A2)
    fun getBeginnerPhrases(accent: String = "US"): List<ShadowPhrase> {
        return ALL_SHADOW_PHRASES.filter {
            it.cefrLevel in listOf("A1", "A2") &&
                    it.accent == accent
        }
    }

    // Obtener frases intermedias (B1-B2)
    fun getIntermediatePhrases(accent: String = "US"): List<ShadowPhrase> {
        return ALL_SHADOW_PHRASES.filter {
            it.cefrLevel in listOf("B1", "B2") &&
                    it.accent == accent
        }
    }

    // Obtener frases avanzadas (C1-C2)
    fun getAdvancedPhrases(accent: String = "US"): List<ShadowPhrase> {
        return ALL_SHADOW_PHRASES.filter {
            it.cefrLevel in listOf("C1", "C2") &&
                    it.accent == accent
        }
    }

    // Buscar frases por texto en inglés
    fun searchByEnglish(query: String): List<ShadowPhrase> {
        return ALL_SHADOW_PHRASES.filter {
            it.text.contains(query, ignoreCase = true)
        }
    }

    // Buscar frases por traducción en español
    fun searchBySpanish(query: String): List<ShadowPhrase> {
        return ALL_SHADOW_PHRASES.filter {
            it.translation.contains(query, ignoreCase = true)
        }
    }

    // Obtener frase aleatoria por nivel
    fun getRandomPhrase(level: String, accent: String = "US"): ShadowPhrase? {
        val filtered = getPhrasesByLevelAndAccent(level, accent)
        return filtered.randomOrNull()
    }

    // Obtener N frases aleatorias para práctica
    fun getRandomPracticeSet(
        count: Int = 10,
        level: String,
        accent: String = "US"
    ): List<ShadowPhrase> {
        return getPhrasesByLevelAndAccent(level, accent).shuffled().take(count)
    }

    // Obtener estadísticas
    fun getStatistics(): Map<String, Int> {
        return mapOf(
            "total" to ALL_SHADOW_PHRASES.size,
            "A1" to getPhrasesByLevel("A1").size,
            "A2" to getPhrasesByLevel("A2").size,
            "B1" to getPhrasesByLevel("B1").size,
            "B2" to getPhrasesByLevel("B2").size,
            "C1" to getPhrasesByLevel("C1").size,
            "C2" to getPhrasesByLevel("C2").size,
            "US" to getPhrasesByAccent("US").size,
            "UK" to getPhrasesByAccent("UK").size,
            "Expression" to getPhrasesByCategory("Expression").size,
            "Slang" to getPhrasesByCategory("Slang").size,
            "Idiom" to getPhrasesByCategory("Idiom").size,
            "Phrasal Verb" to getPhrasesByCategory("Phrasal Verb").size
        )
    }
}

// ─── EJEMPLO DE SESIÓN DE PRÁCTICA ─────────────────────────────

data class PracticeSession(
    val level: String,
    val accent: String,
    val focusCategory: String? = null, // null = todos
    val sessionLength: Int = 20 // número de frases
)

object PracticeManager {

    fun createSession(config: PracticeSession): List<ShadowPhrase> {
        var phrases = ShadowPhrasesManager.getPhrasesByLevelAndAccent(
            config.level,
            config.accent
        )

        // Filtrar por categoría si se especifica
        config.focusCategory?.let { category ->
            phrases = phrases.filter { it.category == category }
        }

        // Devolver conjunto aleatorio
        return phrases.shuffled().take(config.sessionLength)
    }

    // Sesión de revisión mezclada (varios niveles)
    fun createMixedReviewSession(
        levels: List<String>,
        accent: String,
        count: Int = 30
    ): List<ShadowPhrase> {
        return ALL_SHADOW_PHRASES
            .filter { it.cefrLevel in levels && it.accent == accent }
            .shuffled()
            .take(count)
    }

    // Sesión enfocada en phrasal verbs
    fun createPhrasalVerbSession(
        level: String,
        accent: String,
        count: Int = 15
    ): List<ShadowPhrase> {
        return ALL_SHADOW_PHRASES
            .filter {
                it.cefrLevel == level &&
                        it.accent == accent &&
                        it.category == "Phrasal Verb"
            }
            .shuffled()
            .take(count)
    }

    // Sesión de slang moderno
    fun createSlangSession(accent: String, count: Int = 20): List<ShadowPhrase> {
        return ALL_SHADOW_PHRASES
            .filter {
                it.category == "Slang" &&
                        it.accent == accent &&
                        it.cefrLevel in listOf("B1", "B2")
            }
            .shuffled()
            .take(count)
    }
}

// ─── SISTEMA DE PROGRESO DEL USUARIO ───────────────────────────

data class UserProgress(
    val userId: String,
    val currentLevel: String,
    val preferredAccent: String,
    val masteredPhrases: Set<String> = emptySet(), // IDs de frases dominadas
    val practiceHistory: List<PracticeRecord> = emptyList()
)

data class PracticeRecord(
    val phraseId: String,
    val timestamp: Long,
    val wasCorrect: Boolean
)

object ProgressManager {

    // Obtener próximas frases para practicar (espaciado)
    fun getNextPhrases(
        userProgress: UserProgress,
        count: Int = 10
    ): List<ShadowPhrase> {
        val available = ShadowPhrasesManager.getPhrasesByLevelAndAccent(
            userProgress.currentLevel,
            userProgress.preferredAccent
        ).filter { phrase ->
            phrase.text !in userProgress.masteredPhrases
        }

        return available.shuffled().take(count)
    }

    // Calcular progreso por nivel
    fun calculateLevelProgress(
        userProgress: UserProgress,
        level: String
    ): Float {
        val totalPhrases = ShadowPhrasesManager.getPhrasesByLevelAndAccent(
            level,
            userProgress.preferredAccent
        ).size

        val masteredInLevel = ShadowPhrasesManager.getPhrasesByLevelAndAccent(
            level,
            userProgress.preferredAccent
        ).count { it.text in userProgress.masteredPhrases }

        return if (totalPhrases > 0) {
            (masteredInLevel.toFloat() / totalPhrases) * 100
        } else {
            0f
        }
    }

    // Determinar si el usuario está listo para el siguiente nivel
    fun isReadyForNextLevel(userProgress: UserProgress): Boolean {
        val progress = calculateLevelProgress(userProgress, userProgress.currentLevel)
        return progress >= 80f
    }

    // Sugerir siguiente nivel
    fun suggestNextLevel(currentLevel: String): String? {
        return when (currentLevel) {
            "A1" -> "A2"
            "A2" -> "B1"
            "B1" -> "B2"
            "B2" -> "C1"
            "C1" -> "C2"
            "C2" -> null
            else -> null
        }
    }
}

// ─── EJEMPLO DE USO EN UI ──────────────────────────────────────

fun main() {

    // === EJEMPLO 1: Obtener estadísticas ===
    println("=== ESTADÍSTICAS DE LA BASE DE DATOS ===")
    val stats = ShadowPhrasesManager.getStatistics()
    stats.forEach { (key, value) ->
        println("$key: $value frases")
    }
    println()

    // === EJEMPLO 2: Crear sesión de práctica ===
    println("=== SESIÓN DE PRÁCTICA B1 (US) ===")
    val session = PracticeManager.createSession(
        PracticeSession(
            level = "B1",
            accent = "US",
            focusCategory = null,
            sessionLength = 10
        )
    )

    session.forEachIndexed { index, phrase ->
        println("${index + 1}. ${phrase.text}")
        println("   Traducción: ${phrase.translation}")
        println("   Categoría: ${phrase.category}")
        println()
    }

    // === EJEMPLO 3: Obtener phrasal verbs específicos ===
    println("=== PHRASAL VERBS NIVEL B2 (UK) ===")
    val phrasalVerbs = PracticeManager.createPhrasalVerbSession(
        level = "B2",
        accent = "UK",
        count = 5
    )

    phrasalVerbs.forEach { phrase ->
        println("• ${phrase.text} → ${phrase.translation}")
    }
    println()

    // === EJEMPLO 4: Sesión de slang moderno ===
    println("=== SLANG MODERNO (US) ===")
    val slangSession = PracticeManager.createSlangSession(
        accent = "US",
        count = 5
    )

    slangSession.forEach { phrase ->
        println("• ${phrase.text} → ${phrase.translation}")
    }
    println()

    // === EJEMPLO 5: Búsqueda ===
    println("=== BÚSQUEDA: 'vibe' ===")
    val searchResults = ShadowPhrasesManager.searchByEnglish("vibe")
    searchResults.take(5).forEach { phrase ->
        println("• ${phrase.text} (${phrase.cefrLevel}) → ${phrase.translation}")
    }
    println()

    // === EJEMPLO 6: Progreso del usuario ===
    val userProgress = UserProgress(
        userId = "user123",
        currentLevel = "B1",
        preferredAccent = "US",
        masteredPhrases = setOf(
            "I'm gonna head out",
            "What's up dude?",
            "No worries at all"
        )
    )

    val progress = ProgressManager.calculateLevelProgress(userProgress, "B1")
    println("=== PROGRESO DEL USUARIO ===")
    println("Nivel actual: ${userProgress.currentLevel}")
    println("Progreso: ${String.format(java.util.Locale.getDefault(), "%.1f", progress)}%")
    println("¿Listo para siguiente nivel? ${ProgressManager.isReadyForNextLevel(userProgress)}")
}

// ─── RECOMENDACIONES DE IMPLEMENTACIÓN ─────────────────────────

/**
 * ARQUITECTURA RECOMENDADA PARA LA APP:
 *
 * 1. Repository Layer:
 *    - ShadowPhrasesRepository: Gestiona acceso a todas las frases
 *    - UserProgressRepository: Gestiona progreso del usuario
 *    - Usar Room Database para almacenamiento local
 *
 * 2. ViewModel Layer:
 *    - PracticeViewModel: Lógica de sesiones de práctica
 *    - ProgressViewModel: Lógica de progreso y estadísticas
 *    - SearchViewModel: Lógica de búsqueda
 *
 * 3. UI Layer:
 *    - PracticeScreen: Pantalla de práctica con shadowing
 *    - ProgressScreen: Visualización de progreso
 *    - SearchScreen: Búsqueda y filtrado
 *    - SettingsScreen: Preferencias (acento, nivel, etc.)
 *
 * 4. Features Sugeridas:
 *    - Audio nativo para cada frase (TTS o grabaciones)
 *    - Reconocimiento de voz para verificar pronunciación
 *    - Sistema de repetición espaciada (Spaced Repetition)
 *    - Gamificación: puntos, rachas, logros
 *    - Modo offline completo
 *    - Sincronización en la nube (Firebase)
 *    - Desafíos diarios
 *    - Comparativa de acentos US vs UK
 *
 * 5. Tecnologías Recomendadas:
 *    - Jetpack Compose para UI
 *    - Room para base de datos
 *    - Coroutines para operaciones asíncronas
 *    - Hilt para inyección de dependencias
 *    - Google Speech API para reconocimiento de voz
 *    - Firebase para backend (opcional)
 */