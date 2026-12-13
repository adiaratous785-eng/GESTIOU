package com.example.gestionu.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.gestionu.data.model.Student

class StudentDatabase(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_STUDENTS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_MATRICULE TEXT NOT NULL COLLATE NOCASE UNIQUE,
                $COLUMN_LAST_NAME TEXT NOT NULL,
                $COLUMN_FIRST_NAME TEXT NOT NULL,
                $COLUMN_EMAIL TEXT NOT NULL DEFAULT '',
                $COLUMN_PHONE TEXT NOT NULL DEFAULT '',
                $COLUMN_FACULTY TEXT NOT NULL,
                $COLUMN_PROGRAM TEXT NOT NULL,
                $COLUMN_LEVEL TEXT NOT NULL,
                $COLUMN_REGISTRATION_DATE TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun getStudents(): List<Student> {
        val students = mutableListOf<Student>()
        readableDatabase.query(
            TABLE_STUDENTS,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_LAST_NAME COLLATE NOCASE ASC, $COLUMN_FIRST_NAME COLLATE NOCASE ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                students += Student(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    matricule = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MATRICULE)),
                    lastName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LAST_NAME)),
                    firstName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FIRST_NAME)),
                    email = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                    phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)),
                    faculty = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FACULTY)),
                    program = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PROGRAM)),
                    level = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LEVEL)),
                    registrationDate = cursor.getString(
                        cursor.getColumnIndexOrThrow(COLUMN_REGISTRATION_DATE)
                    )
                )
            }
        }
        return students
    }

    fun insertStudent(student: Student): Long =
        writableDatabase.insertOrThrow(TABLE_STUDENTS, null, student.toContentValues())

    fun updateStudent(student: Student): Int =
        writableDatabase.update(
            TABLE_STUDENTS,
            student.toContentValues(),
            "$COLUMN_ID = ?",
            arrayOf(student.id.toString())
        )

    fun deleteStudent(id: Long): Int =
        writableDatabase.delete(TABLE_STUDENTS, "$COLUMN_ID = ?", arrayOf(id.toString()))

    private fun Student.toContentValues(): ContentValues =
        ContentValues().apply {
            put(COLUMN_MATRICULE, matricule.trim())
            put(COLUMN_LAST_NAME, lastName.trim())
            put(COLUMN_FIRST_NAME, firstName.trim())
            put(COLUMN_EMAIL, email.trim())
            put(COLUMN_PHONE, phone.trim())
            put(COLUMN_FACULTY, faculty.trim())
            put(COLUMN_PROGRAM, program.trim())
            put(COLUMN_LEVEL, level.trim())
            put(COLUMN_REGISTRATION_DATE, registrationDate)
        }

    companion object {
        private const val DATABASE_NAME = "gestionu.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_STUDENTS = "students"
        private const val COLUMN_ID = "id"
        private const val COLUMN_MATRICULE = "matricule"
        private const val COLUMN_LAST_NAME = "last_name"
        private const val COLUMN_FIRST_NAME = "first_name"
        private const val COLUMN_EMAIL = "email"
        private const val COLUMN_PHONE = "phone"
        private const val COLUMN_FACULTY = "faculty"
        private const val COLUMN_PROGRAM = "program"
        private const val COLUMN_LEVEL = "level"
        private const val COLUMN_REGISTRATION_DATE = "registration_date"
    }
}
