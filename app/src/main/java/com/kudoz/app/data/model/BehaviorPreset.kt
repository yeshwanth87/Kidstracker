package com.kudoz.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "behavior_presets")
data class BehaviorPreset(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val defaultPoints: Int, // Positive = good, Negative = unwanted
    val emoji: String,
    val isDailyQuest: Boolean = false
) {
    val isPositive: Boolean
        get() = defaultPoints >= 0
}

object DefaultPresets {
    val initialList = listOf(
        // Good behaviors (+)
        BehaviorPreset(title = "Finished Homework", defaultPoints = 15, emoji = "📚", isDailyQuest = true),
        BehaviorPreset(title = "Cleaned Room", defaultPoints = 15, emoji = "🧹", isDailyQuest = true),
        BehaviorPreset(title = "Brushed Teeth", defaultPoints = 5, emoji = "🪥", isDailyQuest = true),
        BehaviorPreset(title = "Kind Words & Sharing", defaultPoints = 10, emoji = "💛"),
        BehaviorPreset(title = "Helped with Chores", defaultPoints = 10, emoji = "🤝"),
        BehaviorPreset(title = "Ate Healthy Meal", defaultPoints = 10, emoji = "🥦"),
        BehaviorPreset(title = "Bedtime on Time", defaultPoints = 10, emoji = "🌙", isDailyQuest = true),
        BehaviorPreset(title = "Reading Time", defaultPoints = 10, emoji = "📖", isDailyQuest = true),

        // Unwanted behaviors (-)
        BehaviorPreset(title = "Too Much Screen Time", defaultPoints = -10, emoji = "📱"),
        BehaviorPreset(title = "Tantrum or Yelling", defaultPoints = -15, emoji = "⚡"),
        BehaviorPreset(title = "Refused Chores", defaultPoints = -10, emoji = "🙅"),
        BehaviorPreset(title = "Unkind Words / Fighting", defaultPoints = -15, emoji = "🌩️"),
        BehaviorPreset(title = "Left Mess Behind", defaultPoints = -5, emoji = "🧸"),
        BehaviorPreset(title = "Stayed Up Past Bedtime", defaultPoints = -10, emoji = "🦉")
    )
}
