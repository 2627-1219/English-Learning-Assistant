package com.sanlitech.miprimerapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    companion object {
        val LEVEL_NAMES = listOf("Rookie", "Explorer", "Conversational", "Fluent", "Master")
        private const val PREFS_NAME = "MimicryPrefs"
        private const val KEY_XP     = "xp"
        private const val KEY_LEVEL  = "level"
    }

    private lateinit var bottomNav: BottomNavigationView
    private lateinit var fragmentContainer: FrameLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!TutorialManager.isOnboardingDone(this)) {
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        AdManager.initialize(this)
        mostrarAppOpenAd()

        bottomNav = findViewById(R.id.bottomNavigationView)
        fragmentContainer = findViewById(R.id.fragmentContainer)

        inicializarAnimaciones()

        if (savedInstanceState == null) {
            loadFragment(LearningFragment())
            bottomNav.selectedItemId = R.id.navLearning
        }

        bottomNav.setOnItemSelectedListener { item ->
            AnimationHelper.fragmentExit(fragmentContainer)

            fragmentContainer.postDelayed({
                val fragment: Fragment = when (item.itemId) {
                    R.id.navLearning  -> LearningFragment()
                    R.id.navShadowing -> ShadowingFragment()
                    R.id.navPhonetic  -> PhoneticFragment()
                    R.id.navWriting   -> WritingFragment()
                    R.id.navFlashcard -> EnglishLearningFragment()
                    else              -> LearningFragment()
                }
                loadFragment(fragment)
                AnimationHelper.fragmentEnter(fragmentContainer)
                item.actionView?.let { view -> AnimationHelper.navItemClick(view) }
            }, 300)

            true
        }
    }

    private fun inicializarAnimaciones() {
        fragmentContainer.alpha = 0f
        fragmentContainer.translationY = 50f
        fragmentContainer.animate().alpha(1f).translationY(0f).setDuration(400).start()

        bottomNav.translationY = 200f
        bottomNav.animate().translationY(0f).setDuration(500).setStartDelay(200).start()
    }

    private fun mostrarAppOpenAd() {
        Handler(Looper.getMainLooper()).postDelayed({
            if (AdManager.isAppOpenReady()) AdManager.showAppOpen(this)
        }, 1500)
    }

    fun navigateTo(itemId: Int) { bottomNav.selectedItemId = itemId }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    // ✅ Abre Jake como pantalla completa — llámalo desde cualquier fragmento
    fun openConversation() {
        startActivity(Intent(this, ConversationActivity::class.java))
    }

    fun addXP(amount: Int): Triple<Int, Int, Boolean> {
        val prefs      = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        var xp         = prefs.getInt(KEY_XP, 0) + amount
        var levelIndex = prefs.getInt(KEY_LEVEL, 0)
        var leveledUp  = false

        if (xp >= 100 && levelIndex < LEVEL_NAMES.size - 1) {
            xp -= 100; levelIndex++; leveledUp = true
        } else if (xp >= 100) { xp = 100 }

        prefs.edit().putInt(KEY_XP, xp).putInt(KEY_LEVEL, levelIndex).apply()
        return Triple(xp, levelIndex, leveledUp)
    }

    fun getXP(): Int = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getInt(KEY_XP, 0)
    fun getLevelIndex(): Int = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).getInt(KEY_LEVEL, 0)

    fun openReminderSettings() { startActivity(Intent(this, ReminderSettingsActivity::class.java)) }
    fun openStatistics() { startActivity(Intent(this, StatisticsActivity::class.java)) }
}