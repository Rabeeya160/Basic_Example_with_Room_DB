package com.example.basic_example_with_room_db

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class RecordsActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private var selectedStudentId: Int = -1
    private var selectedCourseId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_records)

        db = AppDatabase.getDatabase(this)

        val spinnerStudents = findViewById<Spinner>(R.id.spinnerStudents)
        val spinnerCourses = findViewById<Spinner>(R.id.spinnerCourses)
        val etGrade = findViewById<EditText>(R.id.etGrade)
        val etSemester = findViewById<EditText>(R.id.etSemester)
        val btnSaveGrade = findViewById<Button>(R.id.btnSaveGrade)
        val etDate = findViewById<EditText>(R.id.etDate)
        val switchPresent = findViewById<androidx.appcompat.widget.SwitchCompat>(R.id.switchPresent)
        val btnSaveAttendance = findViewById<Button>(R.id.btnSaveAttendance)
        val btnViewReports = findViewById<Button>(R.id.btnViewReports)

        lifecycleScope.launch {
            val students = db.studentDao().getAllStudents().first()
            val studentNames = students.map { "${it.rollNo}: ${it.name}" }
            val studentAdapter = ArrayAdapter(this@RecordsActivity, android.R.layout.simple_spinner_item, studentNames)
            studentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerStudents.adapter = studentAdapter

            spinnerStudents.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                    selectedStudentId = students[position].rollNo
                }
                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }

            val courses = db.courseDao().getAllCourses().first()
            val courseNames = courses.map { "${it.courseId}: ${it.courseName}" }
            val courseAdapter = ArrayAdapter(this@RecordsActivity, android.R.layout.simple_spinner_item, courseNames)
            courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerCourses.adapter = courseAdapter

            spinnerCourses.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                    selectedCourseId = courses[position].courseId
                }
                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        }

        btnSaveGrade.setOnClickListener {
            val gradeVal = etGrade.text.toString().toDoubleOrNull()
            val sem = etSemester.text.toString()
            if (selectedStudentId != -1 && selectedCourseId.isNotEmpty() && gradeVal != null && sem.isNotEmpty()) {
                val grade = Grade(selectedStudentId, selectedCourseId, gradeVal, sem)
                lifecycleScope.launch {
                    db.gradeDao().insertGrade(grade)
                    Toast.makeText(this@RecordsActivity, "Grade Saved", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Fill all grade fields", Toast.LENGTH_SHORT).show()
            }
        }

        btnSaveAttendance.setOnClickListener {
            val date = etDate.text.toString()
            val isPresent = switchPresent.isChecked
            if (selectedStudentId != -1 && selectedCourseId.isNotEmpty() && date.isNotEmpty()) {
                val attendance = Attendance(selectedStudentId, selectedCourseId, date, isPresent)
                lifecycleScope.launch {
                    db.attendanceDao().insertAttendance(attendance)
                    Toast.makeText(this@RecordsActivity, "Attendance Saved", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Fill all attendance fields", Toast.LENGTH_SHORT).show()
            }
        }

        btnViewReports.setOnClickListener {
            startActivity(Intent(this, ReportActivity::class.java))
        }
    }
}
