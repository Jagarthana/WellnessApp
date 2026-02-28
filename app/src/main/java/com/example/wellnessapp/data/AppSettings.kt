package com.example.wellnessapp.data

/**
 * Data class representing app settings
 */
data class AppSettings(
    val hydrationReminderEnabled: Boolean = true,
    val hydrationIntervalMinutes: Int = 60, // Default: 1 hour
    val notificationEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val theme: String = "light" // light, dark, auto
)



