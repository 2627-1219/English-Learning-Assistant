package com.sanlitech.miprimerapp

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.*
import java.util.concurrent.TimeUnit

class NotificationWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        val streak = StreakManager.currentStreak(applicationContext)
        val title  = if (streak > 0) "🔥 $streak day streak!" else "Time to practice!"
        val body   = motivationalMessage(streak)

        sendNotification(title, body)
        return Result.success()
    }

    private fun sendNotification(title: String, body: String) {
        val ctx     = applicationContext
        val manager = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create channel (Android 8+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Daily Reminder",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Daily English practice reminder" }
            manager.createNotificationChannel(channel)
        }

        val intent = Intent(ctx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pending = PendingIntent.getActivity(
            ctx, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()

        manager.notify(NOTIFICATION_ID, notification)
    }

    private fun motivationalMessage(streak: Int): String = when {
        streak == 0  -> "Your English won't improve by itself. 5 minutes is enough!"
        streak < 3   -> "You're just getting started. Keep the habit alive!"
        streak < 7   -> "Great momentum! $streak days in a row 🎯"
        streak < 14  -> "One week strong! You're building real fluency 💪"
        streak < 30  -> "Two weeks! Native speakers notice your progress 🌟"
        else         -> "Legendary! $streak days. You're becoming fluent 🏆"
    }

    companion object {
        private const val CHANNEL_ID       = "mimicry_daily"
        private const val NOTIFICATION_ID  = 1001
        private const val WORK_TAG         = "daily_reminder"

        fun schedule(context: Context) {
            // Calculate delay to 8 PM
            val now   = java.util.Calendar.getInstance()
            val target = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.HOUR_OF_DAY, 20)
                set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0)
                if (before(now)) add(java.util.Calendar.DAY_OF_YEAR, 1)
            }
            val delay = target.timeInMillis - now.timeInMillis

            val request = PeriodicWorkRequestBuilder<NotificationWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .addTag(WORK_TAG)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_TAG,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelAllWorkByTag(WORK_TAG)
        }
    }
}