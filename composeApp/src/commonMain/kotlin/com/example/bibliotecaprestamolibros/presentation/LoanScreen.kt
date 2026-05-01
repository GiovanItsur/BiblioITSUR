package com.example.bibliotecaprestamolibros.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.model.rememberScreenModel
import com.example.bibliotecaprestamolibros.data.LibraryRepository

// Pasamos el Repositorio por el constructor de la pantalla
class LoanScreen(private val repository: LibraryRepository) : Screen {

    @Composable
    override fun Content() {
        // 1. Instanciamos nuestro "ViewModel" (ScreenModel)
        val screenModel = rememberScreenModel { LoanScreenModel(repository) }

        // 2. Observamos el UIState reactivamente
        val state by screenModel.state.collectAsState()

        // 3. Diseño de la pantalla
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Nuevo Préstamo",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Campo para el ID del Estudiante (o escanear QR)
            OutlinedTextField(
                value = state.studentIdInput,
                onValueChange = { screenModel.onStudentIdChanged(it) },
                label = { Text("ID del Estudiante / Matrícula") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Campo para el ID del Libro (o código de barras)
            OutlinedTextField(
                value = state.bookIdInput,
                onValueChange = { screenModel.onBookIdChanged(it) },
                label = { Text("ID del Libro / Código de Barras") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Botón Principal
            Button(
                onClick = { screenModel.registrarPrestamo() },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = !state.isLoading // Se desactiva si está cargando
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Text("Registrar Préstamo", fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Mostrar Mensajes de Éxito o Error
            if (state.errorMessage != null) {
                Text(
                    text = state.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (state.successMessage != null) {
                Text(
                    text = state.successMessage!!,
                    color = Color(0xFF4CAF50), // Verde éxito
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}