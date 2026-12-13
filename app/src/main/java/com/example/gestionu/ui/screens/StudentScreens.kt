package com.example.gestionu.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.gestionu.data.model.Student
import com.example.gestionu.ui.components.EmptyState
import com.example.gestionu.ui.components.FormTextField
import com.example.gestionu.ui.components.MetricCard
import com.example.gestionu.ui.components.SectionHeading
import com.example.gestionu.ui.components.StudentCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LoginScreen(onLogin: () -> Unit) {
    var identity by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("GESTIONU", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
        Text("La gestion universitaire, en toute simplicité.", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(28.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SectionHeading("Connexion", "Connectez-vous à votre espace administrateur")
                FormTextField("Identifiant", identity, { identity = it })
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Mot de passe") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
                )
                if (showError) {
                    Text(
                        "Renseignez votre identifiant et votre mot de passe.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Button(
                    onClick = {
                        if (identity.isNotBlank() && password.isNotBlank()) onLogin()
                        else showError = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Se connecter")
                }
                Text(
                    "Mode local : tout identifiant non vide ouvre la démonstration.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun DashboardScreen(
    students: List<Student>,
    onAddStudent: () -> Unit,
    onOpenStudents: () -> Unit,
    onStudentClick: (Student) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("VOTRE UNIVERSITÉ, EN UN COUP D’ŒIL", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                Text("Bienvenue sur votre tableau de bord", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                Text("Centralisez les dossiers et suivez les inscriptions de vos étudiants.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f))
                Button(
                    onClick = onAddStudent,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Nouvelle inscription")
                }
            }
        }

        SectionHeading("Vue d’ensemble", "Les chiffres de votre établissement")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard("Étudiants", students.size.toString(), "Dossiers enregistrés", Modifier.weight(1f))
            MetricCard("Facultés", students.map { it.faculty.trim().lowercase() }.distinct().size.toString(), "Facultés représentées", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard("Programmes", students.map { it.program.trim().lowercase() }.distinct().size.toString(), "Filières représentées", Modifier.weight(1f))
            MetricCard("Niveaux", students.map { it.level.trim().lowercase() }.distinct().size.toString(), "Niveaux d’étude", Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SectionHeading("Inscriptions récentes")
            TextButton(onClick = onOpenStudents) { Text("Tout voir") }
        }
        if (students.isEmpty()) {
            EmptyState("Aucun étudiant", "Commencez par enregistrer le premier dossier étudiant.")
        } else {
            students.take(3).forEach { student ->
                StudentCard(student, onClick = { onStudentClick(student) })
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun StudentListScreen(
    students: List<Student>,
    onAddStudent: () -> Unit,
    onStudentClick: (Student) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                SectionHeading("Étudiants", "${students.size} dossier(s) enregistré(s)")
            }
            Button(onClick = onAddStudent) { Text("Ajouter") }
        }
        if (students.isEmpty()) {
            EmptyState("Votre liste est vide", "Ajoutez un étudiant pour commencer à gérer les dossiers.")
        } else {
            students.forEach { student ->
                StudentCard(student, onClick = { onStudentClick(student) })
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun SearchScreen(
    students: List<Student>,
    onStudentClick: (Student) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val results = remember(query, students) {
        val term = query.trim()
        if (term.isEmpty()) emptyList() else students.filter {
            it.firstName.contains(term, ignoreCase = true) ||
                it.lastName.contains(term, ignoreCase = true) ||
                it.matricule.contains(term, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeading("Rechercher", "Nom, prénom ou numéro de matricule")
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Rechercher un étudiant") },
            placeholder = { Text("Ex. : Amina ou ETU-2026") },
            singleLine = true,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
        )
        when {
            query.isBlank() -> EmptyState("Recherche rapide", "Saisissez un nom, un prénom ou un matricule.")
            results.isEmpty() -> EmptyState("Aucun résultat", "Essayez un autre nom ou numéro de matricule.")
            else -> {
                Text("${results.size} résultat(s)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                results.forEach { student ->
                    StudentCard(student, onClick = { onStudentClick(student) })
                }
            }
        }
    }
}

@Composable
fun StudentFormScreen(
    student: Student?,
    onSave: (Student) -> Unit,
    onCancel: () -> Unit
) {
    var matricule by remember(student?.id) { mutableStateOf(student?.matricule.orEmpty()) }
    var lastName by remember(student?.id) { mutableStateOf(student?.lastName.orEmpty()) }
    var firstName by remember(student?.id) { mutableStateOf(student?.firstName.orEmpty()) }
    var email by remember(student?.id) { mutableStateOf(student?.email.orEmpty()) }
    var phone by remember(student?.id) { mutableStateOf(student?.phone.orEmpty()) }
    var faculty by remember(student?.id) { mutableStateOf(student?.faculty.orEmpty()) }
    var program by remember(student?.id) { mutableStateOf(student?.program.orEmpty()) }
    var level by remember(student?.id) { mutableStateOf(student?.level.orEmpty()) }
    var showError by remember(student?.id) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeading(
            if (student == null) "Nouvelle inscription" else "Modifier l’étudiant",
            "Les champs marqués d’un astérisque sont obligatoires."
        )
        FormTextField("Matricule *", matricule, { matricule = it })
        FormTextField("Nom *", lastName, { lastName = it })
        FormTextField("Prénom *", firstName, { firstName = it })
        FormTextField("Adresse e-mail", email, { email = it })
        FormTextField("Téléphone", phone, { phone = it })
        FormTextField("Faculté *", faculty, { faculty = it })
        FormTextField("Filière / programme *", program, { program = it })
        FormTextField("Niveau d’étude *", level, { level = it })
        if (showError) {
            Text(
                "Complétez tous les champs obligatoires avant d’enregistrer.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Button(
            onClick = {
                if (
                    matricule.isBlank() || lastName.isBlank() || firstName.isBlank() ||
                    faculty.isBlank() || program.isBlank() || level.isBlank()
                ) {
                    showError = true
                } else {
                    onSave(
                        Student(
                            id = student?.id ?: 0,
                            matricule = matricule.trim(),
                            lastName = lastName.trim(),
                            firstName = firstName.trim(),
                            email = email.trim(),
                            phone = phone.trim(),
                            faculty = faculty.trim(),
                            program = program.trim(),
                            level = level.trim(),
                            registrationDate = student?.registrationDate
                                ?: SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (student == null) "Enregistrer l’étudiant" else "Enregistrer les modifications")
        }
        OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
            Text("Annuler")
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun StudentDetailScreen(
    student: Student,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionHeading("Dossier étudiant", "Informations complètes de l’inscription")
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(student.fullName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(student.matricule, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
                StudentDetailRow("Faculté", student.faculty)
                StudentDetailRow("Filière / programme", student.program)
                StudentDetailRow("Niveau d’étude", student.level)
                StudentDetailRow("E-mail", student.email.ifBlank { "Non renseigné" })
                StudentDetailRow("Téléphone", student.phone.ifBlank { "Non renseigné" })
                StudentDetailRow("Date d’inscription", student.registrationDate)
            }
        }
        Button(onClick = onEdit, modifier = Modifier.fillMaxWidth()) { Text("Modifier le dossier") }
        OutlinedButton(
            onClick = { showDeleteConfirmation = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
        ) {
            Text("Supprimer l’étudiant")
        }
        Spacer(Modifier.height(12.dp))
    }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Supprimer ce dossier ?") },
            text = { Text("Le dossier de ${student.fullName} sera supprimé définitivement de cet appareil.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                        onDelete()
                    }
                ) { Text("Supprimer", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) { Text("Annuler") }
            }
        )
    }
}

@Composable
private fun StudentDetailRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    }
}
