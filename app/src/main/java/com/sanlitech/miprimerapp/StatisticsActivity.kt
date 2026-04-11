package com.sanlitech.miprimerapp

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.sanlitech.miprimerapp.data.PracticeTracker
import com.sanlitech.miprimerapp.data.UserPreferences

class StatisticsActivity : AppCompatActivity() {

    private lateinit var tvCurrentStreak: TextView
    private lateinit var tvLongestStreak: TextView
    private lateinit var tvTotalPractices: TextView
    private lateinit var tvTotalMinutes: TextView
    private lateinit var tvTotalPhrases: TextView
    private lateinit var tvWeeklyDays: TextView
    private lateinit var tvWeeklyMinutes: TextView
    private lateinit var tvWeeklyPhrases: TextView
    private lateinit var tvCompletionRate: TextView
    private lateinit var tvCurrentLevel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_statistics)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Estadísticas"

        initViews()
        loadStatistics()
    }

    private fun initViews() {
        tvCurrentStreak  = findViewById(R.id.tvCurrentStreak)
        tvLongestStreak  = findViewById(R.id.tvLongestStreak)
        tvTotalPractices = findViewById(R.id.tvTotalPractices)
        tvTotalMinutes   = findViewById(R.id.tvTotalMinutes)
        tvTotalPhrases   = findViewById(R.id.tvTotalPhrases)
        tvWeeklyDays     = findViewById(R.id.tvWeeklyDays)
        tvWeeklyMinutes  = findViewById(R.id.tvWeeklyMinutes)
        tvWeeklyPhrases  = findViewById(R.id.tvWeeklyPhrases)
        tvCompletionRate = findViewById(R.id.tvCompletionRate)
        tvCurrentLevel   = findViewById(R.id.tvCurrentLevel)
    }

    private fun loadStatistics() {
        // Estadísticas generales
        val currentStreak  = PracticeTracker.getCurrentStreak(this)
        val longestStreak  = PracticeTracker.getLongestStreak(this)
        val totalPractices = PracticeTracker.getTotalPractices(this)
        val totalMinutes   = PracticeTracker.getTotalMinutes(this)
        val totalPhrases   = PracticeTracker.getTotalPhrases(this)

        // Estadísticas semanales
        val weeklyStats = PracticeTracker.getWeeklyStats(this)

        // ✅ FIX: leer el nivel de aprendizaje desde "learning_progress"
        //    que es donde LearningFragment guarda "Beginner", "Elementary", etc.
        //    UserPreferences guarda el nivel CEFR ("A1", "B1") que es distinto.
        val learningLevel = getSharedPreferences("learning_progress", MODE_PRIVATE)
            .getString("selected_level", null)

        // Si existe el nivel de aprendizaje lo mostramos, sino usamos el CEFR como fallback
        val displayLevel = if (!learningLevel.isNullOrBlank()) {
            learningLevel
        } else {
            UserPreferences.getCurrentLevel(this)
        }

        // Actualizar UI
        tvCurrentStreak.text  = currentStreak.toString()
        tvLongestStreak.text  = longestStreak.toString()
        tvTotalPractices.text = totalPractices.toString()
        tvTotalMinutes.text   = "$totalMinutes min"
        tvTotalPhrases.text   = totalPhrases.toString()

        tvWeeklyDays.text    = "${weeklyStats.daysCompleted}/7"
        tvWeeklyMinutes.text = "${weeklyStats.totalMinutes} min"
        tvWeeklyPhrases.text = weeklyStats.totalPhrases.toString()
        tvCompletionRate.text = "${weeklyStats.completionRate}%"

        tvCurrentLevel.text = displayLevel  // ✅ Ahora muestra "Beginner" correctamente

        // Aplicar colores según el streak
        applyStreakColor(currentStreak)
    }

    private fun applyStreakColor(streak: Int) {
        val color = when {
            streak >= 30 -> 0xFFFFD700.toInt() // Dorado
            streak >= 14 -> 0xFFFFA500.toInt() // Naranja
            streak >= 7  -> 0xFFFF6B6B.toInt() // Rojo
            streak >= 3  -> 0xFF4ECDC4.toInt() // Turquesa
            else         -> 0xFFCCCCCC.toInt() // Gris
        }

        val cardStreak = findViewById<CardView>(R.id.cardCurrentStreak)
        cardStreak.setCardBackgroundColor(color)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}