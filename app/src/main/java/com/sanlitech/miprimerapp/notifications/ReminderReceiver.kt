package com.sanlitech.miprimerapp.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.sanlitech.miprimerapp.MainActivity
import com.sanlitech.miprimerapp.R
import com.sanlitech.miprimerapp.data.PracticeTracker
import com.sanlitech.miprimerapp.data.UserPreferences

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_DAILY_REMINDER -> {
                val reminderType = intent.getStringExtra(EXTRA_REMINDER_TYPE) ?: "morning"
                sendNotification(context, reminderType)
            }
            Intent.ACTION_BOOT_COMPLETED -> {
                // Re-programar todas las alarmas después de reiniciar
                ReminderManager.rescheduleAllReminders(context)
            }
        }
    }

    private fun sendNotification(context: Context, reminderType: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Crear canal de notificación
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Recordatorios Diarios",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones de práctica diaria"
                enableVibration(true)
                enableLights(true)
                lightColor = 0xFFC107
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Intent para abrir la app
        val notificationIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("open_practice", true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            notificationIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Obtener nivel del usuario y streak actual
        val userLevel = UserPreferences.getCurrentLevel(context)
        val streak = PracticeTracker.getCurrentStreak(context)
        val message = getPersonalizedMessage(context, reminderType, userLevel, streak)

        // Construir la notificación
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(message.title)
            .setContentText(message.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message.expandedBody))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setColor(0xFFC107)
            .build()

        notificationManager.notify(NOTIFICATION_ID + reminderType.hashCode(), notification)
    }

    private fun getPersonalizedMessage(
        context: Context,
        reminderType: String,
        userLevel: String,
        streak: Int
    ): NotificationMessage {
        return when (reminderType) {
            "morning" -> getMorningMessage(userLevel, streak)
            "afternoon" -> getAfternoonMessage(userLevel, streak)
            "evening" -> getEveningMessage(context, userLevel, streak)
            else -> getMorningMessage(userLevel, streak)
        }
    }

    private fun getMorningMessage(userLevel: String, streak: Int): NotificationMessage {
        val messages = when (userLevel) {
            "A1" -> listOf(
                NotificationMessage(
                    "🌅 Buenos días!",
                    "Comienza tu día practicando inglés básico",
                    "Solo 5 minutos de práctica pueden hacer la diferencia. ¡Vamos! 💪"
                ),
                NotificationMessage(
                    "☀️ Hora de practicar!",
                    "Repite algunas frases en A1",
                    "La repetición es la clave del aprendizaje. ¡Tú puedes!"
                )
            )
            "A2" -> listOf(
                NotificationMessage(
                    "🌞 ¡Buen día!",
                    "Mejora tu nivel A2 esta mañana",
                    "Estás progresando bien. Sigue así y pronto estarás en B1! 🎯"
                ),
                NotificationMessage(
                    "🎯 Momento de practicar",
                    "Consolida tu nivel A2 hoy",
                    "Cada sesión te acerca más a la fluidez"
                )
            )
            "B1", "B2" -> listOf(
                NotificationMessage(
                    "🚀 ¡Buenos días!",
                    "Nivel intermedio: hora de brillar",
                    "Estás en el nivel perfecto para hacer grandes avances. ¡A por ello! 💫"
                ),
                NotificationMessage(
                    "⭐ Morning practice!",
                    "Let's improve your intermediate skills",
                    "You're doing great! Keep practicing to reach advanced level 🌟"
                )
            )
            "C1", "C2" -> listOf(
                NotificationMessage(
                    "🎓 Good morning, champ!",
                    "Advanced level practice awaits",
                    "You're almost fluent! Polish those advanced skills today 🏆"
                ),
                NotificationMessage(
                    "👑 Top tier practice",
                    "Master level training time",
                    "You've come so far! Let's perfect your pronunciation today"
                )
            )
            else -> listOf(
                NotificationMessage(
                    "🌅 Buenos días!",
                    "Es hora de practicar tu inglés",
                    "La práctica diaria es la clave del éxito"
                )
            )
        }

        val message = messages.random()

        // Agregar información de streak si existe
        if (streak > 0) {
            return message.copy(
                expandedBody = "${message.expandedBody}\n\n🔥 Racha actual: $streak día${if (streak > 1) "s" else ""}"
            )
        }

        return message
    }

    private fun getAfternoonMessage(userLevel: String, streak: Int): NotificationMessage {
        val messages = listOf(
            NotificationMessage(
                "☕ Pausa para practicar",
                "¿Ya practicaste hoy?",
                "Un break perfecto para mejorar tu inglés. ¡Solo 5 minutos! ⏰"
            ),
            NotificationMessage(
                "🌤️ Momento ideal",
                "La tarde es perfecta para practicar",
                "Dale un impulso a tu inglés esta tarde 🚀"
            ),
            NotificationMessage(
                "💪 No lo dejes para después",
                "Practica ahora, agradécete después",
                "Tu yo del futuro te lo agradecerá. ¡Vamos! 🎯"
            )
        )

        val message = messages.random()

        if (streak > 0) {
            return message.copy(
                expandedBody = "${message.expandedBody}\n\n🔥 Mantén tu racha de $streak día${if (streak > 1) "s" else ""}!"
            )
        }

        return message
    }

    private fun getEveningMessage(context: Context, userLevel: String, streak: Int): NotificationMessage {
        val hasCompletedToday = PracticeTracker.hasCompletedToday(context)

        val messages = if (hasCompletedToday) {
            listOf(
                NotificationMessage(
                    "🌟 ¡Excelente trabajo hoy!",
                    "Completaste tu práctica diaria",
                    "Sigue así y alcanzarás tus metas. ¡Descansa bien! 😴"
                ),
                NotificationMessage(
                    "✨ ¡Misión cumplida!",
                    "Ya practicaste hoy, ¡felicidades!",
                    "Tu constancia te llevará lejos. Buen trabajo 👏"
                )
            )
        } else {
            listOf(
                NotificationMessage(
                    "🌙 Última oportunidad",
                    "Aún no has practicado hoy",
                    "¡No pierdas tu racha! Solo faltan 5 minutos ⏰"
                ),
                NotificationMessage(
                    "⚠️ ¡Alerta de racha!",
                    "El día casi termina",
                    "No dejes que tu esfuerzo se pierda. ¡Practica ahora! 🔥"
                ),
                NotificationMessage(
                    "🎯 Último llamado",
                    "Termina el día con tu práctica",
                    "Tu racha de $streak días cuenta contigo. ¡No la rompas! 💪"
                )
            )
        }

        return messages.random()
    }

    data class NotificationMessage(
        val title: String,
        val body: String,
        val expandedBody: String
    )

    companion object {
        const val ACTION_DAILY_REMINDER = "com.sanlitech.miprimerapp.DAILY_REMINDER"
        const val EXTRA_REMINDER_TYPE = "reminder_type"
        const val CHANNEL_ID = "daily_reminder_channel"
        const val NOTIFICATION_ID = 1001
    }
}