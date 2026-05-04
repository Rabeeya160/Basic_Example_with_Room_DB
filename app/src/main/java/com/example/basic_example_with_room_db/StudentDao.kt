package com.example.basic_example_with_room_db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student)

    @Update
    suspend fun updateStudent(student: Student)

    @Delete
    suspend fun deleteStudent(student: Student)

    @Query("SELECT * FROM students")
    fun getAllStudents(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE major = :major")
    fun getStudentsByMajor(major: String): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE rollNo = :rollNo")
    suspend fun getStudentById(rollNo: Int): Student?
}
