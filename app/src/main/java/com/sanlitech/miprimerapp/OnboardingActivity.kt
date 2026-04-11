package com.sanlitech.miprimerapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.method.ScrollingMovementMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2

class OnboardingActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var dotsLayout: LinearLayout
    private lateinit var btnNext: Button
    private lateinit var btnSkip: TextView

    private val totalSlides = 6

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        viewPager  = findViewById(R.id.viewPagerOnboarding)
        dotsLayout = findViewById(R.id.dotsLayout)
        btnNext    = findViewById(R.id.btnOnboardingNext)
        btnSkip    = findViewById(R.id.btnOnboardingSkip)

        viewPager.adapter = OnboardingPagerAdapter()
        setupDots(0)

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                setupDots(position)
                if (position == totalSlides - 1) {
                    btnNext.text = "¡Empezar!"
                    btnSkip.visibility = View.INVISIBLE
                } else {
                    btnNext.text = "Siguiente  →"
                    btnSkip.visibility = View.VISIBLE
                }
            }
        })

        btnNext.setOnClickListener {
            val current = viewPager.currentItem
            if (current < totalSlides - 1) viewPager.currentItem = current + 1
            else finishOnboarding()
        }

        btnSkip.setOnClickListener { finishOnboarding() }
    }

    private fun finishOnboarding() {
        TutorialManager.markOnboardingDone(this)
        startActivity(Intent(this, MainActivity::class.java))
        finish()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    private fun setupDots(activeIndex: Int) {
        dotsLayout.removeAllViews()
        for (i in 0 until totalSlides) {
            val dot = View(this).apply {
                val size   = if (i == activeIndex) 28 else 18
                val params = LinearLayout.LayoutParams(size.dp, size.dp / 2)
                params.marginStart = 6; params.marginEnd = 6
                layoutParams = params
                background = ContextCompat.getDrawable(
                    this@OnboardingActivity,
                    if (i == activeIndex) R.drawable.dot_active else R.drawable.dot_inactive
                )
            }
            dotsLayout.addView(dot)
        }
    }

    private val Int.dp: Int get() = (this * resources.displayMetrics.density).toInt()

    inner class OnboardingPagerAdapter : FragmentStateAdapter(this) {
        override fun getItemCount() = totalSlides
        override fun createFragment(position: Int): Fragment = when (position) {
            0 -> OnboardingWelcomeFragment()
            1 -> OnboardingLearningFragment()
            2 -> OnboardingShadowingFragment()
            3 -> OnboardingPhoneticFragment()
            4 -> OnboardingWritingFlashcardFragment()
            5 -> OnboardingXpFragment()
            else -> OnboardingWelcomeFragment()
        }
    }
}

// ══════════════════════════════════════════════════════════════════════════
//  SLIDE 0 — Bienvenida
// ══════════════════════════════════════════════════════════════════════════
class OnboardingWelcomeFragment : Fragment() {
    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        i.inflate(R.layout.fragment_onboarding_slide, c, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<TextView>(R.id.tvSlideEmoji).text = "👋"
        view.findViewById<TextView>(R.id.tvSlideTitle).text = "¡Bienvenido a Mimicry Speak!"
        view.findViewById<TextView>(R.id.tvSlideDescription).text =
            "Aprende inglés hablando desde el primer día.\n\n" +
                    "5 secciones diseñadas para que tu pronunciación, " +
                    "escritura y vocabulario mejoren de forma natural.\n\n" +
                    "Desliza para ver cómo funciona cada una 👉"
    }
}

// ══════════════════════════════════════════════════════════════════════════
//  SLIDE 1 — Learning con IA intercalada (demo interactiva renovada)
//
//  Muestra el nuevo flujo:
//    Paso 0 — 5 lecciones estáticas del pool
//    Paso 1 — Al terminar 5, la IA detecta el tema y genera 5 más (gratis)
//    Paso 2 — Feedback de IA sobre la respuesta del usuario
//    Paso 3 — Vista del badge de IA con contadores
// ══════════════════════════════════════════════════════════════════════════
class OnboardingLearningFragment : Fragment() {

    private val handler = Handler(Looper.getMainLooper())

    // ── Demo de lecciones estáticas ───────────────────────────────────────
    private val staticLessons = listOf(
        "¿Cómo presentas a un amigo?" to "This is my friend, Carlos.",
        "¿Cómo dices que trabajas desde casa?" to "I work from home.",
        "¿Cómo preguntas la hora?" to "What time is it, please?",
        "¿Cómo pides la cuenta en un restaurante?" to "Could I have the bill, please?",
        "¿Cómo dices que te gusta viajar?" to "I really enjoy travelling."
    )

    // ── Demo de lecciones IA generadas sobre el tema detectado ────────────
    private val aiLessons = listOf(
        "🤖 IA · ¿Cómo describes tu rutina diaria?" to "I usually wake up at 7 and start work by 9.",
        "🤖 IA · ¿Cómo invitas a alguien a salir?" to "Would you like to grab a coffee sometime?",
        "🤖 IA · ¿Cómo dices que estás ocupado?" to "I'm a bit tied up right now, can we talk later?"
    )

    // ── Estado de la demo ─────────────────────────────────────────────────
    private var demoStep       = 0   // 0=estáticas 1=generando 2=IA 3=feedback
    private var lessonIndex    = 0
    private var showingAI      = false

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        i.inflate(R.layout.fragment_onboarding_learning, c, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        // ── Referencias ────────────────────────────────────────────────
        val tvBadge         = view.findViewById<TextView>(R.id.tvDemoBadge)
        val tvQuestion      = view.findViewById<TextView>(R.id.tvDemoQuestion)
        val btnListen       = view.findViewById<Button>(R.id.btnDemoListen)
        val btnSpeak        = view.findViewById<Button>(R.id.btnDemoSpeak)
        val cardAnswer      = view.findViewById<CardView>(R.id.cardDemoAnswer)
        val tvAnswer        = view.findViewById<TextView>(R.id.tvDemoAnswer)
        val cardResult      = view.findViewById<CardView>(R.id.cardDemoResult)
        val tvResult        = view.findViewById<TextView>(R.id.tvDemoResult)
        val tvHint          = view.findViewById<TextView>(R.id.tvDemoHint)
        val cardAIEvent     = view.findViewById<CardView>(R.id.cardDemoAIEvent)
        val tvAIEvent       = view.findViewById<TextView>(R.id.tvDemoAIEvent)
        val btnAIGenerate   = view.findViewById<Button>(R.id.btnDemoAIGenerate)
        val tvAIFeedback    = view.findViewById<TextView>(R.id.tvDemoAIFeedback)

        // ── Estado inicial ─────────────────────────────────────────────
        cardAnswer.visibility  = View.GONE
        cardResult.visibility  = View.GONE
        cardAIEvent.visibility = View.GONE
        tvAIFeedback.visibility = View.GONE

        fun loadLesson() {
            val pool  = if (showingAI) aiLessons else staticLessons
            val pair  = pool[lessonIndex % pool.size]
            val total = if (showingAI) aiLessons.size else staticLessons.size

            // Badge
            tvBadge.text = if (showingAI)
                "🤖 Lección IA · ${lessonIndex + 1}/$total · Tema: Daily life & routines · 5 gen. disponibles"
            else
                "📚 Lección ${lessonIndex + 1}/$total · IA en ${staticLessons.size - lessonIndex} lecciones · 5 gen. disponibles"

            tvQuestion.text         = pair.first
            cardAnswer.visibility   = View.GONE
            cardResult.visibility   = View.GONE
            tvAIFeedback.visibility = View.GONE
            cardAIEvent.visibility  = View.GONE
            btnListen.text          = "🔊 Escuchar"
            btnSpeak.text           = "🎤 Responder"
            tvHint.text             = "Toca 🔊 para escuchar, luego 🎤 para responder"
            demoStep = 0
        }

        // ── Botón escuchar ─────────────────────────────────────────────
        btnListen.setOnClickListener {
            if (demoStep == 0) {
                btnListen.text = "🔊 Reproduciendo..."
                tvHint.text    = "Ahora toca 🎤 para responder"
                handler.postDelayed({
                    if (isAdded) { btnListen.text = "🔊 Escuchar"; demoStep = 1 }
                }, 1400)
            }
        }

        // ── Botón hablar / siguiente ────────────────────────────────────
        btnSpeak.setOnClickListener {
            when (demoStep) {
                1 -> {
                    // Simular respuesta oral
                    btnSpeak.text = "🎤 Escuchando..."
                    tvHint.text   = "Procesando tu respuesta..."
                    handler.postDelayed({
                        if (!isAdded) return@postDelayed
                        val pair = if (showingAI) aiLessons[lessonIndex % aiLessons.size]
                        else staticLessons[lessonIndex % staticLessons.size]

                        btnSpeak.text          = "➡️ Siguiente lección"
                        cardAnswer.visibility  = View.VISIBLE
                        tvAnswer.text          = "📝 Respuesta modelo:\n\"${pair.second}\""
                        cardResult.visibility  = View.VISIBLE
                        tvResult.text          = "🟢 Muy bien  ·  Similitud: 88%  ·  +7 XP"

                        // Feedback IA
                        tvAIFeedback.visibility = View.VISIBLE
                        tvAIFeedback.text       = "⏳ Analizando tu respuesta con IA…"
                        handler.postDelayed({
                            if (isAdded) tvAIFeedback.text =
                                "🤖 ¡Bien pronunciado! Recuerda la contracción natural: \"I'd\" suena más fluido que \"I would\"."
                        }, 1200)

                        tvHint.text = "¡Así funciona cada lección! Toca ➡️ para avanzar"
                        demoStep = 2
                    }, 1600)
                }
                2 -> {
                    // Avanzar a siguiente lección
                    val nextIndex = lessonIndex + 1

                    // ¿Completó las 5 estáticas? → mostrar evento de IA
                    if (!showingAI && nextIndex >= staticLessons.size) {
                        lessonIndex = 0
                        demoStep    = 3

                        // Ocultar botones normales temporalmente
                        cardAnswer.visibility   = View.GONE
                        cardResult.visibility   = View.GONE
                        tvAIFeedback.visibility = View.GONE
                        btnListen.visibility    = View.GONE
                        btnSpeak.visibility     = View.GONE

                        // Mostrar tarjeta del evento IA
                        cardAIEvent.visibility = View.VISIBLE
                        tvAIEvent.text =
                            "🎉 ¡Completaste 5 lecciones de Daily life & routines!\n\n" +
                                    "🤖 La IA detectó tu tema y puede generar 5 lecciones personalizadas.\n\n" +
                                    "✅ Primera batch del día: ¡GRATIS!\n" +
                                    "📊 Generaciones restantes hoy: 5 / 5"
                        btnAIGenerate.text       = "🤖 Generar lecciones IA (gratis)"
                        btnAIGenerate.visibility = View.VISIBLE
                        tvHint.text = "¡Así funciona el sistema de IA intercalada!"
                        tvBadge.text = "⏳ La IA está lista para generar lecciones de tu tema…"
                    } else {
                        lessonIndex = nextIndex % (if (showingAI) aiLessons.size else staticLessons.size)
                        loadLesson()
                    }
                }
            }
        }

        // ── Botón generar lecciones IA ──────────────────────────────────
        btnAIGenerate.setOnClickListener {
            btnAIGenerate.isEnabled = false
            btnAIGenerate.text      = "⏳ Generando…"
            tvAIEvent.text          =
                "🤖 Generando 3 lecciones sobre:\n\"Daily life & routines\"\n\n" +
                        "Nivel: Beginner · Modelo: llama-3.1-8b"
            tvHint.text = "La IA está creando lecciones personalizadas para ti…"

            handler.postDelayed({
                if (!isAdded) return@postDelayed
                cardAIEvent.visibility  = View.GONE
                btnAIGenerate.visibility = View.GONE
                btnListen.visibility    = View.VISIBLE
                btnSpeak.visibility     = View.VISIBLE
                btnAIGenerate.isEnabled = true

                showingAI   = true
                lessonIndex = 0
                loadLesson()
                tvHint.text = "✨ ¡Lecciones IA intercaladas! Practica como antes."
            }, 2000)
        }

        // ── Carga inicial ──────────────────────────────────────────────
        loadLesson()
    }

    override fun onDestroyView() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroyView()
    }
}

// ══════════════════════════════════════════════════════════════════════════
//  SLIDE 2 — Shadowing (demo interactiva)
// ══════════════════════════════════════════════════════════════════════════
class OnboardingShadowingFragment : Fragment() {

    private val handler = Handler(Looper.getMainLooper())
    private var step = 0

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        i.inflate(R.layout.fragment_onboarding_shadowing, c, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val tvUS       = view.findViewById<TextView>(R.id.tvDemoUS)
        val tvUK       = view.findViewById<TextView>(R.id.tvDemoUK)
        val tvPhrase   = view.findViewById<TextView>(R.id.tvDemoPhrase)
        val btnListen  = view.findViewById<Button>(R.id.btnShadowListen)
        val btnSpeak   = view.findViewById<Button>(R.id.btnShadowSpeak)
        val cardResult = view.findViewById<CardView>(R.id.cardShadowResult)
        val tvResult   = view.findViewById<TextView>(R.id.tvShadowDemoResult)
        val tvHint     = view.findViewById<TextView>(R.id.tvShadowHint)

        val phraseUS = "I'd like to schedule a meeting for next week."
        val phraseUK = "I'd like to arrange a meeting for next week."
        var isUK     = false

        tvPhrase.text = phraseUS
        cardResult.visibility = View.INVISIBLE

        tvUS.setOnClickListener {
            isUK = false
            tvPhrase.text = phraseUS
            tvUS.setBackgroundResource(R.drawable.bg_tab_active)
            tvUK.background = null
            cardResult.visibility = View.INVISIBLE
            tvHint.text = "Acento americano seleccionado 🇺🇸"
            step = 0
        }

        tvUK.setOnClickListener {
            isUK = true
            tvPhrase.text = phraseUK
            tvUK.setBackgroundResource(R.drawable.bg_tab_active)
            tvUS.background = null
            cardResult.visibility = View.INVISIBLE
            tvHint.text = "Acento británico seleccionado 🇬🇧"
            step = 0
        }

        btnListen.setOnClickListener {
            btnListen.text = "🔊 Reproduciendo..."
            tvHint.text = "Escucha bien... luego imita 🎤"
            handler.postDelayed({
                if (isAdded) {
                    btnListen.text = "🔊 Escuchar"
                    step = 1
                }
            }, 1500)
        }

        btnSpeak.setOnClickListener {
            if (step >= 1) {
                btnSpeak.text = "🎤 Escuchando..."
                handler.postDelayed({
                    if (!isAdded) return@postDelayed
                    btnSpeak.text = "🎤 Imitar"
                    cardResult.visibility = View.VISIBLE
                    tvResult.text = "🟢 Muy bien  ·  Similitud: 87%  ·  +7 XP"
                    tvHint.text = "¡Así funciona el Shadowing!"
                }, 1800)
            } else {
                tvHint.text = "Primero toca 🔊 para escuchar la frase"
            }
        }
    }

    override fun onDestroyView() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroyView()
    }
}

// ══════════════════════════════════════════════════════════════════════════
//  SLIDE 3 — Phonetic Ambiguity (demo interactiva)
// ══════════════════════════════════════════════════════════════════════════
class OnboardingPhoneticFragment : Fragment() {

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        i.inflate(R.layout.fragment_onboarding_phonetic, c, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val tabs = listOf(
            view.findViewById<TextView>(R.id.tabHomophones),
            view.findViewById<TextView>(R.id.tabMinimal),
            view.findViewById<TextView>(R.id.tabHomographs),
            view.findViewById<TextView>(R.id.tabConnected)
        )
        val tvContent = view.findViewById<TextView>(R.id.tvPhoneticContent)
        val tvHint    = view.findViewById<TextView>(R.id.tvPhoneticHint)

        val contents = listOf(
            "🔤 Homophones\n\nPalabras que suenan igual pero significan diferente:\n\n" +
                    "• their / there / they're\n• to / too / two\n• see / sea",

            "👂 Minimal Pairs\n\nSonidos casi iguales, ¡entrena tu oído!\n\n" +
                    "• ship / sheep\n• bit / beat\n• cat / cut",

            "📖 Homographs\n\nMisma escritura, diferente pronunciación:\n\n" +
                    "• read (presente) / read (pasado)\n• live (vivir) / live (en vivo)\n• wind (viento) / wind (enrollar)",

            "🔗 Connected Speech\n\nCómo el inglés fluye naturalmente:\n\n" +
                    "• gonna = going to\n• wanna = want to\n• didja = did you"
        )

        fun selectTab(index: Int) {
            tabs.forEachIndexed { i, tv ->
                tv.setBackgroundResource(if (i == index) R.drawable.bg_tab_active else 0)
                tv.setTextColor(
                    resources.getColor(
                        if (i == index) R.color.bg_dark else R.color.text_muted, null
                    )
                )
            }
            tvContent.text = contents[index]
            tvHint.text    = "Toca cada pestaña para explorar 👆"
        }

        tabs.forEachIndexed { i, tv -> tv.setOnClickListener { selectTab(i) } }
        selectTab(0)
    }
}

// ══════════════════════════════════════════════════════════════════════════
//  SLIDE 4 — Writing + English Learning Cards (demo interactiva)
// ══════════════════════════════════════════════════════════════════════════
class OnboardingWritingFlashcardFragment : Fragment() {

    private var showingWriting = true
    private var cardFlipped    = false
    private var cardIndex      = 0

    private val demoCards = listOf(
        Triple(
            "VERBO IRREGULAR",
            "✏️ go\n🇪🇸 ir",
            "📌 go · went · gone\n\n" +
                    "🟢 Present: He goes to work\n" +
                    "🔵 Past: He went to the store\n" +
                    "🟡 Future: He will go home\n\n" +
                    "💬 She goes to the gym every day.\n" +
                    "    🇪🇸 Ella va al gimnasio todos los días."
        ),
        Triple(
            "PHRASAL VERB",
            "🔗 give up\n🇪🇸 rendirse / abandonar",
            "✦ Don't give up on your dreams!\n" +
                    "    🇪🇸 ¡No abandones tus sueños!\n\n" +
                    "✦ She gave up smoking last year.\n" +
                    "    🇪🇸 Ella dejó de fumar el año pasado.\n\n" +
                    "📂 Categoría: Motivación"
        ),
        Triple(
            "AUXILIAR MODAL",
            "🔧 should\n🇪🇸 debería",
            "✅ You should exercise daily.\n" +
                    "    🇪🇸 Deberías hacer ejercicio diariamente.\n\n" +
                    "❌ You shouldn't eat too much sugar.\n" +
                    "    🇪🇸 No deberías comer mucho azúcar.\n\n" +
                    "💡 Úsalo para dar consejos o recomendaciones."
        ),
        Triple(
            "ADJETIVO · GRADABLE",
            "📊 happy\n🇪🇸 feliz\n\n" +
                    "Comparativo: happier\n" +
                    "Superlativo: the happiest",
            "✅ She is happy today.\n" +
                    "    🇪🇸 Ella está feliz hoy.\n\n" +
                    "📈 He is happier than yesterday.\n" +
                    "    🇪🇸 Él está más feliz que ayer.\n\n" +
                    "🏆 It was the happiest day of my life.\n" +
                    "    🇪🇸 Fue el día más feliz de mi vida."
        ),
        Triple(
            "PREPOSICIÓN",
            "📍 at\n🇪🇸 en / a (punto exacto)\n\n" +
                    "• Tiempo exacto: at 9 AM\n" +
                    "• Lugar específico: at school",
            "⏰ I wake up at 7 AM.\n" +
                    "    🇪🇸 Me despierto a las 7 AM.\n\n" +
                    "📍 She's at the office.\n" +
                    "    🇪🇸 Ella está en la oficina.\n\n" +
                    "⚠️ Error frecuente:\n" +
                    "❌ I arrive at home → ✅ I arrive home"
        )
    )

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        i.inflate(R.layout.fragment_onboarding_writing, c, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val btnWriting    = view.findViewById<TextView>(R.id.tabWriting)
        val btnFlashcard  = view.findViewById<TextView>(R.id.tabFlashcard)
        val layoutWriting = view.findViewById<View>(R.id.layoutWriting)
        val layoutFlash   = view.findViewById<View>(R.id.layoutFlashcard)

        val tvWritePhrase = view.findViewById<TextView>(R.id.tvWritePhrase)
        val etWriteInput  = view.findViewById<EditText>(R.id.etWriteInput)
        val btnCheck      = view.findViewById<Button>(R.id.btnWriteCheck)
        val tvWriteResult = view.findViewById<TextView>(R.id.tvWriteResult)

        val tvCardFront = view.findViewById<TextView>(R.id.tvCardFront)
        val tvCardBack  = view.findViewById<TextView>(R.id.tvCardBack)
        val btnFlipCard = view.findViewById<Button>(R.id.btnFlipCard)
        val btnNextCard = view.findViewById<Button>(R.id.btnNextCard)
        val tvCardHint  = view.findViewById<TextView>(R.id.tvCardHint)

        tvCardFront.movementMethod = ScrollingMovementMethod()
        tvCardBack.movementMethod  = ScrollingMovementMethod()
        btnFlashcard.text = "🃏 Tarjetas"

        fun showWriting() {
            showingWriting           = true
            layoutWriting.visibility = View.VISIBLE
            layoutFlash.visibility   = View.GONE
            btnWriting.setBackgroundResource(R.drawable.bg_tab_active)
            btnFlashcard.background  = null
            btnWriting.setTextColor(resources.getColor(R.color.bg_dark, null))
            btnFlashcard.setTextColor(resources.getColor(R.color.text_muted, null))
        }

        fun showCards() {
            showingWriting           = false
            layoutWriting.visibility = View.GONE
            layoutFlash.visibility   = View.VISIBLE
            btnFlashcard.setBackgroundResource(R.drawable.bg_tab_active)
            btnWriting.background    = null
            btnFlashcard.setTextColor(resources.getColor(R.color.bg_dark, null))
            btnWriting.setTextColor(resources.getColor(R.color.text_muted, null))
        }

        fun loadCard() {
            cardFlipped            = false
            val (section, front, _) = demoCards[cardIndex]
            tvCardFront.text       = "🏷 $section\n\n$front"
            tvCardBack.text        = demoCards[cardIndex].third
            tvCardFront.visibility = View.VISIBLE
            tvCardBack.visibility  = View.GONE
            tvCardFront.scrollTo(0, 0)
            tvCardBack.scrollTo(0, 0)
            btnFlipCard.text = "🔄 Ver reverso"
            tvCardHint.text  = "Desliza dentro de la tarjeta para leer todo  ·  ${cardIndex + 1}/${demoCards.size}"
        }

        btnWriting.setOnClickListener   { showWriting() }
        btnFlashcard.setOnClickListener { showCards() }

        tvWritePhrase.text = "🔊  \"She works at a hospital\""
        btnCheck.setOnClickListener {
            tvWriteResult.visibility = View.VISIBLE
            tvWriteResult.text = if (etWriteInput.text.toString().trim().isNotEmpty())
                "✅ ¡Bien! La frase correcta es:\n\"She works at a hospital\""
            else
                "✏️ Escribe lo que escuchaste y toca Verificar"
        }

        btnFlipCard.setOnClickListener {
            if (!cardFlipped) {
                tvCardFront.visibility = View.GONE
                tvCardBack.visibility  = View.VISIBLE
                tvCardBack.scrollTo(0, 0)
                btnFlipCard.text = "🔄 Ver frente"
                tvCardHint.text  = "Desliza dentro de la tarjeta para leer todo  ·  ${cardIndex + 1}/${demoCards.size}"
                cardFlipped      = true
            } else {
                tvCardFront.visibility = View.VISIBLE
                tvCardBack.visibility  = View.GONE
                tvCardFront.scrollTo(0, 0)
                btnFlipCard.text = "🔄 Ver reverso"
                tvCardHint.text  = "Desliza dentro de la tarjeta para leer todo  ·  ${cardIndex + 1}/${demoCards.size}"
                cardFlipped      = false
            }
        }

        btnNextCard.setOnClickListener {
            cardIndex = (cardIndex + 1) % demoCards.size
            loadCard()
        }

        showWriting()
        loadCard()
    }
}

// ══════════════════════════════════════════════════════════════════════════
//  SLIDE 5 — XP, Niveles y sistema IA
// ══════════════════════════════════════════════════════════════════════════
class OnboardingXpFragment : Fragment() {
    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?) =
        i.inflate(R.layout.fragment_onboarding_slide, c, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<TextView>(R.id.tvSlideEmoji).text = "⭐"
        view.findViewById<TextView>(R.id.tvSlideTitle).text = "XP, Niveles y IA"
        view.findViewById<TextView>(R.id.tvSlideDescription).text =
            "Cada respuesta correcta te da XP:\n\n" +
                    "🟡 Perfecto → +10 XP\n" +
                    "🟢 Muy bien → +7 XP\n" +
                    "🔵 Bien     → +4 XP\n" +
                    "⚪ Sigue intentando → +1 XP\n\n" +
                    "Acumula 100 XP para subir de nivel.\n\n" +
                    "🤖 Cada 5 lecciones, la IA genera 5 más\n" +
                    "   sobre tu tema actual. ¡La primera es gratis!\n\n" +
                    "📝 Desbloquea A2, B1 y B2 pasando el examen.\n\n" +
                    "¡Tú puedes! 🚀"
    }
}