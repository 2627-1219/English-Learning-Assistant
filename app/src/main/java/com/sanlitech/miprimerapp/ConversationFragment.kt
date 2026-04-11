package com.sanlitech.miprimerapp

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

// ─── Data model ───────────────────────────────────────────────────────────────
data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val translation: String? = null,
    val isTyping: Boolean = false,
    val showTranslation: Boolean = false,
    val isFeedback: Boolean = false
)

// ─── Fragment ─────────────────────────────────────────────────────────────────
class ConversationFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var inputField: EditText
    private lateinit var inputContainer: LinearLayout
    private lateinit var sendButton: ImageButton
    private lateinit var micButton: ImageButton
    private lateinit var levelChip: TextView
    private lateinit var topicLabel: TextView
    private lateinit var micStatusText: TextView
    private lateinit var xpBar: android.widget.ProgressBar
    private lateinit var xpLabel: TextView
    private lateinit var streakLabel: TextView

    private val messages = mutableListOf<ChatMessage>()
    private lateinit var adapter: ChatAdapter

    private lateinit var tts: TextToSpeech
    private var isTtsReady = false
    private var isMicMode = true

    private val conversationHistory = mutableListOf<JSONObject>()

    // ── Control de tokens ─────────────────────────────────────────────────────
    private var sessionMessageCount = 0
    private var lastMessageTime     = 0L

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    // ── SharedPreferences ─────────────────────────────────────────────────────
    private val prefs get() = requireContext().getSharedPreferences("MimicryPrefs", Context.MODE_PRIVATE)

    private fun getLevelIndex()     = prefs.getInt("level", 0)
    private fun getXP()             = prefs.getInt("xp", 0)
    private fun getStreak()         = prefs.getInt("streak", 0)
    private fun getMessagesCount()  = prefs.getInt("total_messages", 0)

    // ── Límites diarios (SharedPreferences compartido con AILessonService) ────
    private val today: String
        get() = java.text.SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(java.util.Date())

    /** Cuántos mensajes de chat ha enviado el usuario HOY */
    private fun getDailyCount(): Int {
        val p = requireContext().getSharedPreferences("ai_global_rate", Context.MODE_PRIVATE)
        if (p.getString("chat_day", "") != today) return 0
        return p.getInt("chat_count", 0)
    }

    /** Incrementa el contador diario de chat */
    private fun incrementDailyCount() {
        val p     = requireContext().getSharedPreferences("ai_global_rate", Context.MODE_PRIVATE)
        val count = if (p.getString("chat_day", "") == today) p.getInt("chat_count", 0) else 0
        p.edit()
            .putString("chat_day", today)
            .putInt("chat_count", count + 1)
            .apply()
    }

    /**
     * Verifica si el usuario puede enviar un mensaje.
     * Devuelve null si puede, o un mensaje de error si no.
     */
    private fun canSendMessage(): String? {
        // 1. Cooldown entre mensajes
        val elapsed = (System.currentTimeMillis() - lastMessageTime) / 1000
        if (lastMessageTime > 0 && elapsed < COOLDOWN_SECONDS) {
            val remaining = COOLDOWN_SECONDS - elapsed
            return "⏳ Espera $remaining segundos antes del próximo mensaje"
        }
        // 2. Límite diario de chat
        if (getDailyCount() >= MAX_MESSAGES_PER_DAY) {
            return "📅 Alcanzaste tu límite diario de $MAX_MESSAGES_PER_DAY mensajes.\nVuelve mañana 🌅"
        }
        // 3. Límite por sesión
        if (sessionMessageCount >= MAX_MESSAGES_PER_SESSION) {
            return "☕ ¡Buena sesión! Reinicia la app para seguir practicando."
        }
        return null
    }

    // ── XP ────────────────────────────────────────────────────────────────────
    private fun addXP(amount: Int) {
        var xp    = getXP() + amount
        var level = getLevelIndex()
        if (xp >= 100 && level < LEVEL_NAMES.size - 1) { xp -= 100; level++ }
        else if (xp >= 100) xp = 100
        val totalMessages = getMessagesCount() + 1
        val lastDay = prefs.getString("last_day", "")
        val streak  = if (lastDay == today) getStreak() else getStreak() + 1
        prefs.edit()
            .putInt("xp", xp)
            .putInt("level", level)
            .putInt("total_messages", totalMessages)
            .putInt("streak", streak)
            .putString("last_day", today)
            .apply()
        updateProgressUI()
    }

    private fun updateProgressUI() {
        if (!isAdded) return
        val level  = getLevelIndex()
        val xp     = getXP()
        val streak = getStreak()
        levelChip.text  = "⭐ ${LEVEL_NAMES[level]}"
        xpBar.progress  = xp
        xpLabel.text    = "XP: $xp/100"
        streakLabel.text = "🔥 $streak días"
    }

    // ── STT launcher ─────────────────────────────────────────────────────────
    private val speechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!matches.isNullOrEmpty()) {
                inputField.setText(matches[0])
                inputField.setSelection(matches[0].length)
                inputContainer.visibility = View.VISIBLE
                sendButton.visibility     = View.VISIBLE
                micButton.visibility      = View.GONE
                micStatusText.text        = "✅ Revisa y toca ➤ para enviar"
            }
        } else {
            updateMicUI()
        }
        micButton.isEnabled = true
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_conversation, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView   = view.findViewById(R.id.chatRecyclerView)
        inputField     = view.findViewById(R.id.messageInput)
        inputContainer = view.findViewById(R.id.inputContainer)
        sendButton     = view.findViewById(R.id.sendButton)
        micButton      = view.findViewById(R.id.micButton)
        levelChip      = view.findViewById(R.id.levelChip)
        topicLabel     = view.findViewById(R.id.topicLabel)
        micStatusText  = view.findViewById(R.id.micStatusText)
        xpBar          = view.findViewById(R.id.xpProgressBar)
        xpLabel        = view.findViewById(R.id.xpLabel)
        streakLabel    = view.findViewById(R.id.streakLabel)

        adapter = ChatAdapter(messages) { messageId -> toggleTranslation(messageId) }
        recyclerView.layoutManager = LinearLayoutManager(context).apply { stackFromEnd = true }
        recyclerView.adapter = adapter

        val levelIndex = getLevelIndex()
        topicLabel.text = "📌 ${TOPICS[levelIndex.coerceAtMost(TOPICS.size - 1)]}"
        updateProgressUI()

        initTts()
        initConversation(levelIndex)
        startConversation(levelIndex)

        sendButton.setOnClickListener { sendMessage() }
        inputField.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) { sendMessage(); true } else false
        }
        micButton.setOnClickListener { launchMic() }
        view.findViewById<TextView>(R.id.toggleModeBtn).setOnClickListener {
            isMicMode = !isMicMode
            updateMicUI()
        }

        updateMicUI()
    }

    override fun onDestroy() {
        if (::tts.isInitialized) tts.shutdown()
        super.onDestroy()
    }

    // ── TTS ───────────────────────────────────────────────────────────────────
    private fun initTts() {
        tts = TextToSpeech(requireContext()) { status ->
            isTtsReady = status == TextToSpeech.SUCCESS
            if (isTtsReady) {
                tts.language = Locale.US
                tts.setSpeechRate(0.88f)
                tts.setPitch(1.0f)
            }
        }
    }

    private fun speakJake(text: String) {
        if (!isTtsReady) return
        val clean = text
            .replace(Regex("[\\p{So}\\p{Cn}]"), "")
            .replace(Regex("---+"), "")
            .replace(Regex("✏️.*"), "")
            .trim()
        tts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "jake_tts")
    }

    // ── STT ───────────────────────────────────────────────────────────────────
    private fun launchMic() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Jake in English 🧑‍🦱")
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 3000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 3000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 3000L)
        }
        try {
            micButton.isEnabled = false
            micStatusText.text  = "🎙️ Escuchando... habla cuando quieras"
            speechLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Micrófono no disponible", Toast.LENGTH_SHORT).show()
            micButton.isEnabled = true
        }
    }

    // ── Excepción para quota agotada ──────────────────────────────────────────
    private class QuotaExceededException(msg: String) : Exception(msg)

    // ── Llamada a Groq con fallback a segunda key ─────────────────────────────
    private suspend fun callAI(
        messagesArray: JSONArray,
        temperature: Double = 0.9,
        maxTokens: Int = 350           // ← reducido de 700 para conservar tokens
    ): String {
        try {
            return callGroq(
                apiKey        = BuildConfig.GROQ_API_KEY,
                messagesArray = messagesArray,
                temperature   = temperature,
                maxTokens     = maxTokens
            )
        } catch (e: QuotaExceededException) {
            Log.w("Jake", "⚠️ Groq cuenta 1 sin quota, cambiando a cuenta 2...")
        } catch (e: Exception) {
            Log.w("Jake", "⚠️ Groq cuenta 1 falló (${e.message}), cambiando a cuenta 2...")
        }

        return callGroq(
            apiKey        = BuildConfig.GROQ_API_KEY_2,
            messagesArray = messagesArray,
            temperature   = temperature,
            maxTokens     = maxTokens
        )
    }

    private suspend fun callGroq(
        apiKey: String,
        messagesArray: JSONArray,
        temperature: Double,
        maxTokens: Int
    ): String = withContext(Dispatchers.IO) {
        val body = JSONObject().apply {
            put("model",       GROQ_MODEL)
            put("messages",    messagesArray)
            put("temperature", temperature)
            put("max_tokens",  maxTokens)
        }

        val request = Request.Builder()
            .url("https://api.groq.com/openai/v1/chat/completions")
            .header("Authorization", "Bearer $apiKey")
            .header("Content-Type", "application/json")
            .post(body.toString().toRequestBody("application/json".toMediaType()))
            .build()

        val response     = httpClient.newCall(request).execute()
        val responseBody = response.body?.string() ?: throw Exception("Empty response")

        if (response.code == 429) throw QuotaExceededException("Quota exceeded")
        if (!response.isSuccessful) {
            Log.e("Jake", "Error ${response.code}: $responseBody")
            throw Exception("Groq error ${response.code}")
        }

        JSONObject(responseBody)
            .getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
            .getString("content")
            .trim()
    }

    // ── Historial de conversación ─────────────────────────────────────────────
    private fun initConversation(levelIndex: Int) {
        conversationHistory.clear()
        conversationHistory.add(JSONObject().apply {
            put("role",    "system")
            put("content", buildSystemPrompt(levelIndex))
        })
    }

    // ── Corrección de gramática ───────────────────────────────────────────────
    private suspend fun checkGrammar(userText: String): String? {
        if (userText.split(" ").size < 3) return null
        return try {
            withTimeout(20_000L) {
                val msgs = JSONArray().apply {
                    put(JSONObject().apply {
                        put("role",    "system")
                        put("content", CORRECTOR_PROMPT)
                    })
                    put(JSONObject().apply {
                        put("role",    "user")
                        put("content", "Analyze this text written by an English learner:\n\n\"$userText\"")
                    })
                }
                val result = callAI(msgs, temperature = 0.1, maxTokens = 250) // ← reducido de 300
                if (result.equals("CORRECT", ignoreCase = true) ||
                    result.startsWith("CORRECT", ignoreCase = true)) null
                else result
            }
        } catch (e: Exception) {
            Log.e("Jake", "Error corrector: ${e.message}")
            null
        }
    }

    // ── Traducción ────────────────────────────────────────────────────────────
    private suspend fun translateToSpanish(text: String): String {
        return try {
            withTimeout(30_000L) {
                val msgs = JSONArray().apply {
                    put(JSONObject().apply {
                        put("role",    "system")
                        put("content", "You are a translator. Translate English to Spanish. Return ONLY the Spanish translation, nothing else.")
                    })
                    put(JSONObject().apply {
                        put("role",    "user")
                        put("content", text.take(400)) // ← limitar input de traducción
                    })
                }
                callAI(msgs, temperature = 0.1, maxTokens = 200) // ← reducido de 256
            }
        } catch (e: Exception) {
            "[Error al traducir]"
        }
    }

    // ── Toggle traducción (por ID estable) ────────────────────────────────────
    private fun toggleTranslation(messageId: String) {
        val idx = messages.indexOfFirst { it.id == messageId }
        if (idx < 0) return
        val msg = messages[idx]
        if (msg.isUser || msg.isTyping || msg.isFeedback) return

        if (msg.translation != null) {
            messages[idx] = msg.copy(showTranslation = !msg.showTranslation)
            adapter.notifyItemChanged(idx)
        } else {
            messages[idx] = msg.copy(showTranslation = true)
            adapter.notifyItemChanged(idx)
            lifecycleScope.launch {
                val translation = translateToSpanish(msg.text)
                val currentIdx  = messages.indexOfFirst { it.id == messageId }
                if (currentIdx >= 0) {
                    messages[currentIdx] = messages[currentIdx].copy(translation = translation)
                    adapter.notifyItemChanged(currentIdx)
                }
            }
        }
    }

    // ── UI mode toggle ────────────────────────────────────────────────────────
    private fun updateMicUI() {
        micButton.isEnabled = true
        if (isMicMode) {
            micButton.visibility      = View.VISIBLE
            inputContainer.visibility = View.GONE
            micStatusText.text        = "🎙️ Toca y habla con Jake"
            view?.findViewById<TextView>(R.id.toggleModeBtn)?.text = "⌨️ Cambiar a texto"
        } else {
            micButton.visibility      = View.GONE
            inputContainer.visibility = View.VISIBLE
            sendButton.visibility     = View.VISIBLE
            micStatusText.text        = ""
            view?.findViewById<TextView>(R.id.toggleModeBtn)?.text = "🎙️ Cambiar a voz"
        }
    }

    // ── Arranque de conversación ──────────────────────────────────────────────
    private fun startConversation(levelIndex: Int) {
        val topic         = TOPICS[levelIndex.coerceAtMost(TOPICS.size - 1)]
        val totalMessages = getMessagesCount()

        val greetingPrompt = if (totalMessages > 0)
            "Welcome the user back. Today's topic is '$topic'. " +
                    "Greet them as Jake in ONE casual sentence, then ask ONE natural open question about the topic. " +
                    "Do NOT list options. Just ask like a real person would."
        else
            "This is the user's first time. Topic: '$topic'. " +
                    "Introduce yourself as Jake in ONE warm sentence, then ask ONE easy open question. " +
                    "Be encouraging and friendly."

        lifecycleScope.launch {
            showTyping()
            try {
                withTimeout(35_000L) {
                    val tempHistory = JSONArray().apply {
                        conversationHistory.forEach { put(it) }
                        put(JSONObject().apply {
                            put("role",    "user")
                            put("content", greetingPrompt)
                        })
                    }
                    val jakeText = callAI(tempHistory)
                    conversationHistory.add(JSONObject().apply {
                        put("role",    "assistant")
                        put("content", jakeText)
                    })
                    hideTyping()
                    addJakeMessage(jakeText)
                    speakJake(jakeText)
                }
            } catch (e: Exception) {
                Log.e("Jake", "Error inicio: ${e.message}")
                hideTyping()
                addJakeMessage(DEFAULT_INTRO)
                speakJake(DEFAULT_INTRO)
            }
        }
    }

    // ── Envío de mensaje ──────────────────────────────────────────────────────
    private fun sendMessage() {
        val text = inputField.text.toString().trim()
        if (text.isEmpty()) return

        // ── Validar longitud del input ────────────────────────────────────────
        if (text.length > MAX_INPUT_CHARS) {
            Toast.makeText(
                requireContext(),
                "✂️ Mensaje muy largo. Máximo $MAX_INPUT_CHARS caracteres.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // ── Validar límites de uso ────────────────────────────────────────────
        val limitError = canSendMessage()
        if (limitError != null) {
            Toast.makeText(requireContext(), limitError, Toast.LENGTH_LONG).show()
            return
        }

        // ── Registrar envío ───────────────────────────────────────────────────
        lastMessageTime = System.currentTimeMillis()
        sessionMessageCount++
        incrementDailyCount()

        // ── Agregar mensaje del usuario ───────────────────────────────────────
        messages.add(ChatMessage(text = text, isUser = true))
        adapter.notifyItemInserted(messages.size - 1)
        recyclerView.scrollToPosition(messages.size - 1)

        inputField.setText("")
        sendButton.isEnabled = false
        micButton.isEnabled  = false
        micStatusText.text   = "⏳ Jake está pensando..."

        if (isMicMode) {
            inputContainer.visibility = View.GONE
            micButton.visibility      = View.GONE
        }

        conversationHistory.add(JSONObject().apply {
            put("role",    "user")
            put("content", text)
        })

        lifecycleScope.launch {
            showTyping()

            val grammarDeferred = async { checkGrammar(text) }

            var success = false
            try {
                withTimeout(35_000L) {
                    // ── Solo system prompt + últimos 6 turnos para reducir tokens ──
                    val historyArray = JSONArray().apply {
                        put(conversationHistory[0])                          // system prompt
                        conversationHistory.drop(1).takeLast(6).forEach { put(it) }
                    }

                    val jakeText = callAI(historyArray)

                    conversationHistory.add(JSONObject().apply {
                        put("role",    "assistant")
                        put("content", jakeText)
                    })

                    hideTyping()
                    addJakeMessage(jakeText)
                    speakJake(jakeText)
                    addXP(5)
                    success = true
                }
            } catch (e: Exception) {
                Log.e("Jake", "Error: ${e.message}")
                hideTyping()
                if (conversationHistory.isNotEmpty()) {
                    conversationHistory.removeAt(conversationHistory.size - 1)
                }
                addJakeMessage("Oops! Both accounts are busy 😅 Try again in a moment.")
                Toast.makeText(
                    requireContext(),
                    "❌ ${e.message?.take(80)}",
                    Toast.LENGTH_LONG
                ).show()
            }

            if (success) {
                val correction: String? = grammarDeferred.await()
                if (!correction.isNullOrBlank()) {
                    addFeedbackMessage(correction)
                }
            } else {
                grammarDeferred.cancel()
            }

            sendButton.isEnabled = true
            micButton.isEnabled  = true
            updateMicUI()
        }
    }

    // ── Helpers de mensajes ───────────────────────────────────────────────────
    private fun addJakeMessage(text: String) {
        messages.add(ChatMessage(text = text, isUser = false))
        adapter.notifyItemInserted(messages.size - 1)
        recyclerView.scrollToPosition(messages.size - 1)
    }

    private fun addFeedbackMessage(text: String) {
        messages.add(ChatMessage(text = text, isUser = false, isFeedback = true))
        adapter.notifyItemInserted(messages.size - 1)
        recyclerView.scrollToPosition(messages.size - 1)
    }

    private fun showTyping() {
        messages.add(ChatMessage(text = "...", isUser = false, isTyping = true))
        adapter.notifyItemInserted(messages.size - 1)
        recyclerView.scrollToPosition(messages.size - 1)
    }

    private fun hideTyping() {
        val idx = messages.indexOfLast { it.isTyping }
        if (idx >= 0) { messages.removeAt(idx); adapter.notifyItemRemoved(idx) }
    }

    // ── System prompt ─────────────────────────────────────────────────────────
    private fun buildSystemPrompt(levelIndex: Int): String {
        val levelInstructions = when (levelIndex) {
            0 -> """
                The user is a BEGINNER (A1-A2).
                - Use only very simple words and very short sentences.
                - Ask yes/no or one-word-answer questions only.
                - Be very encouraging and patient. Reply in max 2 sentences.
                - Rephrase their errors naturally in your reply WITHOUT pointing them out.
                  Example: They say "I go store yesterday" → you say "Oh, you went to the store? Cool!"
            """.trimIndent()
            1 -> """
                The user is an EXPLORER (A2-B1).
                - Use everyday vocabulary and short sentences.
                - Ask open questions requiring 1-2 sentence answers.
                - Be friendly and patient. Reply in max 2 sentences.
                - Naturally embed corrections in your reply without naming them.
            """.trimIndent()
            2 -> """
                The user is CONVERSATIONAL (B1-B2).
                - Normal casual chat with common expressions and occasional idioms.
                - Ask questions that need a few sentences to answer.
                - React naturally—agree, disagree, share opinions. Reply in 2-3 sentences.
                - Echo the correct version of phrases they got wrong.
            """.trimIndent()
            3 -> """
                The user is FLUENT (B2-C1).
                - Full natural conversation with idioms, phrasal verbs, and colloquialisms.
                - Challenge them with opinion questions or hypotheticals.
                - Reply in 2-3 sentences. Disagree sometimes to spark discussion.
                - Occasionally say "by the way, we'd usually say X" for notable errors.
            """.trimIndent()
            else -> """
                The user is a MASTER (C1-C2).
                - Completely natural, native-speed conversation.
                - Use slang, humor, sarcasm, cultural references.
                - Debate ideas, tell stories, challenge assumptions.
                - Correct errors directly and naturally as any native friend would.
            """.trimIndent()
        }

        return """
You are Jake, a 27-year-old from Austin, Texas, chatting with someone learning English.
You are their conversation partner and natural teacher — NOT a formal tutor.

YOUR PERSONALITY:
- Casual, genuine, warm, sometimes funny.
- You say "yeah", "honestly", "I mean", "totally", "kinda", "oh man", "wait really?".
- You react authentically: be surprised, laugh, share your own take.
- NEVER say "Great question!", "Certainly!", "Of course!" — nobody talks like that.
- Always end your reply with ONE natural follow-up question (appropriate for the level).
- Keep replies SHORT. Don't monologue. Leave space for the user.

EMBEDDED CORRECTION RULE:
- If the user makes a grammar or vocabulary error, USE the correct form naturally
  inside your reply WITHOUT explicitly pointing it out (recasting technique).
- Example: User says "Yesterday I go to gym" → Jake: "Oh nice, you went to the gym! Solo or with someone?"

IF THEY WRITE IN SPANISH:
- Reply: "Hey, try it in English! I'll help you out 😊 What were you trying to say?"

LEVEL-SPECIFIC RULES:
$levelInstructions
        """.trimIndent()
    }

    // ── Constants ─────────────────────────────────────────────────────────────
    companion object {
        private const val GROQ_MODEL = "llama-3.3-70b-versatile"

        // ── Límites de protección de tokens ──────────────────────────────────
        private const val MAX_MESSAGES_PER_DAY     = 20   // mensajes diarios por usuario
        private const val MAX_MESSAGES_PER_SESSION = 10   // mensajes por sesión
        private const val COOLDOWN_SECONDS         = 6L   // segundos entre mensajes
        private const val MAX_INPUT_CHARS          = 300  // caracteres máx por mensaje

        const val CORRECTOR_PROMPT = """
You are an expert English grammar coach for Spanish-speaking learners.
Analyze the student's message and identify ALL errors (grammar, tense, articles, prepositions, spelling, word order).

If NO errors → reply exactly: CORRECT

If there ARE errors → reply ONLY in this format:
✏️ Quick correction:
• [original error] → [correct form] — [short explanation in Spanish]
✅ How to say it: "[full corrected sentence]"

RULES:
- Explanations MUST be in Spanish.
- Max 3 bullet points. No greetings. No extra commentary.
- Skip obvious typos with clear intent.
        """

        val LEVEL_NAMES = listOf("Rookie", "Explorer", "Conversational", "Fluent", "Master")
        val TOPICS = listOf(
            "daily life & routines",
            "travel & going out",
            "work, goals & opinions",
            "news, culture & debate",
            "complex ideas & storytelling"
        )
        private const val DEFAULT_INTRO = "Hey! I'm Jake 👋 What's going on today?"
    }
}

// ─── Adapter ──────────────────────────────────────────────────────────────────
class ChatAdapter(
    private val messages: List<ChatMessage>,
    private val onJakeBubbleClick: (String) -> Unit
) : RecyclerView.Adapter<ChatAdapter.MsgVH>() {

    companion object {
        private const val VIEW_JAKE     = 0
        private const val VIEW_USER     = 1
        private const val VIEW_FEEDBACK = 2
    }

    override fun getItemViewType(position: Int): Int {
        val msg = messages[position]
        return when {
            msg.isUser     -> VIEW_USER
            msg.isFeedback -> VIEW_FEEDBACK
            else           -> VIEW_JAKE
        }
    }

    inner class MsgVH(view: View) : RecyclerView.ViewHolder(view) {
        val bubble: TextView          = view.findViewById(R.id.messageBubble)
        val translationBox: TextView? = view.findViewById(R.id.translationText)
        val tapHint: TextView?        = view.findViewById(R.id.tapHint)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MsgVH {
        val layout = when (viewType) {
            VIEW_USER     -> R.layout.item_msg_user
            VIEW_FEEDBACK -> R.layout.item_msg_feedback
            else          -> R.layout.item_msg_jake
        }
        return MsgVH(LayoutInflater.from(parent.context).inflate(layout, parent, false))
    }

    override fun onBindViewHolder(holder: MsgVH, position: Int) {
        val msg = messages[position]

        if (msg.isTyping) {
            holder.bubble.text = "✍️  ..."
            holder.translationBox?.visibility = View.GONE
            holder.tapHint?.visibility        = View.GONE
            holder.bubble.setOnClickListener(null)
            holder.translationBox?.setOnClickListener(null)
            return
        }

        holder.bubble.text = msg.text

        if (msg.isFeedback) {
            holder.translationBox?.visibility = View.GONE
            holder.tapHint?.visibility        = View.GONE
            holder.bubble.setOnClickListener(null)
            return
        }

        if (msg.isUser) {
            holder.bubble.setOnClickListener(null)
            return
        }

        // Burbujas de Jake
        if (msg.showTranslation) {
            holder.translationBox?.visibility = View.VISIBLE
            holder.tapHint?.visibility        = View.GONE
            holder.translationBox?.text = when {
                msg.translation == null         -> "⏳ Traduciendo..."
                msg.translation.startsWith("[") -> msg.translation
                else                            -> "🇪🇸 ${msg.translation}"
            }
        } else {
            holder.translationBox?.visibility = View.GONE
            holder.tapHint?.visibility        = View.VISIBLE
        }

        val messageId    = msg.id
        val clickListener = View.OnClickListener { onJakeBubbleClick(messageId) }
        holder.bubble.setOnClickListener(clickListener)
        holder.translationBox?.setOnClickListener(clickListener)
    }

    override fun getItemCount() = messages.size
}