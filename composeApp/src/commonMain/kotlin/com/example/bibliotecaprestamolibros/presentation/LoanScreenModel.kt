package com.example.bibliotecaprestamolibros.presentation

import cafe.adriel.voyager.core.model.StateScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.example.bibliotecaprestamolibros.data.LibraryRepository
import kotlinx.coroutines.launch

// 1. El UIState (Requisito estricto del profesor)
// Esta data class representa tod lo que la pantalla puede mostrar en un momento dado.
data class LoanUIState(
    val studentIdInput: String = "",
    val bookIdInput: String = "",
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

// 2. El "ViewModel" (Usando ScreenModel de Voyager)
class LoanScreenModel(
    private val repository: LibraryRepository
) : StateScreenModel<LoanUIState>(LoanUIState()) {

    // Funciones para actualizar el estado cuando el usuario escribe en los TextFields
    fun onStudentIdChanged(id: String) {
        mutableState.value = state.value.copy(
            studentIdInput = id,
            errorMessage = null,
            successMessage = null
        )
    }

    fun onBookIdChanged(id: String) {
        mutableState.value = state.value.copy(
            bookIdInput = id,
            errorMessage = null,
            successMessage = null
        )
    }

    // La función principal que se llama al darle clic al botón "Registrar Préstamo"
    fun registrarPrestamo() {
        val currentStudentId = state.value.studentIdInput.toLongOrNull()
        val currentBookId = state.value.bookIdInput.toLongOrNull()

        // Validación básica de la UI
        if (currentStudentId == null || currentBookId == null) {
            mutableState.value = state.value.copy(errorMessage = "Por favor, ingresa IDs válidos (números).")
            return
        }

        // Cambiamos el estado a "Cargando" (ideal para mostrar un CircularProgressIndicator)
        mutableState.value = state.value.copy(isLoading = true, errorMessage = null, successMessage = null)

        // Lanzamos una corrutina porque las operaciones de base de datos no deben bloquear la pantalla
        screenModelScope.launch {
            // Nota: En un escenario final, aquí sacarías la fecha actual del sistema.
            // Por ahora, pondremos una fecha estática para probar.
            val fechaActual = "2026-04-25"

            // Le pedimos al Chef (Repository) que haga la transacción
            val exito = repository.registrarPrestamo(currentStudentId, currentBookId, fechaActual)

            // Actualizamos la UI dependiendo de lo que respondió el Repositorio
            if (exito) {
                mutableState.value = state.value.copy(
                    isLoading = false,
                    successMessage = "¡Préstamo registrado con éxito! Inventario actualizado.",
                    studentIdInput = "", // Limpiamos los campos
                    bookIdInput = ""
                )
            } else {
                mutableState.value = state.value.copy(
                    isLoading = false,
                    errorMessage = "Error: El libro no existe o no tiene stock disponible."
                )
            }
        }
    }

    // Función para limpiar los mensajes de error/éxito después de mostrarlos (ej. en un Snackbar)
    fun clearMessages() {
        mutableState.value = state.value.copy(errorMessage = null, successMessage = null)
    }
}