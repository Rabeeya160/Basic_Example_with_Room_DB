package com.example.basic_example_with_room_db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Simplified Database Setup
@Database(entities = [Student::class, Course::class, Grade::class, Attendance::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    // These link the database to your "Command" files (DAOs)
    abstract fun studentDao(): StudentDao
    abstract fun courseDao(): CourseDao
    abstract fun gradeDao(): GradeDao
    abstract fun attendanceDao(): AttendanceDao

    companion object {
        private var instance: AppDatabase? = null

        // A simple "helper" function to get the database
        fun getDatabase(context: Context): AppDatabase {
            // If we don't have a database instance yet, create one
            if (instance == null) {
                instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "student_db"
                )
                .fallbackToDestructiveMigration() // Clears DB instead of crashing if you change it
                .build()
            }
            // Return the database we created
            return instance!!
        }
    }
}
