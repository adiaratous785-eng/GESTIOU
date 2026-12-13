package com.example.gestionu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.gestionu.data.StudentRepository
import com.example.gestionu.data.local.StudentDatabase
import com.example.gestionu.ui.GestionuApp
import com.example.gestionu.ui.theme.GESTIONUTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = StudentRepository(StudentDatabase(applicationContext))
        setContent {
            GESTIONUTheme {
                GestionuApp(repository)
            }
        }
    }
}
