package com.example.wellnessapp.data

import java.util.Date

/**
 * Data class representing a wellness habit
 */
data class Habit(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val targetCount: Int = 1,
    val unit: String = "times",
    val isActive: Boolean = true,
    val createdAt: Date = Date()
)

/**
 * Data class representing a habit completion entry
 */
data class HabitCompletion(
    val id: String = "",
    val habitId: String = "",
    val date: String = "", // Format: yyyy-MM-dd
    val completedCount: Int = 0,
    val isCompleted: Boolean = false,
    val completedAt: Date = Date()
)



