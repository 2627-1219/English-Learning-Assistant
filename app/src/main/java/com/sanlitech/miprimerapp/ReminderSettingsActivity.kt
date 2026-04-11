package com.sanlitech.miprimerapp

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.switchmaterial.SwitchMaterial
import com.sanlitech.miprimerapp.notifications.ReminderManager
import java.text.SimpleDateFormat
import java.util.*

class ReminderSettingsActivity : AppCompatActivity() {

    private lateinit var switchMorning: SwitchMaterial
    private lateinit var switchAfternoon: SwitchMaterial
    private lateinit var switchEvening: SwitchMaterial

    private lateinit var btnMorningTime: Button
    private lateinit var btnAfternoonTime: Button
    private lateinit var btnEveningTime: Button
    private lateinit var btnViewStats: Button

    private lateinit var tvMorningTime: TextView
    private lateinit var tvAfternoonTime: TextView
    private lateinit var tvEveningTime: TextView

    private var morningHour = 9
    private var morningMinute = 0
    private var afternoonHour = 15
    private var afternoonMinute = 0
    private var eveningHour = 20
    private var eveningMinute = 0

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(
                this,
                "Se necesitan permisos de notificaciones para los recordatorios",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reminder_settings)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Recordatorios"

        initViews()
        loadSavedSettings()
        setupListeners()
        checkNotificationPermission()
    }

    private fun initViews() {
        switchMorning = findViewById(R.id.switchMorning)
        switchAfternoon = findViewById(R.id.switchAfternoon)
        switchEvening = findViewById(R.id.switchEvening)

        btnMorningTime = findViewById(R.id.btnMorningTime)
        btnAfternoonTime = findViewById(R.id.btnAfternoonTime)
        btnEveningTime = findViewById(R.id.btnEveningTime)
        btnViewStats = findViewById(R.id.btnViewStats)

        tvMorningTime = findViewById(R.id.tvMorningTime)
        tvAfternoonTime = findViewById(R.id.tvAfternoonTime)
        tvEveningTime = findViewById(R.id.tvEveningTime)
    }

    private fun loadSavedSettings() {
        // Cargar configuración matutina
        val morningEnabled = ReminderManager.isReminderEnabled(this, "morning")
        val morningTime = ReminderManager.getReminderTime(this, "morning")
        morningHour = morningTime.first
        morningMinute = morningTime.second
        switchMorning.isChecked = morningEnabled
        updateTimeDisplay(tvMorningTime, morningHour, morningMinute)
        btnMorningTime.visibility = if (morningEnabled) View.VISIBLE else View.GONE

        // Cargar configuración vespertina
        val afternoonEnabled = ReminderManager.isReminderEnabled(this, "afternoon")
        val afternoonTime = ReminderManager.getReminderTime(this, "afternoon")
        afternoonHour = afternoonTime.first
        afternoonMinute = afternoonTime.second
        switchAfternoon.isChecked = afternoonEnabled
        updateTimeDisplay(tvAfternoonTime, afternoonHour, afternoonMinute)
        btnAfternoonTime.visibility = if (afternoonEnabled) View.VISIBLE else View.GONE

        // Cargar configuración nocturna
        val eveningEnabled = ReminderManager.isReminderEnabled(this, "evening")
        val eveningTime = ReminderManager.getReminderTime(this, "evening")
        eveningHour = eveningTime.first
        eveningMinute = eveningTime.second
        switchEvening.isChecked = eveningEnabled
        updateTimeDisplay(tvEveningTime, eveningHour, eveningMinute)
        btnEveningTime.visibility = if (eveningEnabled) View.VISIBLE else View.GONE
    }

    private fun setupListeners() {
        // Switch matutino
        switchMorning.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                ReminderManager.scheduleMorningReminder(this, morningHour, morningMinute)
                btnMorningTime.visibility = View.VISIBLE
                showToast("✅ Recordatorio matutino activado")
            } else {
                ReminderManager.cancelMorningReminder(this)
                btnMorningTime.visibility = View.GONE
                showToast("❌ Recordatorio matutino desactivado")
            }
        }

        // Switch vespertino
        switchAfternoon.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                ReminderManager.scheduleAfternoonReminder(this, afternoonHour, afternoonMinute)
                btnAfternoonTime.visibility = View.VISIBLE
                showToast("✅ Recordatorio vespertino activado")
            } else {
                ReminderManager.cancelAfternoonReminder(this)
                btnAfternoonTime.visibility = View.GONE
                showToast("❌ Recordatorio vespertino desactivado")
            }
        }

        // Switch nocturno
        switchEvening.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                ReminderManager.scheduleEveningReminder(this, eveningHour, eveningMinute)
                btnEveningTime.visibility = View.VISIBLE
                showToast("✅ Recordatorio nocturno activado")
            } else {
                ReminderManager.cancelEveningReminder(this)
                btnEveningTime.visibility = View.GONE
                showToast("❌ Recordatorio nocturno desactivado")
            }
        }

        // Botones de cambiar hora
        btnMorningTime.setOnClickListener {
            showTimePicker("morning", morningHour, morningMinute) { hour, minute ->
                morningHour = hour
                morningMinute = minute
                updateTimeDisplay(tvMorningTime, hour, minute)
                ReminderManager.scheduleMorningReminder(this, hour, minute)
                showToast("⏰ Hora actualizada: ${formatTime(hour, minute)}")
            }
        }

        btnAfternoonTime.setOnClickListener {
            showTimePicker("afternoon", afternoonHour, afternoonMinute) { hour, minute ->
                afternoonHour = hour
                afternoonMinute = minute
                updateTimeDisplay(tvAfternoonTime, hour, minute)
                ReminderManager.scheduleAfternoonReminder(this, hour, minute)
                showToast("⏰ Hora actualizada: ${formatTime(hour, minute)}")
            }
        }

        btnEveningTime.setOnClickListener {
            showTimePicker("evening", eveningHour, eveningMinute) { hour, minute ->
                eveningHour = hour
                eveningMinute = minute
                updateTimeDisplay(tvEveningTime, hour, minute)
                ReminderManager.scheduleEveningReminder(this, hour, minute)
                showToast("⏰ Hora actualizada: ${formatTime(hour, minute)}")
            }
        }

        // Botón ver estadísticas
        btnViewStats.setOnClickListener {
            startActivity(Intent(this, StatisticsActivity::class.java))
        }
    }

    private fun showTimePicker(
        type: String,
        currentHour: Int,
        currentMinute: Int,
        onTimeSelected: (Int, Int) -> Unit
    ) {
        TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                onTimeSelected(hourOfDay, minute)
            },
            currentHour,
            currentMinute,
            false
        ).show()
    }

    private fun updateTimeDisplay(textView: TextView, hour: Int, minute: Int) {
        textView.text = formatTime(hour, minute)
    }

    private fun formatTime(hour: Int, minute: Int): String {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
        }
        val format = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return format.format(calendar.time)
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}