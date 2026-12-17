package com.raul.showstream.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SeriesEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ShowStreamDatabase : RoomDatabase() {

    abstract fun seriesDao(): SeriesDao

    companion object {
        @Volatile
        private var instance: ShowStreamDatabase? = null

        fun getDatabase(context: Context): ShowStreamDatabase {
            return instance ?: synchronized(this) {
                val database = instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ShowStreamDatabase::class.java,
                    "showstream_database"
                ).build()

                instance = database
                database
            }
        }
    }
}