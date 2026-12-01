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
import com.kudoz.app.data.model.RewardRedemption

@Database(
    entities = [
        KidProfile::class,
        BehaviorEntry::class,
        BehaviorPreset::class,
        RewardRedemption::class
    ],
    version = 2,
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

        fun getInstance(context: Context): KudozDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KudozDatabase::class.java,
                    "kudoz_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
