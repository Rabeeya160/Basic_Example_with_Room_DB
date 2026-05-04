package com.example.basic_example_with_room_db

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var adapter: StudentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = AppDatabase.getDatabase(this)

        val etName = findViewById<EditText>(R.id.etName)
        val etDob = findViewById<EditText>(R.id.etDob)
        val etMajor = findViewById<EditText>(R.id.etMajor)
        val etContact = findViewById<EditText>(R.id.etContact)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnNext = findViewById<Button>(R.id.btnNext)
        val rvStudents = findViewById<RecyclerView>(R.id.rvStudents)

        adapter = StudentAdapter(emptyList()) { student ->
            deleteStudent(student)
        }
        rvStudents.layoutManager = LinearLayoutManager(this)
        rvStudents.adapter = adapter

        btnSave.setOnClickListener {
            val name = etName.text.toString()
            val dob = etDob.text.toString()
            val major = etMajor.text.toString()
            val contact = etContact.text.toString()

            if (name.isNotEmpty() && dob.isNotEmpty() && major.isNotEmpty() && contact.isNotEmpty()) {
                val student = Student(name = name, dob = dob, major = major, contactInfo = contact)
                saveStudent(student)
                etName.text.clear()
                etDob.text.clear()
                etMajor.text.clear()
                etContact.text.clear()
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        btnNext.setOnClickListener {
            startActivity(Intent(this, CourseRegistrationActivity::class.java))
        }

        lifecycleScope.launch {
            db.studentDao().getAllStudents().collectLatest { students ->
                adapter.updateData(students)
            }
        }
    }

    private fun saveStudent(student: Student) {
        lifecycleScope.launch {
            db.studentDao().insertStudent(student)
            Toast.makeText(this@MainActivity, "Student Saved", Toast.LENGTH_SHORT).show()
        }
    }

    private fun deleteStudent(student: Student) {
        lifecycleScope.launch {
            db.studentDao().deleteStudent(student)
            Toast.makeText(this@MainActivity, "Student Deleted", Toast.LENGTH_SHORT).show()
        }
    }
}
