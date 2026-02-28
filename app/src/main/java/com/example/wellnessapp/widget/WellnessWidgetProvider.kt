package com.example.wellnessapp.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.example.wellnessapp.R
import com.example.wellnessapp.data.DataManager

/**
 * Widget provider for wellness app home screen widget
 */
class WellnessWidgetProvider : AppWidgetProvider() {
    
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }
    
    override fun onEnabled(context: Context) {
        // Called when the first widget is created
    }
    
    override fun onDisabled(context: Context) {
        // Called when the last widget is deleted
    }
    
    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val dataManager = DataManager(context)
            val today = dataManager.getCurrentDate()
            val habits = dataManager.getHabits().filter { it.isActive }
            val completions = dataManager.getHabitCompletionsForDate(today)
            
            val completedCount = completions.count { it.isCompleted }
            val totalCount = habits.size
            val progressPercentage = if (totalCount > 0) (completedCount * 100) / totalCount else 0
            
            val views = RemoteViews(context.packageName, R.layout.wellness_widget)
            views.setTextViewText(R.id.progress_text, "$completedCount/$totalCount habits completed")
            views.setTextViewText(R.id.percentage_text, "$progressPercentage%")
            views.setProgressBar(R.id.progress_bar, 100, progressPercentage, false)
            
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}









