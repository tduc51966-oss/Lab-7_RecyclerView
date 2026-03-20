package com.example.lab7_recyclerview

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: StudentAdapter
    private lateinit var rvStudents: RecyclerView
    private lateinit var fabAdd: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        val mainView = findViewById<android.view.View>(R.id.main)
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }

        dbHelper = DatabaseHelper(this)
        rvStudents = findViewById(R.id.rvStudents)
        fabAdd = findViewById(R.id.fabAdd)

        setupRecyclerView()
        checkAndInsertSampleData()
        loadStudents()

        fabAdd.setOnClickListener {
            showStudentDialog(null)
        }
    }

    private fun setupRecyclerView() {
        adapter = StudentAdapter(mutableListOf(), 
            onEditClick = { student -> showStudentDialog(student) },
            onDeleteClick = { student -> showDeleteConfirmation(student) }
        )
        rvStudents.layoutManager = LinearLayoutManager(this)
        rvStudents.adapter = adapter
    }

    private fun checkAndInsertSampleData() {
        val students = dbHelper.getAllStudents()
        if (students.isEmpty()) {
            for (i in 1..10) {
                dbHelper.addStudent(Student(name = "Student $i", email = "student$i@gmail.com"))
            }
        }
    }

    private fun loadStudents() {
        adapter.updateData(dbHelper.getAllStudents())
    }

    private fun showStudentDialog(student: Student?) {
        val builder = AlertDialog.Builder(this)
        val view = LayoutInflater.from(this).inflate(R.layout.dialog_student, null)
        val etName = view.findViewById<EditText>(R.id.etName)
        val etEmail = view.findViewById<EditText>(R.id.etEmail)

        if (student != null) {
            builder.setTitle("Edit Student")
            etName.setText(student.name)
            etEmail.setText(student.email)
        } else {
            builder.setTitle("Add Student")
        }

        builder.setView(view)
        builder.setPositiveButton("Save") { _, _ ->
            val name = etName.text.toString()
            val email = etEmail.text.toString()
            if (name.isNotEmpty() && email.isNotEmpty()) {
                if (student == null) {
                    dbHelper.addStudent(Student(name = name, email = email))
                } else {
                    student.name = name
                    student.email = email
                    dbHelper.updateStudent(student)
                }
                loadStudents()
            }
        }
        builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    private fun showDeleteConfirmation(student: Student) {
        AlertDialog.Builder(this)
            .setTitle("Delete Student")
            .setMessage("Are you sure you want to delete ${student.name}?")
            .setPositiveButton("Yes") { _, _ ->
                dbHelper.deleteStudent(student.id)
                loadStudents()
            }
            .setNegativeButton("No", null)
            .show()
    }
}
