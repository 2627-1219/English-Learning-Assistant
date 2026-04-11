package com.sanlitech.miprimerapp

/**
 * Detecta el tema principal de un grupo de lecciones analizando las preguntas.
 * Se usa para pedirle a la IA que genere lecciones del mismo contexto
 * que el estudiante está practicando en ese momento.
 */
object TopicDetector {

    // Mapa de palabras clave → nombre del tema (en español e inglés)
    private val TOPIC_KEYWORDS = mapOf(
        // Saludos / Greetings
        "greetings" to setOf(
            "hello", "hi", "good morning", "good afternoon", "good night", "goodbye",
            "how are you", "nice to meet", "saludo", "buenos días", "buenas tardes",
            "buenas noches", "adiós", "hola"
        ),
        // Colores / Colors
        "colors" to setOf(
            "red", "blue", "green", "yellow", "orange", "purple", "pink", "black",
            "white", "brown", "grey", "gray", "color", "colour", "rojo", "azul",
            "verde", "amarillo", "naranja", "morado", "negro", "blanco"
        ),
        // Números / Numbers
        "numbers" to setOf(
            "one", "two", "three", "four", "five", "six", "seven", "eight", "nine",
            "ten", "number", "count", "first", "second", "third", "número", "contar"
        ),
        // Familia / Family
        "family" to setOf(
            "mother", "father", "sister", "brother", "family", "parents", "children",
            "son", "daughter", "grandmother", "grandfather", "aunt", "uncle",
            "mamá", "papá", "familia", "hermano", "hermana", "hijo", "hija"
        ),
        // Comida / Food
        "food" to setOf(
            "eat", "food", "drink", "breakfast", "lunch", "dinner", "restaurant",
            "hungry", "thirsty", "apple", "bread", "water", "milk", "coffee",
            "comida", "comer", "beber", "desayuno", "almuerzo", "cena", "hambre"
        ),
        // Animales / Animals
        "animals" to setOf(
            "dog", "cat", "bird", "fish", "horse", "cow", "pig", "chicken",
            "lion", "tiger", "elephant", "animal", "pet", "perro", "gato",
            "pájaro", "mascota"
        ),
        // Cuerpo humano / Body
        "body" to setOf(
            "head", "hand", "foot", "feet", "eye", "ear", "nose", "mouth",
            "arm", "leg", "body", "cabeza", "mano", "pie", "ojo", "oreja",
            "nariz", "boca", "brazo", "pierna"
        ),
        // Casa / Home
        "home" to setOf(
            "house", "home", "room", "bedroom", "kitchen", "bathroom", "living room",
            "door", "window", "table", "chair", "bed", "casa", "habitación",
            "cocina", "baño", "sala", "puerta", "ventana", "mesa", "silla", "cama"
        ),
        // Trabajo / Work
        "work" to setOf(
            "work", "job", "office", "meeting", "boss", "colleague", "email",
            "schedule", "deadline", "salary", "trabajo", "empleo", "oficina",
            "jefe", "colega", "reunión", "salario"
        ),
        // Viajes / Travel
        "travel" to setOf(
            "travel", "trip", "flight", "hotel", "airport", "passport", "visa",
            "vacation", "holiday", "ticket", "viaje", "vuelo", "hotel", "aeropuerto",
            "pasaporte", "vacaciones", "boleto"
        ),
        // Tiempo / Weather
        "weather" to setOf(
            "weather", "rain", "sun", "sunny", "cloudy", "cold", "hot", "warm",
            "snow", "wind", "temperature", "clima", "lluvia", "sol", "nublado",
            "frío", "calor", "nieve", "viento"
        ),
        // Tiempo verbal / Time
        "time" to setOf(
            "today", "tomorrow", "yesterday", "morning", "afternoon", "evening",
            "night", "week", "month", "year", "hour", "minute", "hoy", "mañana",
            "ayer", "semana", "mes", "año", "hora", "minuto"
        ),
        // Emociones / Emotions
        "emotions" to setOf(
            "happy", "sad", "angry", "excited", "nervous", "tired", "bored",
            "love", "like", "feel", "emotion", "feliz", "triste", "enojado",
            "emocionado", "nervioso", "cansado", "aburrido", "amor", "sentir"
        ),
        // Ropa / Clothes
        "clothes" to setOf(
            "shirt", "pants", "dress", "shoes", "hat", "jacket", "coat",
            "clothes", "wear", "camisa", "pantalón", "vestido", "zapatos",
            "sombrero", "chaqueta", "ropa", "usar"
        ),
        // Salud / Health
        "health" to setOf(
            "doctor", "hospital", "medicine", "sick", "pain", "headache",
            "health", "pill", "symptom", "médico", "hospital", "medicina",
            "enfermo", "dolor", "salud", "pastilla", "síntoma"
        )
    )

    // Nombres amigables para el prompt de IA
    private val TOPIC_DISPLAY_NAMES = mapOf(
        "greetings"  to "greetings and introductions",
        "colors"     to "colors",
        "numbers"    to "numbers and counting",
        "family"     to "family members",
        "food"       to "food and drinks",
        "animals"    to "animals and pets",
        "body"       to "the human body",
        "home"       to "home and furniture",
        "work"       to "work and office",
        "travel"     to "travel and transportation",
        "weather"    to "weather and seasons",
        "time"       to "time and dates",
        "emotions"   to "feelings and emotions",
        "clothes"    to "clothing and fashion",
        "health"     to "health and medical situations",
        "general"    to "everyday English conversation"
    )

    /**
     * Detecta el tema dominante de una lista de lecciones.
     * @param lessons Las lecciones del batch actual (idealmente 5)
     * @return El nombre del tema en inglés para usar en el prompt de IA
     */
    fun detectTopic(lessons: List<AILesson>): String {
        if (lessons.isEmpty()) return TOPIC_DISPLAY_NAMES["general"]!!

        // Combinar pregunta + traducción de todas las lecciones del batch
        val combinedText = lessons.joinToString(" ") {
            "${it.question} ${it.translation} ${it.modelAnswer}"
        }.lowercase()

        // Contar coincidencias por tema
        val scores = TOPIC_KEYWORDS.mapValues { (_, keywords) ->
            keywords.count { keyword -> combinedText.contains(keyword) }
        }

        val topTopic = scores.maxByOrNull { it.value }
            ?.takeIf { it.value > 0 }
            ?.key ?: "general"

        return TOPIC_DISPLAY_NAMES[topTopic] ?: TOPIC_DISPLAY_NAMES["general"]!!
    }

    /**
     * Detecta el tema y devuelve también el nombre corto para logs/UI
     */
    fun detectTopicWithLabel(lessons: List<AILesson>): Pair<String, String> {
        if (lessons.isEmpty()) return Pair("general", "conversación general")

        val combinedText = lessons.joinToString(" ") {
            "${it.question} ${it.translation} ${it.modelAnswer}"
        }.lowercase()

        val scores = TOPIC_KEYWORDS.mapValues { (_, keywords) ->
            keywords.count { keyword -> combinedText.contains(keyword) }
        }

        val topTopic = scores.maxByOrNull { it.value }
            ?.takeIf { it.value > 0 }
            ?.key ?: "general"

        val displayName = TOPIC_DISPLAY_NAMES[topTopic] ?: TOPIC_DISPLAY_NAMES["general"]!!
        val spanishLabel = when (topTopic) {
            "greetings"  -> "saludos"
            "colors"     -> "colores"
            "numbers"    -> "números"
            "family"     -> "familia"
            "food"       -> "comida y bebidas"
            "animals"    -> "animales"
            "body"       -> "cuerpo humano"
            "home"       -> "hogar"
            "work"       -> "trabajo"
            "travel"     -> "viajes"
            "weather"    -> "clima"
            "time"       -> "tiempo y fechas"
            "emotions"   -> "emociones"
            "clothes"    -> "ropa"
            "health"     -> "salud"
            else         -> "inglés cotidiano"
        }

        return Pair(displayName, spanishLabel)
    }
}