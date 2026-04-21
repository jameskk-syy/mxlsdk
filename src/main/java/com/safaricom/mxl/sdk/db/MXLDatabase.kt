package com.safaricom.mxl.sdk.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.safaricom.mxl.sdk.model.entity.QueuedEvent

@Database(entities = [QueuedEvent::class], version = 1, exportSchema = false)
abstract class MXLDatabase : RoomDatabase() {
    abstract fun eventQueueDao(): EventQueueDao

    companion object {
        @Volatile
        private var INSTANCE: MXLDatabase? = null

        fun getInstance(context: Context): MXLDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MXLDatabase::class.java,
                    "mxl_telemetry.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
