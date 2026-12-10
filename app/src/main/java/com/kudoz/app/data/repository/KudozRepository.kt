package com.kudoz.app.data.repository

import com.kudoz.app.data.export.KudozBackupData
import com.kudoz.app.data.local.KudozDao
import com.kudoz.app.data.model.BehaviorEntry
import com.kudoz.app.data.model.BehaviorPreset
import com.kudoz.app.data.model.DefaultPresets
import com.kudoz.app.data.model.KidProfile
import com.kudoz.app.data.model.MilestoneOverride
import com.kudoz.app.data.model.RewardItem
import com.kudoz.app.data.model.RewardRedemption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.YearMonth
import java.time.ZoneId

class KudozRepository(private val dao: KudozDao) {

    val profiles: Flow<List<KidProfile>> = dao.getAllProfiles()
    val presets: Flow<List<BehaviorPreset>> = dao.getAllPresets()

    suspend fun ensureDefaultPresetsSeeded() = withContext(Dispatchers.IO) {
        if (dao.getPresetCount() == 0) {
            dao.insertPresets(DefaultPresets.initialList)
        }
    }

    suspend fun ensureDefaultProfileSeeded() = withContext(Dispatchers.IO) {
        if (dao.getAllProfilesOnce().isEmpty()) {
            val profileId = dao.insertProfile(
                KidProfile(
                    name = "Leo",
                    avatarEmoji = "🦁",
                    accentColorHex = 0xFF4F46E5L,
                    monthlyGoal = 50,
                    rewardTitle = "Weekend Trip to the Zoo",
                ),
            )
            val now = System.currentTimeMillis()
            dao.insertEntry(
                BehaviorEntry(
                    profileId = profileId,
                    title = "Cleaned bedroom & toys",
                    points = 5,
                    notes = "Great job tidying up!",
                    timestamp = now - (86400000L * 1),
                ),
            )
            dao.insertEntry(
                BehaviorEntry(
                    profileId = profileId,
                    title = "Helped set the dinner table",
                    points = 3,
                    notes = "Very helpful!",
                    timestamp = now - (86400000L * 2),
                ),
            )
        }
    }

    fun getEntriesForMonth(profileId: Long, yearMonth: YearMonth): Flow<List<BehaviorEntry>> {
        val (start, end) = yearMonth.toEpochRange()
        return dao.getEntriesForProfileInRange(profileId, start, end)
    }

    fun getAllEntriesForMonth(yearMonth: YearMonth): Flow<List<BehaviorEntry>> {
        val (start, end) = yearMonth.toEpochRange()
        return dao.getAllEntriesInRange(start, end)
    }

    fun getAllEntriesForProfile(profileId: Long): Flow<List<BehaviorEntry>> =
        dao.getAllEntriesForProfile(profileId)

    suspend fun getEntriesForMonthOnce(profileId: Long, yearMonth: YearMonth): List<BehaviorEntry> {
        val (start, end) = yearMonth.toEpochRange()
        return dao.getEntriesForProfileInRangeOnce(profileId, start, end)
    }

    fun getRedemptionsForProfile(profileId: Long): Flow<List<RewardRedemption>> =
        dao.getRedemptionsForProfile(profileId)

    fun getOverridesForProfile(profileId: Long): Flow<List<MilestoneOverride>> =
        dao.getOverridesForProfile(profileId)

    fun getRewardItemsForProfile(profileId: Long): Flow<List<RewardItem>> =
        dao.getRewardItemsForProfile(profileId)

    suspend fun getBackupSnapshot(): KudozBackupData {
        return KudozBackupData(
            profiles = dao.getAllProfilesOnce(),
            entries = dao.getAllEntriesOnce(),
            presets = dao.getAllPresetsOnce(),
            redemptions = dao.getAllRedemptionsOnce(),
            milestoneOverrides = dao.getAllOverridesOnce(),
            rewardItems = dao.getAllRewardItemsOnce()
        )
    }

    suspend fun replaceAllData(backup: KudozBackupData) {
        dao.replaceAllData(
            profiles = backup.profiles,
            entries = backup.entries,
            presets = backup.presets,
            redemptions = backup.redemptions,
            milestoneOverrides = backup.milestoneOverrides,
            rewardItems = backup.rewardItems
        )
    }

    suspend fun addProfile(profile: KidProfile): Long = dao.insertProfile(profile)
    suspend fun updateProfile(profile: KidProfile) = dao.updateProfile(profile)
    suspend fun deleteProfile(profile: KidProfile) = dao.deleteProfile(profile)

    suspend fun addEntry(entry: BehaviorEntry): Long = dao.insertEntry(entry)
    suspend fun updateEntry(entry: BehaviorEntry) = dao.updateEntry(entry)
    suspend fun deleteEntry(entry: BehaviorEntry) = dao.deleteEntry(entry)

    suspend fun addPreset(preset: BehaviorPreset): Long = dao.insertPreset(preset)
    suspend fun updatePreset(preset: BehaviorPreset) = dao.updatePreset(preset)
    suspend fun deletePreset(preset: BehaviorPreset) = dao.deletePreset(preset)

    suspend fun addRedemption(redemption: RewardRedemption): Long = dao.insertRedemption(redemption)
    suspend fun deleteRedemption(redemption: RewardRedemption) = dao.deleteRedemption(redemption)

    suspend fun saveMilestoneOverride(override: MilestoneOverride): Long = dao.insertOverride(override)
    suspend fun resetMilestoneOverride(profileId: Long, milestoneId: String) {
        dao.deleteOverride(profileId, milestoneId)
    }

    suspend fun addRewardItem(item: RewardItem): Long = dao.insertRewardItem(item)
    suspend fun updateRewardItem(item: RewardItem) = dao.updateRewardItem(item)
    suspend fun deleteRewardItem(item: RewardItem) = dao.deleteRewardItem(item)

    private fun YearMonth.toEpochRange(): Pair<Long, Long> {
        val zone = ZoneId.systemDefault()
        val start = this.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val end = this.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return start to end
    }
}
