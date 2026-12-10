package com.kudoz.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "reward_redemptions",
    foreignKeys = [
        ForeignKey(
            entity = KidProfile::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["profileId"]), Index(value = ["yearMonth"])]
)
data class RewardRedemption(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val profileId: Long,
    val yearMonth: String, // Format: "yyyy-MM"
    val rewardTitle: String,
    val starsTarget: Int,
    val starsAchieved: Int,
    val redeemedAt: Long = System.currentTimeMillis(),
    val pointsSpent: Int = 0
)
