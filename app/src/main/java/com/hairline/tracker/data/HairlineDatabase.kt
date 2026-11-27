package com.hairline.tracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PhotoEntry::class, TreatmentItem::class, DailyLog::class],
    version = 1,
    exportSchema = false
)
abstract class HairlineDatabase : RoomDatabase() {
    abstract fun hairlineDao(): HairlineDao

    companion object {
        @Volatile
        private var INSTANCE: HairlineDatabase? = null

        fun getInstance(context: Context): HairlineDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HairlineDatabase::class.java,
                    "hairline_tracker.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
