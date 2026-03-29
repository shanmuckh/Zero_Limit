package com.example.me_vs_me.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.me_vs_me.data.database.dao.TaskDao
import com.example.me_vs_me.data.database.dao.TaskLogDao
import com.example.me_vs_me.data.database.entity.Task
import com.example.me_vs_me.data.database.entity.TaskLog

@Database(
    entities = [Task::class, TaskLog::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun taskLogDao(): TaskLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "me_vs_me_database"
            )
                .fallbackToDestructiveMigration()
                .build()
        }
    }
}
