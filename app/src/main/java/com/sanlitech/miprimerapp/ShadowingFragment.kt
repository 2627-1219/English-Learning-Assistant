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
import androidx.fragment.app.Fragment
import java.util.Locale

class ShadowingFragment : Fragment() {

    private lateinit var tvLevel: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvXp: TextView
    private lateinit var tvUS: TextView
    private lateinit var tvUK: TextView
    private lateinit var tvCounter: TextView
    private lateinit var tvCategory: TextView
    private lateinit var tvPhrase: TextView
    private lateinit var btnShowTranslation: TextView
    private lateinit var tvTranslation: TextView
    private lateinit var btnListen: Button
    private lateinit var btnSpeak: Button
    private lateinit var btnNext: Button
    private lateinit var btnPrev: ImageButton
    private lateinit var btnNextArrow: ImageButton
    private lateinit var cardResult: CardView
    private lateinit var tvResult: TextView
    private lateinit var tvSimilarity: TextView
    private lateinit var cardJake: CardView  // ✅ NUEVO

    private lateinit var tvA1: TextView
    private lateinit var tvA2: TextView
    private lateinit var tvB1: TextView
    private lateinit var tvB2: TextView
    private lateinit var tvC1: TextView
    private lateinit var tvC2: TextView
    private lateinit var layoutLevels: LinearLayout

    private lateinit var tts: TextToSpeech
    private var isTtsReady = false
    private var isUK = false
    private var currentIndex = 0
    private var showingTranslation = false
    private var currentLevel: String = "A1"

    private lateinit var progressRepo: ShadowProgressRepository

    private val buttonTexts = mapOf(
        "A1" to mapOf(
            "listen" to "🔊 ESCUCHAR",
            "speak"  to "🎤 HABLAR",
            "next"   to "SIGUIENTE →",
            "show"   to "👁 VER TRADUCCIÓN",
            "hide"   to "🙈 OCULTAR"
        ),
        "A2" to mapOf(
            "listen" to "🔊 ESCUCHAR",
            "speak"  to "🎤 HABLAR",
            "next"   to "SIGUIENTE →",
            "show"   to "👁 VER TRADUCCIÓN",
            "hide"   to "🙈 OCULTAR"
        )
    )

    private val filteredPhrases: List<ShadowPhrase>
        get() = ALL_SHADOW_PHRASES.filter {
            it.accent == (if (isUK) "UK" else "US") && it.cefrLevel == currentLevel
        }

    private val speechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!matches.isNullOrEmpty()) processResult(matches[0])
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_shadowing, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindViews(view)
        progressRepo = ShadowProgressRepository(requireContext())
        loadProgress()
        initTts()
        setupListeners()
        inicializarAnimaciones()
        updateLevelTabs()
        updateButtonTexts()
        loadPhrase()
    }

    override fun onResume() {
        super.onResume()
        updateXpBar()
        updateLevelTabs()
    }

    override fun onPause() {
        super.onPause()
        saveProgress()
    }

    override fun onDestroy() {
        if (::tts.isInitialized) tts.shutdown()
        super.onDestroy()
    }

    private fun inicializarAnimaciones() {
        AnimationHelper.slideInLeft(tvLevel, requireContext())
        AnimationHelper.slideInRight(progressBar, requireContext())

        tvPhrase.alpha = 0f
        tvPhrase.translationY = 50f
        tvPhrase.postDelayed({
            tvPhrase.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(300)
                .start()
        }, 200)

        AnimationHelper.slideInLeft(btnListen, requireContext())
        AnimationHelper.slideInRight(btnSpeak, requireContext())
    }

    private fun saveProgress() {
        val prefs = requireContext().getSharedPreferences("shadowing_progress", android.content.Context.MODE_PRIVATE)
        prefs.edit().apply {
            putBoolean("is_uk", isUK)
            putString("current_level", currentLevel)
            putInt("current_index", currentIndex)
            apply()
        }
    }

    private fun loadProgress() {
        val prefs = requireContext().getSharedPreferences("shadowing_progress", android.content.Context.MODE_PRIVATE)
        isUK = prefs.getBoolean("is_uk", false)
        currentLevel = prefs.getString("current_level", "A1") ?: "A1"
        currentIndex = prefs.getInt("current_index", 0)
    }

    private fun bindViews(v: View) {
        tvLevel            = v.findViewById(R.id.tvShadowLevel)
        progressBar        = v.findViewById(R.id.progressShadow)
        tvXp               = v.findViewById(R.id.tvXpShadow)
        tvUS               = v.findViewById(R.id.tvUS)
        tvUK               = v.findViewById(R.id.tvUK)
        tvCounter          = v.findViewById(R.id.tvShadowCounter)
        tvCategory         = v.findViewById(R.id.tvCategory)
        tvPhrase           = v.findViewById(R.id.tvShadowPhrase)
        btnShowTranslation = v.findViewById(R.id.btnShowTranslation)
        tvTranslation      = v.findViewById(R.id.tvShadowTranslation)
        btnListen          = v.findViewById(R.id.btnShadowListen)
        btnSpeak           = v.findViewById(R.id.btnShadowSpeak)
        btnNext            = v.findViewById(R.id.btnShadowNext)
        btnPrev            = v.findViewById(R.id.btnShadowPrev)
        btnNextArrow       = v.findViewById(R.id.btnShadowNextArrow)
        cardResult         = v.findViewById(R.id.cardResult)
        tvResult           = v.findViewById(R.id.tvShadowResult)
        tvSimilarity       = v.findViewById(R.id.tvShadowSimilarity)
        tvA1               = v.findViewById(R.id.tvA1)
        tvA2               = v.findViewById(R.id.tvA2)
        tvB1               = v.findViewById(R.id.tvB1)
        tvB2               = v.findViewById(R.id.tvB2)
        tvC1               = v.findViewById(R.id.tvC1)
        tvC2               = v.findViewById(R.id.tvC2)
        layoutLevels       = v.findViewById(R.id.layoutLevels)
        cardJake           = v.findViewById(R.id.cardJake)  // ✅ NUEVO
    }

    private fun initTts() {
        tts = TextToSpeech(requireContext()) { status ->
            isTtsReady = status == TextToSpeech.SUCCESS
            if (isTtsReady) applyTtsLocale()
        }
    }

    private fun applyTtsLocale() {
        if (!isTtsReady) return
        val locale = if (isUK) Locale.UK else Locale.US
        val result = tts.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            Toast.makeText(requireContext(), "Voz no disponible, usando defecto", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupListeners() {
        tvUS.setOnClickListener {
            AnimationHelper.onClickAnimation(tvUS, requireContext())
            setAccent(false)
        }
        tvUK.setOnClickListener {
            AnimationHelper.onClickAnimation(tvUK, requireContext())
            setAccent(true)
        }
        tvA1.setOnClickListener {
            AnimationHelper.onClickAnimation(tvA1, requireContext())
            changeLevel("A1")
        }
        tvA2.setOnClickListener {
            AnimationHelper.onClickAnimation(tvA2, requireContext())
            intentarCambiarA("A2")
        }
        tvB1.setOnClickListener {
            AnimationHelper.onClickAnimation(tvB1, requireContext())
            changeLevel("B1")
        }
        tvB2.setOnClickListener {
            AnimationHelper.onClickAnimation(tvB2, requireContext())
            changeLevel("B2")
        }
        tvC1.setOnClickListener {
            AnimationHelper.onClickAnimation(tvC1, requireContext())
            changeLevel("C1")
        }
        tvC2.setOnClickListener {
            AnimationHelper.onClickAnimation(tvC2, requireContext())
            changeLevel("C2")
        }
        btnShowTranslation.setOnClickListener {
            AnimationHelper.onClickAnimation(btnShowTranslation, requireContext())
            showingTranslation = !showingTranslation
            tvTranslation.visibility = if (showingTranslation) View.VISIBLE else View.GONE
            val texts = buttonTexts[currentLevel]
            btnShowTranslation.text = if (showingTranslation)
                texts?.get("hide") ?: "🙈 Hide translation"
            else
                texts?.get("show") ?: "👁 Show translation"
        }
        btnListen.setOnClickListener {
            AnimationHelper.pulse(btnListen, requireContext())
            currentPhrase()?.let { tts.speak(it.text, TextToSpeech.QUEUE_FLUSH, null, "shadow_tts") }
        }
        btnSpeak.setOnClickListener {
            AnimationHelper.onClickAnimation(btnSpeak, requireContext())
            launchRecognizer()
        }
        btnNext.setOnClickListener {
            AnimationHelper.onClickAnimation(btnNext, requireContext())
            goNext()
        }
        btnNextArrow.setOnClickListener {
            AnimationHelper.onClickAnimation(btnNextArrow, requireContext())
            goNext()
        }
        btnPrev.setOnClickListener {
            AnimationHelper.onClickAnimation(btnPrev, requireContext())
            goPrev()
        }

        // ✅ NUEVO: Abrir conversación con Jake
        cardJake.setOnClickListener {
            AnimationHelper.onClickAnimation(cardJake, requireContext())
            (requireActivity() as MainActivity).openConversation()
        }
    }

    private fun intentarCambiarA(level: String) {
        if (level != "A2") { changeLevel(level); return }
        when {
            progressRepo.isLevelUnlocked(level) -> changeLevel(level)
            progressRepo.isLevelComplete("A1", if (isUK) "UK" else "US") -> mostrarDialogoDesbloqueoA2()
            else -> Toast.makeText(
                requireContext(),
                "Completa el nivel A1 primero para desbloquear A2",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun mostrarDialogoDesbloqueoA2() {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("🔓 Desbloquear A2")
            .setMessage("¡Completaste el nivel A1 de Shadowing!\n\n📺 Mira un video corto para desbloquear el nivel A2.")
            .setPositiveButton("Ver video") { _, _ ->
                if (AdManager.isRewardedReady()) {
                    AdManager.showRewardedAd(
                        activity    = requireActivity(),
                        onRewarded  = {
                            progressRepo.completeLevel("A1")
                            AdProgressManager.markShadowingLevelDone(requireContext(), "A1")
                            Toast.makeText(requireContext(), "🎉 ¡Nivel A2 desbloqueado!", Toast.LENGTH_LONG).show()
                            updateLevelTabs()
                            changeLevel("A2")
                        },
                        onDismissed = {
                            Toast.makeText(requireContext(), "❌ Debes ver el video completo para desbloquear A2", Toast.LENGTH_LONG).show()
                        },
                        onFailed    = {
                            Toast.makeText(requireContext(), "⏳ Video no disponible ahora, intenta luego", Toast.LENGTH_SHORT).show()
                            AdManager.loadRewarded(requireContext())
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

    private fun changeLevel(level: String) {
        if (!progressRepo.isLevelUnlocked(level)) {
            Toast.makeText(requireContext(), "Completa el nivel anterior primero", Toast.LENGTH_SHORT).show()
            return
        }
        currentLevel = level
        currentIndex = 0
        updateLevelTabs()
        updateButtonTexts()
        loadPhrase()
        saveProgress()
    }

    private fun setAccent(uk: Boolean) {
        isUK = uk
        tvUS.background = if (!uk) resources.getDrawable(R.drawable.bg_tab_active, null) else null
        tvUK.background = if (uk)  resources.getDrawable(R.drawable.bg_tab_active, null) else null
        tvUS.setTextColor(resources.getColor(if (!uk) R.color.bg_dark else R.color.text_muted, null))
        tvUK.setTextColor(resources.getColor(if (uk)  R.color.bg_dark else R.color.text_muted, null))
        applyTtsLocale()
        currentIndex = 0
        loadPhrase()
        saveProgress()
    }

    private fun updateLevelTabs() {
        val levelViews = listOf(tvA1, tvA2, tvB1, tvB2, tvC1, tvC2)
        val levelNames = listOf("A1", "A2", "B1", "B2", "C1", "C2")
        levelViews.forEachIndexed { i, tv ->
            val unlocked = progressRepo.isLevelUnlocked(levelNames[i])
            tv.isEnabled = true
            tv.alpha     = if (unlocked) 1.0f else 0.5f
            tv.background = if (levelNames[i] == currentLevel)
                resources.getDrawable(R.drawable.bg_tab_active, null)
            else null
            tv.setTextColor(resources.getColor(
                if (levelNames[i] == currentLevel) R.color.bg_dark else R.color.text_muted, null
            ))
        }
    }

    private fun updateButtonTexts() {
        val texts = buttonTexts[currentLevel]
        if (texts != null) {
            btnListen.text = texts["listen"]
            btnSpeak.text  = texts["speak"]
            btnNext.text   = texts["next"]
        } else {
            btnListen.text = "🔊 Listen"
            btnSpeak.text  = "🎤 Speak"
            btnNext.text   = "Next phrase →"
        }
        btnShowTranslation.text = if (showingTranslation)
            texts?.get("hide") ?: "🙈 Hide translation"
        else
            texts?.get("show") ?: "👁 Show translation"
    }

    private fun goNext() {
        val list = filteredPhrases
        if (list.isEmpty()) return
        currentIndex = (currentIndex + 1) % list.size
        loadPhrase()
        saveProgress()
    }

    private fun goPrev() {
        val list = filteredPhrases
        if (list.isEmpty()) return
        currentIndex = if (currentIndex - 1 < 0) list.size - 1 else currentIndex - 1
        loadPhrase()
        saveProgress()
    }

    private fun currentPhrase(): ShadowPhrase? {
        val list = filteredPhrases
        return if (list.isEmpty()) null else list[currentIndex % list.size]
    }

    private fun loadPhrase() {
        val phrase = currentPhrase() ?: run {
            tvPhrase.text = "No hay frases para este nivel"
            return
        }
        val list = filteredPhrases
        tvCounter.text           = "${(currentIndex % list.size) + 1} / ${list.size}"
        tvCategory.text          = phrase.category
        tvPhrase.text            = phrase.text
        tvTranslation.text       = phrase.translation
        tvTranslation.visibility = View.GONE
        showingTranslation       = false
        btnShowTranslation.text  = buttonTexts[currentLevel]?.get("show") ?: "👁 Show translation"
        cardResult.visibility    = View.GONE
        tvResult.text            = ""
        tvSimilarity.text        = ""

        tvPhrase.alpha = 0f
        tvPhrase.translationY = 50f
        tvPhrase.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(300)
            .start()
    }

    private fun launchRecognizer() {
        val locale = if (isUK) Locale.UK else Locale.US
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale.toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Say it in ${if (isUK) "British" else "American"} English")
        }
        try { speechLauncher.launch(intent) }
        catch (e: Exception) {
            Toast.makeText(requireContext(), "Reconocimiento de voz no disponible", Toast.LENGTH_SHORT).show()
        }
    }

    private fun processResult(recognized: String) {
        val target = currentPhrase()?.text ?: return
        val score  = SpeechUtils.similarity(recognized, target)
        val (xpGained, label) = SpeechUtils.scoreToReward(score)

        cardResult.visibility = View.VISIBLE
        tvResult.text         = label
        tvSimilarity.text     = "Similitud: $score%  ·  Dijiste: \"$recognized\""

        if (xpGained > 0) {
            AnimationHelper.writingCheckAnimation(cardResult)

            val phrase   = currentPhrase() ?: return
            val phraseId = ALL_SHADOW_PHRASES.indexOf(phrase)

            if (!progressRepo.isPhraseCompleted(phraseId)) {
                progressRepo.markPhraseCompleted(phraseId)

                val showAd = AdProgressManager.recordShadowingWord(requireContext(), currentLevel)
                if (showAd && AdManager.isRewardedInterstitialReady()) {
                    AdManager.showRewardedInterstitial(requireActivity())
                }
            }

            val accent = if (isUK) "UK" else "US"
            if (progressRepo.isLevelComplete(currentLevel, accent)) {
                progressRepo.completeLevel(currentLevel)
                Toast.makeText(requireContext(), "🎉 ¡Nivel $currentLevel completado!", Toast.LENGTH_LONG).show()
                updateLevelTabs()

                if (currentLevel == "A1") {
                    AdProgressManager.markShadowingLevelDone(requireContext(), "A1")
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        if (isAdded) mostrarDialogoDesbloqueoA2()
                    }, 1500)
                }
            }

            val (_, newLevel, leveledUp) = (activity as MainActivity).addXP(xpGained)
            updateXpBar()
            if (leveledUp) {
                Toast.makeText(requireContext(), "🎉 ¡Subiste de nivel! ${MainActivity.LEVEL_NAMES[newLevel]}", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(requireContext(), "+$xpGained XP", Toast.LENGTH_SHORT).show()
            }
        } else {
            AnimationHelper.shake(cardResult, 500)
        }
    }

    private fun updateXpBar() {
        val main  = activity as? MainActivity ?: return
        val xp    = main.getXP()
        val level = main.getLevelIndex()
        tvLevel.text         = MainActivity.LEVEL_NAMES[level]
        progressBar.progress = xp
        tvXp.text            = "$xp / 100 XP"
    }
}