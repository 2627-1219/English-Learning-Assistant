package com.sanlitech.miprimerapp

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.flexbox.FlexboxLayout
import java.util.Locale

class WritingFragment : Fragment() {

    // ── Vistas ────────────────────────────────────────────────
    private lateinit var tvWritingMode:        TextView
    private lateinit var tvWritingLevel:        TextView
    private lateinit var tvWritingCounter:      TextView
    private lateinit var tvWritingInstruction:  TextView
    private lateinit var tvWritingPhrase:       TextView
    private lateinit var tvWritingTranslation:  TextView
    private lateinit var tvWritingFeedback:     TextView
    private lateinit var btnModeFill:           TextView
    private lateinit var btnModeOrder:          TextView
    private lateinit var btnWritingShowTrans:   Button
    private lateinit var btnFillPlay:           Button
    private lateinit var tvFillPlayHint:        TextView
    private lateinit var btnFillCheck:          Button
    private lateinit var btnOrderClear:         Button
    private lateinit var btnOrderCheck:         Button
    private lateinit var btnWritingNext:        Button
    private lateinit var etFillAnswer:          EditText
    private lateinit var layoutFillBlank:       LinearLayout
    private lateinit var layoutWordOrder:       LinearLayout
    private lateinit var containerBuilt:        LinearLayout
    private lateinit var containerScrambled:    FlexboxLayout
    private lateinit var containerLevelTabs:    LinearLayout
    private lateinit var btnWritingPrev:        ImageButton
    private lateinit var btnWritingNextArrow:   ImageButton

    // ── Estado ────────────────────────────────────────────────
    private val levels = listOf("A1", "A2", "B1", "B2", "C1")
    private val levelButtons = mutableMapOf<String, TextView>()

    private enum class Mode { FILL, ORDER }
    private var currentMode  = Mode.FILL
    private var previousMode: Mode? = null
    private var currentIndex = 0
    private var cefrFilter   = "A1"
    private val builtWords   = mutableListOf<String>()
    private var fillPlayCount = 0

    private var shuffledFill:  List<LearningPhrase> = emptyList()
    private var shuffledOrder: List<LearningPhrase> = emptyList()

    // ── TTS ───────────────────────────────────────────────────
    private lateinit var tts: TextToSpeech
    private var ttsReady = false

    // ── Datos filtrados ───────────────────────────────────────
    private val filteredPhrases: List<LearningPhrase>
        get() = if (currentMode == Mode.FILL) shuffledFill else shuffledOrder

    private val currentPhrase: LearningPhrase?
        get() = filteredPhrases.getOrNull(currentIndex % filteredPhrases.size.coerceAtLeast(1))

    private fun reshuffleLists() {
        val base = LEARNING_PHRASES.filter { it.cefrLevel == cefrFilter }
        shuffledFill  = base.shuffled()
        shuffledOrder = base.shuffled()
    }

    // ── Lifecycle ─────────────────────────────────────────────
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_writing, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindViews(view)
        buildLevelTabs()

        // ✅ RECUPERAR PROGRESO GUARDADO
        loadProgress()

        initTts()
        setupModeButtons()
        setupFillMode()
        setupOrderMode()
        setupNavArrows()
        reshuffleLists()
        loadCard()
    }

    override fun onPause() {
        super.onPause()
        // ✅ GUARDAR PROGRESO AL SALIR
        saveProgress()
    }

    override fun onDestroy() {
        if (::tts.isInitialized) tts.shutdown()
        super.onDestroy()
    }

    // ══════════════════════════════════════════════════════════════════════
    //  ✅ PERSISTENCIA DE PROGRESO
    // ══════════════════════════════════════════════════════════════════════
    private fun saveProgress() {
        val prefs = requireContext().getSharedPreferences("writing_progress_state", android.content.Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString("current_mode", currentMode.name)
            putString("cefr_filter", cefrFilter)
            putInt("current_index", currentIndex)
            apply()
        }
    }

    private fun loadProgress() {
        val prefs = requireContext().getSharedPreferences("writing_progress_state", android.content.Context.MODE_PRIVATE)
        val modeName = prefs.getString("current_mode", Mode.FILL.name) ?: Mode.FILL.name
        currentMode = Mode.valueOf(modeName)
        cefrFilter = prefs.getString("cefr_filter", "A1") ?: "A1"
        currentIndex = prefs.getInt("current_index", 0)
    }

    // ── Bind ──────────────────────────────────────────────────
    private fun bindViews(v: View) {
        tvWritingMode        = v.findViewById(R.id.tvWritingMode)
        tvWritingLevel       = v.findViewById(R.id.tvWritingLevel)
        tvWritingCounter     = v.findViewById(R.id.tvWritingCounter)
        tvWritingInstruction = v.findViewById(R.id.tvWritingInstruction)
        tvWritingPhrase      = v.findViewById(R.id.tvWritingPhrase)
        tvWritingTranslation = v.findViewById(R.id.tvWritingTranslation)
        tvWritingFeedback    = v.findViewById(R.id.tvWritingFeedback)
        btnModeFill          = v.findViewById(R.id.btnModeFill)
        btnModeOrder         = v.findViewById(R.id.btnModeOrder)
        btnWritingShowTrans  = v.findViewById(R.id.btnWritingShowTrans)
        btnFillPlay          = v.findViewById(R.id.btnFillPlay)
        tvFillPlayHint       = v.findViewById(R.id.tvFillPlayHint)
        btnFillCheck         = v.findViewById(R.id.btnFillCheck)
        btnOrderClear        = v.findViewById(R.id.btnOrderClear)
        btnOrderCheck        = v.findViewById(R.id.btnOrderCheck)
        btnWritingNext       = v.findViewById(R.id.btnWritingNext)
        etFillAnswer         = v.findViewById(R.id.etFillAnswer)
        layoutFillBlank      = v.findViewById(R.id.layoutFillBlank)
        layoutWordOrder      = v.findViewById(R.id.layoutWordOrder)
        containerBuilt       = v.findViewById(R.id.containerBuilt)
        containerScrambled   = v.findViewById(R.id.containerScrambled)
        containerLevelTabs   = v.findViewById(R.id.containerLevelTabs)
        btnWritingPrev       = v.findViewById(R.id.btnWritingPrev)
        btnWritingNextArrow  = v.findViewById(R.id.btnWritingNextArrow)
    }

    // ── TTS ───────────────────────────────────────────────────
    private fun initTts() {
        tts = TextToSpeech(requireContext()) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.US)
                ttsReady = true
            }
        }
    }

    private fun speak(text: String) {
        if (ttsReady) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "wr")
    }

    // ── Level tabs ────────────────────────────────────────────
    private fun buildLevelTabs() {
        containerLevelTabs.removeAllViews()
        levels.forEach { level ->
            val btn = TextView(requireContext()).apply {
                textSize = 12f
                gravity  = android.view.Gravity.CENTER
                setPadding(20, 8, 20, 8)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    .also { it.setMargins(3, 0, 3, 0) }

                val unlocked = isLevelUnlocked(level)
                text = if (unlocked) level else "🔒"
                setOnClickListener {
                    if (isLevelUnlocked(level)) {
                        selectLevel(level)
                    } else {
                        val prevLevel = levels[levels.indexOf(level) - 1]
                        if (AdProgressManager.areBothWritingModesCompleted(requireContext(), prevLevel)) {
                            mostrarDialogoDesbloqueoConVideo(level, prevLevel)
                        } else {
                            Toast.makeText(
                                requireContext(),
                                "Completa Listen & Write y Word Order de $prevLevel primero",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            }
            levelButtons[level] = btn
            containerLevelTabs.addView(btn)
        }
        applyLevelTabVisuals()
    }

    // ── Desbloqueo de nivel con video ─────────────────────────
    private fun mostrarDialogoDesbloqueoConVideo(levelToUnlock: String, completedLevel: String) {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("🔓 Desbloquear $levelToUnlock")
            .setMessage(
                "¡Completaste Listen & Write y Word Order de $completedLevel!\n\n" +
                        "📺 Mira un video corto para desbloquear el nivel $levelToUnlock."
            )
            .setPositiveButton("Ver video") { _, _ ->
                if (AdManager.isRewardedReady()) {
                    AdManager.showRewardedAd(
                        activity = requireActivity(),
                        onRewarded = {
                            AdProgressManager.markWritingLevelUnlockedByAd(requireContext(), levelToUnlock)
                            unlockWritingLevel(levelToUnlock)
                            Toast.makeText(requireContext(), "🎉 ¡Nivel $levelToUnlock desbloqueado!", Toast.LENGTH_LONG).show()
                            selectLevel(levelToUnlock)
                        },
                        onDismissed = {
                            Toast.makeText(requireContext(), "Debes ver el video completo", Toast.LENGTH_SHORT).show()
                        },
                        onFailed = {
                            Toast.makeText(requireContext(), "Video no disponible ahora", Toast.LENGTH_SHORT).show()
                        }
                    )
                } else {
                    Toast.makeText(requireContext(), "⏳ Video no disponible, intenta luego", Toast.LENGTH_SHORT).show()
                    AdManager.loadRewarded(requireContext())
                }
            }
            .setNegativeButton("Ahora no", null)
            .show()
    }

    private fun unlockWritingLevel(level: String) {
        val prefs = requireContext().getSharedPreferences("writing_unlocked", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("unlocked_$level", true).apply()
        buildLevelTabs()
    }

    private fun selectLevel(level: String) {
        cefrFilter   = level
        currentIndex = 0
        previousMode = null
        reshuffleLists()
        applyLevelTabVisuals()
        loadCard()
        // ✅ GUARDAR CAMBIO
        saveProgress()
    }

    private fun applyLevelTabVisuals() {
        levels.forEach { level ->
            val btn      = levelButtons[level] ?: return@forEach
            val unlocked = isLevelUnlocked(level)
            val active   = level == cefrFilter && unlocked

            if (active) {
                btn.setBackgroundResource(R.drawable.bg_tab_active)
                btn.setTextColor(resources.getColor(R.color.bg_dark, null))
                btn.setTypeface(null, android.graphics.Typeface.BOLD)
            } else if (unlocked) {
                btn.setBackgroundResource(R.drawable.bg_tab_inactive)
                btn.setTextColor(resources.getColor(R.color.text_muted, null))
                btn.setTypeface(null, android.graphics.Typeface.NORMAL)
            } else {
                btn.setBackgroundResource(R.drawable.bg_tab_inactive)
                btn.setTextColor(Color.parseColor("#555566"))
                btn.setTypeface(null, android.graphics.Typeface.NORMAL)
            }
        }
    }

    // ── Level unlock logic ────────────────────────────────────
    private fun isLevelUnlocked(level: String): Boolean {
        val index = levels.indexOf(level)
        if (index == 0) return true

        if (AdProgressManager.isWritingLevelUnlockedByAd(requireContext(), level)) return true

        val prevLevel = levels[index - 1]
        return isLevelCompleted(prevLevel)
    }

    private fun isLevelCompleted(level: String): Boolean {
        val prefs      = prefs()
        val correctSet = prefs.getStringSet("correct_$level", emptySet()) ?: emptySet()
        val total      = LEARNING_PHRASES.count { it.cefrLevel == level }
        return correctSet.size >= total
    }

    private fun recordCorrectPhrase(phrase: LearningPhrase) {
        val prefs       = prefs()
        val key         = "correct_${phrase.cefrLevel}"
        val existing    = prefs.getStringSet(key, mutableSetOf())!!.toMutableSet()
        val wasComplete = isLevelCompleted(phrase.cefrLevel)
        existing.add(phrase.text)
        prefs.edit().putStringSet(key, existing).apply()

        val modeName = if (currentMode == Mode.FILL) "FILL" else "ORDER"
        val showAd   = AdProgressManager.recordWritingPhrase(requireContext(), phrase.cefrLevel, modeName)
        if (showAd && AdManager.isRewardedInterstitialReady()) {
            AdManager.showRewardedInterstitial(requireActivity())
        }

        checkModeCompletion(phrase.cefrLevel)

        if (!wasComplete && isLevelCompleted(phrase.cefrLevel)) {
            buildLevelTabs()
            val idx  = levels.indexOf(phrase.cefrLevel)
            val next = levels.getOrNull(idx + 1)
            if (next != null) {
                Toast.makeText(requireContext(), "🎉 $next unlocked!", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun checkModeCompletion(level: String) {
        val modeName   = if (currentMode == Mode.FILL) "FILL" else "ORDER"
        val correctSet = prefs().getStringSet("correct_$level", emptySet()) ?: emptySet()
        val total      = LEARNING_PHRASES.count { it.cefrLevel == level }
        if (correctSet.size >= total) {
            AdProgressManager.markWritingModeCompleted(requireContext(), level, modeName)
        }
    }

    private fun prefs() =
        requireContext().getSharedPreferences("writing_progress", Context.MODE_PRIVATE)

    private fun levelProgressText(level: String): String {
        val done  = (prefs().getStringSet("correct_$level", emptySet()) ?: emptySet()).size
        val total = LEARNING_PHRASES.count { it.cefrLevel == level }
        return "$done/$total"
    }

    // ── Mode tabs ─────────────────────────────────────────────
    private fun setupModeButtons() {
        btnModeFill.setOnClickListener {
            val prev = currentMode
            currentMode  = Mode.FILL
            currentIndex = 0

            if (prev == Mode.ORDER && previousMode == null) {
                previousMode = prev
                if (AdProgressManager.isFirstWritingModeSwitch(requireContext(), cefrFilter)
                    && AdManager.isRewardedInterstitialReady()) {
                    AdManager.showRewardedInterstitial(requireActivity())
                }
            }
            applyModeVisuals()
            loadCard()
            // ✅ GUARDAR CAMBIO
            saveProgress()
        }

        btnModeOrder.setOnClickListener {
            val prev = currentMode
            currentMode  = Mode.ORDER
            currentIndex = 0

            if (prev == Mode.FILL && previousMode == null) {
                previousMode = prev
                if (AdProgressManager.isFirstWritingModeSwitch(requireContext(), cefrFilter)
                    && AdManager.isRewardedInterstitialReady()) {
                    AdManager.showRewardedInterstitial(requireActivity())
                }
            }
            applyModeVisuals()
            loadCard()
            // ✅ GUARDAR CAMBIO
            saveProgress()
        }

        // ✅ APLICAR VISUALES CON MODO GUARDADO
        applyModeVisuals()
    }

    private fun applyModeVisuals() {
        val fill = currentMode == Mode.FILL
        btnModeFill.background  = resources.getDrawable(if (fill)  R.drawable.bg_tab_active else R.drawable.bg_tab_inactive, null)
        btnModeOrder.background = resources.getDrawable(if (!fill) R.drawable.bg_tab_active else R.drawable.bg_tab_inactive, null)
        btnModeFill.setTextColor(resources.getColor(if (fill)  R.color.bg_dark else R.color.text_muted, null))
        btnModeOrder.setTextColor(resources.getColor(if (!fill) R.color.bg_dark else R.color.text_muted, null))
        layoutFillBlank.visibility = if (fill)  View.VISIBLE else View.GONE
        layoutWordOrder.visibility = if (!fill) View.VISIBLE else View.GONE
        tvWritingMode.text         = if (fill)  "LISTEN & WRITE" else "WORD ORDER"
        tvWritingInstruction.text  = if (fill)
            "Listen and write the complete sentence:"
        else
            "Build the sentence in English:"
    }

    // ── Fill mode ─────────────────────────────────────────────
    private fun setupFillMode() {
        btnFillPlay.setOnClickListener {
            val phrase = currentPhrase ?: return@setOnClickListener
            if (!ttsReady) return@setOnClickListener
            fillPlayCount++
            speak(phrase.text)
            tvFillPlayHint.text = "Played ${fillPlayCount}× — listen as many times as you need"
        }

        btnFillCheck.setOnClickListener {
            val phrase = currentPhrase ?: return@setOnClickListener
            val answer = etFillAnswer.text.toString().trim()
            if (answer.isEmpty()) {
                if (fillPlayCount == 0) { btnFillPlay.performClick(); return@setOnClickListener }
                Toast.makeText(requireContext(), "Write something first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val score = similarity(answer, phrase.text)
            val ok    = score >= 0.85
            tvWritingPhrase.text       = phrase.text
            tvWritingPhrase.visibility = View.VISIBLE
            showFeedback(ok, phrase.text)
            SpacedRepetitionManager.record(requireContext(), phrase.text, ok)
            if (ok) {
                speak(phrase.text)
                recordCorrectPhrase(phrase)
            }
        }

        btnWritingShowTrans.setOnClickListener {
            tvWritingTranslation.visibility = View.VISIBLE
            btnWritingShowTrans.visibility  = View.GONE
        }

        btnWritingNext.setOnClickListener { advance() }
    }

    // ── Word order mode ───────────────────────────────────────
    private fun setupOrderMode() {
        btnOrderClear.setOnClickListener { currentPhrase?.let { buildOrderUI(it.text) } }
        btnOrderCheck.setOnClickListener {
            val phrase = currentPhrase ?: return@setOnClickListener
            val built  = builtWords.joinToString(" ")
            val ok     = normalize(built) == normalize(phrase.text)
            showFeedback(ok, phrase.text)
            SpacedRepetitionManager.record(requireContext(), phrase.text, ok)
            if (ok) {
                speak(phrase.text)
                recordCorrectPhrase(phrase)
            }
        }
    }

    // ── Nav arrows ────────────────────────────────────────────
    private fun setupNavArrows() {
        btnWritingNextArrow.setOnClickListener { advance() }
        btnWritingPrev.setOnClickListener      { goBack()  }
    }

    // ── Load card ─────────────────────────────────────────────
    private fun loadCard() {
        val phrase = currentPhrase ?: return
        val list   = filteredPhrases

        fillPlayCount = 0
        tvWritingLevel.text   = "CEFR: ${phrase.cefrLevel}  ${levelProgressText(phrase.cefrLevel)}"
        tvWritingCounter.text = "${(currentIndex % list.size) + 1} / ${list.size}"

        if (currentMode == Mode.ORDER) {
            tvWritingPhrase.text            = "🇪🇸 ${phrase.translation}"
            tvWritingPhrase.visibility      = View.VISIBLE
            btnWritingShowTrans.visibility  = View.GONE
            tvWritingTranslation.visibility = View.GONE
        } else {
            tvWritingPhrase.text            = phrase.text
            tvWritingPhrase.visibility      = View.GONE
            btnWritingShowTrans.visibility  = View.VISIBLE
            tvWritingTranslation.text       = "🇪🇸 ${phrase.translation}"
            tvWritingTranslation.visibility = View.GONE
        }

        etFillAnswer.setText("")
        tvFillPlayHint.text          = "Tap to listen, then write what you hear"
        tvWritingFeedback.visibility = View.GONE
        btnWritingNext.visibility    = View.GONE

        if (currentMode == Mode.ORDER) buildOrderUI(phrase.text)
        applyModeVisuals()
    }

    private fun advance() {
        val list = filteredPhrases
        currentIndex = (currentIndex + 1) % list.size
        loadCard()
        // ✅ GUARDAR POSICIÓN
        saveProgress()
    }

    private fun goBack() {
        val list = filteredPhrases
        if (list.isEmpty()) return
        currentIndex = if (currentIndex - 1 < 0) list.size - 1 else currentIndex - 1
        loadCard()
        // ✅ GUARDAR POSICIÓN
        saveProgress()
    }

    // ── Word order helpers ────────────────────────────────────
    private fun buildOrderUI(sentence: String) {
        builtWords.clear()
        containerBuilt.removeAllViews()
        containerScrambled.removeAllViews()
        sentence.split(" ").toMutableList().also { it.shuffle() }
            .forEach { word -> addChip(word, toBuilt = false) }
        tvWritingFeedback.visibility = View.GONE
        btnWritingNext.visibility    = View.GONE
    }

    private fun addChip(word: String, toBuilt: Boolean) {
        val chip = TextView(requireContext()).apply {
            text     = word
            textSize = 14f
            setTextColor(Color.parseColor("#E0E0E0"))
            setPadding(20, 10, 20, 10)
            setBackgroundColor(Color.parseColor(if (toBuilt) "#003330" else "#1E1E35"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).also { it.setMargins(4, 4, 4, 4) }
        }
        if (toBuilt) {
            chip.setOnClickListener {
                builtWords.remove(word)
                containerBuilt.removeView(chip)
                addChip(word, false)
            }
            containerBuilt.addView(chip)
            builtWords.add(word)
        } else {
            chip.setOnClickListener {
                containerScrambled.removeView(chip)
                addChip(word, true)
            }
            containerScrambled.addView(chip)
        }
    }

    // ── Helpers ───────────────────────────────────────────────
    private fun normalize(s: String) =
        s.lowercase().trim().replace(Regex("[^a-z0-9' ]"), "")

    private fun similarity(a: String, b: String): Double {
        val wa = normalize(a).split(" ").filter { it.isNotEmpty() }.toSet()
        val wb = normalize(b).split(" ").filter { it.isNotEmpty() }.toSet()
        if (wb.isEmpty()) return 0.0
        return wa.intersect(wb).size.toDouble() / wb.size.toDouble()
    }

    private fun showFeedback(ok: Boolean, correctSentence: String) {
        tvWritingFeedback.visibility = View.VISIBLE
        btnWritingNext.visibility    = View.VISIBLE
        if (ok) {
            tvWritingFeedback.text = "✅  Correct!"
            tvWritingFeedback.setTextColor(Color.parseColor("#00C9B1"))
            tvWritingFeedback.setBackgroundColor(Color.parseColor("#0A2520"))
        } else {
            tvWritingFeedback.text = "❌  Answer: \"$correctSentence\""
            tvWritingFeedback.setTextColor(Color.parseColor("#F5C842"))
            tvWritingFeedback.setBackgroundColor(Color.parseColor("#1F1500"))
        }
    }
}