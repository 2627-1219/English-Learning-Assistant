package com.sanlitech.miprimerapp

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.util.Locale

enum class ExamQuestionType { MULTIPLE_CHOICE, ORAL, TRANSLATION, DICTATION, EMOJI_MATCH }

data class ExamQuestion(
    val type:          ExamQuestionType,
    val prompt:        String,
    val audioText:     String,
    val correctAnswer: String,
    val options:       List<String> = emptyList(),
    val emoji:         String       = ""
)

class LevelExamFragment : Fragment() {

    companion object {
        const val ARG_LEVEL      = "exam_level"
        const val PREFS_NAME     = "level_prefs"
        const val PREFS_UNLOCKED = "unlocked_levels"

        val LEVEL_ORDER = listOf("Beginner", "A1", "A2", "B1", "B2", "C1")

        fun passingThreshold(level: String) = when (level) {
            "Beginner"   -> 75
            "A1", "A2"   -> 80
            else         -> 90
        }
        fun questionCount(level: String) = if (level == "Beginner") 8 else 10

        fun newInstance(level: String) = LevelExamFragment().apply {
            arguments = Bundle().apply { putString(ARG_LEVEL, level) }
        }

        fun isUnlocked(fragment: Fragment, level: String): Boolean {
            if (level == "Beginner") return true
            val prefs = fragment.requireContext()
                .getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE)
            return (prefs.getStringSet(PREFS_UNLOCKED, setOf("Beginner")) ?: setOf("Beginner"))
                .contains(level)
        }

        fun unlockLevel(fragment: Fragment, level: String) {
            val prefs = fragment.requireContext()
                .getSharedPreferences(PREFS_NAME, android.content.Context.MODE_PRIVATE)
            val current = prefs.getStringSet(PREFS_UNLOCKED, mutableSetOf("Beginner"))
                ?.toMutableSet() ?: mutableSetOf("Beginner")
            current.add(level)
            prefs.edit().putStringSet(PREFS_UNLOCKED, current).apply()
        }

        private fun extractEmoji(prompt: String): String {
            val cp = prompt.codePoints().findFirst().orElse(-1)
            if (cp == -1) return ""
            val type = Character.getType(cp)
            return if (type == Character.OTHER_SYMBOL.toInt() || type == Character.SURROGATE.toInt() || cp > 0x2600)
                String(Character.toChars(cp)) else ""
        }

        private fun beginnerPracticeOnly(phrases: List<SpokenPhrase>) =
            phrases.filter { "🎤" in it.question || "PREGUNTA" in it.question }

        fun firstOption(text: String): String =
            text.split(Regex("[!./,;]+")).map { it.trim() }.filter { it.isNotEmpty() }.firstOrNull() ?: text
    }

    // ── Views ──────────────────────────────────────────────────────────────
    private lateinit var cardLevelSelector:    CardView
    private lateinit var spinnerLevelSelector: Spinner
    private lateinit var btnStartExam:         Button
    private lateinit var tvExamTitle:          TextView
    private lateinit var tvExamProgress:       TextView
    private lateinit var progressExam:         ProgressBar
    private lateinit var tvQuestionType:       TextView
    private lateinit var tvPrompt:             TextView
    private lateinit var btnPlayAudio:         ImageButton
    private lateinit var cardMultipleChoice:   CardView
    private lateinit var btnOpt0:              Button
    private lateinit var btnOpt1:              Button
    private lateinit var btnOpt2:              Button
    private lateinit var btnOpt3:              Button
    private lateinit var cardOral:             CardView
    private lateinit var btnSpeakOral:         Button
    private lateinit var tvOralFeedback:       TextView
    private lateinit var cardWritten:          CardView
    private lateinit var etWritten:            EditText
    private lateinit var btnSubmitWritten:     Button
    private lateinit var cardFeedback:         CardView
    private lateinit var tvFeedbackResult:     TextView
    private lateinit var tvFeedbackCorrect:    TextView
    private lateinit var btnNextQuestion:      Button
    private lateinit var cardResults:          CardView
    private lateinit var tvResultsTitle:       TextView
    private lateinit var tvResultsScore:       TextView
    private lateinit var tvResultsMessage:     TextView
    private lateinit var btnRetry:             Button
    private lateinit var btnContinue:          Button
    private lateinit var cardQuestion:         CardView

    // ── NEW: IA loading overlay ────────────────────────────────────────────
    // Agrega en fragment_level_exam.xml:
    //   <ProgressBar android:id="@+id/progressExamAILoad" ... android:visibility="gone"/>
    //   <TextView android:id="@+id/tvExamAIStatus" ... android:visibility="gone"/>
    private var progressExamAILoad: ProgressBar? = null
    private var tvExamAIStatus:     TextView?    = null

    // ── State ──────────────────────────────────────────────────────────────
    private lateinit var tts: TextToSpeech
    private var isTtsReady   = false
    private var examLevel    = "Beginner"
    private var questions    = listOf<ExamQuestion>()
    private var currentQ     = 0
    private var correctCount = 0
    private var answered     = false
    private var isLoadingAI  = false

    private val localeES = Locale("es", "CO")
    private val localeEN = Locale.US

    private val speechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!matches.isNullOrEmpty()) evaluateOral(matches[0])
            else tvOralFeedback.text = "❌ Didn't catch that. Try again!"
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Lifecycle
    // ══════════════════════════════════════════════════════════════════════
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_level_exam, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        examLevel = arguments?.getString(ARG_LEVEL) ?: "Beginner"
        bindViews(view)
        initTts()
        setupLevelSelector()
    }

    override fun onDestroy() {
        if (::tts.isInitialized) tts.shutdown()
        super.onDestroy()
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Bind views
    // ══════════════════════════════════════════════════════════════════════
    private fun bindViews(v: View) {
        cardLevelSelector    = v.findViewById(R.id.cardLevelSelector)
        spinnerLevelSelector = v.findViewById(R.id.spinnerLevelSelector)
        btnStartExam         = v.findViewById(R.id.btnStartExam)
        tvExamTitle          = v.findViewById(R.id.tvExamTitle)
        tvExamProgress       = v.findViewById(R.id.tvExamProgress)
        progressExam         = v.findViewById(R.id.progressExam)
        tvQuestionType       = v.findViewById(R.id.tvExamQuestionType)
        tvPrompt             = v.findViewById(R.id.tvExamPrompt)
        btnPlayAudio         = v.findViewById(R.id.btnExamPlayAudio)
        cardMultipleChoice   = v.findViewById(R.id.cardExamMultipleChoice)
        btnOpt0              = v.findViewById(R.id.btnExamOpt0)
        btnOpt1              = v.findViewById(R.id.btnExamOpt1)
        btnOpt2              = v.findViewById(R.id.btnExamOpt2)
        btnOpt3              = v.findViewById(R.id.btnExamOpt3)
        cardOral             = v.findViewById(R.id.cardExamOral)
        btnSpeakOral         = v.findViewById(R.id.btnExamSpeak)
        tvOralFeedback       = v.findViewById(R.id.tvExamOralFeedback)
        cardWritten          = v.findViewById(R.id.cardExamWritten)
        etWritten            = v.findViewById(R.id.etExamWritten)
        btnSubmitWritten     = v.findViewById(R.id.btnExamSubmitWritten)
        cardFeedback         = v.findViewById(R.id.cardExamFeedback)
        tvFeedbackResult     = v.findViewById(R.id.tvExamFeedbackResult)
        tvFeedbackCorrect    = v.findViewById(R.id.tvExamFeedbackCorrect)
        btnNextQuestion      = v.findViewById(R.id.btnExamNextQuestion)
        cardResults          = v.findViewById(R.id.cardExamResults)
        tvResultsTitle       = v.findViewById(R.id.tvExamResultsTitle)
        tvResultsScore       = v.findViewById(R.id.tvExamResultsScore)
        tvResultsMessage     = v.findViewById(R.id.tvExamResultsMessage)
        btnRetry             = v.findViewById(R.id.btnExamRetry)
        btnContinue          = v.findViewById(R.id.btnExamContinue)
        cardQuestion         = v.findViewById(R.id.cardExamQuestion)

        // Opcionales — si los agregas al XML
        progressExamAILoad   = v.findViewById(R.id.progressExamAILoad)
        tvExamAIStatus       = v.findViewById(R.id.tvExamAIStatus)
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Level Selector
    // ══════════════════════════════════════════════════════════════════════
    private fun setupLevelSelector() {
        cardQuestion.visibility      = View.GONE
        cardFeedback.visibility      = View.GONE
        cardResults.visibility       = View.GONE
        cardLevelSelector.visibility = View.VISIBLE

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            LEVEL_ORDER
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        spinnerLevelSelector.adapter = adapter
        spinnerLevelSelector.setSelection(LEVEL_ORDER.indexOf(examLevel).coerceAtLeast(0))

        btnStartExam.setOnClickListener {
            examLevel = spinnerLevelSelector.selectedItem.toString()
            cardLevelSelector.visibility = View.GONE
            buildExamWithAI()
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Build exam — IA primero, fallback estático si falla
    // ══════════════════════════════════════════════════════════════════════
    private fun buildExamWithAI() {
        val threshold = passingThreshold(examLevel)
        tvExamTitle.text = "📝 Examen: $examLevel  (pasa con ≥ $threshold%)"

        // Mostrar estado de carga
        showAILoadingState(true)

        viewLifecycleOwner.lifecycleScope.launch {
            questions = AIExamService.generateExamQuestions(
                context   = requireContext(),
                cefrLevel = examLevel
            )

            if (!isAdded) return@launch

            progressExam.max = questions.size
            showAILoadingState(false)

            if (questions.isEmpty()) {
                // Fallback total: construir examen estático
                buildExamStatic()
            }
            showQuestion()
        }
    }

    private fun showAILoadingState(loading: Boolean) {
        isLoadingAI = loading
        progressExamAILoad?.visibility = if (loading) View.VISIBLE else View.GONE
        tvExamAIStatus?.visibility     = if (loading) View.VISIBLE else View.GONE
        tvExamAIStatus?.text           = "✨ Generando examen personalizado para nivel $examLevel…"
        btnStartExam.isEnabled         = !loading
        if (loading) cardQuestion.visibility = View.GONE
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Build exam estático (fallback — igual que el original)
    // ══════════════════════════════════════════════════════════════════════
    private fun buildExamStatic() {
        questions = when (examLevel) {
            "Beginner" -> buildBeginnerExam()
            "A1"       -> buildA1Exam()
            "A2"       -> buildA2Exam()
            else       -> buildAdvancedExam(examLevel)
        }
    }

    private fun buildBeginnerExam(): List<ExamQuestion> {
        val all       = SPOKEN_PHRASES.filter { it.cefrLevel == "Beginner" }.shuffled()
        val practice  = beginnerPracticeOnly(all)
        val allAnswers = all.map { firstOption(it.modelAnswer) }.distinct()
        val result    = mutableListOf<ExamQuestion>()

        practice.take(3).forEach { phrase ->
            val correct     = firstOption(phrase.modelAnswer)
            val distractors = buildDistractors(correct, allAnswers, 3)
            result.add(ExamQuestion(ExamQuestionType.MULTIPLE_CHOICE, cleanBeginnerPrompt(phrase.question), cleanBeginnerPrompt(phrase.question), correct.lowercase(), (listOf(correct) + distractors).shuffled(), extractEmoji(phrase.question)))
        }
        practice.drop(3).take(2).forEach { phrase ->
            result.add(ExamQuestion(ExamQuestionType.ORAL, "🎤 Escucha y di la respuesta en inglés:\n\"${cleanBeginnerPrompt(phrase.question)}\"", cleanBeginnerPrompt(phrase.question), firstOption(phrase.modelAnswer).lowercase(), emoji = extractEmoji(phrase.question)))
        }
        practice.drop(5).take(2).forEach { phrase ->
            result.add(ExamQuestion(ExamQuestionType.TRANSLATION, "✍️ Traduce al inglés:\n\n\"${phrase.translation}\"", phrase.translation, firstOption(phrase.modelAnswer).lowercase(), emoji = extractEmoji(phrase.question)))
        }
        val emojiPool = all.filter { extractEmoji(it.question).isNotEmpty() && "APRENDE" in it.question }.shuffled().take(1)
        emojiPool.forEach { phrase ->
            val correct     = firstOption(phrase.modelAnswer)
            val distractors = buildDistractors(correct, allAnswers, 3)
            result.add(ExamQuestion(ExamQuestionType.EMOJI_MATCH, "¿Cuál es la palabra en inglés? ${extractEmoji(phrase.question)}\n(${phrase.translation})", correct, correct.lowercase(), (listOf(correct) + distractors).shuffled(), extractEmoji(phrase.question)))
        }
        return result.shuffled().take(questionCount(examLevel))
    }

    private fun buildA1Exam(): List<ExamQuestion> {
        val pool       = SPOKEN_PHRASES.filter { it.cefrLevel == "A1" }.shuffled().take(40)
        val allAnswers = SPOKEN_PHRASES.map { firstOption(it.modelAnswer) }.distinct()
        val result     = mutableListOf<ExamQuestion>()
        pool.take(3).forEach { phrase ->
            val correct = firstOption(phrase.modelAnswer)
            result.add(ExamQuestion(ExamQuestionType.MULTIPLE_CHOICE, phrase.question, phrase.question, correct.lowercase(), (listOf(correct) + buildDistractors(correct, allAnswers, 3)).shuffled()))
        }
        pool.drop(3).take(3).forEach { phrase ->
            result.add(ExamQuestion(ExamQuestionType.ORAL, "🎤 Escucha y responde en inglés:", phrase.question, firstOption(phrase.modelAnswer).lowercase()))
        }
        pool.drop(6).take(2).forEach { phrase ->
            result.add(ExamQuestion(ExamQuestionType.TRANSLATION, "✍️ Traduce al inglés:\n\n\"${phrase.translation}\"", phrase.translation, firstOption(phrase.modelAnswer).lowercase()))
        }
        pool.drop(8).take(2).forEach { phrase ->
            val answer = firstOption(phrase.modelAnswer)
            result.add(ExamQuestion(ExamQuestionType.DICTATION, "👂 Escucha y escribe lo que oyes:", answer, answer.lowercase()))
        }
        return result.shuffled().take(questionCount(examLevel))
    }

    private fun buildA2Exam(): List<ExamQuestion> {
        val pool       = SPOKEN_PHRASES.filter { it.cefrLevel == "A2" }.shuffled().take(40)
        val allAnswers = SPOKEN_PHRASES.map { firstOption(it.modelAnswer) }.distinct()
        val result     = mutableListOf<ExamQuestion>()
        pool.take(3).forEach { phrase ->
            val correct = firstOption(phrase.modelAnswer)
            result.add(ExamQuestion(ExamQuestionType.MULTIPLE_CHOICE, phrase.question, phrase.question, correct.lowercase(), (listOf(correct) + buildDistractors(correct, allAnswers, 3)).shuffled()))
        }
        pool.drop(3).take(2).forEach { phrase ->
            result.add(ExamQuestion(ExamQuestionType.ORAL, "🎤 Escucha y responde en inglés:", phrase.question, firstOption(phrase.modelAnswer).lowercase()))
        }
        pool.drop(5).take(3).forEach { phrase ->
            result.add(ExamQuestion(ExamQuestionType.TRANSLATION, "✍️ Traduce al inglés:\n\n\"${phrase.translation}\"", phrase.translation, firstOption(phrase.modelAnswer).lowercase()))
        }
        pool.drop(8).take(2).forEach { phrase ->
            val answer = firstOption(phrase.modelAnswer)
            result.add(ExamQuestion(ExamQuestionType.DICTATION, "👂 Escucha y escribe lo que oyes (oración completa):", answer, answer.lowercase()))
        }
        return result.shuffled().take(questionCount(examLevel))
    }

    private fun buildAdvancedExam(level: String): List<ExamQuestion> {
        val pool       = SPOKEN_PHRASES.filter { it.cefrLevel == level }.shuffled().take(40)
        val allAnswers = SPOKEN_PHRASES.map { firstOption(it.modelAnswer) }.distinct()
        val result     = mutableListOf<ExamQuestion>()
        pool.take(2).forEach { phrase ->
            val correct = firstOption(phrase.modelAnswer)
            result.add(ExamQuestion(ExamQuestionType.MULTIPLE_CHOICE, phrase.question, phrase.question, correct.lowercase(), (listOf(correct) + buildDistractors(correct, allAnswers, 3)).shuffled()))
        }
        pool.drop(2).take(3).forEach { phrase ->
            result.add(ExamQuestion(ExamQuestionType.ORAL, "🎤 Escucha y responde completamente en inglés:", phrase.question, firstOption(phrase.modelAnswer).lowercase()))
        }
        pool.drop(5).take(3).forEach { phrase ->
            result.add(ExamQuestion(ExamQuestionType.TRANSLATION, "✍️ Traduce esta idea al inglés:\n\n\"${phrase.translation}\"", phrase.translation, firstOption(phrase.modelAnswer).lowercase()))
        }
        pool.drop(8).take(2).forEach { phrase ->
            val answer = firstOption(phrase.modelAnswer)
            result.add(ExamQuestion(ExamQuestionType.DICTATION, "👂 Escucha y transcribe exactamente lo que oyes:", answer, answer.lowercase()))
        }
        return result.shuffled().take(questionCount(level))
    }

    private fun buildDistractors(correct: String, allAnswers: List<String>, count: Int) =
        allAnswers.filter { it.lowercase() != correct.lowercase() && it.isNotBlank() }.shuffled().take(count)

    private fun cleanBeginnerPrompt(prompt: String) =
        prompt.replace(Regex("^🎤\\s*(PRACTICA:\\s*|PREGUNTA:\\s*)?"), "").trim().replaceFirstChar { it.uppercaseChar() }

    // ══════════════════════════════════════════════════════════════════════
    //  TTS
    // ══════════════════════════════════════════════════════════════════════
    private fun initTts() {
        tts = TextToSpeech(requireContext()) { status ->
            isTtsReady = status == TextToSpeech.SUCCESS
            if (isTtsReady) tts.setLanguage(localeEN)
        }
    }
    private fun speakEN(text: String) { if (!isTtsReady) return; tts.setLanguage(localeEN); tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "exam_tts") }
    private fun speakES(text: String) { if (!isTtsReady) return; tts.setLanguage(localeES); tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "exam_tts") }

    // ══════════════════════════════════════════════════════════════════════
    //  Show question (sin cambios respecto al original)
    // ══════════════════════════════════════════════════════════════════════
    private fun showQuestion() {
        if (currentQ >= questions.size) { showResults(); return }
        val q = questions[currentQ]
        answered = false
        tvExamProgress.text   = "${currentQ + 1} / ${questions.size}"
        progressExam.progress = currentQ
        tvQuestionType.text   = when (q.type) {
            ExamQuestionType.MULTIPLE_CHOICE -> "📋 Opción Múltiple"
            ExamQuestionType.ORAL            -> "🎤 Oral"
            ExamQuestionType.TRANSLATION     -> "✍️ Traducción"
            ExamQuestionType.DICTATION       -> "👂 Dictado"
            ExamQuestionType.EMOJI_MATCH     -> "🏷️ Relacionar"
        }
        tvPrompt.text = q.prompt
        cardMultipleChoice.visibility = View.GONE
        cardOral.visibility           = View.GONE
        cardWritten.visibility        = View.GONE
        cardFeedback.visibility       = View.GONE
        cardResults.visibility        = View.GONE
        cardQuestion.visibility       = View.VISIBLE
        tvOralFeedback.text           = ""

        when (q.type) {
            ExamQuestionType.MULTIPLE_CHOICE,
            ExamQuestionType.EMOJI_MATCH -> showMultipleChoice(q)
            ExamQuestionType.ORAL        -> { cardOral.visibility = View.VISIBLE; btnSpeakOral.setOnClickListener { launchRecognizer() } }
            ExamQuestionType.TRANSLATION,
            ExamQuestionType.DICTATION   -> showWritten(q)
        }

        btnPlayAudio.setOnClickListener {
            when (q.type) {
                ExamQuestionType.TRANSLATION -> speakES(q.audioText)
                else                         -> speakEN(q.audioText)
            }
        }

        when (q.type) {
            ExamQuestionType.TRANSLATION -> view?.postDelayed({ speakES(q.audioText) }, 400)
            ExamQuestionType.DICTATION   -> { view?.postDelayed({ speakEN(q.audioText) }, 400); view?.postDelayed({ speakEN(q.audioText) }, 2800) }
            else                         -> view?.postDelayed({ speakEN(q.audioText) }, 400)
        }
    }

    private fun showMultipleChoice(q: ExamQuestion) {
        cardMultipleChoice.visibility = View.VISIBLE
        val opts = q.options
        val btns = listOf(btnOpt0, btnOpt1, btnOpt2, btnOpt3)
        btns.forEachIndexed { i, btn ->
            btn.text      = opts.getOrElse(i) { "" }
            btn.isEnabled = true
            btn.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.purple_500))
            btn.setOnClickListener { evaluateMultipleChoice(opts[i], btn, btns) }
        }
    }

    private fun showWritten(q: ExamQuestion) {
        cardWritten.visibility = View.VISIBLE
        etWritten.text.clear()
        etWritten.hint = when (q.type) {
            ExamQuestionType.DICTATION   -> "Escribe lo que oyes…"
            ExamQuestionType.TRANSLATION -> "Escribe la traducción en inglés…"
            else                         -> "Escribe tu respuesta…"
        }
        btnSubmitWritten.setOnClickListener {
            val input = etWritten.text.toString().trim()
            if (input.isNotEmpty()) evaluateWritten(input)
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Evaluate — sin cambios
    // ══════════════════════════════════════════════════════════════════════
    private fun evaluateMultipleChoice(chosen: String, clicked: Button, allBtns: List<Button>) {
        if (answered) return
        answered  = true
        val q         = questions[currentQ]
        val isCorrect = SpeechUtils.normalize(chosen) == q.correctAnswer
        allBtns.forEach { it.isEnabled = false }
        clicked.setBackgroundColor(ContextCompat.getColor(requireContext(), if (isCorrect) android.R.color.holo_green_dark else android.R.color.holo_red_dark))
        if (!isCorrect) allBtns.firstOrNull { SpeechUtils.normalize(it.text.toString()) == q.correctAnswer }
            ?.setBackgroundColor(ContextCompat.getColor(requireContext(), android.R.color.holo_green_dark))
        if (isCorrect) correctCount++
        showFeedback(isCorrect, q.correctAnswer)
    }

    private fun evaluateOral(recognized: String) {
        if (answered) return
        answered = true
        val q = questions[currentQ]
        val threshold = when (examLevel) { "Beginner" -> 50; "A1" -> 60; "A2" -> 65; else -> 70 }
        val isCorrect = SpeechUtils.similarity(recognized, q.correctAnswer) >= threshold
        tvOralFeedback.text = "You said: \"$recognized\""
        if (isCorrect) correctCount++
        showFeedback(isCorrect, q.correctAnswer)
    }

    private fun evaluateWritten(input: String) {
        if (answered) return
        answered = true
        val q = questions[currentQ]
        val simThreshold = when (examLevel) { "Beginner" -> 75; "A1" -> 80; "A2" -> 82; else -> 85 }
        val isCorrect = SpeechUtils.normalize(input) == q.correctAnswer ||
                SpeechUtils.similarity(input, q.correctAnswer) >= simThreshold
        if (isCorrect) correctCount++
        showFeedback(isCorrect, q.correctAnswer)
    }

    private fun showFeedback(isCorrect: Boolean, correctAnswer: String) {
        cardFeedback.visibility = View.VISIBLE
        tvFeedbackResult.text = if (isCorrect) "✅ ¡Correcto!" else "❌ Incorrecto"
        tvFeedbackResult.setTextColor(ContextCompat.getColor(requireContext(),
            if (isCorrect) android.R.color.holo_green_dark else android.R.color.holo_red_dark))
        tvFeedbackCorrect.text = "Respuesta: $correctAnswer"
        speakEN(correctAnswer)
        val isLast = currentQ >= questions.size - 1
        btnNextQuestion.text = if (isLast) "Ver Resultados 🏁" else "Siguiente →"
        btnNextQuestion.setOnClickListener { currentQ++; showQuestion() }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Results — sin cambios
    // ══════════════════════════════════════════════════════════════════════
    private fun showResults() {
        cardQuestion.visibility = View.GONE
        cardFeedback.visibility = View.GONE
        cardResults.visibility  = View.VISIBLE

        val total     = questions.size
        val percent   = (correctCount * 100) / total
        val threshold = passingThreshold(examLevel)
        val passed    = percent >= threshold

        tvResultsScore.text = "$correctCount / $total  ($percent%)"

        val nextLevelIndex = LEVEL_ORDER.indexOf(examLevel) + 1
        val nextLevel      = LEVEL_ORDER.getOrNull(nextLevelIndex)

        if (passed) {
            tvResultsTitle.text = "🎉 ¡Aprobaste!"
            tvResultsTitle.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_green_dark))
            tvResultsMessage.text = if (nextLevel != null) "¡Excelente! Desbloqueaste el nivel $nextLevel 🔓"
            else "¡Increíble! ¡Dominaste todos los niveles! 🏆"
            if (nextLevel != null) unlockLevel(this, nextLevel)
            btnContinue.visibility = View.VISIBLE
            btnContinue.text = if (nextLevel != null) "Ir a $nextLevel →" else "🏆 Finalizar"
            btnContinue.setOnClickListener {
                parentFragmentManager.setFragmentResult(
                    "exam_passed",
                    Bundle().apply { putString("passed_level", examLevel); putString("next_level", nextLevel ?: "") }
                )
                parentFragmentManager.popBackStack()
            }
        } else {
            tvResultsTitle.text = "😔 Aún no…"
            tvResultsTitle.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark))
            tvResultsMessage.text = "Necesitas $threshold% para pasar. Obtuviste $percent%.\n¡Sigue practicando! 💪"
            btnContinue.visibility = View.GONE
        }

        btnRetry.setOnClickListener { currentQ = 0; correctCount = 0; cardResults.visibility = View.GONE; setupLevelSelector() }

        val levelBonus = LEVEL_ORDER.indexOf(examLevel) * 5
        val xp = if (passed) 50 + levelBonus else (correctCount * 3)
        (activity as? MainActivity)?.addXP(xp)
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Speech recognizer
    // ══════════════════════════════════════════════════════════════════════
    private fun launchRecognizer() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_WEB_SEARCH)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Say your answer in English 🎤")
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, if (examLevel == "Beginner") 2500L else 2000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, if (examLevel == "Beginner") 2000L else 1500L)
        }
        try { speechLauncher.launch(intent) }
        catch (e: Exception) { Toast.makeText(requireContext(), "Micrófono no disponible", Toast.LENGTH_SHORT).show() }
    }
}