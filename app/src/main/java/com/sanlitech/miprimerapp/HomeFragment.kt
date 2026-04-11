package com.sanlitech.miprimerapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment

class HomeFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_home, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        StreakManager.advanceDay(requireContext())
        setupHeader(view)
        setupStreakBar(view)
        setupDailyCard(view)
        setupQuickCards(view)
        setupSRStatus(view)
    }

    override fun onResume() {
        super.onResume()
        view?.let {
            setupHeader(it)
            setupStreakBar(it)
            setupDailyCard(it)
            setupSRStatus(it)
        }
    }

    private fun setupHeader(v: View) {
        val main  = activity as? MainActivity ?: return
        val hour  = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val greeting = when {
            hour < 12 -> "Good morning"
            hour < 18 -> "Good afternoon"
            else      -> "Good evening"
        }
        v.findViewById<TextView>(R.id.tvGreeting).text = greeting
        v.findViewById<TextView>(R.id.tvUserLevel).text = MainActivity.LEVEL_NAMES[main.getLevelIndex()]

        val xp = main.getXP()
        v.findViewById<ProgressBar>(R.id.progressXpHome).progress = xp
        v.findViewById<TextView>(R.id.tvXpHome).text = "$xp / 100 XP"
    }

    private fun setupStreakBar(v: View) {
        val streak  = StreakManager.currentStreak(requireContext())
        val best    = StreakManager.bestStreak(requireContext())
        val total   = StreakManager.totalSessions(requireContext())
        val week    = StreakManager.weekActivity(requireContext())

        v.findViewById<TextView>(R.id.tvStreakCount).text  = "$streak"
        v.findViewById<TextView>(R.id.tvBestStreak).text  = "Best: $best"
        v.findViewById<TextView>(R.id.tvTotalSessions).text = "$total\nsessions"

        val dotIds = listOf(R.id.dot0, R.id.dot1, R.id.dot2, R.id.dot3, R.id.dot4, R.id.dot5, R.id.dot6)
        dotIds.forEachIndexed { i, id ->
            val dot = v.findViewById<View>(id)
            dot.setBackgroundResource(
                if (week.getOrElse(i) { false }) R.drawable.dot_active else R.drawable.dot_inactive
            )
        }
    }

    private fun setupDailyCard(v: View) {
        val done     = DailySession.isDoneToday(requireContext())
        val cardDone = v.findViewById<View>(R.id.cardSessionDone)
        val cardNew  = v.findViewById<View>(R.id.cardSessionNew)

        if (done) {
            cardDone.visibility = View.VISIBLE
            cardNew.visibility  = View.GONE
            val score = DailySession.lastScore(requireContext())
            v.findViewById<TextView>(R.id.tvSessionScore).text = "Today's score: $score%"
        } else {
            cardDone.visibility = View.GONE
            cardNew.visibility  = View.VISIBLE
            v.findViewById<Button>(R.id.btnStartSession).setOnClickListener {
                (activity as? MainActivity)?.navigateTo(R.id.navLearning)
            }
        }
    }

    private fun setupQuickCards(v: View) {
        v.findViewById<View>(R.id.cardShadowing).setOnClickListener {
            (activity as? MainActivity)?.navigateTo(R.id.navShadowing)
        }
        v.findViewById<View>(R.id.cardLearn).setOnClickListener {
            (activity as? MainActivity)?.navigateTo(R.id.navLearning)
        }
        v.findViewById<View>(R.id.cardPractice).setOnClickListener {
            (activity as? MainActivity)?.navigateTo(R.id.navWriting)
        }
        v.findViewById<View>(R.id.cardPhonetics).setOnClickListener {
            (activity as? MainActivity)?.navigateTo(R.id.navPhonetic)
        }
    }

    private fun setupSRStatus(v: View) {
        // Los IDs deben coincidir exactamente con los que genera
        // EnglishLearningFragment.recordAnswer() para leer el progreso correctamente
        val allIds = mutableListOf<String>().apply {
            VERB_CARDS.forEach      { add("verb_${it.infinitive}") }
            GRAMMAR_CARDS.forEach   { add("grammar_${it.tense}") }
            PHRASAL_VERBS.forEach   { add("pv_${it.phrase}") }
            AUXILIARY_CARDS.forEach { add("aux_${it.auxiliary}") }
            GET_CARDS.forEach       { add("get_${it.expression}") }
        }

        val due     = SpacedRepetition.getDueCards(requireContext(), allIds).size
        val mastery = SpacedRepetition.masteryPercent(requireContext(), allIds)
        val stats   = SpacedRepetition.globalStats(requireContext())

        v.findViewById<TextView>(R.id.tvSRDue).text       = "$due"
        v.findViewById<TextView>(R.id.tvSRMastery).text   = "$mastery%"
        v.findViewById<TextView>(R.id.tvSRSeen).text      = "${stats["totalSeen"]} / ${allIds.size}"
        v.findViewById<ProgressBar>(R.id.progressMastery).progress = mastery
    }
}