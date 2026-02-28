package com.example.wellnessapp.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnessapp.R
import com.example.wellnessapp.adapters.HabitsAdapter
import com.example.wellnessapp.data.DataManager
import com.example.wellnessapp.data.Habit
import com.google.android.material.floatingactionbutton.FloatingActionButton

/**
 * Fragment for managing daily habits
 */
class HabitsFragment : Fragment() {
    
    private lateinit var dataManager: DataManager
    private lateinit var habitsAdapter: HabitsAdapter
    private lateinit var habitsRecyclerView: RecyclerView
    private lateinit var addHabitFab: FloatingActionButton
    private lateinit var addHabitFabHeader: FloatingActionButton
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_habits, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        dataManager = DataManager(requireContext())
        setupViews(view)
        setupRecyclerView()
        loadHabits()
    }
    
    private fun setupViews(view: View) {
        habitsRecyclerView = view.findViewById(R.id.habits_recycler)
        addHabitFab = view.findViewById(R.id.add_habit_fab)
        addHabitFabHeader = view.findViewById(R.id.add_habit_fab_header)
        
        addHabitFab.setOnClickListener {
            showAddHabitDialog()
        }
        
        addHabitFabHeader.setOnClickListener {
            showAddHabitDialog()
        }
    }
    
    private fun setupRecyclerView() {
        habitsAdapter = HabitsAdapter(
            onHabitEdit = { habit -> showEditHabitDialog(habit) },
            onHabitDelete = { habit -> showDeleteHabitDialog(habit) },
            onHabitToggle = { habit -> toggleHabitActive(habit) }
        )
        
        habitsRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = habitsAdapter
        }
    }
    
    private fun loadHabits() {
        val habits = dataManager.getHabits()
        habitsAdapter.updateHabits(habits)
    }
    
    private fun showAddHabitDialog() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_habit, null)
        val nameEditText = dialogView.findViewById<EditText>(R.id.habit_name_edit)
        val descriptionEditText = dialogView.findViewById<EditText>(R.id.habit_description_edit)
        val targetEditText = dialogView.findViewById<EditText>(R.id.habit_target_edit)
        val unitEditText = dialogView.findViewById<EditText>(R.id.habit_unit_edit)
        
        AlertDialog.Builder(requireContext())
            .setTitle("Add New Habit")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = nameEditText.text.toString().trim()
                val description = descriptionEditText.text.toString().trim()
                val targetText = targetEditText.text.toString().trim()
                val unit = unitEditText.text.toString().trim()
                
                if (name.isNotEmpty() && targetText.isNotEmpty()) {
                    val target = targetText.toIntOrNull() ?: 1
                    val habit = Habit(
                        id = dataManager.generateId(),
                        name = name,
                        description = description,
                        targetCount = target,
                        unit = unit.ifEmpty { "times" },
                        isActive = true,
                        createdAt = java.util.Date()
                    )
                    
                    dataManager.addHabit(habit)
                    loadHabits()
                    Toast.makeText(context, "Habit added successfully", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Please fill in all required fields", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showEditHabitDialog(habit: Habit) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_habit, null)
        val nameEditText = dialogView.findViewById<EditText>(R.id.habit_name_edit)
        val descriptionEditText = dialogView.findViewById<EditText>(R.id.habit_description_edit)
        val targetEditText = dialogView.findViewById<EditText>(R.id.habit_target_edit)
        val unitEditText = dialogView.findViewById<EditText>(R.id.habit_unit_edit)
        
        // Pre-fill with existing data
        nameEditText.setText(habit.name)
        descriptionEditText.setText(habit.description)
        targetEditText.setText(habit.targetCount.toString())
        unitEditText.setText(habit.unit)
        
        AlertDialog.Builder(requireContext())
            .setTitle("Edit Habit")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val name = nameEditText.text.toString().trim()
                val description = descriptionEditText.text.toString().trim()
                val targetText = targetEditText.text.toString().trim()
                val unit = unitEditText.text.toString().trim()
                
                if (name.isNotEmpty() && targetText.isNotEmpty()) {
                    val target = targetText.toIntOrNull() ?: 1
                    val updatedHabit = habit.copy(
                        name = name,
                        description = description,
                        targetCount = target,
                        unit = unit.ifEmpty { "times" }
                    )
                    
                    dataManager.updateHabit(updatedHabit)
                    loadHabits()
                    Toast.makeText(context, "Habit updated successfully", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Please fill in all required fields", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showDeleteHabitDialog(habit: Habit) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete '${habit.name}'?")
            .setPositiveButton("Delete") { _, _ ->
                dataManager.deleteHabit(habit.id)
                loadHabits()
                Toast.makeText(context, "Habit deleted successfully", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun toggleHabitActive(habit: Habit) {
        val updatedHabit = habit.copy(isActive = !habit.isActive)
        dataManager.updateHabit(updatedHabit)
        loadHabits()
    }
}
