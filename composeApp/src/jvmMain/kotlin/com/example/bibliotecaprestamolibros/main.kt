package com.example.bibliotecaprestamolibros

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.bibliotecaprestamolibros.database.DatabaseDriverFactory

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Biblioteca Prestamo Libros",
    ) {
        // Aquí pasamos la instancia específica de Desktop
        App(DatabaseDriverFactory())
    }
}