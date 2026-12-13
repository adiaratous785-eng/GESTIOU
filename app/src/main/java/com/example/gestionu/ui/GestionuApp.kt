package com.example.gestionu.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.activity.compose.BackHandler
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gestionu.data.StudentRepository
import com.example.gestionu.data.model.Student
import com.example.gestionu.ui.components.AppTopBar
import com.example.gestionu.ui.screens.DashboardScreen
import com.example.gestionu.ui.screens.LoginScreen
import com.example.gestionu.ui.screens.SearchScreen
import com.example.gestionu.ui.screens.StudentDetailScreen
import com.example.gestionu.ui.screens.StudentFormScreen
import com.example.gestionu.ui.screens.StudentListScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class Destination {
    HOME,
    STUDENTS,
    SEARCH,
    FORM,
    DETAIL
}

@Composable
fun GestionuApp(repository: StudentRepository) {
    var signedIn by remember { mutableStateOf(false) }
    var destination by remember { mutableStateOf(Destination.HOME) }
    var returnDestination by remember { mutableStateOf(Destination.STUDENTS) }
    var selectedStudent by remember { mutableStateOf<Student?>(null) }
    var students by remember { mutableStateOf<List<Student>>(emptyList()) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(repository) {
        students = withContext(Dispatchers.IO) { repository.getStudents() }
    }

    BackHandler(enabled = signedIn && destination in setOf(Destination.FORM, Destination.DETAIL)) {
        destination = when (destination) {
            Destination.FORM -> if (selectedStudent == null) returnDestination else Destination.DETAIL
            Destination.DETAIL -> returnDestination
            else -> Destination.HOME
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (signedIn) {
                AppTopBar {
                    signedIn = false
                    destination = Destination.HOME
                    selectedStudent = null
                }
            }
        },
        bottomBar = {
            if (signedIn && destination in setOf(Destination.HOME, Destination.STUDENTS, Destination.SEARCH)) {
                NavigationBar {
                    NavigationBarItem(
                        selected = destination == Destination.HOME,
                        onClick = { destination = Destination.HOME },
                        icon = { Text("⌂") },
                        label = { Text("Accueil") }
                    )
                    NavigationBarItem(
                        selected = destination == Destination.STUDENTS,
                        onClick = { destination = Destination.STUDENTS },
                        icon = { Text("▤") },
                        label = { Text("Étudiants") }
                    )
                    NavigationBarItem(
                        selected = destination == Destination.SEARCH,
                        onClick = { destination = Destination.SEARCH },
                        icon = { Text("⌕") },
                        label = { Text("Recherche") }
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
        ) {
            if (!signedIn) {
                LoginScreen(onLogin = { signedIn = true })
            } else {
                when (destination) {
                    Destination.HOME -> DashboardScreen(
                        students = students,
                        onAddStudent = {
                            returnDestination = destination
                            selectedStudent = null
                            destination = Destination.FORM
                        },
                        onOpenStudents = { destination = Destination.STUDENTS },
                        onStudentClick = {
                            returnDestination = Destination.HOME
                            selectedStudent = it
                            destination = Destination.DETAIL
                        }
                    )

                    Destination.STUDENTS -> StudentListScreen(
                        students = students,
                        onAddStudent = {
                            returnDestination = destination
                            selectedStudent = null
                            destination = Destination.FORM
                        },
                        onStudentClick = {
                            returnDestination = Destination.STUDENTS
                            selectedStudent = it
                            destination = Destination.DETAIL
                        }
                    )

                    Destination.SEARCH -> SearchScreen(
                        students = students,
                        onStudentClick = {
                            returnDestination = Destination.SEARCH
                            selectedStudent = it
                            destination = Destination.DETAIL
                        }
                    )

                    Destination.FORM -> StudentFormScreen(
                        student = selectedStudent,
                        onSave = { student ->
                            scope.launch {
                                val saved = withContext(Dispatchers.IO) {
                                    repository.saveStudent(student)
                                }
                                if (saved) {
                                    students = withContext(Dispatchers.IO) { repository.getStudents() }
                                    destination = Destination.STUDENTS
                                    selectedStudent = null
                                    snackbarHostState.showSnackbar("Le dossier a été enregistré.")
                                } else {
                                    snackbarHostState.showSnackbar("Ce numéro de matricule est déjà utilisé.")
                                }
                            }
                        },
                        onCancel = {
                            destination = if (selectedStudent == null) returnDestination else Destination.DETAIL
                        }
                    )

                    Destination.DETAIL -> {
                        val student = selectedStudent
                        if (student == null) {
                            destination = Destination.STUDENTS
                        } else {
                            StudentDetailScreen(
                                student = student,
                                onEdit = { destination = Destination.FORM },
                                onDelete = {
                                    scope.launch {
                                        withContext(Dispatchers.IO) {
                                            repository.deleteStudent(student.id)
                                        }
                                        students = withContext(Dispatchers.IO) {
                                            repository.getStudents()
                                        }
                                        selectedStudent = null
                                        destination = Destination.STUDENTS
                                        snackbarHostState.showSnackbar("Le dossier a été supprimé.")
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
