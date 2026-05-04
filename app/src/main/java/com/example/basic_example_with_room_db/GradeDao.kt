package com.example.basic_example_with_room_db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GradeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrade(grade: Grade)

    @Update
    suspend fun updateGrade(grade: Grade)

    @Delete
    suspend fun deleteGrade(grade: Grade)

    @Query("SELECT * FROM grades WHERE studentId = :studentId")
    fun getGradesForStudent(studentId: Int): Flow<List<Grade>>

    @Query("""
        SELECT SUM(g.grade * c.credits) / SUM(c.credits) 
        FROM grades g 
        JOIN courses c ON g.courseId = c.courseId 
        WHERE g.studentId = :studentId
    """)
    fun calculateGPA(studentId: Int): Flow<Double?>
}
