package com.sanlitech.miprimerapp

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.Locale

class LearningFragment : Fragment() {

    // ── Views ──────────────────────────────────────────────────────────────
    private lateinit var tvLevel:           TextView
    private lateinit var progressBar:       ProgressBar
    private lateinit var tvXp:              TextView
    private lateinit var spinnerCefr:       Spinner
    private lateinit var tvCefrDesc:        TextView
    private lateinit var tvCounter:         TextView
    private lateinit var tvQuestion:        TextView
    private lateinit var btnListenQuestion: Button
    private lateinit var btnSpeak:          Button
    private lateinit var btnNext:           Button
    private lateinit var btnPrev:           ImageButton
    private lateinit var btnNextArrow:      ImageButton
    private lateinit var btnTakeExam:       Button
    private lateinit var btnShowTutorial:   TextView
    private lateinit var cardModelAnswer:   CardView
    private lateinit var tvModelAnswerLabel:TextView
    private lateinit var tvModelAnswer:     TextView
    private lateinit var btnListenAnswer:   Button
    private lateinit var btnListenUserSaid: Button
    private lateinit var tvUserSaidInCard:  TextView
    private lateinit var btnShowTranslation:TextView
    private lateinit var tvTranslation:     TextView
    private lateinit var cardResult:        CardView
    private lateinit var tvResult:          TextView
    private lateinit var tvUserSaid:        TextView
    private var btnReminders: TextView? = null
    private var btnStats:     TextView? = null

    // ── Views IA ──────────────────────────────────────────────────────────
    private lateinit var progressAILoad: ProgressBar
    private lateinit var tvAIBadge:      TextView
    private lateinit var btnRefreshAI:   Button
    private lateinit var tvAITip:        TextView
    private lateinit var tvAIFeedback:   TextView

    // ── TTS ────────────────────────────────────────────────────────────────
    private lateinit var tts: TextToSpeech
    private var isTtsReady    = false
    private var pendingAutoPlay: String? = null
    private val localeES = Locale.Builder().setLanguage("es").setRegion("CO").build()
    private val localeEN = Locale.US

    // ── Estado general ─────────────────────────────────────────────────────
    private var selectedLevel      = "Beginner"
    private var currentIndex       = 0
    private var showingTranslation = false
    private var lastRecognized     = ""

    // ── Estado IA ──────────────────────────────────────────────────────────
    private var loadJob:     Job? = null
    private var feedbackJob: Job? = null

    // ── Auto-avance ────────────────────────────────────────────────────────
    private val autoNextHandler = Handler(Looper.getMainLooper())
    private var autoNextRunnable: Runnable? = null

    // ══════════════════════════════════════════════════════════════════════
    //  Sistema de lecciones intercaladas
    // ══════════════════════════════════════════════════════════════════════

    private var masterList: MutableList<AILesson> = mutableListOf()
    private var staticConsumed = 0
    private var nextInterleaveIndex = INTERLEAVE_EVERY
    private var pendingAIBatchAt = -1
    private var aiBatchesGeneratedToday = 0
    private var isInsertingAI = false

    private val fullStaticPool: List<AILesson>
        get() = AILessonService.staticFallback(requireContext(), selectedLevel)

    companion object {
        const val INTERLEAVE_EVERY = 10
        const val AI_BATCH_SIZE    = 5
    }

    // ── Speech recognizer ──────────────────────────────────────────────────
    private val speechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val raw = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!raw.isNullOrEmpty()) {
                val fixed = raw.map { fixCommonSTTErrors(it) }.distinct()
                showSpeechConfirmation(fixed)
            } else {
                showNoSpeechDetected()
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Lifecycle
    // ══════════════════════════════════════════════════════════════════════
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_learning, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindViews(view)
        loadProgress()
        initTts()
        setupSpinner()
        setupListeners()
        inicializarAnimaciones()
        updateXpBar()
        buildMasterList()
        loadQuestion()
        updateExamButton()
        updateBadge()
    }

    override fun onResume()  { super.onResume();  updateXpBar(); updateExamButton() }
    override fun onPause()   { super.onPause();   saveProgress() }
    override fun onDestroy() {
        loadJob?.cancel(); feedbackJob?.cancel()
        autoNextRunnable?.let { autoNextHandler.removeCallbacks(it) }
        if (::tts.isInitialized) tts.shutdown()
        super.onDestroy()
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Construcción inicial de masterList
    // ══════════════════════════════════════════════════════════════════════
    private fun buildMasterList() {
        masterList.clear()
        val pool   = fullStaticPool
        val toLoad = minOf(INTERLEAVE_EVERY, pool.size)
        masterList.addAll(pool.take(toLoad))
        staticConsumed      = toLoad
        nextInterleaveIndex = INTERLEAVE_EVERY
        pendingAIBatchAt    = -1
        isInsertingAI       = false
        if (currentIndex >= masterList.size) currentIndex = 0
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Navegación
    // ══════════════════════════════════════════════════════════════════════
    private fun goNext() {
        if (masterList.isEmpty()) return
        val nextIdx = currentIndex + 1

        if (nextIdx >= nextInterleaveIndex && pendingAIBatchAt != nextInterleaveIndex && !isInsertingAI) {
            currentIndex = nextIdx.coerceAtMost(masterList.size - 1)
            triggerAIInterleave()
            return
        }

        currentIndex = nextIdx
        if (currentIndex >= masterList.size) {
            val pool = fullStaticPool
            if (staticConsumed < pool.size) {
                val next = pool.subList(staticConsumed, minOf(staticConsumed + INTERLEAVE_EVERY, pool.size))
                masterList.addAll(next)
                staticConsumed    += next.size
                nextInterleaveIndex = masterList.size
                pendingAIBatchAt    = -1
            } else {
                currentIndex = masterList.size - 1
                onAllLessonsCompleted()
                return
            }
        }
        loadQuestion()
        saveProgress()
    }

    private fun goPrev() {
        if (masterList.isEmpty()) return
        currentIndex = (currentIndex - 1).coerceAtLeast(0)
        loadQuestion()
        saveProgress()
    }

    private fun currentLesson(): AILesson? = masterList.getOrNull(currentIndex)

    // ══════════════════════════════════════════════════════════════════════
    //  Intercalación contextual de IA
    // ══════════════════════════════════════════════════════════════════════
    private fun triggerAIInterleave() {
        pendingAIBatchAt = nextInterleaveIndex
        isInsertingAI    = true

        val batchStart = (currentIndex - INTERLEAVE_EVERY + 1).coerceAtLeast(0)
        val batch      = masterList.subList(batchStart, currentIndex + 1)
        val (topicEn, topicEs) = TopicDetector.detectTopicWithLabel(batch)

        val remaining    = AILessonService.remainingToday(requireContext(), selectedLevel)
        val isFirstBatch = aiBatchesGeneratedToday == 0

        when {
            remaining <= 0 -> {
                isInsertingAI = false
                appendNextStaticBatch()
                loadQuestion()
            }
            isFirstBatch -> {
                toast("🤖 ¡Completaste $INTERLEAVE_EVERY lecciones de $topicEs! Generando lecciones IA gratis…")
                fetchAndInsertAIBatch(topicEn, topicEs)
            }
            else -> {
                mostrarDialogoBatchIA(topicEs, remaining) {
                    fetchAndInsertAIBatch(topicEn, topicEs)
                }
            }
        }
    }

    private fun mostrarDialogoBatchIA(topicEs: String, remaining: Int, onConfirm: () -> Unit) {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("🎬 ¡Momento especial!")
            .setMessage(
                "¡Completaste 5 lecciones de $topicEs! 🎉\n\n" +
                        "La IA puede generar $AI_BATCH_SIZE lecciones personalizadas " +
                        "sobre $topicEs.\n\n" +
                        "📊 Generaciones restantes hoy: $remaining / 5\n" +
                        "✅ Solo necesitas ver un video corto."
            )
            .setPositiveButton("🎬 Ver video") { _, _ -> lanzarAnuncioParaBatchIA(topicEs, remaining, onConfirm) }
            .setNegativeButton("Continuar sin IA") { _, _ ->
                isInsertingAI = false
                appendNextStaticBatch()
                loadQuestion()
            }
            .show()
    }

    private fun lanzarAnuncioParaBatchIA(topicEs: String, remaining: Int, onConfirm: () -> Unit) {
        if (!AdManager.isAdReady()) {
            toast("⏳ Video no disponible. Continuando con lecciones estáticas.")
            AdManager.loadAd(requireContext())
            isInsertingAI = false
            appendNextStaticBatch()
            loadQuestion()
            return
        }
        AdManager.showRewardedAd(
            activity    = requireActivity(),
            onRewarded  = {
                toast("✨ ¡Video completado! Generando $AI_BATCH_SIZE lecciones de $topicEs… ($remaining restantes)")
                onConfirm()
            },
            onDismissed = {
                toast("❌ Video no completado. Continuando con lecciones estáticas.")
                isInsertingAI = false
                appendNextStaticBatch()
                loadQuestion()
            },
            onFailed = {
                toast("⏳ Video no disponible. Continuando.")
                AdManager.loadAd(requireContext())
                isInsertingAI = false
                appendNextStaticBatch()
                loadQuestion()
            }
        )
    }

    private fun fetchAndInsertAIBatch(topicEn: String, topicEs: String) {
        loadJob?.cancel()
        setAILoading(true)

        loadJob = viewLifecycleOwner.lifecycleScope.launch {
            val result = AILessonService.getLessonsByTopic(
                context      = requireContext(),
                cefrLevel    = selectedLevel,
                topicHint    = topicEn,
                batchSize    = AI_BATCH_SIZE,
                forceRefresh = true
            )

            if (!isAdded) return@launch
            setAILoading(false)

            val newLessons: List<AILesson> = when (result) {
                is AIResult.Success  -> result.data.take(AI_BATCH_SIZE)
                is AIResult.Fallback -> result.data.take(AI_BATCH_SIZE)
                else                 -> emptyList()
            }

            if (newLessons.isNotEmpty()) {
                val insertAt = (currentIndex + 1).coerceAtMost(masterList.size)
                masterList.addAll(insertAt, newLessons)
                aiBatchesGeneratedToday++
                nextInterleaveIndex = insertAt + newLessons.size + INTERLEAVE_EVERY
                pendingAIBatchAt    = -1
                toast("✨ +${newLessons.size} lecciones de IA sobre $topicEs intercaladas!")
                appendNextStaticBatch()
            } else {
                toast("ℹ️ No se pudieron generar lecciones IA. Continuando.")
                appendNextStaticBatch()
            }

            isInsertingAI = false
            updateBadge()
            loadQuestion()
            saveProgress()
        }
    }

    private fun appendNextStaticBatch() {
        val pool = fullStaticPool
        if (staticConsumed >= pool.size) return
        val next = pool.subList(staticConsumed, minOf(staticConsumed + INTERLEAVE_EVERY, pool.size))
        masterList.addAll(next)
        staticConsumed += next.size
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Completó todas las lecciones del nivel
    // ══════════════════════════════════════════════════════════════════════
    private fun onAllLessonsCompleted() {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("🎉 ¡Nivel completado!")
            .setMessage(
                "¡Completaste todas las lecciones de $selectedLevel!\n\n" +
                        "📚 Lecciones totales: ${masterList.size}\n" +
                        "🤖 Lecciones IA: ${masterList.count { it.isAIGenerated }}\n\n" +
                        "¿Listo para tomar el examen y avanzar al siguiente nivel?"
            )
            .setPositiveButton("📝 Ir al examen") { _, _ -> manejarBotonExamen() }
            .setNegativeButton("Repasar lecciones") { _, _ ->
                currentIndex = 0
                masterList.shuffle()
                loadQuestion()
                toast("🔄 Repasando lecciones de $selectedLevel")
            }
            .show()
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Botón 🔄 manual
    // ══════════════════════════════════════════════════════════════════════
    private fun handleRefreshButton() {
        val remaining = AILessonService.remainingToday(requireContext(), selectedLevel)
        val used      = AILessonService.getUsedToday(requireContext(), selectedLevel)

        when {
            remaining <= 0 ->
                toast("🚫 Límite de lecciones IA para $selectedLevel hoy. ¡Vuelve mañana!")
            used == 0 -> {
                val (topicEn, topicEs) = detectCurrentTopic()
                toast("🤖 Generando lecciones de IA sobre $topicEs…")
                fetchAndInsertAIBatch(topicEn, topicEs)
            }
            else -> {
                val (_, topicEs) = detectCurrentTopic()
                mostrarDialogoBatchIA(topicEs, remaining) {
                    val (topicEn2, _) = detectCurrentTopic()
                    fetchAndInsertAIBatch(topicEn2, topicEs)
                }
            }
        }
    }

    private fun detectCurrentTopic(): Pair<String, String> {
        val start = (currentIndex - INTERLEAVE_EVERY + 1).coerceAtLeast(0)
        val batch = masterList.subList(start, (currentIndex + 1).coerceAtMost(masterList.size))
        return TopicDetector.detectTopicWithLabel(batch)
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Feedback IA
    // ══════════════════════════════════════════════════════════════════════
    private fun fetchAIFeedback(userSaid: String, wasCorrect: Boolean = false) {
        val lesson = currentLesson() ?: return
        feedbackJob?.cancel()
        tvAIFeedback.text       = "⏳ Analizando tu respuesta…"
        tvAIFeedback.visibility = View.VISIBLE
        feedbackJob = viewLifecycleOwner.lifecycleScope.launch {
            val fb = AILessonService.getFeedback(
                context     = requireContext(),
                cefrLevel   = selectedLevel,
                modelAnswer = lesson.modelAnswer,
                userSaid    = userSaid
            )
            if (!isAdded) return@launch
            tvAIFeedback.text = "🤖 $fb"

            // ── Auto-avance: solo si fue correcta, 3 s DESPUÉS del feedback ──
            if (wasCorrect) {
                tvAIFeedback.append("\n\n⏭ Siguiente pregunta en 10 s…")
                autoNextRunnable?.let { autoNextHandler.removeCallbacks(it) }
                autoNextRunnable = Runnable { if (isAdded) goNext() }.also {
                    autoNextHandler.postDelayed(it, 10000L)
                }
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  UI helpers
    // ══════════════════════════════════════════════════════════════════════
    private fun setAILoading(loading: Boolean) {
        if (!isAdded) return
        progressAILoad.visibility = if (loading) View.VISIBLE else View.GONE
        btnRefreshAI.isEnabled    = !loading
    }

    private fun updateBadge() {
        if (!isAdded) return
        val remaining  = AILessonService.remainingToday(requireContext(), selectedLevel)
        val isAILesson = currentLesson()?.isAIGenerated == true
        val nextIn     = (nextInterleaveIndex - currentIndex).coerceAtLeast(0)

        tvAIBadge.visibility = View.VISIBLE
        tvAIBadge.text = when {
            isAILesson -> {
                val (_, topicEs) = detectCurrentTopic()
                "🤖 Lección IA · Tema: $topicEs · $remaining gen. restantes hoy"
            }
            nextIn <= 0 -> "⏳ Generando lecciones IA…"
            else -> "📚 Lección ${currentIndex + 1}/${masterList.size} · IA en $nextIn lecciones · $remaining gen. disponibles"
        }
        updateRefreshButton(needsAd = AILessonService.getUsedToday(requireContext(), selectedLevel) >= 1 && remaining > 0)
    }

    private fun updateRefreshButton(needsAd: Boolean) {
        if (!isAdded) return
        val remaining = AILessonService.remainingToday(requireContext(), selectedLevel)
        btnRefreshAI.text = when {
            remaining <= 0 -> "⏰ Límite alcanzado para $selectedLevel"
            needsAd        -> "🎬 Ver video → +$AI_BATCH_SIZE lecciones IA del tema actual"
            else           -> "🔄 +$AI_BATCH_SIZE lecciones IA del tema actual (gratis)"
        }
        btnRefreshAI.isEnabled = remaining > 0 && !isInsertingAI
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Bind views
    // ══════════════════════════════════════════════════════════════════════
    private fun bindViews(v: View) {
        tvLevel             = v.findViewById(R.id.tvLearnLevel)
        progressBar         = v.findViewById(R.id.progressLearn)
        tvXp                = v.findViewById(R.id.tvXpLearn)
        spinnerCefr         = v.findViewById(R.id.spinnerCefr)
        tvCefrDesc          = v.findViewById(R.id.tvCefrDesc)
        tvCounter           = v.findViewById(R.id.tvLearnCounter)
        tvQuestion          = v.findViewById(R.id.tvLearnQuestion)
        btnListenQuestion   = v.findViewById(R.id.btnLearnListenQuestion)
        btnSpeak            = v.findViewById(R.id.btnLearnSpeak)
        btnNext             = v.findViewById(R.id.btnLearnNext)
        btnPrev             = v.findViewById(R.id.btnLearnPrev)
        btnNextArrow        = v.findViewById(R.id.btnLearnNextArrow)
        cardModelAnswer     = v.findViewById(R.id.cardModelAnswer)
        tvModelAnswerLabel  = v.findViewById(R.id.tvModelAnswerLabel)
        tvModelAnswer       = v.findViewById(R.id.tvModelAnswer)
        btnListenAnswer     = v.findViewById(R.id.btnListenAnswer)
        btnListenUserSaid   = v.findViewById(R.id.btnListenUserSaid)
        tvUserSaidInCard    = v.findViewById(R.id.tvUserSaidInCard)
        btnShowTranslation  = v.findViewById(R.id.btnLearnShowTranslation)
        tvTranslation       = v.findViewById(R.id.tvLearnTranslation)
        cardResult          = v.findViewById(R.id.cardLearnResult)
        tvResult            = v.findViewById(R.id.tvLearnResult)
        tvUserSaid          = v.findViewById(R.id.tvLearnSimilarity)
        btnTakeExam         = v.findViewById(R.id.btnLearnTakeExam)
        btnShowTutorial     = v.findViewById(R.id.btnShowTutorial)
        progressAILoad      = v.findViewById(R.id.progressAILoad)
        tvAIBadge           = v.findViewById(R.id.tvAIBadge)
        btnRefreshAI        = v.findViewById(R.id.btnRefreshAI)
        tvAITip             = v.findViewById(R.id.tvAITip)
        tvAIFeedback        = v.findViewById(R.id.tvAIFeedback)
        btnReminders        = v.findViewById(R.id.btnReminders)
        btnStats            = v.findViewById(R.id.btnStats)
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Listeners
    // ══════════════════════════════════════════════════════════════════════
    private fun setupListeners() {
        btnListenQuestion.setOnClickListener {
            AnimationHelper.onClickAnimation(btnListenQuestion, requireContext())
            currentLesson()?.let { speakBilingual(it.question) }
        }
        btnSpeak.setOnClickListener {
            AnimationHelper.onClickAnimation(btnSpeak, requireContext())
            launchRecognizer()
        }
        btnListenAnswer.setOnClickListener {
            AnimationHelper.onClickAnimation(btnListenAnswer, requireContext())
            currentLesson()?.let { speak(it.modelAnswer) }
        }
        btnListenUserSaid.setOnClickListener {
            AnimationHelper.onClickAnimation(btnListenUserSaid, requireContext())
            if (lastRecognized.isNotBlank()) speak(lastRecognized)
        }
        btnShowTranslation.setOnClickListener {
            AnimationHelper.onClickAnimation(btnShowTranslation, requireContext())
            showingTranslation = !showingTranslation
            tvTranslation.visibility = if (showingTranslation) View.VISIBLE else View.GONE
            btnShowTranslation.text  = if (showingTranslation) "🙈  Ocultar traducción" else "👁  Ver traducción"
        }
        btnNext.setOnClickListener      { AnimationHelper.onClickAnimation(btnNext, requireContext()); goNext() }
        btnNextArrow.setOnClickListener { AnimationHelper.onClickAnimation(btnNextArrow, requireContext()); goNext() }
        btnPrev.setOnClickListener      { AnimationHelper.onClickAnimation(btnPrev, requireContext()); goPrev() }
        btnTakeExam.setOnClickListener  { AnimationHelper.onClickAnimation(btnTakeExam, requireContext()); manejarBotonExamen() }
        btnShowTutorial.setOnClickListener {
            AnimationHelper.onClickAnimation(btnShowTutorial, requireContext())
            launchTutorial()
        }
        btnRefreshAI.setOnClickListener {
            AnimationHelper.onClickAnimation(btnRefreshAI, requireContext())
            handleRefreshButton()
        }
        btnReminders?.setOnClickListener {
            AnimationHelper.onClickAnimation(it, requireContext())
            (activity as? MainActivity)?.openReminderSettings()
        }
        btnStats?.setOnClickListener {
            AnimationHelper.onClickAnimation(it, requireContext())
            (activity as? MainActivity)?.openStatistics()
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Cargar pregunta
    // ══════════════════════════════════════════════════════════════════════
    private fun loadQuestion() {
        autoNextRunnable?.let { autoNextHandler.removeCallbacks(it) }
        autoNextRunnable = null
        showingTranslation = false
        lastRecognized     = ""
        val lesson = currentLesson() ?: run { tvQuestion.text = "Cargando lecciones…"; return }
        val total  = masterList.size.coerceAtLeast(1)

        tvCounter.text  = "${currentIndex + 1} / $total"
        tvQuestion.text = lesson.question

        if (lesson.tip.isNotBlank() && lesson.isAIGenerated) {
            tvAITip.text       = "💡 ${lesson.tip}"
            tvAITip.visibility = View.VISIBLE
        } else {
            tvAITip.visibility = View.GONE
        }

        cardModelAnswer.visibility   = View.GONE
        tvModelAnswer.text           = ""
        tvUserSaidInCard.text        = ""
        tvUserSaidInCard.visibility  = View.GONE
        btnListenUserSaid.visibility = View.GONE
        tvTranslation.visibility     = View.GONE
        btnShowTranslation.text      = "👁  Ver traducción"
        tvModelAnswerLabel.text      = "Respuesta modelo"
        cardResult.visibility        = View.GONE
        tvResult.text                = ""
        tvUserSaid.text              = ""
        tvAIFeedback.visibility      = View.GONE
        tvAIFeedback.text            = ""

        updateBadge()
        updateExamButton()

        if (isTtsReady) speakBilingual(lesson.question) else pendingAutoPlay = lesson.question
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Confirmación antes de procesar la respuesta oral
    // ══════════════════════════════════════════════════════════════════════
    private fun showSpeechConfirmation(alternatives: List<String>) {
        val best = alternatives.firstOrNull() ?: return

        if (alternatives.size == 1) {
            android.app.AlertDialog.Builder(requireContext())
                .setTitle("🎤 ¿Dijiste esto?")
                .setMessage("\"$best\"")
                .setPositiveButton("✅ Sí, enviar") { _, _ -> processAnswer(best) }
                .setNegativeButton("🔄 Repetir")    { _, _ -> launchRecognizer() }
                .setNeutralButton("❌ Cancelar", null)
                .setCancelable(false)
                .show()
            return
        }

        val items = alternatives.toTypedArray()
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("🎤 ¿Cuál se acerca más a lo que dijiste?")
            .setItems(items) { _, which -> processAnswer(alternatives[which]) }
            .setNeutralButton("🔄 Repetir") { _, _ -> launchRecognizer() }
            .setNegativeButton("❌ Cancelar", null)
            .setCancelable(false)
            .show()
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Corrector fonético STT
    // ══════════════════════════════════════════════════════════════════════
    private fun fixCommonSTTErrors(raw: String): String {
        var s = raw.trim()
        val fixes = listOf(
            Regex("\biron\b",          RegexOption.IGNORE_CASE) to "I am",
            Regex("\bi'm\b",           RegexOption.IGNORE_CASE) to "I am",
            Regex("\baim\b",           RegexOption.IGNORE_CASE) to "I am",
            Regex("\bI and\b",         RegexOption.IGNORE_CASE) to "I am",
            Regex("\bI Ann\b",         RegexOption.IGNORE_CASE) to "I am",
            Regex("\bI em\b",          RegexOption.IGNORE_CASE) to "I am",
            Regex("\beye\b",           RegexOption.IGNORE_CASE) to "I",
            Regex("\baye\b",           RegexOption.IGNORE_CASE) to "I",
            Regex("\bhe's\b",          RegexOption.IGNORE_CASE) to "he is",
            Regex("\bshe's\b",         RegexOption.IGNORE_CASE) to "she is",
            Regex("\bthey're\b",       RegexOption.IGNORE_CASE) to "they are",
            Regex("\bwe're\b",         RegexOption.IGNORE_CASE) to "we are",
            Regex("\byou're\b",        RegexOption.IGNORE_CASE) to "you are",
            Regex("\bit's\b",          RegexOption.IGNORE_CASE) to "it is",
            Regex("\bthere's\b",       RegexOption.IGNORE_CASE) to "there is",
            Regex("\bmy name it\b",    RegexOption.IGNORE_CASE) to "my name is",
            Regex("\bmy names\b",      RegexOption.IGNORE_CASE) to "my name is",
            Regex("\byears hold\b",    RegexOption.IGNORE_CASE) to "years old",
            Regex("\bI come from\b",   RegexOption.IGNORE_CASE) to "I am from",
            Regex("\bfine thanks\b",   RegexOption.IGNORE_CASE) to "fine, thank you",
            Regex("\bthanks you\b",    RegexOption.IGNORE_CASE) to "thank you",
            Regex("\byour welcome\b",  RegexOption.IGNORE_CASE) to "you're welcome",
            Regex("\bhelo\b",          RegexOption.IGNORE_CASE) to "hello",
            Regex("\bhellow\b",        RegexOption.IGNORE_CASE) to "hello",
            Regex("\bgood mornin\b",   RegexOption.IGNORE_CASE) to "good morning",
            Regex("\bto\b(?=\\s+years|\\s+old)", RegexOption.IGNORE_CASE) to "two",
            Regex("\btoo\b(?=\\s+years|\\s+old)", RegexOption.IGNORE_CASE) to "two",
            Regex("\bt shirt\b",       RegexOption.IGNORE_CASE) to "t-shirt",
            Regex("\btea shirt\b",     RegexOption.IGNORE_CASE) to "t-shirt",
            Regex("\bblew\b",          RegexOption.IGNORE_CASE) to "blue",
            Regex("\bpurpel\b",        RegexOption.IGNORE_CASE) to "purple",
            Regex("\bskool\b",         RegexOption.IGNORE_CASE) to "school",
            Regex("\bliberry\b",       RegexOption.IGNORE_CASE) to "library",
            Regex("\bswiming\b",       RegexOption.IGNORE_CASE) to "swimming",
            Regex("\bruning\b",        RegexOption.IGNORE_CASE) to "running",
            Regex("\bwalkin\b",        RegexOption.IGNORE_CASE) to "walking"
        )
        for ((pattern, replacement) in fixes) s = pattern.replace(s, replacement)
        return s
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Procesar respuesta oral
    // ══════════════════════════════════════════════════════════════════════
    private fun processAnswer(recognized: String) {
        val lesson = currentLesson() ?: return
        lastRecognized = recognized
        val score             = SpeechUtils.similarity(recognized, lesson.modelAnswer)
        val (xpGained, label) = SpeechUtils.scoreToReward(score)

        cardResult.visibility        = View.VISIBLE
        tvResult.text                = label
        tvUserSaid.text              = "Dijiste: \"$recognized\""
        cardModelAnswer.visibility   = View.VISIBLE
        tvModelAnswer.text           = lesson.modelAnswer
        tvTranslation.text           = lesson.translation
        tvModelAnswerLabel.text      = "Respuesta modelo  ·  toca 🔊 para escucharla"
        tvUserSaidInCard.text        = "Lo que dijiste: \"$recognized\""
        tvUserSaidInCard.visibility  = View.VISIBLE
        btnListenUserSaid.visibility = View.VISIBLE

        if (xpGained > 0) {
            AnimationHelper.writingCheckAnimation(cardResult)
            val (_, newLevel, leveledUp) = (activity as MainActivity).addXP(xpGained)
            updateXpBar()
            if (leveledUp) toast("🎉 ¡Subiste de nivel! ${MainActivity.LEVEL_NAMES[newLevel]}")
            else           toast("+$xpGained XP")
        } else {
            AnimationHelper.writingErrorAnimation(cardResult)
        }
        fetchAIFeedback(recognized, wasCorrect = xpGained > 0)
    }

    private fun showNoSpeechDetected() {
        cardResult.visibility = View.VISIBLE
        tvResult.text         = "🎤 ¡No te escuché!"
        tvUserSaid.text       = "Habla claro e intenta de nuevo. ¡Toca el micrófono! 🎙️"
        AnimationHelper.shake(cardResult, 500)
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Spinner CEFR
    // ══════════════════════════════════════════════════════════════════════
    private fun setupSpinner() {
        val adapter = ArrayAdapter(requireContext(), R.layout.spinner_item_white, SPOKEN_CEFR_LEVELS)
        adapter.setDropDownViewResource(R.layout.spinner_item_white)
        spinnerCefr.adapter = adapter
        val savedIndex = SPOKEN_CEFR_LEVELS.indexOf(selectedLevel)
        if (savedIndex >= 0) spinnerCefr.setSelection(savedIndex, false)
        tvCefrDesc.text = SPOKEN_CEFR_DESCRIPTIONS[selectedLevel] ?: ""

        spinnerCefr.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                val chosen = SPOKEN_CEFR_LEVELS[pos]
                if (chosen == selectedLevel) return
                if (!LevelExamFragment.isUnlocked(this@LearningFragment, chosen)) {
                    spinnerCefr.setSelection(SPOKEN_CEFR_LEVELS.indexOf(selectedLevel).coerceAtLeast(0), false)
                    toast("🔒 ¡Primero pasa el examen del nivel anterior!")
                    return
                }
                selectedLevel           = chosen
                tvCefrDesc.text         = SPOKEN_CEFR_DESCRIPTIONS[selectedLevel] ?: ""
                currentIndex            = 0
                aiBatchesGeneratedToday = 0
                buildMasterList()
                loadQuestion()
                updateExamButton()
                updateBadge()
                saveProgress()
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  TTS
    // ══════════════════════════════════════════════════════════════════════
    private fun initTts() {
        tts = TextToSpeech(requireContext()) { status ->
            isTtsReady = status == TextToSpeech.SUCCESS
            if (isTtsReady) {
                tts.setLanguage(localeEN)
                pendingAutoPlay?.let { speakBilingual(it); pendingAutoPlay = null }
            }
        }
    }

    private fun cleanForTts(raw: String) = raw
        .replace(Regex("[^\\x00-\\xFF]"), "")
        .replace(Regex("(?i)(APRENDE|PRACTICA|PREGUNTA REPASO|PREGUNTA|GRAN REPASO FINAL|REPASO\\s\\w+|REPASO)\\s*:\\s*"), "")
        .replace(Regex("[→•·]"), "").replace(Regex("\\[.*?]"), "")
        .replace(Regex("[¡¿!?]"), "").replace(Regex("[.,](?=\\s|\$)"), "")
        .replace(Regex("\\s{2,}"), " ").trim()

    private fun speakBilingual(raw: String) {
        if (!isTtsReady) return
        val cleaned = cleanForTts(raw)
        if (cleaned.isEmpty()) return
        tts.setLanguage(detectLocale(cleaned))
        tts.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, "tts")
    }

    private fun speak(text: String) {
        if (!isTtsReady) return
        val cleaned = cleanForTts(text.split(Regex("[!./,]+")).firstOrNull()?.trim() ?: text)
        if (cleaned.isEmpty()) return
        tts.setLanguage(localeEN)
        tts.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, "tts")
    }

    private fun detectLocale(text: String): Locale {
        val lower   = text.lowercase()
        val esScore = listOf("á","é","í","ó","ú","ñ"," el "," la "," en "," de "," es "," que ").count { lower.contains(it) }
        val enScore = listOf(" the "," is "," are "," you "," my "," i "," we "," do ").count { lower.contains(it) }
        return if (esScore >= enScore) localeES else localeEN
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Recognizer
    // ══════════════════════════════════════════════════════════════════════
    private fun launchRecognizer() {
        val isBeginner = selectedLevel == "Beginner"
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1500L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 1500L)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            putExtra(RecognizerIntent.EXTRA_PROMPT,
                if (isBeginner) "¡Di la palabra o frase en inglés! 🎤" else "Responde en inglés…")
        }
        try { speechLauncher.launch(intent) }
        catch (e: Exception) { toast("Micrófono no disponible") }
    }

    private fun inicializarAnimaciones() {
        AnimationHelper.slideInLeft(tvLevel, requireContext())
        AnimationHelper.slideInRight(progressBar, requireContext())
        AnimationHelper.zoomIn(tvQuestion, requireContext())
        AnimationHelper.zoomIn(btnSpeak, requireContext())
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Progress
    // ══════════════════════════════════════════════════════════════════════
    private fun saveProgress() {
        requireContext().getSharedPreferences("learning_progress", android.content.Context.MODE_PRIVATE)
            .edit()
            .putString("selected_level", selectedLevel)
            .putInt("current_index", currentIndex)
            .putInt("static_consumed_$selectedLevel", staticConsumed)
            .putInt("next_interleave_$selectedLevel", nextInterleaveIndex)
            .putInt("ai_batches_today_$selectedLevel", aiBatchesGeneratedToday)
            .apply()
    }

    private fun loadProgress() {
        val p = requireContext().getSharedPreferences("learning_progress", android.content.Context.MODE_PRIVATE)
        selectedLevel           = p.getString("selected_level", "Beginner") ?: "Beginner"
        currentIndex            = p.getInt("current_index", 0)
        staticConsumed          = p.getInt("static_consumed_$selectedLevel", 0)
        nextInterleaveIndex     = p.getInt("next_interleave_$selectedLevel", INTERLEAVE_EVERY)
        aiBatchesGeneratedToday = p.getInt("ai_batches_today_$selectedLevel", 0)
    }

    private fun updateXpBar() {
        val main = activity as? MainActivity ?: return
        tvLevel.text         = MainActivity.LEVEL_NAMES[main.getLevelIndex()]
        progressBar.progress = main.getXP()
        tvXp.text            = "${main.getXP()} / 100 XP"
    }

    private fun toast(msg: String) {
        if (isAdded) Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
    }

    // ══════════════════════════════════════════════════════════════════════
    //  Examen — sin restricción de intentos
    // ══════════════════════════════════════════════════════════════════════
    private fun updateExamButton() {
        val nextIndex = LevelExamFragment.LEVEL_ORDER.indexOf(selectedLevel) + 1
        val nextLevel = LevelExamFragment.LEVEL_ORDER.getOrNull(nextIndex)

        if (nextLevel == null || LevelExamFragment.isUnlocked(this, nextLevel)) {
            btnTakeExam.visibility = View.GONE
            return
        }

        btnTakeExam.visibility = View.VISIBLE
        btnTakeExam.text = "📝 Tomar examen → $nextLevel"
    }

    private fun manejarBotonExamen() {
        lanzarFragmentoExamen()
    }

    private fun lanzarFragmentoExamen() {
        val examFragment = LevelExamFragment.newInstance(selectedLevel)
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, examFragment)
            .addToBackStack("exam_$selectedLevel")
            .commit()
        parentFragmentManager.setFragmentResultListener("exam_passed", viewLifecycleOwner) { _, bundle ->
            val nextLevel = bundle.getString("next_level") ?: return@setFragmentResultListener
            if (nextLevel.isNotEmpty()) {
                val idx = SPOKEN_CEFR_LEVELS.indexOf(nextLevel)
                if (idx >= 0) {
                    // ── Cambio automático de nivel ───────────────────────────
                    selectedLevel           = nextLevel
                    tvCefrDesc.text         = SPOKEN_CEFR_DESCRIPTIONS[selectedLevel] ?: ""
                    currentIndex            = 0
                    aiBatchesGeneratedToday = 0
                    spinnerCefr.setSelection(idx, false)
                    buildMasterList()
                    loadQuestion()
                    updateBadge()
                    saveProgress()
                    toast("🎉 ¡Nivel desbloqueado! Ahora estás en $nextLevel")
                }
            }
            updateExamButton()
        }
    }

    private fun launchTutorial() {
        TutorialManager.reset(requireContext())
        startActivity(android.content.Intent(requireContext(), OnboardingActivity::class.java))
    }
}