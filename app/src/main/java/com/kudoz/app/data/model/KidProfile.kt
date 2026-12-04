package com.kudoz.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kid_profiles")
data class KidProfile(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val avatarEmoji: String = "🦁",
    val accentColorHex: Long = 0xFF4F46E5,
    val monthlyGoal: Int = 100,
    val rewardTitle: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val ageGroup: String = AgeGroup.AGES_8_10.name,
    val milestoneTheme: String = ExplorerRealm.CONSTELLATIONS.name
) {
    val ageGroupEnum: AgeGroup
        get() = AgeGroup.fromName(ageGroup)

    val explorerRealmEnum: ExplorerRealm
        get() = ExplorerRealm.fromName(milestoneTheme)
}

object ProfileDefaults {
    val avatars = listOf(
        "🦁", "🦄", "🚀", "🦖", "🦋", "🐼",
        "🦊", "🌟", "🐱", "🐶", "🎨", "⚽",
        "🐰", "🐙", "🤖", "🌈"
    )

    val accentColors = listOf(
        0xFF4F46E5L, // Indigo
        0xFF0EA5E9L, // Sky Blue
        0xFF10B981L, // Emerald
        0xFFF59E0BL, // Amber
        0xFFEC4899L, // Pink
        0xFF8B5CF6L, // Violet
        0xFFEF4444L, // Coral Red
        0xFF14B8A6L  // Teal
    )
}
