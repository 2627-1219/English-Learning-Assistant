package com.sanlitech.miprimerapp.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

object ReminderManager {

    private const val PREFS_NAME = "reminder_prefs"
    private const val KEY_ENABLED = "reminder_enabled"
    private const val KEY_MORNING_ENABLED = "morning_enabled"
    private const val KEY_AFTERNOON_ENABLED = "afternoon_enabled"
    private const val KEY_EVENING_ENABLED = "evening_enabled"
    private const val KEY_MORNING_HOUR = "morning_hour"
    private const val KEY_MORNING_MINUTE = "morning_minute"
    private const val KEY_AFTERNOON_HOUR = "afternoon_hour"
    private const val KEY_AFTERNOON_MINUTE = "afternoon_minute"
    private const val KEY_EVENING_HOUR = "evening_hour"
    private const val KEY_EVENING_MINUTE = "evening_minute"

    private const val REQUEST_CODE_MORNING = 100
    private const val REQUEST_CODE_AFTERNOON = 101
    private const val REQUEST_CODE_EVENING = 102

    /**
     * Programa recordatorio matutino
     */
    fun scheduleMorningReminder(context: Context, hour: Int = 9, minute: Int = 0) {
        scheduleReminder(context, "morning", hour, minute, REQUEST_CODE_MORNING)
        saveReminderTime(context, "morning", hour, minute, true)
    }

    /**
     * Programa recordatorio vespertino
     */
    fun scheduleAfternoonReminder(context: Context, hour: Int = 15, minute: Int = 0) {
        scheduleReminder(context, "afternoon", hour, minute, REQUEST_CODE_AFTERNOON)
        saveReminderTime(context, "afternoon", hour, minute, true)
    }

    /**
     * Programa recordatorio nocturno
     */
    fun scheduleEveningReminder(context: Context, hour: Int = 20, minute: Int = 0) {
        scheduleReminder(context, "evening", hour, minute, REQUEST_CODE_EVENING)
        saveReminderTime(context, "evening", hour, minute, true)
    }

    /**
     * Programa un recordatorio específico
     */
    private fun scheduleReminder(context: Context, type: String, hour: Int, minute: Int, requestCode: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_DAILY_REMINDER
            putExtra(ReminderReceiver.EXTRA_REMINDER_TYPE, type)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)

            if (timeInMillis < System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } else {
            alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
        }
    }

    /**
     * Cancela recordatorio matutino
     */
    fun cancelMorningReminder(context: Context) {
        cancelReminder(context, REQUEST_CODE_MORNING)
        saveReminderTime(context, "morning", 9, 0, false)
    }

    /**
     * Cancela recordatorio vespertino
     */
    fun cancelAfternoonReminder(context: Context) {
        cancelReminder(context, REQUEST_CODE_AFTERNOON)
        saveReminderTime(context, "afternoon", 15, 0, false)
    }

    /**
     * Cancela recordatorio nocturno
     */
    fun cancelEveningReminder(context: Context) {
        cancelReminder(context, REQUEST_CODE_EVENING)
        saveReminderTime(context, "evening", 20, 0, false)
    }

    /**
     * Cancela un recordatorio específico
     */
    private fun cancelReminder(context: Context, requestCode: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    /**
     * Cancela todos los recordatorios
     */
    fun cancelAllReminders(context: Context) {
        cancelMorningReminder(context)
        cancelAfternoonReminder(context)
        cancelEveningReminder(context)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_ENABLED, false)
            .apply()
    }

    /**
     * Re-programa todos los recordatorios activos
     */
    fun rescheduleAllReminders(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        if (prefs.getBoolean(KEY_MORNING_ENABLED, false)) {
            val hour = prefs.getInt(KEY_MORNING_HOUR, 9)
            val minute = prefs.getInt(KEY_MORNING_MINUTE, 0)
            scheduleMorningReminder(context, hour, minute)
        }

        if (prefs.getBoolean(KEY_AFTERNOON_ENABLED, false)) {
            val hour = prefs.getInt(KEY_AFTERNOON_HOUR, 15)
            val minute = prefs.getInt(KEY_AFTERNOON_MINUTE, 0)
            scheduleAfternoonReminder(context, hour, minute)
        }

        if (prefs.getBoolean(KEY_EVENING_ENABLED, false)) {
            val hour = prefs.getInt(KEY_EVENING_HOUR, 20)
            val minute = prefs.getInt(KEY_EVENING_MINUTE, 0)
            scheduleEveningReminder(context, hour, minute)
        }
    }

    /**
     * Verifica si algún recordatorio está activado
     */
    fun isAnyReminderEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_MORNING_ENABLED, false) ||
                prefs.getBoolean(KEY_AFTERNOON_ENABLED, false) ||
                prefs.getBoolean(KEY_EVENING_ENABLED, false)
    }

    /**
     * Obtiene el estado de un recordatorio específico
     */
    fun isReminderEnabled(context: Context, type: String): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return when (type) {
            "morning" -> prefs.getBoolean(KEY_MORNING_ENABLED, false)
            "afternoon" -> prefs.getBoolean(KEY_AFTERNOON_ENABLED, false)
            "evening" -> prefs.getBoolean(KEY_EVENING_ENABLED, false)
            else -> false
        }
    }

    /**
     * Obtiene la hora de un recordatorio
     */
    fun getReminderTime(context: Context, type: String): Pair<Int, Int> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return when (type) {
            "morning" -> Pair(
                prefs.getInt(KEY_MORNING_HOUR, 9),
                prefs.getInt(KEY_MORNING_MINUTE, 0)
            )
            "afternoon" -> Pair(
                prefs.getInt(KEY_AFTERNOON_HOUR, 15),
                prefs.getInt(KEY_AFTERNOON_MINUTE, 0)
            )
            "evening" -> Pair(
                prefs.getInt(KEY_EVENING_HOUR, 20),
                prefs.getInt(KEY_EVENING_MINUTE, 0)
            )
            else -> Pair(9, 0)
        }
    }

    /**
     * Guarda la configuración de tiempo de un recordatorio
     */
    private fun saveReminderTime(context: Context, type: String, hour: Int, minute: Int, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()

        when (type) {
            "morning" -> {
                editor.putInt(KEY_MORNING_HOUR, hour)
                editor.putInt(KEY_MORNING_MINUTE, minute)
                editor.putBoolean(KEY_MORNING_ENABLED, enabled)
            }
            "afternoon" -> {
                editor.putInt(KEY_AFTERNOON_HOUR, hour)
                editor.putInt(KEY_AFTERNOON_MINUTE, minute)
                editor.putBoolean(KEY_AFTERNOON_ENABLED, enabled)
            }
            "evening" -> {
                editor.putInt(KEY_EVENING_HOUR, hour)
                editor.putInt(KEY_EVENING_MINUTE, minute)
                editor.putBoolean(KEY_EVENING_ENABLED, enabled)
            }
        }

        editor.putBoolean(KEY_ENABLED, isAnyReminderEnabled(context))
        editor.apply()
    }
}