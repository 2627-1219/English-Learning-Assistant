package com.sanlitech.miprimerapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class PracticeFragment : Fragment() {

    private lateinit var tabWrite: TextView
    private lateinit var tabDictation: TextView
    private lateinit var tabFlashcards: TextView

    private var currentMode = PracticeMode.WRITING

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View =
        inflater.inflate(R.layout.fragment_practice, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tabWrite      = view.findViewById(R.id.tabWrite)
        tabDictation  = view.findViewById(R.id.tabDictation)
        tabFlashcards = view.findViewById(R.id.tabFlashcards)

        setupTabs()
        switchTo(PracticeMode.WRITING)
    }

    private fun setupTabs() {
        tabWrite.setOnClickListener      { switchTo(PracticeMode.WRITING) }
        tabDictation.setOnClickListener  { switchTo(PracticeMode.DICTATION) }
        tabFlashcards.setOnClickListener { switchTo(PracticeMode.FLASHCARDS) }
    }

    private fun switchTo(mode: PracticeMode) {
        currentMode = mode
        updateTabVisuals()

        val fragment: Fragment = when (mode) {
            PracticeMode.WRITING    -> WritingFragment()
            PracticeMode.DICTATION  -> DictationFragment()
            PracticeMode.FLASHCARDS -> EnglishLearningFragment()
        }

        childFragmentManager.beginTransaction()
            .replace(R.id.practiceContainer, fragment)
            .commit()
    }

    private fun updateTabVisuals() {
        listOf(
            tabWrite      to PracticeMode.WRITING,
            tabDictation  to PracticeMode.DICTATION,
            tabFlashcards to PracticeMode.FLASHCARDS
        ).forEach { (tab, mode) ->
            val active = mode == currentMode
            tab.background = resources.getDrawable(
                if (active) R.drawable.bg_tab_active else R.drawable.bg_tab_inactive, null
            )
            tab.setTextColor(resources.getColor(
                if (active) R.color.bg_dark else R.color.text_muted, null
            ))
        }
    }
}

enum class PracticeMode { WRITING, DICTATION, FLASHCARDS }