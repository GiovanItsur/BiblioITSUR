package com.example.bibliotecaprestamolibros.presentation

import cafe.adriel.voyager.core.model.StateScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.example.bibliotecaprestamolibros.data.LibraryRepository
import com.example.bibliotecaprestamolibros.database.User // El modelo autogenerado por SQLDelight
import kotlinx.coroutines.launch

// 1. El estado de la UI para el Login
data class LoginUIState(
    val matriculaInput: String = "",
    val passwordInput: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loggedUser: User? = null // Si esto tiene datos, significa que el login fue exitoso
)

// 2. El "ViewModel" del Login
class LoginScreenModel(
    private val repository: LibraryRepository
) : StateScreenModel<LoginUIState>(LoginUIState()) {

    init {
        // vamos a inyectar un par de usuarios de prueba solo si no existen.
        screenModelScope.launch {
            val usuariosActuales = repository.obtenerTodosLosUsuarios()
            if (usuariosActuales.isEmpty()) {
                repository.agregarUsuario("admin", "Admin Biblioteca", "1234", "ADMIN")
                repository.agregarUsuario("al123", "Giovan Trujillo", "pass", "ALUMNO")
            }
        }
    }

    // Funciones para actualizar lo que el usuario teclea
    fun onMatriculaChanged(matricula: String) {
        mutableState.value = state.value.copy(matriculaInput = matricula, errorMessage = null)
    }

    fun onPasswordChanged(password: String) {
        mutableState.value = state.value.copy(passwordInput = password, errorMessage = null)
    }

    // La función principal del botón "Iniciar Sesión"
    fun iniciarSesion() {
        val matricula = state.value.matriculaInput
        val password = state.value.passwordInput

        // Validación de campos vacíos
        if (matricula.isBlank() || password.isBlank()) {
            mutableState.value = state.value.copy(errorMessage = "Por favor, llena todos los campos.")
            return
        }

        // Mostrar la ruedita de carga
        mutableState.value = state.value.copy(isLoading = true, errorMessage = null)

        screenModelScope.launch {
            // Vamos a la base de datos a preguntar si existe
            val usuarioEncontrado = repository.login(matricula, password)

            if (usuarioEncontrado != null) {
                // ¡Éxito! Guardamos el usuario en el estado
                mutableState.value = state.value.copy(
                    isLoading = false,
                    loggedUser = usuarioEncontrado
                )
            } else {
                // Error: Credenciales incorrectas
                mutableState.value = state.value.copy(
                    isLoading = false,
                    errorMessage = "Matrícula o contraseña incorrectas."
                )
            }
        }
    }

    // Limpia el usuario logueado (por si en el futuro quieres un botón de "Cerrar sesión")
    fun resetLoginState() {
        mutableState.value = state.value.copy(loggedUser = null, matriculaInput = "", passwordInput = "")
    }
}