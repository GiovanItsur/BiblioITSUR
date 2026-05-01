package com.example.bibliotecaprestamolibros

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import cafe.adriel.voyager.navigator.Navigator
import com.example.bibliotecaprestamolibros.database.DatabaseDriverFactory
import com.example.bibliotecaprestamolibros.database.createDatabase
import com.example.bibliotecaprestamolibros.data.LibraryRepository
import com.example.bibliotecaprestamolibros.presentation.LoginScreen

@Composable
fun App(driverFactory: DatabaseDriverFactory) {
    // Inicializamos la base de datos y el repositorio una sola vez
    val database = remember { createDatabase(driverFactory) }
    val repository = remember { LibraryRepository(database) }

    MaterialTheme {
        // Voyager Navigator: Establece LoanScreen como la pantalla inicial
        Navigator(LoginScreen(repository))
    }
}