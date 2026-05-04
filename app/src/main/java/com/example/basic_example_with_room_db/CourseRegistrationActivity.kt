package com.example.basic_example_with_room_db

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class CourseRegistrationActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_course_registration)

        db = AppDatabase.getDatabase(this)

        val etCourseId = findViewById<EditText>(R.id.etCourseId)
        val etCourseName = findViewById<EditText>(R.id.etCourseName)
        val etDept = findViewById<EditText>(R.id.etDept)
        val etCredits = findViewById<EditText>(R.id.etCredits)
        val btnSaveCourse = findViewById<Button>(R.id.btnSaveCourse)
        val btnGoToRecords = findViewById<Button>(R.id.btnGoToRecords)

        btnSaveCourse.setOnClickListener {
            val id = etCourseId.text.toString()
            val name = etCourseName.text.toString()
            val dept = etDept.text.toString()
            val creditsStr = etCredits.text.toString()

            if (id.isNotEmpty() && name.isNotEmpty() && dept.isNotEmpty() && creditsStr.isNotEmpty()) {
                val course = Course(id, name, dept, creditsStr.toInt())
                lifecycleScope.launch {
                    db.courseDao().insertCourse(course)
                    Toast.makeText(this@CourseRegistrationActivity, "Course Saved", Toast.LENGTH_SHORT).show()
                    etCourseId.text.clear()
                    etCourseName.text.clear()
                    etDept.text.clear()
                    etCredits.text.clear()
                }
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        btnGoToRecords.setOnClickListener {
            startActivity(Intent(this, RecordsActivity::class.java))
        }
    }
}
