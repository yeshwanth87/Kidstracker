package com.kudoz.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONArray
import org.json.JSONObject

enum class RoutineSlot(val label: String, val emoji: String) {
    MORNING("Morning", "🌅"),
    AFTERNOON("Day", "☀️"),
    EVENING("Bedtime", "🌙"),
    ANYTIME("Anytime", "📌");

    companion object {
        fun fromName(raw: String?): RoutineSlot {
            return entries.find { it.name.equals(raw, ignoreCase = true) } ?: ANYTIME
        }

        fun forHour(hourOfDay: Int): RoutineSlot = when {
            hourOfDay < 12 -> MORNING
            hourOfDay < 17 -> AFTERNOON
            else -> EVENING
        }
    }
}

data class HabitTier(
    val label: String,
    val points: Int
)

object HabitTierSerializer {
    fun encode(tiers: List<HabitTier>): String {
        val clean = tiers.filter { it.label.trim().isNotEmpty() }.take(8)
        if (clean.isEmpty()) return ""
        val arr = JSONArray()
        clean.forEach { t ->
            arr.put(
                JSONObject().apply {
                    put("label", t.label.trim().take(40))
                    put("points", t.points.coerceIn(-1000, 1000))
                }
            )
        }
        return arr.toString()
    }

    fun decode(raw: String?): List<HabitTier> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val label = obj.optString("label", "").trim()
                    if (label.isNotEmpty()) {
                        add(
                            HabitTier(
                                label = label,
                                points = obj.optInt("points", 0).coerceIn(-1000, 1000)
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }
}

@Entity(tableName = "behavior_presets")
data class BehaviorPreset(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val defaultPoints: Int, // Positive = good, Negative = unwanted, 0 = neutral check-in
    val emoji: String,
    val isDailyQuest: Boolean = false,
    val routineSlot: String = RoutineSlot.ANYTIME.name,
    val tiersJson: String = ""
) {
    val isPositive: Boolean
        get() = defaultPoints >= 0

    val routineSlotEnum: RoutineSlot
        get() = RoutineSlot.fromName(routineSlot)

    val tiers: List<HabitTier>
        get() = HabitTierSerializer.decode(tiersJson)

    val hasMcqTiers: Boolean
        get() = tiers.isNotEmpty()
}

object DefaultPresets {
    private val wakeUpTiers = HabitTierSerializer.encode(
        listOf(
            HabitTier("By 7:30 AM", 10),
            HabitTier("By 7:45 AM", 5),
            HabitTier("8:00 AM+", 0)
        )
    )

    private val schoolReadyTiers = HabitTierSerializer.encode(
        listOf(
            HabitTier("On Time", 10),
            HabitTier("5m Late", 3),
            HabitTier("Late", -5)
        )
    )

    private val screenLimitTiers = HabitTierSerializer.encode(
        listOf(
            HabitTier("< 30 min", 10),
            HabitTier("30–60 min", 3),
            HabitTier("> 60 min", -10)
        )
    )

    private val bedtimeTiers = HabitTierSerializer.encode(
        listOf(
            HabitTier("By 8:30 PM", 10),
            HabitTier("By 9:00 PM", 5),
            HabitTier("9:30 PM+", 0)
        )
    )

    val mcqRoutineTemplates = listOf(
        BehaviorPreset(
            title = "Wake Up Time",
            defaultPoints = 10,
            emoji = "🌅",
            isDailyQuest = true,
            routineSlot = RoutineSlot.MORNING.name,
            tiersJson = wakeUpTiers
        ),
        BehaviorPreset(
            title = "School Time",
            defaultPoints = 10,
            emoji = "🚌",
            isDailyQuest = true,
            routineSlot = RoutineSlot.MORNING.name,
            tiersJson = schoolReadyTiers
        ),
        BehaviorPreset(
            title = "Morning Brush",
            defaultPoints = 5,
            emoji = "🪥",
            isDailyQuest = true,
            routineSlot = RoutineSlot.MORNING.name
        ),
        BehaviorPreset(
            title = "Screen Time Check",
            defaultPoints = 10,
            emoji = "📱",
            isDailyQuest = true,
            routineSlot = RoutineSlot.AFTERNOON.name,
            tiersJson = screenLimitTiers
        ),
        BehaviorPreset(
            title = "Night Brush",
            defaultPoints = 5,
            emoji = "🪥",
            isDailyQuest = true,
            routineSlot = RoutineSlot.EVENING.name
        ),
        BehaviorPreset(
            title = "Bedtime",
            defaultPoints = 10,
            emoji = "🌙",
            isDailyQuest = true,
            routineSlot = RoutineSlot.EVENING.name,
            tiersJson = bedtimeTiers
        )
    )

    val initialList = listOf(
        // Recurring Daily Routines (Morning / Day / Bedtime)
        BehaviorPreset(
            title = "Wake Up Time",
            defaultPoints = 10,
            emoji = "🌅",
            isDailyQuest = true,
            routineSlot = RoutineSlot.MORNING.name,
            tiersJson = wakeUpTiers
        ),
        BehaviorPreset(
            title = "Morning Brush",
            defaultPoints = 5,
            emoji = "🪥",
            isDailyQuest = true,
            routineSlot = RoutineSlot.MORNING.name
        ),
        BehaviorPreset(
            title = "School Time",
            defaultPoints = 10,
            emoji = "🚌",
            isDailyQuest = true,
            routineSlot = RoutineSlot.MORNING.name,
            tiersJson = schoolReadyTiers
        ),
        BehaviorPreset(
            title = "Finished Homework",
            defaultPoints = 15,
            emoji = "📚",
            isDailyQuest = true,
            routineSlot = RoutineSlot.AFTERNOON.name
        ),
        BehaviorPreset(
            title = "Cleaned Room",
            defaultPoints = 15,
            emoji = "🧹",
            isDailyQuest = true,
            routineSlot = RoutineSlot.AFTERNOON.name
        ),
        BehaviorPreset(
            title = "Screen Time Check",
            defaultPoints = 10,
            emoji = "📱",
            isDailyQuest = true,
            routineSlot = RoutineSlot.AFTERNOON.name,
            tiersJson = screenLimitTiers
        ),
        BehaviorPreset(
            title = "Night Brush",
            defaultPoints = 5,
            emoji = "🪥",
            isDailyQuest = true,
            routineSlot = RoutineSlot.EVENING.name
        ),
        BehaviorPreset(
            title = "Bedtime",
            defaultPoints = 10,
            emoji = "🌙",
            isDailyQuest = true,
            routineSlot = RoutineSlot.EVENING.name,
            tiersJson = bedtimeTiers
        ),
        BehaviorPreset(
            title = "Reading Time",
            defaultPoints = 10,
            emoji = "📖",
            isDailyQuest = true,
            routineSlot = RoutineSlot.EVENING.name
        ),

        // One-time / Anytime Quick Habits (+)
        BehaviorPreset(title = "Kind Words & Sharing", defaultPoints = 10, emoji = "💛"),
        BehaviorPreset(title = "Helped with Chores", defaultPoints = 10, emoji = "🤝"),
        BehaviorPreset(title = "Ate Healthy Meal", defaultPoints = 10, emoji = "🥦"),

        // Unwanted behaviors (-)
        BehaviorPreset(title = "Too Much Screen Time", defaultPoints = -10, emoji = "📱"),
        BehaviorPreset(title = "Tantrum or Yelling", defaultPoints = -15, emoji = "⚡"),
        BehaviorPreset(title = "Refused Chores", defaultPoints = -10, emoji = "🙅"),
        BehaviorPreset(title = "Unkind Words / Fighting", defaultPoints = -15, emoji = "🌩️"),
        BehaviorPreset(title = "Left Mess Behind", defaultPoints = -5, emoji = "🧸"),
        BehaviorPreset(title = "Stayed Up Past Bedtime", defaultPoints = -10, emoji = "🦉")
    )
}
