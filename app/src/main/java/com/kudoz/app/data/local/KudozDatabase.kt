package com.kudoz.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.kudoz.app.data.model.BehaviorEntry
import com.kudoz.app.data.model.BehaviorPreset
import com.kudoz.app.data.model.KidProfile
import com.kudoz.app.data.model.MilestoneOverride
import com.kudoz.app.data.model.RewardItem
import com.kudoz.app.data.model.RewardRedemption

@Database(
    entities = [
        KidProfile::class,
        BehaviorEntry::class,
        BehaviorPreset::class,
        RewardRedemption::class,
        MilestoneOverride::class,
        RewardItem::class
    ],
    version = 5,
    exportSchema = false
)
abstract class KudozDatabase : RoomDatabase() {
    abstract fun kudozDao(): KudozDao

    companion object {
        @Volatile
        private var INSTANCE: KudozDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `reward_redemptions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `profileId` INTEGER NOT NULL,
                        `yearMonth` TEXT NOT NULL,
                        `rewardTitle` TEXT NOT NULL,
                        `starsTarget` INTEGER NOT NULL,
                        `starsAchieved` INTEGER NOT NULL,
                        `redeemedAt` INTEGER NOT NULL,
                        FOREIGN KEY(`profileId`) REFERENCES `kid_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_reward_redemptions_profileId` ON `reward_redemptions` (`profileId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_reward_redemptions_yearMonth` ON `reward_redemptions` (`yearMonth`)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `kid_profiles` ADD COLUMN `ageGroup` TEXT NOT NULL DEFAULT 'AGES_8_10'"
                )
                db.execSQL(
                    "ALTER TABLE `kid_profiles` ADD COLUMN `milestoneTheme` TEXT NOT NULL DEFAULT 'CONSTELLATIONS'"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `milestone_overrides` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `profileId` INTEGER NOT NULL,
                        `milestoneId` TEXT NOT NULL,
                        `customName` TEXT NOT NULL,
                        `customEmoji` TEXT NOT NULL,
                        `customRequiredStars` INTEGER NOT NULL,
                        `customFact` TEXT NOT NULL,
                        `customLesson` TEXT NOT NULL,
                        FOREIGN KEY(`profileId`) REFERENCES `kid_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_milestone_overrides_profileId` ON `milestone_overrides` (`profileId`)"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_milestone_overrides_profileId_milestoneId` ON `milestone_overrides` (`profileId`, `milestoneId`)"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `behavior_presets` ADD COLUMN `isDailyQuest` INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "UPDATE `behavior_presets` SET `isDailyQuest` = 1 WHERE `title` IN ('Finished Homework', 'Cleaned Room', 'Brushed Teeth', 'Bedtime on Time', 'Reading Time')"
                )
                db.execSQL(
                    "ALTER TABLE `reward_redemptions` ADD COLUMN `pointsSpent` INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `reward_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `profileId` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `emoji` TEXT NOT NULL,
                        `starCost` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        FOREIGN KEY(`profileId`) REFERENCES `kid_profiles`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_reward_items_profileId` ON `reward_items` (`profileId`)"
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `behavior_presets` ADD COLUMN `routineSlot` TEXT NOT NULL DEFAULT 'ANYTIME'"
                )
                db.execSQL(
                    "ALTER TABLE `behavior_presets` ADD COLUMN `tiersJson` TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "UPDATE `behavior_presets` SET `routineSlot` = 'MORNING' WHERE `title` IN ('Brushed Teeth', 'Morning Brush', 'Wake Up Time', 'School Time')"
                )
                db.execSQL(
                    "UPDATE `behavior_presets` SET `routineSlot` = 'AFTERNOON' WHERE `title` IN ('Finished Homework', 'Cleaned Room', 'Screen Time Check')"
                )
                db.execSQL(
                    "UPDATE `behavior_presets` SET `routineSlot` = 'EVENING' WHERE `title` IN ('Bedtime on Time', 'Bedtime', 'Night Brush', 'Reading Time')"
                )
            }
        }

        fun getInstance(context: Context): KudozDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KudozDatabase::class.java,
                    "kudoz_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
