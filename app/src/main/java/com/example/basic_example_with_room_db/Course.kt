package com.example.basic_example_with_room_db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class Course(
    @PrimaryKey val courseId: String,
    val courseName: String,
    val department: String,
    val credits: Int
)
