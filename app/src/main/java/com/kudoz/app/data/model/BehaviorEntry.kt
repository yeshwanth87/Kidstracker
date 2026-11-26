package com.kudoz.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "behavior_entries",
    foreignKeys = [
        ForeignKey(
            entity = KidProfile::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["profileId"]), Index(value = ["timestamp"])]
)
data class BehaviorEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val profileId: Long,
    val title: String,
    val points: Int, // Positive for good behavior, negative for unwanted behavior
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {
    val isPositive: Boolean
        get() = points >= 0
}
