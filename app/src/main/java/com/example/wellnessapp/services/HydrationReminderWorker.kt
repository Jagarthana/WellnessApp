package com.example.wellnessapp.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.wellnessapp.MainActivity
import com.example.wellnessapp.R
import com.example.wellnessapp.data.DataManager

/**
 * Worker class for hydration reminders
 */
class HydrationReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {
        val dataManager = DataManager(applicationContext)
        val settings = dataManager.getSettings()
        
        // Only send notification if reminders are enabled
        if (settings.hydrationReminderEnabled && settings.notificationEnabled) {
            sendHydrationNotification()
        }
        
        return Result.success()
    }
    
    private fun sendHydrationNotification() {
        val context = applicationContext
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        // Create notification channel for Android 8.0+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Hydration Reminders",
                NotificationManager.IMPORTANCE_HIGH  // HIGH importance for heads-up display
            ).apply {
                description = "Reminders to stay hydrated"
                enableLights(true)
                enableVibration(true)
                setShowBadge(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500)
            }
            notificationManager.createNotificationChannel(channel)
        }
        
        // Create intent to open the app
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // Get vibration setting
        val settings = DataManager(context).getSettings()
        
        // Build notification with heads-up display settings
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_water_drop)
            .setContentTitle(context.getString(R.string.hydration_notification_title))
            .setContentText(context.getString(R.string.hydration_notification_text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)  // HIGH priority for heads-up
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setDefaults(NotificationCompat.DEFAULT_SOUND or 
                if (settings.vibrationEnabled) NotificationCompat.DEFAULT_VIBRATE else 0)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
        
        // Show notification
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
    
    companion object {
        private const val CHANNEL_ID = "hydration_reminders"
        private const val NOTIFICATION_ID = 1
        
        /**
         * Send a test notification immediately (for testing purposes)
         */
        fun sendTestNotification(context: Context, settings: com.example.wellnessapp.data.AppSettings) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            
            // Create notification channel for Android 8.0+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Hydration Reminders",
                    NotificationManager.IMPORTANCE_HIGH  // HIGH importance for heads-up display
                ).apply {
                    description = "Reminders to stay hydrated"
                    enableLights(true)
                    enableVibration(true)
                    setShowBadge(true)
                    vibrationPattern = longArrayOf(0, 500, 200, 500)
                }
                notificationManager.createNotificationChannel(channel)
            }
            
            // Create intent to open the app
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            // Build notification with heads-up display settings
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_water_drop)
                .setContentTitle(context.getString(R.string.hydration_notification_title))
                .setContentText(context.getString(R.string.hydration_notification_text))
                .setPriority(NotificationCompat.PRIORITY_HIGH)  // HIGH priority for heads-up
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setDefaults(NotificationCompat.DEFAULT_SOUND or 
                    if (settings.vibrationEnabled) NotificationCompat.DEFAULT_VIBRATE else 0)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .build()
            
            // Show notification
            notificationManager.notify(NOTIFICATION_ID, notification)
        }
    }
}




