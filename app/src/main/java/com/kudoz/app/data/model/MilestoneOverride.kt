package com.kudoz.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "milestone_overrides",
    foreignKeys = [
        ForeignKey(
            entity = KidProfile::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["profileId"]),
        Index(value = ["profileId", "milestoneId"], unique = true)
    ]
)
data class MilestoneOverride(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val profileId: Long,
    val milestoneId: String,
    val customName: String,
    val customEmoji: String,
    val customRequiredStars: Int,
    val customFact: String,
    val customLesson: String
)
