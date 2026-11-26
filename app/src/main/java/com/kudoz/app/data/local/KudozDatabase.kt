package com.kudoz.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.kudoz.app.data.model.BehaviorEntry
import com.kudoz.app.data.model.BehaviorPreset
import com.kudoz.app.data.model.KidProfile

@Database(
    entities = [
        KidProfile::class,
        BehaviorEntry::class,
        BehaviorPreset::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KudozDatabase : RoomDatabase() {
    abstract fun kudozDao(): KudozDao

    companion object {
        @Volatile
        private var INSTANCE: KudozDatabase? = null

        fun getInstance(context: Context): KudozDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KudozDatabase::class.java,
                    "kudoz_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
