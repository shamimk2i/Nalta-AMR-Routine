package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [RoutineEntryEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class NaltaRoutineDatabase : RoomDatabase() {
    abstract fun routineDao(): RoutineDao

    companion object {
        @Volatile
        private var INSTANCE: NaltaRoutineDatabase? = null

        fun getInstance(context: Context): NaltaRoutineDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NaltaRoutineDatabase::class.java,
                    "nalta_routine.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
