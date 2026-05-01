package com.example.bibliotecaprestamolibros.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import com.example.bibliotecaprestamolibros.data.LibraryRepository

// Recibimos el ID del alumno por el constructor
class StudentDashboardScreen(
    private val studentId: Long,
    private val repository: LibraryRepository
) : Screen {

    @Composable
    override fun Content() {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Bienvenido Alumno",
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(text = "Tu ID en el sistema es: $studentId")
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Próximamente: Aquí verás tus préstamos activos.")
        }
    }
}