package com.example.wellnessapp.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.Switch
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnessapp.R
import com.example.wellnessapp.data.Habit

/**
 * Adapter for displaying and managing habits
 */
class HabitsAdapter(
    private val onHabitEdit: (Habit) -> Unit,
    private val onHabitDelete: (Habit) -> Unit,
    private val onHabitToggle: (Habit) -> Unit
) : RecyclerView.Adapter<HabitsAdapter.HabitViewHolder>() {
    
    private var habits: List<Habit> = emptyList()
    
    fun updateHabits(habits: List<Habit>) {
        this.habits = habits
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        holder.bind(habit)
    }
    
    override fun getItemCount(): Int = habits.size
    
    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val habitName: TextView = itemView.findViewById(R.id.habit_name)
        private val habitDescription: TextView = itemView.findViewById(R.id.habit_description)
        private val habitTarget: TextView = itemView.findViewById(R.id.habit_target)
        private val activeSwitch: Switch = itemView.findViewById(R.id.active_switch)
        private val editButton: ImageButton = itemView.findViewById(R.id.edit_button)
        private val deleteButton: ImageButton = itemView.findViewById(R.id.delete_button)
        
        fun bind(habit: Habit) {
            habitName.text = habit.name
            habitDescription.text = habit.description
            habitTarget.text = "Target: ${habit.targetCount} ${habit.unit}"
            
            // Remove listener before setting checked state to prevent triggering
            activeSwitch.setOnCheckedChangeListener(null)
            activeSwitch.isChecked = habit.isActive
            
            // Set up click listeners after setting state
            activeSwitch.setOnCheckedChangeListener { _, isChecked ->
                onHabitToggle(habit)
            }
            
            editButton.setOnClickListener {
                onHabitEdit(habit)
            }
            
            deleteButton.setOnClickListener {
                onHabitDelete(habit)
            }
        }
    }
}





