package com.example.wellnessapp.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnessapp.R
import com.example.wellnessapp.adapters.TodayHabitsAdapter
import com.example.wellnessapp.data.DataManager
import com.example.wellnessapp.data.Habit
import com.example.wellnessapp.data.HabitCompletion
import com.example.wellnessapp.data.MoodEntry
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textview.MaterialTextView
import java.text.SimpleDateFormat
import java.util.*
import java.util.Calendar

/**
 * Home fragment showing today's overview
 */
class HomeFragment : Fragment() {
    
    private lateinit var dataManager: DataManager
    private lateinit var todayHabitsAdapter: TodayHabitsAdapter
    private lateinit var habitsRecyclerView: RecyclerView
    private lateinit var habitsCountText: MaterialTextView
    private lateinit var waterCountText: MaterialTextView
    private lateinit var streakCountText: MaterialTextView
    private lateinit var moodDisplayText: MaterialTextView
    private lateinit var habitsProgressText: MaterialTextView
    private lateinit var habitsProgressBar: ProgressBar
    private lateinit var progressPercentage: MaterialTextView
    private lateinit var moodCard: MaterialCardView
    private lateinit var moodText: MaterialTextView
    private lateinit var hydrationCard: MaterialCardView
    private lateinit var hydrationText: MaterialTextView
    private lateinit var chartCard: MaterialCardView
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        dataManager = DataManager(requireContext())
        setupViews(view)
        setupRecyclerView()
        loadTodayData()
    }
    
    private fun setupViews(view: View) {
        habitsRecyclerView = view.findViewById(R.id.today_habits_recycler)
        habitsCountText = view.findViewById(R.id.habits_count)
        waterCountText = view.findViewById(R.id.water_count)
        streakCountText = view.findViewById(R.id.streak_count)
        moodDisplayText = view.findViewById(R.id.mood_display)
        habitsProgressText = view.findViewById(R.id.habits_progress_text)
        habitsProgressBar = view.findViewById(R.id.habits_progress_bar)
        progressPercentage = view.findViewById(R.id.progress_percentage)
        moodCard = view.findViewById(R.id.mood_card)
        moodText = view.findViewById(R.id.mood_text)
        hydrationCard = view.findViewById(R.id.hydration_card)
        hydrationText = view.findViewById(R.id.hydration_text)
        chartCard = view.findViewById(R.id.chart_card)
        
        // Set up mood card click listener
        moodCard.setOnClickListener {
            // Navigate to mood journal
            (activity as? com.example.wellnessapp.MainActivity)?.let { mainActivity ->
                mainActivity.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation)
                    .selectedItemId = R.id.nav_mood
            }
        }
        
        // Set up hydration card click listener
        hydrationCard.setOnClickListener {
            // Navigate to settings for hydration reminders
            (activity as? com.example.wellnessapp.MainActivity)?.let { mainActivity ->
                mainActivity.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation)
                    .selectedItemId = R.id.nav_settings
            }
        }
        
        // Set up chart card click listener
        chartCard.setOnClickListener {
            // Show chart dialog
            showChartDialog()
        }
        
        // Set up "Manage Habits" click listener
        view.findViewById<TextView>(R.id.habits_progress_text)?.setOnClickListener {
            // Navigate to habits section
            (activity as? com.example.wellnessapp.MainActivity)?.let { mainActivity ->
                mainActivity.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation)
                    .selectedItemId = R.id.nav_habits
            }
        }
        
        // Set up "Manage Habits" link click listener
        view.findViewById<TextView>(R.id.manage_habits_link)?.setOnClickListener {
            // Navigate to habits section
            (activity as? com.example.wellnessapp.MainActivity)?.let { mainActivity ->
                mainActivity.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation)
                    .selectedItemId = R.id.nav_habits
            }
        }
    }
    
    private fun setupRecyclerView() {
        todayHabitsAdapter = TodayHabitsAdapter(
            onHabitToggle = { habit, isCompleted ->
                toggleHabitCompletion(habit, isCompleted)
            }
        )
        
        habitsRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = todayHabitsAdapter
        }
    }
    
    private fun loadTodayData() {
        val today = dataManager.getCurrentDate()
        val habits = dataManager.getHabits().filter { it.isActive }
        val completions = dataManager.getHabitCompletionsForDate(today)
        val moodEntries = dataManager.getMoodEntriesForDate(today)
        
        // Update habits list
        todayHabitsAdapter.updateHabits(habits, completions)
        
        // Update summary cards
        val completedCount = completions.count { it.isCompleted }
        val totalCount = habits.size
        val progressPercentageValue = if (totalCount > 0) (completedCount * 100) / totalCount else 0
        
        // Habits card
        habitsCountText.text = "$completedCount/$totalCount"
        habitsProgressText.text = "$completedCount of $totalCount completed"
        habitsProgressBar.progress = progressPercentageValue
        progressPercentage.text = "$progressPercentageValue%"
        
        // Water card (simulate water intake - in real app, this would be tracked)
        val waterIntake = 6 // This would come from water tracking data
        val waterGoal = 8
        waterCountText.text = "$waterIntake/$waterGoal"
        
        // Streak card (calculate current streak)
        val streak = calculateCurrentStreak()
        streakCountText.text = streak.toString()
        
        // Mood card
        val latestMood = moodEntries.maxByOrNull { it.createdAt }
        if (latestMood != null) {
            moodDisplayText.text = latestMood.emoji
            moodText.text = "Latest mood: ${latestMood.emoji} ${latestMood.mood}"
        } else {
            moodDisplayText.text = "N/A"
            moodText.text = "Log your mood today"
        }
        
        // Update hydration reminder
        val settings = dataManager.getSettings()
        if (settings.hydrationReminderEnabled) {
            hydrationText.text = "Hydration reminders every ${settings.hydrationIntervalMinutes} minutes"
        } else {
            hydrationText.text = "Enable hydration reminders"
        }
    }
    
    private fun calculateCurrentStreak(): Int {
        // Calculate consecutive days of habit completion
        val habits = dataManager.getHabits().filter { it.isActive }
        if (habits.isEmpty()) return 0
        
        var streak = 0
        val calendar = Calendar.getInstance()
        
        while (true) {
            val dateString = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(calendar.time)
            val completions = dataManager.getHabitCompletionsForDate(dateString)
            val completedHabits = completions.count { it.isCompleted }
            
            if (completedHabits == habits.size) {
                streak++
                calendar.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }
        
        return streak
    }
    
    private fun toggleHabitCompletion(habit: Habit, isCompleted: Boolean) {
        val today = dataManager.getCurrentDate()
        val completion = HabitCompletion(
            id = dataManager.generateId(),
            habitId = habit.id,
            date = today,
            completedCount = if (isCompleted) habit.targetCount else 0,
            isCompleted = isCompleted,
            completedAt = Date()
        )
        
        dataManager.addHabitCompletion(completion)
        loadTodayData() // Refresh the data
    }
    
    private fun showChartDialog() {
        val chartFragment = ChartFragment()
        chartFragment.show(parentFragmentManager, "chart_dialog")
    }
    
    override fun onResume() {
        super.onResume()
        loadTodayData() // Refresh when returning to this fragment
    }
}
