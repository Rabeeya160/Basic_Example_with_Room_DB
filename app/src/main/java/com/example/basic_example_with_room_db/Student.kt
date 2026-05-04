package com.example.basic_example_with_room_db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true) val rollNo: Int = 0,
    val name: String,
    val dob: String,
    val major: String,
    val contactInfo: String
)
