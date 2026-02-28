package com.example.wellnessapp.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnessapp.R
import com.example.wellnessapp.data.Habit
import com.example.wellnessapp.data.HabitCompletion

/**
 * Adapter for displaying today's habits with completion status
 */
class TodayHabitsAdapter(
    private val onHabitToggle: (Habit, Boolean) -> Unit
) : RecyclerView.Adapter<TodayHabitsAdapter.HabitViewHolder>() {
    
    private var habits: List<Habit> = emptyList()
    private var completions: List<HabitCompletion> = emptyList()
    
    fun updateHabits(habits: List<Habit>, completions: List<HabitCompletion>) {
        this.habits = habits
        this.completions = completions
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_today_habit, parent, false)
        return HabitViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        val completion = completions.find { it.habitId == habit.id }
        val isCompleted = completion?.isCompleted ?: false
        
        holder.bind(habit, isCompleted)
    }
    
    override fun getItemCount(): Int = habits.size
    
    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val habitName: TextView = itemView.findViewById(R.id.habit_name)
        private val habitDescription: TextView = itemView.findViewById(R.id.habit_description)
        private val habitTarget: TextView = itemView.findViewById(R.id.habit_target)
        private val completionCheckbox: CheckBox = itemView.findViewById(R.id.completion_checkbox)
        
        fun bind(habit: Habit, isCompleted: Boolean) {
            habitName.text = habit.name
            habitDescription.text = habit.description
            habitTarget.text = "Target: ${habit.targetCount} ${habit.unit}"
            
            // Remove listener before setting checked state to prevent triggering
            completionCheckbox.setOnCheckedChangeListener(null)
            completionCheckbox.isChecked = isCompleted
            
            // Set listener after setting the checked state
            completionCheckbox.setOnCheckedChangeListener { _, checked ->
                onHabitToggle(habit, checked)
            }
        }
    }
}





