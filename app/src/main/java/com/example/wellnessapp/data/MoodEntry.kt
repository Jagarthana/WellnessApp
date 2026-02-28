package com.example.wellnessapp.data

import java.util.Date

/**
 * Data class representing a mood entry
 */
data class MoodEntry(
    val id: String = "",
    val emoji: String = "😊",
    val mood: String = "Happy",
    val note: String = "",
    val date: String = "", // Format: yyyy-MM-dd
    val time: String = "", // Format: HH:mm
    val createdAt: Date = Date()
)

/**
 * Available mood options with emojis
 */
object MoodOptions {
    val moods = listOf(
        "😊" to "Happy",
        "😢" to "Sad", 
        "😴" to "Tired",
        "😤" to "Angry",
        "😰" to "Anxious",
        "😌" to "Calm",
        "🤗" to "Excited",
        "😔" to "Disappointed",
        "😎" to "Confident",
        "🥰" to "Loved"
    )
}



