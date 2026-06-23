package com.example.a212044_ariekasyafiqah_drnazatul_project2.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WorkoutEntity::class, SleepEntity::class, ProfileEntity::class, TaskEntity::class],
    version = 2,                      // ← bumped from 1 to 2 because we added a new table
    exportSchema = false
)
abstract class PawLifeDatabase : RoomDatabase() {

    abstract fun workoutDao(): WorkoutDao
    abstract fun sleepDao(): SleepDao
    abstract fun profileDao(): ProfileDao
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: PawLifeDatabase? = null

        fun getDatabase(context: Context): PawLifeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PawLifeDatabase::class.java,
                    "pawlife_database"
                )
                    .fallbackToDestructiveMigration()  // wipes & rebuilds on version bump
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}