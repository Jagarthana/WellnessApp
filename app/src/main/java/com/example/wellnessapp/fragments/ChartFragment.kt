package com.example.wellnessapp.fragments

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.example.wellnessapp.R
import com.example.wellnessapp.data.DataManager
import com.example.wellnessapp.data.MoodEntry
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import java.text.SimpleDateFormat
import java.util.*

/**
 * DialogFragment for displaying mood trend chart
 */
class ChartFragment : DialogFragment() {
    
    private lateinit var dataManager: DataManager
    private lateinit var moodChart: LineChart
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_chart, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Set dialog properties
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        
        dataManager = DataManager(requireContext())
        moodChart = view.findViewById(R.id.mood_chart)
        
        setupChart()
        loadMoodData()
    }
    
    
    private fun setupChart() {
        moodChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            
            // Configure X-axis
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                granularity = 1f
                setDrawGridLines(false)
                setDrawAxisLine(true)
            }
            
            // Configure Y-axis
            axisLeft.apply {
                setDrawGridLines(true)
                setDrawAxisLine(true)
                axisMinimum = 0f
                axisMaximum = 10f
                granularity = 1f
            }
            
            axisRight.isEnabled = false
            
            legend.isEnabled = false
        }
    }
    
    private fun loadMoodData() {
        val moodEntries = dataManager.getMoodEntries()
        val last7Days = getLast7Days()
        
        // Group moods by date and get the latest mood for each day
        val dailyMoods = mutableMapOf<String, MoodEntry>()
        moodEntries.forEach { mood ->
            if (last7Days.contains(mood.date)) {
                val existing = dailyMoods[mood.date]
                if (existing == null || mood.createdAt > existing.createdAt) {
                    dailyMoods[mood.date] = mood
                }
            }
        }
        
        // Create chart data
        val entries = mutableListOf<Entry>()
        val labels = mutableListOf<String>()
        
        last7Days.forEachIndexed { index, date ->
            val mood = dailyMoods[date]
            val moodValue = getMoodValue(mood?.mood ?: "Neutral")
            entries.add(Entry(index.toFloat(), moodValue.toFloat()))
            labels.add(formatDate(date))
        }
        
        // Create dataset
        val dataSet = LineDataSet(entries, "Mood Trend").apply {
            color = Color.parseColor("#4CAF50")
            setCircleColor(Color.parseColor("#4CAF50"))
            lineWidth = 3f
            circleRadius = 6f
            setDrawFilled(true)
            fillColor = Color.parseColor("#4CAF50")
            fillAlpha = 50
            setDrawValues(false)
        }
        
        val lineData = LineData(dataSet)
        moodChart.data = lineData
        
        // Set X-axis labels
        moodChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        
        // Refresh chart
        moodChart.invalidate()
    }
    
    private fun getLast7Days(): List<String> {
        val days = mutableListOf<String>()
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        
        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            days.add(dateFormat.format(calendar.time))
        }
        
        return days
    }
    
    private fun getMoodValue(mood: String): Int {
        return when (mood.lowercase()) {
            "happy" -> 9
            "excited" -> 10
            "confident" -> 8
            "loved" -> 9
            "calm" -> 7
            "neutral" -> 5
            "tired" -> 4
            "disappointed" -> 3
            "sad" -> 2
            "anxious" -> 3
            "angry" -> 1
            else -> 5
        }
    }
    
    private fun formatDate(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
            val date = inputFormat.parse(dateString)
            outputFormat.format(date ?: Date())
        } catch (e: Exception) {
            dateString
        }
    }
}
