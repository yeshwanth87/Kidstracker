package com.kudoz.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.kudoz.app.data.model.BehaviorEntry
import com.kudoz.app.data.model.BehaviorPreset
import com.kudoz.app.data.model.KidProfile
import com.kudoz.app.data.model.MilestoneOverride
import com.kudoz.app.data.model.RewardItem
import com.kudoz.app.data.model.RewardRedemption
import kotlinx.coroutines.flow.Flow

@Dao
interface KudozDao {

    // --- Profiles ---
    @Query("SELECT * FROM kid_profiles ORDER BY createdAt ASC")
    fun getAllProfiles(): Flow<List<KidProfile>>

    @Query("SELECT * FROM kid_profiles ORDER BY createdAt ASC")
    suspend fun getAllProfilesOnce(): List<KidProfile>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: KidProfile): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfiles(profiles: List<KidProfile>)

    @Update
    suspend fun updateProfile(profile: KidProfile)

    @Delete
    suspend fun deleteProfile(profile: KidProfile)

    @Query("DELETE FROM kid_profiles")
    suspend fun deleteAllProfiles(): Int

    // --- Behavior Entries ---
    @Query(
        """
        SELECT * FROM behavior_entries
        WHERE profileId = :profileId
          AND timestamp >= :startMillis
          AND timestamp < :endMillis
        ORDER BY timestamp DESC
        """
    )
    fun getEntriesForProfileInRange(
        profileId: Long,
        startMillis: Long,
        endMillis: Long
    ): Flow<List<BehaviorEntry>>

    @Query(
        """
        SELECT * FROM behavior_entries
        WHERE timestamp >= :startMillis
          AND timestamp < :endMillis
        ORDER BY timestamp DESC
        """
    )
    fun getAllEntriesInRange(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<BehaviorEntry>>

    @Query("SELECT * FROM behavior_entries WHERE profileId = :profileId ORDER BY timestamp DESC")
    fun getAllEntriesForProfile(profileId: Long): Flow<List<BehaviorEntry>>

    @Query(
        """
        SELECT * FROM behavior_entries
        WHERE profileId = :profileId
          AND timestamp >= :startMillis
          AND timestamp < :endMillis
        ORDER BY timestamp DESC
        """
    )
    suspend fun getEntriesForProfileInRangeOnce(
        profileId: Long,
        startMillis: Long,
        endMillis: Long
    ): List<BehaviorEntry>

    @Query("SELECT * FROM behavior_entries WHERE profileId = :profileId ORDER BY timestamp DESC")
    suspend fun getAllEntriesForProfileOnce(profileId: Long): List<BehaviorEntry>

    @Query("SELECT * FROM behavior_entries ORDER BY timestamp DESC")
    suspend fun getAllEntriesOnce(): List<BehaviorEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: BehaviorEntry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntries(entries: List<BehaviorEntry>)

    @Update
    suspend fun updateEntry(entry: BehaviorEntry)

    @Delete
    suspend fun deleteEntry(entry: BehaviorEntry)

    @Query("DELETE FROM behavior_entries")
    suspend fun deleteAllEntries(): Int

    // --- Behavior Presets ---
    @Query("SELECT * FROM behavior_presets ORDER BY defaultPoints DESC, title ASC")
    fun getAllPresets(): Flow<List<BehaviorPreset>>

    @Query("SELECT * FROM behavior_presets ORDER BY defaultPoints DESC, title ASC")
    suspend fun getAllPresetsOnce(): List<BehaviorPreset>

    @Query("SELECT COUNT(*) FROM behavior_presets")
    suspend fun getPresetCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(preset: BehaviorPreset): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPresets(presets: List<BehaviorPreset>)

    @Update
    suspend fun updatePreset(preset: BehaviorPreset)

    @Delete
    suspend fun deletePreset(preset: BehaviorPreset)

    @Query("DELETE FROM behavior_presets")
    suspend fun deleteAllPresets(): Int

    // --- Reward Redemptions ---
    @Query("SELECT * FROM reward_redemptions WHERE profileId = :profileId ORDER BY yearMonth DESC, redeemedAt DESC")
    fun getRedemptionsForProfile(profileId: Long): Flow<List<RewardRedemption>>

    @Query("SELECT * FROM reward_redemptions ORDER BY redeemedAt DESC")
    suspend fun getAllRedemptionsOnce(): List<RewardRedemption>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRedemption(redemption: RewardRedemption): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRedemptions(redemptions: List<RewardRedemption>)

    @Delete
    suspend fun deleteRedemption(redemption: RewardRedemption)

    @Query("DELETE FROM reward_redemptions")
    suspend fun deleteAllRedemptions(): Int

    // --- Milestone Overrides ---
    @Query("SELECT * FROM milestone_overrides WHERE profileId = :profileId ORDER BY id ASC")
    fun getOverridesForProfile(profileId: Long): Flow<List<MilestoneOverride>>

    @Query("SELECT * FROM milestone_overrides WHERE profileId = :profileId ORDER BY id ASC")
    suspend fun getOverridesForProfileOnce(profileId: Long): List<MilestoneOverride>

    @Query("SELECT * FROM milestone_overrides ORDER BY id ASC")
    suspend fun getAllOverridesOnce(): List<MilestoneOverride>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOverride(override: MilestoneOverride): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOverrides(overrides: List<MilestoneOverride>)

    @Query("DELETE FROM milestone_overrides WHERE profileId = :profileId AND milestoneId = :milestoneId")
    suspend fun deleteOverride(profileId: Long, milestoneId: String): Int

    @Query("DELETE FROM milestone_overrides")
    suspend fun deleteAllOverrides(): Int

    // --- Reward Shop Items ---
    @Query("SELECT * FROM reward_items WHERE profileId = :profileId ORDER BY starCost ASC, createdAt ASC")
    fun getRewardItemsForProfile(profileId: Long): Flow<List<RewardItem>>

    @Query("SELECT * FROM reward_items ORDER BY starCost ASC, createdAt ASC")
    suspend fun getAllRewardItemsOnce(): List<RewardItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRewardItem(item: RewardItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRewardItems(items: List<RewardItem>)

    @Update
    suspend fun updateRewardItem(item: RewardItem)

    @Delete
    suspend fun deleteRewardItem(item: RewardItem)

    @Query("DELETE FROM reward_items")
    suspend fun deleteAllRewardItems(): Int

    // --- Full Restore Transaction ---
    @Transaction
    suspend fun replaceAllData(
        profiles: List<KidProfile>,
        entries: List<BehaviorEntry>,
        presets: List<BehaviorPreset>,
        redemptions: List<RewardRedemption> = emptyList(),
        milestoneOverrides: List<MilestoneOverride> = emptyList(),
        rewardItems: List<RewardItem> = emptyList()
    ) {
        deleteAllRewardItems()
        deleteAllOverrides()
        deleteAllRedemptions()
        deleteAllEntries()
        deleteAllProfiles()
        if (profiles.isNotEmpty()) {
            insertProfiles(profiles)
        }
        val validProfileIds = profiles.map { it.id }.toSet()
        val validEntries = entries.filter { it.profileId in validProfileIds }
        if (validEntries.isNotEmpty()) {
            insertEntries(validEntries)
        }
        val validRedemptions = redemptions.filter { it.profileId in validProfileIds }
        if (validRedemptions.isNotEmpty()) {
            insertRedemptions(validRedemptions)
        }
        val validOverrides = milestoneOverrides.filter { it.profileId in validProfileIds }
        if (validOverrides.isNotEmpty()) {
            insertOverrides(validOverrides)
        }
        val validRewardItems = rewardItems.filter { it.profileId in validProfileIds }
        if (validRewardItems.isNotEmpty()) {
            insertRewardItems(validRewardItems)
        }
        if (presets.isNotEmpty()) {
            deleteAllPresets()
            insertPresets(presets)
        }
    }
}
