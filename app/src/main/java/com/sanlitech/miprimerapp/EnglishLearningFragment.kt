package com.sanlitech.miprimerapp

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import java.util.Locale

class EnglishLearningFragment : Fragment() {

    private lateinit var spinnerSection: Spinner
    private lateinit var tvSectionLabel: TextView
    private lateinit var tvCounter: TextView
    private lateinit var btnPrev: ImageButton
    private lateinit var btnNextArrow: ImageButton

    private lateinit var cardFront: CardView
    private lateinit var tvFrontTag: TextView
    private lateinit var tvFrontTitle: TextView
    private lateinit var tvFrontSubtitle: TextView
    private lateinit var tvFrontBody: TextView
    private lateinit var btnListen: Button

    private lateinit var cardBack: CardView
    private lateinit var tvBackTag: TextView
    private lateinit var tvBackContent: TextView
    private lateinit var tvBackExtra: TextView

    private lateinit var etELUserExample: EditText
    private lateinit var btnELSaveExample: Button
    private lateinit var btnELClearExample: Button
    private lateinit var tvELExampleFeedback: TextView

    private lateinit var btnHard: Button
    private lateinit var btnGood: Button
    private lateinit var btnEasy: Button
    private lateinit var btnNext: Button

    private lateinit var layoutQuiz: CardView
    private lateinit var tvQuizQuestion: TextView
    private lateinit var btnOpt1: Button
    private lateinit var btnOpt2: Button
    private lateinit var btnOpt3: Button
    private lateinit var btnOpt4: Button
    private lateinit var tvQuizFeedback: TextView
    private lateinit var btnQuizNext: Button
    private lateinit var btnToggleMode: Button

    private lateinit var tts: TextToSpeech
    private var ttsReady = false

    private var currentSection = "Verbos"
    private var currentIndex = 0
    private var flipped = false
    private var quizMode = false
    private var selectedTense = 0

    companion object {
        private val TENSE_LABELS = listOf("Present", "Past", "Future", "Perfect", "All Forms")
        private const val PREFS_EXAMPLES = "el_user_examples"
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View =
        inflater.inflate(R.layout.fragment_english_learning, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindViews(view)
        loadProgress()
        initTts()
        setupSpinner()
        setupListeners()
        loadCard()
        AnimationHelper.fadeIn(cardFront, 500)
    }

    override fun onPause()   { super.onPause();   saveProgress() }
    override fun onStop()    { super.onStop();    saveProgress() }
    override fun onDestroy() { saveProgress(); if (::tts.isInitialized) tts.shutdown(); super.onDestroy() }

    private fun bindViews(v: View) {
        spinnerSection  = v.findViewById(R.id.spinnerELSection)
        tvSectionLabel  = v.findViewById(R.id.tvELSectionLabel)
        tvCounter       = v.findViewById(R.id.tvELCounter)
        btnPrev         = v.findViewById(R.id.btnELPrev)
        btnNextArrow    = v.findViewById(R.id.btnELNextArrow)
        cardFront       = v.findViewById(R.id.cardELFront)
        tvFrontTag      = v.findViewById(R.id.tvELFrontTag)
        tvFrontTitle    = v.findViewById(R.id.tvELFrontTitle)
        tvFrontSubtitle = v.findViewById(R.id.tvELFrontSubtitle)
        tvFrontBody     = v.findViewById(R.id.tvELFrontBody)
        btnListen       = v.findViewById(R.id.btnELListen)
        cardBack            = v.findViewById(R.id.cardELBack)
        tvBackTag           = v.findViewById(R.id.tvELBackTag)
        tvBackContent       = v.findViewById(R.id.tvELBackContent)
        tvBackExtra         = v.findViewById(R.id.tvELBackExtra)
        etELUserExample     = v.findViewById(R.id.etELUserExample)
        btnELSaveExample    = v.findViewById(R.id.btnELSaveExample)
        btnELClearExample   = v.findViewById(R.id.btnELClearExample)
        tvELExampleFeedback = v.findViewById(R.id.tvELExampleFeedback)
        btnHard         = v.findViewById(R.id.btnELHard)
        btnGood         = v.findViewById(R.id.btnELGood)
        btnEasy         = v.findViewById(R.id.btnELEasy)
        btnNext         = v.findViewById(R.id.btnELNext)
        layoutQuiz      = v.findViewById(R.id.layoutELQuiz)
        tvQuizQuestion  = v.findViewById(R.id.tvELQuizQuestion)
        btnOpt1         = v.findViewById(R.id.btnELOpt1)
        btnOpt2         = v.findViewById(R.id.btnELOpt2)
        btnOpt3         = v.findViewById(R.id.btnELOpt3)
        btnOpt4         = v.findViewById(R.id.btnELOpt4)
        tvQuizFeedback  = v.findViewById(R.id.tvELQuizFeedback)
        btnQuizNext     = v.findViewById(R.id.btnELQuizNext)
        btnToggleMode   = v.findViewById(R.id.btnELToggleMode)
    }

    // ── Progress ────────────────────────────────────────────────────────

    private fun saveProgress() {
        try {
            requireContext().getSharedPreferences("el_progress", Context.MODE_PRIVATE).edit().apply {
                putString("section", currentSection); putInt("index", currentIndex); commit()
            }
        } catch (_: Exception) {}
    }

    private fun loadProgress() {
        try {
            val p = requireContext().getSharedPreferences("el_progress", Context.MODE_PRIVATE)
            currentSection = p.getString("section", "Verbos") ?: "Verbos"
            currentIndex   = p.getInt("index", 0)
        } catch (_: Exception) { currentSection = "Verbos"; currentIndex = 0 }
    }

    // ── User examples ───────────────────────────────────────────────────

    private fun currentCardKey(): String {
        val list = cardList()
        if (list.isEmpty()) return "unknown"
        val i = currentIndex % list.size
        return when (currentSection) {
            "Verbos"          -> "verb_ex_${(list[i] as VerbCard).infinitive}"
            "Gramática"       -> "grammar_ex_${(list[i] as GrammarCard).tense}"
            "Phrasal Verbs"   -> "pv_ex_${(list[i] as PhrasalVerbCard).phrase}"
            "Auxiliares"      -> "aux_ex_${(list[i] as AuxiliaryCard).auxiliary}"
            "Uso del GET"     -> "get_ex_${(list[i] as GetCard).expression}"
            "Preposiciones"   -> "prep_ex_${(list[i] as PrepositionCard).preposition}"  // ✅ NUEVO
            "Adjetivos"       -> "adj_ex_${(list[i] as AdjectiveCard).adjective}"        // ✅ NUEVO
            else              -> "card_ex_$i"
        }
    }

    private fun saveUserExample() {
        val text = etELUserExample.text.toString().trim()
        if (text.isEmpty()) { showExampleFeedback("⚠️ Escribe algo antes de guardar", true); return }
        try {
            requireContext().getSharedPreferences(PREFS_EXAMPLES, Context.MODE_PRIVATE)
                .edit().putString(currentCardKey(), text).apply()
            showExampleFeedback("✅ ¡Ejemplo guardado! +3 XP", false)
            hideKeyboard()
            (activity as? MainActivity)?.addXP(3)
        } catch (_: Exception) { showExampleFeedback("❌ No se pudo guardar", true) }
    }

    private fun loadUserExample() {
        try {
            val saved = requireContext().getSharedPreferences(PREFS_EXAMPLES, Context.MODE_PRIVATE)
                .getString(currentCardKey(), "") ?: ""
            etELUserExample.setText(saved)
            tvELExampleFeedback.visibility = View.GONE
        } catch (_: Exception) { etELUserExample.setText("") }
    }

    private fun clearUserExample() {
        try {
            requireContext().getSharedPreferences(PREFS_EXAMPLES, Context.MODE_PRIVATE)
                .edit().remove(currentCardKey()).apply()
        } catch (_: Exception) {}
        etELUserExample.setText("")
        showExampleFeedback("🗑 Ejemplo borrado", false)
        hideKeyboard()
    }

    private fun showExampleFeedback(msg: String, isError: Boolean) {
        tvELExampleFeedback.text = msg
        tvELExampleFeedback.setTextColor(
            if (isError) resources.getColor(android.R.color.holo_orange_light, null)
            else resources.getColor(R.color.teal_accent, null)
        )
        tvELExampleFeedback.visibility = View.VISIBLE
        tvELExampleFeedback.postDelayed({ if (isAdded) tvELExampleFeedback.visibility = View.GONE }, 3000)
    }

    private fun hideKeyboard() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(etELUserExample.windowToken, 0)
    }

    // ── Init ────────────────────────────────────────────────────────────

    private fun initTts() {
        tts = TextToSpeech(requireContext()) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (ttsReady) tts.language = Locale.US
        }
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(requireContext(), R.layout.spinner_item_white, EL_SECTIONS)
        adapter.setDropDownViewResource(R.layout.spinner_item_white)
        spinnerSection.adapter = adapter
        val saved = EL_SECTIONS.indexOf(currentSection)
        if (saved >= 0) spinnerSection.setSelection(saved, false)
        spinnerSection.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>, v: View?, pos: Int, id: Long) {
                val n = EL_SECTIONS[pos]
                if (n != currentSection) {
                    currentSection = n; currentIndex = 0; selectedTense = 0; quizMode = false
                    exitQuizMode(); loadCard(); saveProgress()
                }
            }
            override fun onNothingSelected(p: AdapterView<*>) {}
        }
    }

    private fun setupListeners() {
        btnPrev.setOnClickListener        { AnimationHelper.onClickAnimation(btnPrev, requireContext()); goBack() }
        btnNextArrow.setOnClickListener   { AnimationHelper.onClickAnimation(btnNextArrow, requireContext()); advance() }
        cardFront.setOnClickListener      { if (!flipped && !quizMode) { AnimationHelper.flashcardFlipAnimation(cardFront); cardFront.postDelayed({ flipCard() }, 150) } }
        btnListen.setOnClickListener      { AnimationHelper.onClickAnimation(btnListen, requireContext()); speakCurrentCard() }
        btnHard.setOnClickListener        { AnimationHelper.flashcardBounceAnimation(btnHard); recordAnswer(AnswerQuality.HARD); advance() }
        btnGood.setOnClickListener        { AnimationHelper.flashcardBounceAnimation(btnGood); recordAnswer(AnswerQuality.GOOD); (activity as? MainActivity)?.addXP(5); advance() }
        btnEasy.setOnClickListener        { AnimationHelper.flashcardBounceAnimation(btnEasy); recordAnswer(AnswerQuality.EASY); (activity as? MainActivity)?.addXP(8); advance() }
        btnNext.setOnClickListener        { AnimationHelper.onClickAnimation(btnNext, requireContext()); advance() }
        btnToggleMode.setOnClickListener  { AnimationHelper.onClickAnimation(btnToggleMode, requireContext()); quizMode = !quizMode; if (quizMode) enterQuizMode() else exitQuizMode() }
        btnQuizNext.setOnClickListener    { advance(); loadQuiz() }
        btnELSaveExample.setOnClickListener  { AnimationHelper.onClickAnimation(btnELSaveExample, requireContext()); saveUserExample() }
        btnELClearExample.setOnClickListener { AnimationHelper.onClickAnimation(btnELClearExample, requireContext()); clearUserExample() }
    }

    // ── Card loading ────────────────────────────────────────────────────

    // ✅ FIX 1: cardList() — añadidos casos Preposiciones y Adjetivos
    private fun cardList(): List<Any> = when (currentSection) {
        "Verbos"        -> VERB_CARDS
        "Gramática"     -> GRAMMAR_CARDS
        "Phrasal Verbs" -> PHRASAL_VERBS
        "Auxiliares"    -> AUXILIARY_CARDS
        "Uso del GET"   -> GET_CARDS
        "Preposiciones" -> PREPOSITION_CARDS   // ✅ NUEVO
        "Adjetivos"     -> ADJECTIVE_CARDS     // ✅ NUEVO
        else            -> VERB_CARDS
    }

    private fun loadCard() {
        val list = cardList(); if (list.isEmpty()) return
        flipped = false; cardFront.visibility = View.VISIBLE; cardBack.visibility = View.GONE; showRatingButtons(false)
        val i = currentIndex % list.size
        tvCounter.text = "${i + 1} / ${list.size}"; tvSectionLabel.text = currentSection; resetCardTransform()

        // ✅ FIX 2: loadCard() when — añadidos casos Preposiciones y Adjetivos
        when (currentSection) {
            "Verbos"        -> loadVerbCard(list[i] as VerbCard)
            "Gramática"     -> loadGrammarCard(list[i] as GrammarCard)
            "Phrasal Verbs" -> loadPhrasalCard(list[i] as PhrasalVerbCard)
            "Auxiliares"    -> loadAuxCard(list[i] as AuxiliaryCard)
            "Uso del GET"   -> loadGetCard(list[i] as GetCard)
            "Preposiciones" -> loadPrepositionCard(list[i] as PrepositionCard)  // ✅ NUEVO
            "Adjetivos"     -> loadAdjectiveCard(list[i] as AdjectiveCard)      // ✅ NUEVO
        }
        btnListen.postDelayed({ if (ttsReady && isAdded) speakCurrentCard() }, 500)
        if (quizMode) loadQuiz()
    }

    private fun loadVerbCard(v: VerbCard) {
        tvFrontTag.text = "VERBO IRREGULAR"; tvFrontTitle.text = v.infinitive; tvFrontSubtitle.text = v.spanish
        tvFrontBody.text = "📌 ${v.infinitive}  •  ${v.pastSimple}  •  ${v.pastParticiple}\n\n" + buildTenseBlock(v)
        tvBackTag.text = "CONJUGACIÓN COMPLETA"; tvBackContent.text = buildFullConjugation(v)
        tvBackExtra.text =
            "💬 ${v.examplePresent}\n    🇪🇸 ${v.examplePresentEs}\n\n" +
                    "💬 ${v.examplePast}\n    🇪🇸 ${v.examplePastEs}\n\n" +
                    "💬 ${v.exampleFuture}\n    🇪🇸 ${v.exampleFutureEs}\n\n" +
                    "💬 ${v.examplePerfect}\n    🇪🇸 ${v.examplePerfectEs}"
    }

    private fun buildTenseBlock(v: VerbCard): String = when (selectedTense) {
        0 -> "🟢 Present\nSimple: He ${v.presentSimple}\nContinuous: He ${v.presentContinuous}\nPerfect: He ${v.presentPerfect}"
        1 -> "🔵 Past\nSimple: He ${v.pastSimple}\nContinuous: He ${v.pastContinuous}\nPerfect: He ${v.pastPerfect}"
        2 -> "🟡 Future\nSimple: He ${v.futureSimple}\nContinuous: He will be ${v.infinitive.infinitiveToGerund()}ing"
        3 -> "🔴 Conditional\nHe ${v.conditional}\nHe would have ${v.pastParticiple}"
        else -> buildFullConjugation(v)
    }

    private fun buildFullConjugation(v: VerbCard): String =
        "Base form: ${v.infinitive}\nPast simple: ${v.pastSimple}\nPast participle: ${v.pastParticiple}\n\n" +
                "✦ Present simple (he/she/it): ${v.presentSimple}\n✦ Present continuous: ${v.presentContinuous}\n" +
                "✦ Present perfect: ${v.presentPerfect}\n✦ Past simple: ${v.pastSimple}\n" +
                "✦ Past continuous: ${v.pastContinuous}\n✦ Past perfect: ${v.pastPerfect}\n" +
                "✦ Future simple: ${v.futureSimple}\n✦ Conditional: ${v.conditional}"

    private fun loadGrammarCard(g: GrammarCard) {
        tvFrontTag.text = "GRAMMAR"; tvFrontTitle.text = g.tense; tvFrontSubtitle.text = g.spanishName
        tvFrontBody.text = "📌 ${g.use}\n\n✅ + ${g.structurePositive}\n❌ − ${g.structureNegative}\n❓ ? ${g.structureQuestion}\n\n⏱ Signal words: ${g.signalWords}"
        tvBackTag.text = "EJEMPLOS + TIP"
        tvBackContent.text =
            "✅  ${g.examplePositive}\n    🇪🇸 ${g.examplePositiveEs}\n\n" +
                    "❌  ${g.exampleNegative}\n    🇪🇸 ${g.exampleNegativeEs}\n\n" +
                    "❓  ${g.exampleQuestion}\n    🇪🇸 ${g.exampleQuestionEs}"
        tvBackExtra.text = "💡 ${g.tip}"
    }

    private fun loadPhrasalCard(p: PhrasalVerbCard) {
        tvFrontTag.text = "PHRASAL VERB"; tvFrontTitle.text = p.phrase; tvFrontSubtitle.text = "🇪🇸 ${p.spanish}"
        tvFrontBody.text = "💬 ${p.example1}"
        tvBackTag.text = "SIGNIFICADO + EJEMPLOS"
        tvBackContent.text =
            "🇪🇸  ${p.spanish}\n\n" +
                    "✦  ${p.example1}\n    🇪🇸 ${p.example1Es}\n\n" +
                    "✦  ${p.example2}\n    🇪🇸 ${p.example2Es}"
        tvBackExtra.text = "📂 Categoría: ${p.category}"
    }

    private fun loadAuxCard(a: AuxiliaryCard) {
        tvFrontTag.text = "AUXILIAR MODAL"; tvFrontTitle.text = a.auxiliary; tvFrontSubtitle.text = a.spanish
        tvFrontBody.text = "📌 ${a.mainUse}\n\n" + a.uses.joinToString("\n") { "• $it" }
        tvBackTag.text = "EJEMPLOS"
        tvBackContent.text =
            "✅  ${a.examplePositive}\n    🇪🇸 ${a.examplePositiveEs}\n\n" +
                    "❌  ${a.exampleNegative}\n    🇪🇸 ${a.exampleNegativeEs}\n\n" +
                    "❓  ${a.exampleQuestion}\n    🇪🇸 ${a.exampleQuestionEs}"
        tvBackExtra.text = "💡 ${a.notes}"
    }

    private fun loadGetCard(g: GetCard) {
        tvFrontTag.text = "USO DEL GET · ${g.category.uppercase()}"; tvFrontTitle.text = g.expression; tvFrontSubtitle.text = "🇪🇸 ${g.spanish}"
        tvFrontBody.text = "💬 ${g.example1}"
        tvBackTag.text = "SIGNIFICADO + EJEMPLOS"
        tvBackContent.text =
            "🇪🇸  ${g.spanish}\n\n" +
                    "✦  ${g.example1}\n    🇪🇸 ${g.example1Es}\n\n" +
                    "✦  ${g.example2}\n    🇪🇸 ${g.example2Es}"
        tvBackExtra.text = "📂 Uso: ${g.category}"
    }

    // ✅ NUEVO: Renderizado de tarjeta de Preposición
    private fun loadPrepositionCard(p: PrepositionCard) {
        tvFrontTag.text = "PREPOSICIÓN"
        tvFrontTitle.text = p.preposition
        tvFrontSubtitle.text = "🇪🇸 ${p.spanishMeaning}"
        tvFrontBody.text = p.mainUses.joinToString("\n") { "• $it" }

        tvBackTag.text = "EJEMPLOS + ERRORES COMUNES"
        tvBackContent.text =
            "⏰ Tiempo:\n${p.exampleTime}\n    🇪🇸 ${p.exampleTimeEs}\n\n" +
                    "📍 Lugar:\n${p.examplePlace}\n    🇪🇸 ${p.examplePlaceEs}\n\n" +
                    "📌 Otro:\n${p.exampleOther}\n    🇪🇸 ${p.exampleOtherEs}"
        tvBackExtra.text = "⚠️ Error frecuente: ${p.commonMistake}\n\n💡 ${p.tip}"
    }

    // ✅ NUEVO: Renderizado de tarjeta de Adjetivo
    private fun loadAdjectiveCard(a: AdjectiveCard) {
        tvFrontTag.text = "ADJETIVO · ${a.type.uppercase()}"
        tvFrontTitle.text = a.adjective
        tvFrontSubtitle.text = "🇪🇸 ${a.spanish}"
        tvFrontBody.text =
            "📊 Comparativo: ${a.comparative}\n" +
                    "🏆 Superlativo: ${a.superlative}\n\n" +
                    "✅ ${a.posPositive}\n    🇪🇸 ${a.posPositiveEs}"

        tvBackTag.text = "GRADACIÓN + COLOCACIONES"
        tvBackContent.text =
            "✅  ${a.posPositive}\n    🇪🇸 ${a.posPositiveEs}\n\n" +
                    "❌  ${a.posNegative}\n    🇪🇸 ${a.posNegativeEs}\n\n" +
                    "📈  ${a.posComparative}\n    🇪🇸 ${a.posComparativeEs}\n\n" +
                    "🏆  ${a.posSuperlative}\n    🇪🇸 ${a.posSuperlativeEs}"
        tvBackExtra.text = "🔗 Colocaciones: ${a.commonCollocations}\n\n💡 ${a.tip}"
    }

    // ── Quiz ────────────────────────────────────────────────────────────

    private fun enterQuizMode() {
        btnToggleMode.text = "📖 Study Mode"; cardFront.visibility = View.GONE; cardBack.visibility = View.GONE
        layoutQuiz.visibility = View.VISIBLE; showRatingButtons(false); loadQuiz()
    }

    private fun exitQuizMode() {
        btnToggleMode.text = "🎯 Practice Mode"; layoutQuiz.visibility = View.GONE
        cardFront.visibility = View.VISIBLE; cardBack.visibility = View.GONE; showRatingButtons(false); loadCard()
    }

    private fun loadQuiz() {
        val list = cardList(); if (list.size < 4) return
        val i = currentIndex % list.size
        tvQuizFeedback.visibility = View.GONE; btnQuizNext.visibility = View.GONE
        listOf(btnOpt1, btnOpt2, btnOpt3, btnOpt4).forEach { it.isEnabled = true; it.setBackgroundResource(R.drawable.bg_btn_ghost) }

        // ✅ FIX 3: loadQuiz() when — añadidos casos Preposiciones y Adjetivos
        when (currentSection) {
            "Verbos"        -> buildVerbQuiz(list, i)
            "Gramática"     -> buildGrammarQuiz(list, i)
            "Phrasal Verbs" -> buildPhrasalQuiz(list, i)
            "Auxiliares"    -> buildAuxQuiz(list, i)
            "Uso del GET"   -> buildGetQuiz(list, i)
            "Preposiciones" -> buildPrepositionQuiz(list, i)  // ✅ NUEVO
            "Adjetivos"     -> buildAdjectiveQuiz(list, i)    // ✅ NUEVO
        }
    }

    private fun buildVerbQuiz(list: List<Any>, i: Int) {
        val c = list[i] as VerbCard; tvQuizQuestion.text = "¿Cuál es el Past Simple de «${c.infinitive}»?"
        setQuizOptions(c.pastSimple, list.filter { it != c }.shuffled().take(3).map { (it as VerbCard).pastSimple })
    }
    private fun buildGrammarQuiz(list: List<Any>, i: Int) {
        val c = list[i] as GrammarCard; tvQuizQuestion.text = "¿Qué tiempo verbal es «${c.tense}»?"
        setQuizOptions(c.spanishName, list.filter { it != c }.shuffled().take(3).map { (it as GrammarCard).spanishName })
    }
    private fun buildPhrasalQuiz(list: List<Any>, i: Int) {
        val c = list[i] as PhrasalVerbCard; tvQuizQuestion.text = "¿Qué significa «${c.phrase}»?"
        setQuizOptions(c.spanish, list.filter { it != c }.shuffled().take(3).map { (it as PhrasalVerbCard).spanish })
    }
    private fun buildAuxQuiz(list: List<Any>, i: Int) {
        val c = list[i] as AuxiliaryCard; tvQuizQuestion.text = "El auxiliar «${c.auxiliary}» significa en español:"
        setQuizOptions(c.spanish, list.filter { it != c }.shuffled().take(3).map { (it as AuxiliaryCard).spanish })
    }
    private fun buildGetQuiz(list: List<Any>, i: Int) {
        val c = list[i] as GetCard; tvQuizQuestion.text = "¿Qué significa «${c.expression}»?"
        setQuizOptions(c.spanish, list.filter { it != c }.shuffled().take(3).map { (it as GetCard).spanish })
    }

    // ✅ NUEVO: Quiz de Preposiciones
    private fun buildPrepositionQuiz(list: List<Any>, i: Int) {
        val c = list[i] as PrepositionCard
        tvQuizQuestion.text = "La preposición «${c.preposition}» significa:"
        setQuizOptions(
            c.spanishMeaning,
            list.filter { it != c }.shuffled().take(3).map { (it as PrepositionCard).spanishMeaning }
        )
    }

    // ✅ NUEVO: Quiz de Adjetivos
    private fun buildAdjectiveQuiz(list: List<Any>, i: Int) {
        val c = list[i] as AdjectiveCard
        tvQuizQuestion.text = "¿Cuál es el superlativo de «${c.adjective}»?"
        setQuizOptions(
            c.superlative,
            list.filter { it != c && (it as AdjectiveCard).superlative != "—" }
                .shuffled().take(3).map { (it as AdjectiveCard).superlative }
        )
    }

    private fun setQuizOptions(correct: String, wrong: List<String>) {
        val opts = (wrong.take(3) + correct).shuffled()
        val btns = listOf(btnOpt1, btnOpt2, btnOpt3, btnOpt4)
        opts.forEachIndexed { i, t -> btns[i].text = t; btns[i].setOnClickListener { b -> handleQuizAnswer((b as Button).text == correct, correct, btns) } }
    }

    private fun handleQuizAnswer(correct: Boolean, correctText: String, buttons: List<Button>) {
        buttons.forEach { b -> b.isEnabled = false
            if (b.text == correctText) b.setBackgroundResource(R.drawable.bg_btn_correct)
            else if (!correct) b.setBackgroundResource(R.drawable.bg_btn_wrong)
        }
        tvQuizFeedback.text = if (correct) "✅ ¡Correcto!" else "❌ La respuesta era: $correctText"
        tvQuizFeedback.visibility = View.VISIBLE; btnQuizNext.visibility = View.VISIBLE
        if (correct) (activity as? MainActivity)?.addXP(5)
    }

    // ── Flip ────────────────────────────────────────────────────────────

    private fun flipCard() {
        flipped = true; cardFront.visibility = View.GONE; cardBack.visibility = View.VISIBLE
        showRatingButtons(true)
        loadUserExample()
        saveProgress()
    }

    private fun flipBack() {
        flipped = false; hideKeyboard()
        cardFront.visibility = View.VISIBLE; cardBack.visibility = View.GONE
        showRatingButtons(false); saveProgress()
    }

    private fun showRatingButtons(show: Boolean) {
        val vis = if (show) View.VISIBLE else View.GONE
        btnHard.visibility = vis; btnGood.visibility = vis; btnEasy.visibility = vis; btnNext.visibility = vis
    }

    // ── Navigation ──────────────────────────────────────────────────────

    private fun advance() {
        val size = cardList().size; if (size == 0) return; hideKeyboard()
        val cur = if (quizMode) layoutQuiz else if (flipped) cardBack else cardFront
        AnimationHelper.fadeOut(cur, 150)
        cur.postDelayed({ currentIndex = (currentIndex + 1) % size; loadCard(); AnimationHelper.fadeIn(if (quizMode) layoutQuiz else cardFront, 150); saveProgress() }, 150)
    }

    private fun goBack() {
        val size = cardList().size; if (size == 0) return; hideKeyboard()
        val cur = if (quizMode) layoutQuiz else if (flipped) cardBack else cardFront
        AnimationHelper.fadeOut(cur, 150)
        cur.postDelayed({ currentIndex = if (currentIndex - 1 < 0) size - 1 else currentIndex - 1; loadCard(); AnimationHelper.fadeIn(if (quizMode) layoutQuiz else cardFront, 150); saveProgress() }, 150)
    }

    // ── TTS ─────────────────────────────────────────────────────────────

    private fun speakCurrentCard() {
        if (!ttsReady || !isAdded) return
        val list = cardList(); if (list.isEmpty()) return
        val i = currentIndex % list.size
        val text = when (currentSection) {
            "Verbos"        -> (list[i] as VerbCard).infinitive
            "Gramática"     -> (list[i] as GrammarCard).examplePositive
            "Phrasal Verbs" -> (list[i] as PhrasalVerbCard).phrase
            "Auxiliares"    -> (list[i] as AuxiliaryCard).examplePositive
            "Uso del GET"   -> (list[i] as GetCard).example1
            "Preposiciones" -> (list[i] as PrepositionCard).exampleTime    // ✅ NUEVO
            "Adjetivos"     -> (list[i] as AdjectiveCard).posPositive       // ✅ NUEVO
            else -> ""
        }
        if (text.isNotBlank()) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "el_tts")
    }

    // ── Helpers ─────────────────────────────────────────────────────────

    private fun recordAnswer(quality: AnswerQuality) {
        val list = cardList(); if (list.isEmpty()) return
        val i = currentIndex % list.size

        // ✅ FIX 4: recordAnswer() when — añadidos casos Preposiciones y Adjetivos
        val key = when (currentSection) {
            "Verbos"        -> "verb_${(list[i] as VerbCard).infinitive}"
            "Gramática"     -> "grammar_${(list[i] as GrammarCard).tense}"
            "Phrasal Verbs" -> "pv_${(list[i] as PhrasalVerbCard).phrase}"
            "Auxiliares"    -> "aux_${(list[i] as AuxiliaryCard).auxiliary}"
            "Uso del GET"   -> "get_${(list[i] as GetCard).expression}"
            "Preposiciones" -> "prep_${(list[i] as PrepositionCard).preposition}"  // ✅ NUEVO
            "Adjetivos"     -> "adj_${(list[i] as AdjectiveCard).adjective}"        // ✅ NUEVO
            else            -> "card_$i"
        }
        SpacedRepetition.recordAnswer(requireContext(), key, quality)
    }

    private fun resetCardTransform() {
        listOf(cardFront, cardBack).forEach { c ->
            c.translationX = 0f; c.translationY = 0f; c.rotation = 0f
            c.rotationY = 0f; c.scaleX = 1f; c.scaleY = 1f; c.alpha = 1f
        }
    }
}

private fun String.infinitiveToGerund(): String {
    if (endsWith("ie")) return dropLast(2) + "y"
    if (endsWith("e") && length > 2) return dropLast(1)
    return this
}