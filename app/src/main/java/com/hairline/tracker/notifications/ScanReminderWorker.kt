package com.hairline.tracker.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.hairline.tracker.MainActivity
import com.hairline.tracker.R
import com.hairline.tracker.data.DateUtils
import com.hairline.tracker.data.HairlineDatabase
import kotlinx.coroutines.flow.first
import java.time.DayOfWeek
import java.time.LocalDate
import java.util.concurrent.TimeUnit

class ScanReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences("hairline_prefs", Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean("reminders_enabled", false)
        if (!enabled) return Result.success()

        val savedDays = prefs.getString("preferred_scan_days", null)
        val preferredDays = if (savedDays.isNullOrBlank()) {
            setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY)
        } else {
            savedDays.split(",")
                .mapNotNull { runCatching { DayOfWeek.valueOf(it.trim()) }.getOrNull() }
                .toSet()
        }

        val today = LocalDate.now().dayOfWeek
        if (today !in preferredDays) return Result.success()

        val todayKey = DateUtils.todayKey()
        val dao = HairlineDatabase.getInstance(applicationContext).hairlineDao()
        val alreadyScannedToday = dao.observeAllPhotos().first().any { it.dateKey == todayKey }
        if (alreadyScannedToday) return Result.success()

        postReminderNotification(applicationContext)
        return Result.success()
    }

    companion object {
        private const val CHANNEL_ID = "hairline_scan_reminders"
        private const val WORK_NAME = "hairline_twice_weekly_reminder"
        private const val NOTIFICATION_ID = 1002

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "2x Weekly Scan Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Reminds you on your 2 chosen days each week to take progress photos."
                }
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                manager.createNotificationChannel(channel)
            }
        }

        fun syncSchedule(context: Context, enabled: Boolean) {
            val workManager = WorkManager.getInstance(context)
            if (enabled) {
                ensureChannel(context)
                val request = PeriodicWorkRequestBuilder<ScanReminderWorker>(
                    24, TimeUnit.HOURS
                ).build()
                workManager.enqueueUniquePeriodicWork(
                    WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
            } else {
                workManager.cancelUniqueWork(WORK_NAME)
            }
        }

        fun postReminderNotification(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return
            }

            ensureChannel(context)
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Hairline Check-In")
                .setContentText("Today is your scheduled scan day. Take a quick progress photo.")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build()

            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
    }
}
