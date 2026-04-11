package com.sanlitech.miprimerapp

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment

class StatsFragment : Fragment() {

    private lateinit var tvStatsGreeting:       TextView
    private lateinit var tvStreakNumber:         TextView
    private lateinit var tvStreakStatus:         TextView
    private lateinit var tvStatsLevel:           TextView
    private lateinit var tvStatsXP:              TextView
    private lateinit var progressStatsXP:        ProgressBar
    private lateinit var tvStatsMastered:        TextView
    private lateinit var tvStatsPracticed:       TextView
    private lateinit var tvStatsDueToday:        TextView
    private lateinit var btnStatsGoReview:       Button
    private lateinit var containerCefrProgress:  LinearLayout
    private lateinit var btnStatsReset:          Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_stats, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindViews(view)
        loadStats()
        setupButtons()
    }

    override fun onResume() { super.onResume(); loadStats() }

    private fun bindViews(v: View) {
        tvStatsGreeting     = v.findViewById(R.id.tvStatsGreeting)
        tvStreakNumber      = v.findViewById(R.id.tvStreakNumber)
        tvStreakStatus      = v.findViewById(R.id.tvStreakStatus)
        tvStatsLevel        = v.findViewById(R.id.tvStatsLevel)
        tvStatsXP           = v.findViewById(R.id.tvStatsXP)
        progressStatsXP     = v.findViewById(R.id.progressStatsXP)
        tvStatsMastered     = v.findViewById(R.id.tvStatsMastered)
        tvStatsPracticed    = v.findViewById(R.id.tvStatsPracticed)
        tvStatsDueToday     = v.findViewById(R.id.tvStatsDueToday)
        btnStatsGoReview    = v.findViewById(R.id.btnStatsGoReview)
        containerCefrProgress = v.findViewById(R.id.containerCefrProgress)
        btnStatsReset       = v.findViewById(R.id.btnStatsReset)
    }

    private fun loadStats() {
        val ctx = requireContext()

        // Streak
        val streak    = DailySessionManager.getDayStreak(ctx)
        val doneToday = DailySessionManager.isSessionDoneToday(ctx)
        tvStreakNumber.text = streak.toString()
        tvStreakStatus.text = if (doneToday) "✅ Done today" else "⏳ Practice today!"
        tvStreakStatus.setTextColor(
            if (doneToday) Color.parseColor("#00C9B1") else Color.parseColor("#F5C842"))

        tvStatsGreeting.text = when {
            streak >= 30 -> "You're unstoppable! 🏆"
            streak >= 14 -> "Impressive streak! 🔥"
            streak >= 7  -> "Great momentum! 💪"
            streak >= 3  -> "Keep it up! 🎯"
            streak == 0  -> "Start your streak today!"
            else         -> "Good start! 🌱"
        }

        // XP / Level
        val activity  = requireActivity() as MainActivity
        val xp        = activity.getXP()
        val levelIdx  = activity.getLevelIndex()
        val levelName = MainActivity.LEVEL_NAMES.getOrElse(levelIdx) { "Master" }
        tvStatsLevel.text     = "⭐ $levelName"
        tvStatsXP.text        = "$xp / 100 XP"
        progressStatsXP.progress = xp

        // SRS stats
        tvStatsMastered.text  = SpacedRepetitionManager.getMasteredCount(ctx).toString()
        tvStatsPracticed.text = SpacedRepetitionManager.getTotalPracticed(ctx).toString()

        // Due today
        val dueCount = SpacedRepetitionManager.getDueToday(
            ctx, LEARNING_PHRASES.map { it.text }, 999
        ).size
        tvStatsDueToday.text = if (dueCount == 0) "You're all caught up! ✨"
        else "$dueCount phrase${if (dueCount == 1) "" else "s"} to review"

        buildCefrBars()
    }

    private fun buildCefrBars() {
        containerCefrProgress.removeAllViews()
        val ctx    = requireContext()
        val levels = listOf("A1","A2","B1","B2","C1")
        val colors = listOf("#00C9B1","#42A5F5","#AB47BC","#F5C842","#FF7043")

        levels.forEachIndexed { idx, level ->
            val inLevel  = LEARNING_PHRASES.filter { it.cefrLevel == level }
            val mastered = inLevel.count { p ->
                SpacedRepetitionManager.getStreak(ctx, p.text) >= 3
            }
            val pct = if (inLevel.isEmpty()) 0 else (mastered * 100 / inLevel.size)

            val row = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).also { it.setMargins(0,0,0,14) }
            }
            val labelRow = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).also { it.setMargins(0,0,0,6) }
            }
            val tvLabel = TextView(ctx).apply {
                text = "$level · $mastered / ${inLevel.size}"; textSize = 13f
                setTextColor(Color.WHITE)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val tvPct = TextView(ctx).apply {
                text = "$pct%"; textSize = 13f
                setTextColor(Color.parseColor(colors[idx]))
                textAlignment = View.TEXT_ALIGNMENT_TEXT_END
            }
            labelRow.addView(tvLabel); labelRow.addView(tvPct)

            val bar = ProgressBar(ctx, null, android.R.attr.progressBarStyleHorizontal).apply {
                max = 100; progress = pct
                progressTintList = android.content.res.ColorStateList.valueOf(
                    Color.parseColor(colors[idx]))
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 18)
            }
            row.addView(labelRow); row.addView(bar)
            containerCefrProgress.addView(row)
        }
    }

    private fun setupButtons() {
        btnStatsGoReview.setOnClickListener {
            (requireActivity() as? MainActivity)?.navigateTo(R.id.navLearning)  // ✅ corregido
        }
        btnStatsReset.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Reset all progress?")
                .setMessage("This will erase all XP, levels, and SRS data. Cannot be undone.")
                .setPositiveButton("Reset") { _, _ ->
                    listOf("MimicryPrefs","srs_prefs","daily_prefs").forEach { name ->
                        requireContext().getSharedPreferences(name, 0).edit().clear().apply()
                    }
                    Toast.makeText(requireContext(), "Progress reset", Toast.LENGTH_SHORT).show()
                    loadStats()
                }
                .setNegativeButton("Cancel", null).show()
        }
    }
}