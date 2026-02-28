# WellnessApp - Android Wellness Management Application

## Overview
WellnessApp is a comprehensive Android application designed to help users manage their daily health routines and track their wellness journey. The app combines multiple features including habit tracking, mood journaling, hydration reminders, and data visualization.

## Features

### 1. Daily Habit Tracker
- **Add, Edit, Delete Habits**: Create custom wellness habits with descriptions, target counts, and units
- **Progress Tracking**: Visual completion status for each day
- **Active/Inactive Toggle**: Enable or disable habits as needed
- **Real-time Updates**: Instant progress updates on the home screen

### 2. Mood Journal with Emoji Selector
- **Emoji-based Mood Selection**: Choose from 10 different mood emojis
- **Mood History**: View past mood entries with timestamps
- **Notes Support**: Add personal notes to mood entries
- **Calendar View**: Browse mood history by date

### 3. Hydration Reminder System
- **Customizable Intervals**: Set reminder intervals from 15 minutes to 4 hours
- **Smart Notifications**: WorkManager-based background reminders
- **Settings Control**: Enable/disable notifications and vibration
- **Persistent Settings**: Reminder preferences saved across sessions

### 4. Advanced Features
- **Mood Trend Chart**: MPAndroidChart integration showing 7-day mood trends
- **Home Screen Widget**: Display today's habit completion percentage
- **Data Sharing**: Share mood summaries via implicit intents
- **Responsive UI**: Adapts to different screen sizes and orientations

## Technical Implementation

### Architecture
- **Fragments**: Modular UI components for different screens
- **Bottom Navigation**: Easy navigation between main features
- **Material Design**: Modern UI following Material Design principles
- **MVVM Pattern**: Clean separation of concerns

### Data Persistence
- **SharedPreferences**: Local storage for user data and settings
- **JSON Serialization**: Gson for complex data structures
- **No Database**: Lightweight storage solution as per requirements

### Key Components

#### Data Models
- `Habit`: Represents wellness habits with metadata
- `HabitCompletion`: Tracks daily habit completion
- `MoodEntry`: Stores mood data with emoji and notes
- `AppSettings`: Application configuration

#### Services
- `HydrationReminderWorker`: Background notification service
- `DataManager`: Centralized data persistence layer

#### UI Components
- `HomeFragment`: Dashboard with today's overview
- `HabitsFragment`: Habit management interface
- `MoodJournalFragment`: Mood logging and history
- `SettingsFragment`: App configuration
- `ChartFragment`: Mood trend visualization

### Dependencies
```kotlin
// Navigation
implementation("androidx.navigation:navigation-fragment-ktx:2.7.6")
implementation("androidx.navigation:navigation-ui-ktx:2.7.6")

// WorkManager for notifications
implementation("androidx.work:work-runtime-ktx:2.9.0")

// MPAndroidChart for charts
implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

// Gson for JSON serialization
implementation("com.google.code.gson:gson:2.10.1")
```

## Color Palette
The app uses a wellness-focused color scheme:
- **Primary Green**: #4CAF50 (main brand color)
- **Secondary Blue**: #2196F3 (accent color)
- **Success Green**: #4CAF50 (completion indicators)
- **Mood Colors**: Various colors for different mood states
- **Background**: Light grey (#FAFAFA) for clean appearance

## Permissions
- `POST_NOTIFICATIONS`: For hydration reminders
- `VIBRATE`: For notification feedback
- `WAKE_LOCK`: For background work
- `RECEIVE_BOOT_COMPLETED`: For persistent reminders

## Usage

### Getting Started
1. Launch the app to see the home dashboard
2. Navigate using the bottom navigation bar
3. Add your first habit in the Habits section
4. Log your mood in the Mood Journal
5. Configure hydration reminders in Settings

### Habit Management
1. Tap the "+" button in the Habits section
2. Enter habit name, description, target count, and unit
3. Toggle habits active/inactive as needed
4. Edit or delete habits using the action buttons

### Mood Tracking
1. Go to the Mood Journal section
2. Tap "Log Mood" to open the emoji selector
3. Choose your mood and add optional notes
4. View your mood history below

### Settings Configuration
1. Navigate to Settings
2. Enable/disable hydration reminders
3. Set your preferred reminder interval
4. Configure notification and vibration settings

## Screenshots
The app features:
- Clean, intuitive interface with Material Design
- Colorful mood selection with emojis
- Progress tracking with visual indicators
- Responsive layout for phones and tablets
- Dark/light theme support

## Requirements Met
✅ **Daily Habit Tracker**: Full CRUD operations with progress tracking  
✅ **Mood Journal**: Emoji selector with history view  
✅ **Hydration Reminder**: WorkManager-based notifications  
✅ **Advanced Features**: Home screen widget + mood trend chart  
✅ **Data Persistence**: SharedPreferences with JSON serialization  
✅ **Responsive UI**: Material Design with proper theming  
✅ **Navigation**: Fragment-based architecture with bottom navigation  
✅ **Intents**: Implicit intents for sharing functionality  

## Code Quality
- **Well-documented**: Comprehensive comments and documentation
- **Clean Architecture**: Proper separation of concerns
- **Error Handling**: Graceful error handling throughout
- **Performance**: Efficient data management and UI updates
- **Maintainable**: Modular design for easy extension

## Future Enhancements
- Database integration for larger datasets
- Cloud synchronization
- Social features for sharing progress
- Advanced analytics and insights
- Integration with fitness trackers
- Custom habit categories
- Achievement system

## Development Notes
This application was developed as a comprehensive wellness management solution, demonstrating proficiency in Android development, Material Design principles, data persistence, background services, and modern Android architecture patterns.

The app successfully combines multiple complex features into a cohesive user experience while maintaining code quality and following Android best practices.









