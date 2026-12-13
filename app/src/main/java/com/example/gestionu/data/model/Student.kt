package com.example.gestionu.data.model

data class Student(
    val id: Long = 0,
    val matricule: String,
    val lastName: String,
    val firstName: String,
    val email: String = "",
    val phone: String = "",
    val faculty: String,
    val program: String,
    val level: String,
    val registrationDate: String
) {
    val fullName: String
        get() = "$firstName $lastName"
}
