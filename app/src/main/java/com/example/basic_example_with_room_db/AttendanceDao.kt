package com.example.basic_example_with_room_db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: Attendance)


    @Query("SELECT * FROM attendance WHERE studentId = :studentId AND courseId = :courseId")
    fun getAttendanceForStudentAndCourse(studentId: Int, courseId: String): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance WHERE studentId = :studentId")
    fun getAllAttendanceForStudent(studentId: Int): Flow<List<Attendance>>

    @Query("SELECT COUNT(*) FROM attendance WHERE studentId = :studentId AND isPresent = 1")
    fun getTotalPresentCount(studentId: Int): Flow<Int>

    @Query("SELECT COUNT(*) FROM attendance WHERE studentId = :studentId")
    fun getTotalDaysCount(studentId: Int): Flow<Int>
}
