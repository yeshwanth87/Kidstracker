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

    @Delete
    suspend fun deletePreset(preset: BehaviorPreset)

    @Query("DELETE FROM behavior_presets")
    suspend fun deleteAllPresets(): Int

    // --- Full Restore Transaction ---
    @Transaction
    suspend fun replaceAllData(
        profiles: List<KidProfile>,
        entries: List<BehaviorEntry>,
        presets: List<BehaviorPreset>
    ) {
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
        if (presets.isNotEmpty()) {
            deleteAllPresets()
            insertPresets(presets)
        }
    }
}
