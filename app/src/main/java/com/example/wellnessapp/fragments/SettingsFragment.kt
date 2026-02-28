package com.example.wellnessapp.fragments

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.wellnessapp.R
import com.example.wellnessapp.data.AppSettings
import com.example.wellnessapp.data.DataManager
import com.example.wellnessapp.services.HydrationReminderWorker
import com.google.android.material.card.MaterialCardView
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textview.MaterialTextView
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.ExistingPeriodicWorkPolicy
import java.util.concurrent.TimeUnit

/**
 * Fragment for app settings and configuration
 */
class SettingsFragment : Fragment() {
    
    private lateinit var dataManager: DataManager
    private lateinit var hydrationSwitch: SwitchMaterial
    private lateinit var notificationSwitch: SwitchMaterial
    private lateinit var vibrationSwitch: SwitchMaterial
    private lateinit var intervalText: MaterialTextView
    private lateinit var intervalCard: MaterialCardView
    private lateinit var shareCard: MaterialCardView
    private lateinit var testNotificationCard: MaterialCardView
    private lateinit var widgetCard: MaterialCardView
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        dataManager = DataManager(requireContext())
        setupViews(view)
        loadSettings()
    }
    
    private fun setupViews(view: View) {
        hydrationSwitch = view.findViewById(R.id.hydration_switch)
        notificationSwitch = view.findViewById(R.id.notification_switch)
        vibrationSwitch = view.findViewById(R.id.vibration_switch)
        intervalText = view.findViewById(R.id.interval_text)
        intervalCard = view.findViewById(R.id.interval_card)
        shareCard = view.findViewById(R.id.share_card)
        testNotificationCard = view.findViewById(R.id.test_notification_card)
        widgetCard = view.findViewById(R.id.widget_card)
        
        // Set up click listeners
        hydrationSwitch.setOnCheckedChangeListener { _, isChecked ->
            updateHydrationSettings(isChecked)
        }
        
        notificationSwitch.setOnCheckedChangeListener { _, isChecked ->
            updateNotificationSettings(isChecked)
        }
        
        vibrationSwitch.setOnCheckedChangeListener { _, isChecked ->
            updateVibrationSettings(isChecked)
        }
        
        intervalCard.setOnClickListener {
            showIntervalDialog()
        }
        
        shareCard.setOnClickListener {
            shareMoodSummary()
        }
        
        testNotificationCard.setOnClickListener {
            testNotification()
        }
        
        widgetCard.setOnClickListener {
            showWidgetInfo()
        }
    }
    
    private fun loadSettings() {
        val settings = dataManager.getSettings()
        
        hydrationSwitch.isChecked = settings.hydrationReminderEnabled
        notificationSwitch.isChecked = settings.notificationEnabled
        vibrationSwitch.isChecked = settings.vibrationEnabled
        
        updateIntervalText(settings.hydrationIntervalMinutes)
        updateIntervalCardVisibility(settings.hydrationReminderEnabled)
    }
    
    private fun updateHydrationSettings(enabled: Boolean) {
        val settings = dataManager.getSettings()
        val updatedSettings = settings.copy(hydrationReminderEnabled = enabled)
        dataManager.saveSettings(updatedSettings)
        
        updateIntervalCardVisibility(enabled)
        
        if (enabled) {
            startHydrationReminders(updatedSettings.hydrationIntervalMinutes)
            Toast.makeText(context, "Hydration reminders enabled", Toast.LENGTH_SHORT).show()
        } else {
            stopHydrationReminders()
            Toast.makeText(context, "Hydration reminders disabled", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun updateNotificationSettings(enabled: Boolean) {
        val settings = dataManager.getSettings()
        val updatedSettings = settings.copy(notificationEnabled = enabled)
        dataManager.saveSettings(updatedSettings)
        
        Toast.makeText(context, "Notifications ${if (enabled) "enabled" else "disabled"}", Toast.LENGTH_SHORT).show()
    }
    
    private fun updateVibrationSettings(enabled: Boolean) {
        val settings = dataManager.getSettings()
        val updatedSettings = settings.copy(vibrationEnabled = enabled)
        dataManager.saveSettings(updatedSettings)
        
        Toast.makeText(context, "Vibration ${if (enabled) "enabled" else "disabled"}", Toast.LENGTH_SHORT).show()
    }
    
    private fun updateIntervalCardVisibility(enabled: Boolean) {
        intervalCard.visibility = if (enabled) View.VISIBLE else View.GONE
    }
    
    private fun updateIntervalText(minutes: Int) {
        val hours = minutes / 60
        val remainingMinutes = minutes % 60
        
        val intervalText = when {
            hours > 0 && remainingMinutes > 0 -> "$hours hours $remainingMinutes minutes"
            hours > 0 -> "$hours hours"
            else -> "$minutes minutes"
        }
        
        this.intervalText.text = "Reminder interval: $intervalText"
    }
    
    private fun showIntervalDialog() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_interval_selector, null)
        val seekBar = dialogView.findViewById<SeekBar>(R.id.interval_seekbar)
        val intervalDisplay = dialogView.findViewById<MaterialTextView>(R.id.interval_display)
        
        val currentSettings = dataManager.getSettings()
        val currentMinutes = currentSettings.hydrationIntervalMinutes
        
        // Set up seekbar (15 minutes to 4 hours)
        seekBar.max = 225 // 4 hours in 15-minute increments
        seekBar.progress = (currentMinutes - 15) / 15
        updateIntervalDisplay(intervalDisplay, currentMinutes)
        
        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val minutes = (progress * 15) + 15
                updateIntervalDisplay(intervalDisplay, minutes)
            }
            
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
        
        AlertDialog.Builder(requireContext())
            .setTitle("Set Reminder Interval")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val minutes = (seekBar.progress * 15) + 15
                val settings = dataManager.getSettings()
                val updatedSettings = settings.copy(hydrationIntervalMinutes = minutes)
                dataManager.saveSettings(updatedSettings)
                
                updateIntervalText(minutes)
                
                if (updatedSettings.hydrationReminderEnabled) {
                    startHydrationReminders(minutes)
                }
                
                Toast.makeText(context, "Reminder interval updated", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun updateIntervalDisplay(textView: MaterialTextView, minutes: Int) {
        val hours = minutes / 60
        val remainingMinutes = minutes % 60
        
        val displayText = when {
            hours > 0 && remainingMinutes > 0 -> "$hours hours $remainingMinutes minutes"
            hours > 0 -> "$hours hours"
            else -> "$minutes minutes"
        }
        
        textView.text = displayText
    }
    
    private fun startHydrationReminders(intervalMinutes: Int) {
        // WorkManager requires minimum 15 minutes for PeriodicWork
        val safeInterval = maxOf(intervalMinutes, 15)
        
        val workRequest = PeriodicWorkRequestBuilder<HydrationReminderWorker>(
            safeInterval.toLong(),
            TimeUnit.MINUTES
        )
            .addTag(HYDRATION_WORK_TAG)
            .build()
        
        // Use enqueueUniquePeriodicWork to replace existing work
        WorkManager.getInstance(requireContext()).enqueueUniquePeriodicWork(
            HYDRATION_WORK_NAME,
            ExistingPeriodicWorkPolicy.REPLACE,
            workRequest
        )
    }
    
    private fun stopHydrationReminders() {
        WorkManager.getInstance(requireContext()).cancelUniqueWork(HYDRATION_WORK_NAME)
    }
    
    private fun testNotification() {
        val settings = dataManager.getSettings()
        
        if (!settings.notificationEnabled) {
            Toast.makeText(context, "Please enable notifications first", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Send a test notification immediately
        HydrationReminderWorker.sendTestNotification(requireContext(), settings)
        Toast.makeText(context, "Test notification sent!", Toast.LENGTH_SHORT).show()
    }
    
    companion object {
        private const val HYDRATION_WORK_TAG = "hydration_reminder"
        private const val HYDRATION_WORK_NAME = "hydration_reminder_work"
    }
    
    private fun shareMoodSummary() {
        val moodEntries = dataManager.getMoodEntries()
        val today = dataManager.getCurrentDate()
        val todayMoods = moodEntries.filter { it.date == today }
        
        if (todayMoods.isNotEmpty()) {
            val latestMood = todayMoods.maxByOrNull { it.createdAt }
            val shareText = "Today I'm feeling ${latestMood?.emoji} ${latestMood?.mood}!\n\nTracked with WellnessApp"
            
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            
            startActivity(Intent.createChooser(shareIntent, "Share your mood"))
        } else {
            Toast.makeText(context, "No mood logged today to share", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showWidgetInfo() {
        AlertDialog.Builder(requireContext())
            .setTitle("Home Screen Widget")
            .setMessage("Add the WellnessApp widget to your home screen to see today's habit completion progress at a glance!")
            .setPositiveButton("OK", null)
            .show()
    }
}
