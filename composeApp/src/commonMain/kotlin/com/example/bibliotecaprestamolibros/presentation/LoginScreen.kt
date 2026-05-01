package com.example.bibliotecaprestamolibros.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.example.bibliotecaprestamolibros.data.LibraryRepository

class LoginScreen(private val repository: LibraryRepository) : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val screenModel = rememberScreenModel { LoginScreenModel(repository) }
        val state by screenModel.state.collectAsState()

        //Observa si loggedUser cambia
        LaunchedEffect(state.loggedUser) {
            val user = state.loggedUser
            if (user != null) {
                if (user.rol == "ADMIN") {
                    // El admin va a la pantalla de hacer préstamos (o un Dashboard)
                    navigator.push(BookScreen(repository))
                } else if (user.rol == "ALUMNO") {
                    // El alumno irá a ver sus propios préstamos
                    navigator.push(StudentDashboardScreen(user.id_user, repository))
                }
                // Limpiamos el estado para que si hace "Logout", no vuelva a entrar solo
                screenModel.resetLoginState()
            }
        }

        // Diseño del Login
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "BiblioITSUR",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(text = "Inicia sesión para continuar", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(modifier = Modifier.height(48.dp))

            OutlinedTextField(
                value = state.matriculaInput,
                onValueChange = { screenModel.onMatriculaChanged(it) },
                label = { Text("Matrícula / Usuario") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = state.passwordInput,
                onValueChange = { screenModel.onPasswordChanged(it) },
                label = { Text("Contraseña") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(), // Oculta la contraseña con puntitos
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { screenModel.iniciarSesion() },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = !state.isLoading
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                } else {
                    Text("Entrar", fontSize = 16.sp)
                }
            }

            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = state.errorMessage!!, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}