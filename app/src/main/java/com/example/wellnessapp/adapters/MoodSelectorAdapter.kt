package com.example.wellnessapp.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import com.example.wellnessapp.R

/**
 * Adapter for mood selector grid
 */
class MoodSelectorAdapter(
    private val onMoodSelected: (Pair<String, String>) -> Unit
) : BaseAdapter() {
    
    private var moods: List<Pair<String, String>> = emptyList()
    
    fun updateMoods(moods: List<Pair<String, String>>) {
        this.moods = moods
        notifyDataSetChanged()
    }
    
    override fun getCount(): Int = moods.size
    
    override fun getItem(position: Int): Pair<String, String> = moods[position]
    
    override fun getItemId(position: Int): Long = position.toLong()
    
    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(parent?.context)
            .inflate(R.layout.item_mood_selector, parent, false)
        
        val mood = getItem(position)
        val emojiText = view.findViewById<TextView>(R.id.mood_emoji)
        val moodText = view.findViewById<TextView>(R.id.mood_name)
        
        emojiText.text = mood.first
        moodText.text = mood.second
        
        view.setOnClickListener {
            onMoodSelected(mood)
        }
        
        return view
    }
}









