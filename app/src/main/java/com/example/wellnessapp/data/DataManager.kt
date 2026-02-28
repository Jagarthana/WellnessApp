package com.example.wellnessapp.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

/**
 * Manages data persistence using SharedPreferences
 */
class DataManager(private val context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences("wellness_app", Context.MODE_PRIVATE)
    private val gson = Gson()
    
    // Habit Management
    fun saveHabits(habits: List<Habit>) {
        val json = gson.toJson(habits)
        prefs.edit().putString("habits", json).apply()
    }
    
    fun getHabits(): List<Habit> {
        val json = prefs.getString("habits", null) ?: return emptyList()
        val type = object : TypeToken<List<Habit>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }
    
    fun addHabit(habit: Habit) {
        val habits = getHabits().toMutableList()
        habits.add(habit)
        saveHabits(habits)
    }
    
    fun updateHabit(habit: Habit) {
        val habits = getHabits().toMutableList()
        val index = habits.indexOfFirst { it.id == habit.id }
        if (index != -1) {
            habits[index] = habit
            saveHabits(habits)
        }
    }
    
    fun deleteHabit(habitId: String) {
        val habits = getHabits().toMutableList()
        habits.removeAll { it.id == habitId }
        saveHabits(habits)
    }
    
    // Habit Completion Management
    fun saveHabitCompletions(completions: List<HabitCompletion>) {
        val json = gson.toJson(completions)
        prefs.edit().putString("habit_completions", json).apply()
    }
    
    fun getHabitCompletions(): List<HabitCompletion> {
        val json = prefs.getString("habit_completions", null) ?: return emptyList()
        val type = object : TypeToken<List<HabitCompletion>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }
    
    fun addHabitCompletion(completion: HabitCompletion) {
        val completions = getHabitCompletions().toMutableList()
        // Remove existing completion for same habit and date
        completions.removeAll { it.habitId == completion.habitId && it.date == completion.date }
        completions.add(completion)
        saveHabitCompletions(completions)
    }
    
    fun getHabitCompletionsForDate(date: String): List<HabitCompletion> {
        return getHabitCompletions().filter { it.date == date }
    }
    
    fun getHabitCompletionsForHabit(habitId: String): List<HabitCompletion> {
        return getHabitCompletions().filter { it.habitId == habitId }
    }
    
    // Mood Entry Management
    fun saveMoodEntries(entries: List<MoodEntry>) {
        val json = gson.toJson(entries)
        prefs.edit().putString("mood_entries", json).apply()
    }
    
    fun getMoodEntries(): List<MoodEntry> {
        val json = prefs.getString("mood_entries", null) ?: return emptyList()
        val type = object : TypeToken<List<MoodEntry>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }
    
    fun addMoodEntry(entry: MoodEntry) {
        val entries = getMoodEntries().toMutableList()
        entries.add(entry)
        saveMoodEntries(entries)
    }
    
    fun getMoodEntriesForDate(date: String): List<MoodEntry> {
        return getMoodEntries().filter { it.date == date }
    }
    
    fun getMoodEntriesForWeek(startDate: String): List<MoodEntry> {
        return getMoodEntries().filter { entry ->
            val entryDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(entry.date)
            val start = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(startDate)
            val end = Calendar.getInstance().apply {
                time = start
                add(Calendar.DAY_OF_YEAR, 6)
            }.time
            
            entryDate != null && entryDate >= start && entryDate <= end
        }
    }
    
    // Settings Management
    fun saveSettings(settings: AppSettings) {
        val json = gson.toJson(settings)
        prefs.edit().putString("app_settings", json).apply()
    }
    
    fun getSettings(): AppSettings {
        val json = prefs.getString("app_settings", null) ?: return AppSettings()
        return gson.fromJson(json, AppSettings::class.java) ?: AppSettings()
    }
    
    // Utility functions
    fun getCurrentDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }
    
    fun getCurrentTime(): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }
    
    fun generateId(): String {
        return UUID.randomUUID().toString()
    }
}



