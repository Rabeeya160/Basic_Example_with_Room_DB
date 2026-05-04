package com.example.basic_example_with_room_db

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReportActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report)

        db = AppDatabase.getDatabase(this)

        val spinnerReportStudents = findViewById<Spinner>(R.id.spinnerReportStudents)
        val tvReportStudentName = findViewById<TextView>(R.id.tvReportStudentName)
        val tvReportGPA = findViewById<TextView>(R.id.tvReportGPA)
        val tvReportAttendance = findViewById<TextView>(R.id.tvReportAttendance)
        val tvDetailedGrades = findViewById<TextView>(R.id.tvDetailedGrades)

        lifecycleScope.launch {
            val students = db.studentDao().getAllStudents().first()
            val studentNames = students.map { "${it.rollNo}: ${it.name}" }
            val studentAdapter = ArrayAdapter(this@ReportActivity, android.R.layout.simple_spinner_item, studentNames)
            spinnerReportStudents.adapter = studentAdapter

            spinnerReportStudents.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                    val selectedStudent = students[position]
                    updateReport(selectedStudent, tvReportStudentName, tvReportGPA, tvReportAttendance, tvDetailedGrades)
                }
                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        }
    }

    private fun updateReport(
        student: Student,
        nameTv: TextView,
        gpaTv: TextView,
        attendanceTv: TextView,
        gradesTv: TextView
    ) {
        nameTv.text = "Name: ${student.name} (Roll: ${student.rollNo})"
        
        lifecycleScope.launch {
            db.gradeDao().calculateGPA(student.rollNo).collect { gpa ->
                gpaTv.text = "Overall GPA: ${String.format("%.2f", gpa ?: 0.0)}"
            }
        }

        lifecycleScope.launch {
            db.gradeDao().getGradesForStudent(student.rollNo).collect { grades ->
                val sb = StringBuilder("Detailed Grades:\n")
                grades.forEach {
                    sb.append("${it.courseId}: ${it.grade} (${it.semester})\n")
                }
                gradesTv.text = if (grades.isEmpty()) "Detailed Grades: No records" else sb.toString()
            }
        }

        lifecycleScope.launch {
            combine(
                db.attendanceDao().getTotalPresentCount(student.rollNo),
                db.attendanceDao().getTotalDaysCount(student.rollNo)
            ) { present, total ->
                if (total > 0) {
                    val percentage = (present.toDouble() / total.toDouble()) * 100
                    "Attendance Summary: $present/$total days (${String.format("%.1f", percentage)}%)"
                } else {
                    "Attendance Summary: No records"
                }
            }.collect { summary ->
                attendanceTv.text = summary
            }
        }
    }
}
