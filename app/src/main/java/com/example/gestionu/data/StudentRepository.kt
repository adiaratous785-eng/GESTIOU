package com.example.gestionu.data

import android.database.sqlite.SQLiteConstraintException
import com.example.gestionu.data.local.StudentDatabase
import com.example.gestionu.data.model.Student

class StudentRepository(private val database: StudentDatabase) {
    fun getStudents(): List<Student> = database.getStudents()

    fun saveStudent(student: Student): Boolean =
        try {
            if (student.id == 0L) {
                database.insertStudent(student)
            } else {
                database.updateStudent(student)
            }
            true
        } catch (_: SQLiteConstraintException) {
            false
        }

    fun deleteStudent(id: Long) {
        database.deleteStudent(id)
    }
}
