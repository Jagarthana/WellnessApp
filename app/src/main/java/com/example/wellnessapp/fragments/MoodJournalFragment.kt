package com.example.wellnessapp.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.GridView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnessapp.R
import com.example.wellnessapp.adapters.MoodHistoryAdapter
import com.example.wellnessapp.adapters.MoodSelectorAdapter
import com.example.wellnessapp.data.DataManager
import com.example.wellnessapp.data.MoodEntry
import com.example.wellnessapp.data.MoodOptions
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textview.MaterialTextView
import java.text.SimpleDateFormat
import java.util.*

/**
 * Fragment for mood journal functionality
 */
class MoodJournalFragment : Fragment() {
    
    private lateinit var dataManager: DataManager
    private lateinit var moodHistoryAdapter: MoodHistoryAdapter
    private lateinit var moodHistoryRecycler: RecyclerView
    private lateinit var logMoodButton: MaterialButton
    private lateinit var addMoodFab: FloatingActionButton
    private lateinit var todayMoodCard: MaterialCardView
    private lateinit var todayMoodText: MaterialTextView
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_mood_journal, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        dataManager = DataManager(requireContext())
        setupViews(view)
        setupRecyclerView()
        loadMoodData()
    }
    
    private fun setupViews(view: View) {
        moodHistoryRecycler = view.findViewById(R.id.mood_history_recycler)
        logMoodButton = view.findViewById(R.id.log_mood_button)
        addMoodFab = view.findViewById(R.id.add_mood_fab)
        todayMoodCard = view.findViewById(R.id.today_mood_card)
        todayMoodText = view.findViewById(R.id.today_mood_text)
        
        logMoodButton.setOnClickListener {
            showMoodSelectorDialog()
        }
        
        addMoodFab.setOnClickListener {
            showMoodSelectorDialog()
        }
    }
    
    private fun setupRecyclerView() {
        moodHistoryAdapter = MoodHistoryAdapter()
        moodHistoryRecycler.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = moodHistoryAdapter
        }
    }
    
    private fun loadMoodData() {
        val today = dataManager.getCurrentDate()
        val todayMoods = dataManager.getMoodEntriesForDate(today)
        val allMoods = dataManager.getMoodEntries().sortedByDescending { it.createdAt }
        
        // Update today's mood display
        val latestTodayMood = todayMoods.maxByOrNull { it.createdAt }
        if (latestTodayMood != null) {
            todayMoodText.text = "Today: ${latestTodayMood.emoji} ${latestTodayMood.mood}"
            if (latestTodayMood.note.isNotEmpty()) {
                todayMoodText.text = "${todayMoodText.text}\n\"${latestTodayMood.note}\""
            }
        } else {
            todayMoodText.text = "No mood logged today"
        }
        
        // Update mood history
        moodHistoryAdapter.updateMoods(allMoods)
    }
    
    private fun showMoodSelectorDialog() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_mood_selector, null)
        val moodGrid = dialogView.findViewById<GridView>(R.id.mood_grid)
        val noteEditText = dialogView.findViewById<EditText>(R.id.mood_note_edit)
        
        val moodAdapter = MoodSelectorAdapter { selectedMood ->
            // Handle mood selection
            val note = noteEditText.text.toString().trim()
            val moodEntry = MoodEntry(
                id = dataManager.generateId(),
                emoji = selectedMood.first,
                mood = selectedMood.second,
                note = note,
                date = dataManager.getCurrentDate(),
                time = dataManager.getCurrentTime(),
                createdAt = Date()
            )
            
            dataManager.addMoodEntry(moodEntry)
            loadMoodData()
            Toast.makeText(context, "Mood logged successfully", Toast.LENGTH_SHORT).show()
        }
        
        moodGrid.adapter = moodAdapter
        moodAdapter.updateMoods(MoodOptions.moods)
        
        AlertDialog.Builder(requireContext())
            .setTitle("Log Your Mood")
            .setView(dialogView)
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    override fun onResume() {
        super.onResume()
        loadMoodData() // Refresh when returning to this fragment
    }
}
