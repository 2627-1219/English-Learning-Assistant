package com.sanlitech.miprimerapp

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import java.util.Locale

class PhoneticFragment : Fragment() {

    private lateinit var tvTitle: TextView
    private lateinit var tvCounter: TextView
    private lateinit var tvWordA: TextView
    private lateinit var tvPronA: TextView
    private lateinit var tvMeaningA: TextView
    private lateinit var tvWordB: TextView
    private lateinit var tvPronB: TextView
    private lateinit var tvMeaningB: TextView
    private lateinit var tvExampleA: TextView
    private lateinit var tvExampleB: TextView
    private lateinit var tvTip: TextView
    private lateinit var tvExamplesLabel: TextView
    private lateinit var tvTipLabel: TextView
    private lateinit var btnListenA: Button
    private lateinit var btnListenB: Button
    private lateinit var btnPlayExampleA: Button
    private lateinit var btnPlayExampleB: Button
    private lateinit var btnGotIt: Button
    private lateinit var btnNeedsPractice: Button
    private lateinit var btnNext: Button
    private lateinit var btnPrev: ImageButton
    private lateinit var btnNextArrow: ImageButton
    private lateinit var tabHomophones: TextView
    private lateinit var tabMinimal: TextView
    private lateinit var tabHomographs: TextView
    private lateinit var tabConnected: TextView

    private lateinit var tts: TextToSpeech
    private var ttsReady = false

    private var currentType  = PhoneticType.HOMOPHONES
    private var currentIndex = 0

    private val currentTabName: String
        get() = currentType.name

    private val currentList: List<PhoneticCard>
        get() = when (currentType) {
            PhoneticType.HOMOPHONES    -> HOMOPHONES + HOMOPHONES_EXTRA
            PhoneticType.MINIMAL_PAIRS -> MINIMAL_PAIRS + MINIMAL_PAIRS_EXTRA
            PhoneticType.HOMOGRAPHS    -> HOMOGRAPHS + HOMOGRAPHS_EXTRA
            PhoneticType.CONNECTED     -> CONNECTED_SPEECH + CONNECTED_SPEECH_EXTRA
        }

    private val currentCard: PhoneticCard?
        get() = currentList.getOrNull(currentIndex % currentList.size.coerceAtLeast(1))

    // ── Lifecycle ─────────────────────────────────────────────────────────
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_phonetic, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindViews(view)

        // ✅ RECUPERAR PROGRESO GUARDADO
        loadProgress()

        initTts()
        setupTabs()
        setupButtons()

        // ✅ ANIMACIONES AL CARGAR
        inicializarAnimaciones()

        checkAndShowTabAd(isTabChange = false)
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
    //  ✅ ANIMACIONES INICIALES
    // ══════════════════════════════════════════════════════════════════════
    private fun inicializarAnimaciones() {
        AnimationHelper.slideInLeft(tvTitle, requireContext())

        // Animar palabras con delay progresivo (✅ CORREGIDO: sin requireContext())
        val words = listOf(tvWordA, tvWordB)
        words.forEachIndexed { index, word ->
            word.postDelayed({
                AnimationHelper.phoneticsLetterAnimation(word)
            }, index * 150L)
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  ✅ PERSISTENCIA DE PROGRESO
    // ══════════════════════════════════════════════════════════════════════
    private fun saveProgress() {
        val prefs = requireContext().getSharedPreferences("phonetic_progress", android.content.Context.MODE_PRIVATE)
        prefs.edit().apply {
            putString("current_type", currentType.name)
            putInt("current_index", currentIndex)
            apply()
        }
    }

    private fun loadProgress() {
        val prefs = requireContext().getSharedPreferences("phonetic_progress", android.content.Context.MODE_PRIVATE)
        val typeName = prefs.getString("current_type", PhoneticType.HOMOPHONES.name) ?: PhoneticType.HOMOPHONES.name
        currentType = PhoneticType.valueOf(typeName)
        currentIndex = prefs.getInt("current_index", 0)
    }

    // ── Bind ──────────────────────────────────────────────────────────────
    private fun bindViews(v: View) {
        tvTitle          = v.findViewById(R.id.tvPhoneticTitle)
        tvCounter        = v.findViewById(R.id.tvPhoneticCounter)
        tvWordA          = v.findViewById(R.id.tvWordA)
        tvPronA          = v.findViewById(R.id.tvPronA)
        tvMeaningA       = v.findViewById(R.id.tvMeaningA)
        tvWordB          = v.findViewById(R.id.tvWordB)
        tvPronB          = v.findViewById(R.id.tvPronB)
        tvMeaningB       = v.findViewById(R.id.tvMeaningB)
        tvExampleA       = v.findViewById(R.id.tvExampleA)
        tvExampleB       = v.findViewById(R.id.tvExampleB)
        tvTip            = v.findViewById(R.id.tvTip)
        tvExamplesLabel  = v.findViewById(R.id.tvExamplesLabel)
        tvTipLabel       = v.findViewById(R.id.tvTipLabel)
        btnListenA       = v.findViewById(R.id.btnListenA)
        btnListenB       = v.findViewById(R.id.btnListenB)
        btnPlayExampleA  = v.findViewById(R.id.btnPlayExampleA)
        btnPlayExampleB  = v.findViewById(R.id.btnPlayExampleB)
        btnGotIt         = v.findViewById(R.id.btnGotIt)
        btnNeedsPractice = v.findViewById(R.id.btnNeedsPractice)
        btnNext          = v.findViewById(R.id.btnPhoneticNext)
        btnPrev          = v.findViewById(R.id.btnPhoneticPrev)
        btnNextArrow     = v.findViewById(R.id.btnPhoneticNextArrow)
        tabHomophones    = v.findViewById(R.id.tabHomophones)
        tabMinimal       = v.findViewById(R.id.tabMinimal)
        tabHomographs    = v.findViewById(R.id.tabHomographs)
        tabConnected     = v.findViewById(R.id.tabConnected)
    }

    // ── TTS ───────────────────────────────────────────────────────────────
    private fun initTts() {
        tts = TextToSpeech(requireContext()) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.US)
                ttsReady = true
            }
        }
    }

    private fun speak(text: String) {
        if (!ttsReady) return
        // ✅ ANIMACIÓN AL REPRODUCIR SONIDO (✅ CORREGIDO: sin parámetros extra)
        AnimationHelper.phoneticsSoundAnimation(tvWordA)
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "phonetic_tts")
    }

    // ── Tabs ──────────────────────────────────────────────────────────────
    private fun setupTabs() {
        val tabs = listOf(
            tabHomophones to PhoneticType.HOMOPHONES,
            tabMinimal    to PhoneticType.MINIMAL_PAIRS,
            tabHomographs to PhoneticType.HOMOGRAPHS,
            tabConnected  to PhoneticType.CONNECTED
        )
        tabs.forEach { (tab, type) ->
            tab.setOnClickListener {
                // ✅ ANIMACIÓN DE CLICK EN TAB
                AnimationHelper.onClickAnimation(tab, requireContext())

                currentType  = type
                currentIndex = 0
                updateTabVisuals()
                checkAndShowTabAd(isTabChange = true)
                loadCard()
                // ✅ GUARDAR CAMBIO
                saveProgress()
            }
        }

        // ✅ ACTUALIZAR VISUALES CON TIPO GUARDADO
        updateTabVisuals()
    }

    private fun updateTabVisuals() {
        val allTabs = listOf(
            tabHomophones to PhoneticType.HOMOPHONES,
            tabMinimal    to PhoneticType.MINIMAL_PAIRS,
            tabHomographs to PhoneticType.HOMOGRAPHS,
            tabConnected  to PhoneticType.CONNECTED
        )
        allTabs.forEach { (tab, type) ->
            val active = type == currentType
            tab.background = resources.getDrawable(
                if (active) R.drawable.bg_tab_active else R.drawable.bg_tab_inactive, null
            )
            tab.setTextColor(resources.getColor(
                if (active) R.color.bg_dark else R.color.text_muted, null
            ))
        }
    }

    // ── Ad logic ──────────────────────────────────────────────────────────
    private fun checkAndShowTabAd(isTabChange: Boolean) {
        val ctx  = requireContext()
        val tab  = currentTabName
        val show = when {
            AdProgressManager.isFirstTimePhoneticTab(ctx, tab) -> true
            isTabChange && AdProgressManager.phoneticTabInactive6h(ctx, tab) -> true
            else -> false
        }
        AdProgressManager.recordPhoneticActivity(ctx, tab)

        if (show && AdManager.isRewardedInterstitialReady()) {
            AdManager.showRewardedInterstitial(requireActivity())
        }
    }

    // ── Buttons ───────────────────────────────────────────────────────────
    private fun setupButtons() {
        btnListenA.setOnClickListener {
            // ✅ ANIMACIÓN AL REPRODUCIR (✅ CORREGIDO: sin parámetros extra)
            AnimationHelper.phoneticsSoundAnimation(tvWordA)
            AnimationHelper.phoneticsPulseAnimation(btnListenA)

            currentCard?.let { speak(it.wordA) }
        }

        btnListenB.setOnClickListener {
            // ✅ ANIMACIÓN AL REPRODUCIR (✅ CORREGIDO: sin parámetros extra)
            AnimationHelper.phoneticsSoundAnimation(tvWordB)
            AnimationHelper.phoneticsPulseAnimation(btnListenB)

            currentCard?.let {
                speak(if (it.type == PhoneticType.CONNECTED) it.exampleB else it.wordB)
            }
        }

        btnPlayExampleA.setOnClickListener {
            // ✅ ANIMACIÓN DE CLICK
            AnimationHelper.onClickAnimation(btnPlayExampleA, requireContext())
            currentCard?.let { speak(it.exampleA) }
        }

        btnPlayExampleB.setOnClickListener {
            // ✅ ANIMACIÓN DE CLICK
            AnimationHelper.onClickAnimation(btnPlayExampleB, requireContext())
            currentCard?.let { speak(it.exampleB) }
        }

        btnGotIt.setOnClickListener {
            // ✅ CORREGIDO: Usar writingCheckAnimation en lugar de successAnimation
            AnimationHelper.writingCheckAnimation(btnGotIt)

            Toast.makeText(requireContext(), "🎯 ¡Muy bien! Sigue así", Toast.LENGTH_SHORT).show()
            val showAd = AdProgressManager.recordPhoneticPhrase(requireContext())
            if (showAd && AdManager.isRewardedInterstitialReady()) {
                AdManager.showRewardedInterstitial(requireActivity())
            }
            goNext()
        }

        btnNeedsPractice.setOnClickListener {
            // ✅ ANIMACIÓN DE REPETIR
            AnimationHelper.pulse(btnNeedsPractice, requireContext())

            currentCard?.let {
                speak(it.wordA)
                tts.playSilentUtterance(600, TextToSpeech.QUEUE_ADD, null)
                tts.speak(
                    if (it.type == PhoneticType.CONNECTED) it.exampleB else it.wordB,
                    TextToSpeech.QUEUE_ADD, null, "b"
                )
            }
            Toast.makeText(requireContext(), "👂 Escucha con atención", Toast.LENGTH_SHORT).show()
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
    }

    // ── Navigation ────────────────────────────────────────────────────────
    private fun goNext() {
        val size = currentList.size
        if (size == 0) return
        currentIndex = (currentIndex + 1) % size
        loadCard()
        // ✅ GUARDAR POSICIÓN
        saveProgress()
    }

    private fun goPrev() {
        val size = currentList.size
        if (size == 0) return
        currentIndex = if (currentIndex - 1 < 0) size - 1 else currentIndex - 1
        loadCard()
        // ✅ GUARDAR POSICIÓN
        saveProgress()
    }

    // ── Load card ─────────────────────────────────────────────────────────
    private fun loadCard() {
        val card = currentCard ?: return
        val list = currentList

        tvTitle.text   = card.type.label
        tvCounter.text = "${(currentIndex % list.size) + 1} / ${list.size}"

        tvExamplesLabel.text  = "EJEMPLOS"
        tvTipLabel.text       = "💡 CLAVE PARA IDENTIFICAR LA DIFERENCIA"
        btnNeedsPractice.text = "🔁  De nuevo"
        btnGotIt.text         = "✅  ¡Lo tengo!"
        btnNext.text          = "Saltar  →"

        if (card.type == PhoneticType.CONNECTED) {
            tvWordA.text    = "\"${card.wordA}\""
            tvPronA.text    = card.pronA
            tvMeaningA.text = "Escrito / Con cuidado"
            tvWordB.text    = "\"${card.wordB}\""
            tvPronB.text    = card.pronB
            tvMeaningB.text = "Natural / Como nativo"
        } else {
            tvWordA.text    = card.wordA
            tvPronA.text    = card.pronA
            tvMeaningA.text = card.meaningA
            tvWordB.text    = card.wordB
            tvPronB.text    = card.pronB
            tvMeaningB.text = card.meaningB
        }

        tvExampleA.text = card.exampleA
        tvExampleB.text = card.exampleB
        tvTip.text      = card.tip

        // ✅ RE-ANIMAR PALABRAS AL CAMBIAR DE CARD (✅ CORREGIDO: sin requireContext())
        AnimationHelper.phoneticsLetterAnimation(tvWordA)
        tvWordB.postDelayed({
            AnimationHelper.phoneticsLetterAnimation(tvWordB)
        }, 150)
    }
}