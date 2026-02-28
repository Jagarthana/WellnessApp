package com.example.wellnessapp.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnessapp.R
import com.example.wellnessapp.data.MoodEntry
import java.text.SimpleDateFormat
import java.util.*

/**
 * Adapter for mood history list
 */
class MoodHistoryAdapter : RecyclerView.Adapter<MoodHistoryAdapter.MoodViewHolder>() {
    
    private var moods: List<MoodEntry> = emptyList()
    
    fun updateMoods(moods: List<MoodEntry>) {
        this.moods = moods
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood_history, parent, false)
        return MoodViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val mood = moods[position]
        holder.bind(mood)
    }
    
    override fun getItemCount(): Int = moods.size
    
    inner class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val emojiText: TextView = itemView.findViewById(R.id.mood_emoji)
        private val moodName: TextView = itemView.findViewById(R.id.mood_name)
        private val dateText: TextView = itemView.findViewById(R.id.mood_date)
        private val timeText: TextView = itemView.findViewById(R.id.mood_time)
        private val noteText: TextView = itemView.findViewById(R.id.mood_note)
        
        fun bind(mood: MoodEntry) {
            emojiText.text = mood.emoji
            moodName.text = mood.mood
            dateText.text = formatDate(mood.date)
            timeText.text = mood.time
            
            if (mood.note.isNotEmpty()) {
                noteText.text = mood.note
                noteText.visibility = View.VISIBLE
            } else {
                noteText.visibility = View.GONE
            }
        }
        
        private fun formatDate(dateString: String): String {
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val outputFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                val date = inputFormat.parse(dateString)
                outputFormat.format(date ?: Date())
            } catch (e: Exception) {
                dateString
            }
        }
    }
}









