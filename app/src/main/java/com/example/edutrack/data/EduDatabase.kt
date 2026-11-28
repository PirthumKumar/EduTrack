package com.example.edutrack.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Subject::class, StudySession::class], version = 1, exportSchema = false)
abstract class EduDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun sessionDao(): SessionDao

    companion object {
        @Volatile private var instance: EduDatabase? = null

        fun get(context: Context): EduDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, EduDatabase::class.java, "edutrack.db"
            ).build().also { instance = it }
        }
    }
}
