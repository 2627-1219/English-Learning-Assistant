package com.sanlitech.miprimerapp

import android.graphics.Color
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import java.util.Locale

class DictationFragment : Fragment() {

    private lateinit var btnDictPlay:      Button
    private lateinit var tvDictHint:       TextView
    private lateinit var tvDictCounter:    TextView
    private lateinit var etDictAnswer:     EditText
    private lateinit var btnDictCheck:     Button
    private lateinit var cardDictFeedback: CardView
    private lateinit var tvDictResult:     TextView
    private lateinit var tvDictCorrect:    TextView
    private lateinit var tvDictTranslation:TextView
    private lateinit var btnDictNext:      Button
    private lateinit var btnSpeedSlow:     TextView
    private lateinit var btnSpeedNormal:   TextView

    private lateinit var tts: TextToSpeech
    private var ttsReady    = false
    private var speechRate  = 0.7f
    private var currentIndex = 0
    private var playCount    = 0

    // usa LEARNING_PHRASES (nombre real en PhraseData.kt)
    private val phrases by lazy {
        LEARNING_PHRASES.filter { it.cefrLevel in listOf("A1", "A2", "B1") }.shuffled()
    }

    private val current get() = phrases.getOrNull(currentIndex % phrases.size.coerceAtLeast(1))

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_dictation, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindViews(view); initTts(); setupButtons(); loadCard()
    }

    override fun onDestroy() { if (::tts.isInitialized) tts.shutdown(); super.onDestroy() }

    private fun bindViews(v: View) {
        btnDictPlay       = v.findViewById(R.id.btnDictPlay)
        tvDictHint        = v.findViewById(R.id.tvDictHint)
        tvDictCounter     = v.findViewById(R.id.tvDictCounter)
        etDictAnswer      = v.findViewById(R.id.etDictAnswer)
        btnDictCheck      = v.findViewById(R.id.btnDictCheck)
        cardDictFeedback  = v.findViewById(R.id.cardDictFeedback)
        tvDictResult      = v.findViewById(R.id.tvDictResult)
        tvDictCorrect     = v.findViewById(R.id.tvDictCorrect)
        tvDictTranslation = v.findViewById(R.id.tvDictTranslation)
        btnDictNext       = v.findViewById(R.id.btnDictNext)
        btnSpeedSlow      = v.findViewById(R.id.btnSpeedSlow)
        btnSpeedNormal    = v.findViewById(R.id.btnSpeedNormal)
    }

    private fun initTts() {
        tts = TextToSpeech(requireContext()) { status ->
            if (status == TextToSpeech.SUCCESS) { tts.setLanguage(Locale.US); ttsReady = true }
        }
    }

    private fun setupButtons() {
        btnDictPlay.setOnClickListener { playPhrase() }
        btnSpeedSlow.setOnClickListener   { speechRate = 0.65f; updateSpeedVisuals(true) }
        btnSpeedNormal.setOnClickListener { speechRate = 1.0f;  updateSpeedVisuals(false) }
        btnDictCheck.setOnClickListener   { checkAnswer() }
        btnDictNext.setOnClickListener    { advance() }
    }

    private fun loadCard() {
        val p = current ?: return
        tvDictCounter.text = "${(currentIndex % phrases.size) + 1} / ${phrases.size}"
        etDictAnswer.setText("")
        cardDictFeedback.visibility = View.GONE
        btnDictNext.visibility      = View.GONE
        tvDictHint.text = "Tap 🔊 to listen, then write what you hear"
        playCount = 0
    }

    private fun playPhrase() {
        if (!ttsReady) return
        val p = current ?: return
        playCount++
        tts.setSpeechRate(speechRate)
        tts.speak(p.text, TextToSpeech.QUEUE_FLUSH, null, "dict")
        tvDictHint.text = "Played ${playCount}x — listen as many times as you need"
    }

    private fun checkAnswer() {
        val p      = current ?: return
        val answer = etDictAnswer.text.toString().trim()
        if (answer.isEmpty()) { playPhrase(); return }
        val score  = similarity(answer, p.text)
        val isOk   = score >= 0.80
        cardDictFeedback.visibility = View.VISIBLE
        btnDictNext.visibility      = View.VISIBLE
        tvDictCorrect.text     = p.text
        tvDictTranslation.text = "🇪🇸 ${p.translation}"
        if (isOk) {
            tvDictResult.text = "✅  ${(score*100).toInt()}% — Great!"
            tvDictResult.setTextColor(Color.parseColor("#00C9B1"))
        } else {
            tvDictResult.text = "❌  ${(score*100).toInt()}% — Keep practicing"
            tvDictResult.setTextColor(Color.parseColor("#F5C842"))
        }
        SpacedRepetitionManager.record(requireContext(), p.text, isOk)
        tts.setSpeechRate(1.0f)
        tts.speak(p.text, TextToSpeech.QUEUE_ADD, null, "dict_correct")
    }

    private fun advance() { currentIndex = (currentIndex + 1) % phrases.size; loadCard() }

    private fun updateSpeedVisuals(slow: Boolean) {
        btnSpeedSlow.background = resources.getDrawable(
            if (slow) R.drawable.bg_tab_active else R.drawable.bg_tab_inactive, null)
        btnSpeedSlow.setTextColor(resources.getColor(
            if (slow) R.color.bg_dark else R.color.text_muted, null))
        btnSpeedNormal.background = resources.getDrawable(
            if (!slow) R.drawable.bg_tab_active else R.drawable.bg_tab_inactive, null)
        btnSpeedNormal.setTextColor(resources.getColor(
            if (!slow) R.color.bg_dark else R.color.text_muted, null))
    }

    private fun similarity(a: String, b: String): Double {
        val wa = normalize(a).split(" ").toSet()
        val wb = normalize(b).split(" ").toSet()
        if (wb.isEmpty()) return 0.0
        return wa.intersect(wb).size.toDouble() / wb.size.toDouble()
    }

    private fun normalize(s: String) = s.lowercase().trim().replace(Regex("[^a-z0-9' ]"), "")
}