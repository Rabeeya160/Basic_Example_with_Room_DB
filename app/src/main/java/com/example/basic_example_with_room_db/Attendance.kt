package com.example.basic_example_with_room_db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "attendance",
    primaryKeys = ["studentId", "courseId", "date"],
    foreignKeys = [
        ForeignKey(
            entity = Student::class,
            parentColumns = ["rollNo"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Course::class,
            parentColumns = ["courseId"],
            childColumns = ["courseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("studentId"), Index("courseId")]
)
data class Attendance(
    val studentId: Int,
    val courseId: String,
    val date: String,
    val isPresent: Boolean
)
