package com.example.bibliotecaprestamolibros.presentation

import cafe.adriel.voyager.core.model.StateScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.example.bibliotecaprestamolibros.data.LibraryRepository
import com.example.bibliotecaprestamolibros.database.Book
import kotlinx.coroutines.launch

// 1. El Estado de la UI
data class BookUIState(
    val books: List<Book> = emptyList(),
    val codigoInput: String = "",
    val tituloInput: String = "",
    val autorInput: String = "",
    val stockInput: String = "",
    val bookToDelete: Book? = null, // Guarda el libro que se va a borrar para pedir confirmación
    val errorMessage: String? = null
)

// 2. El ViewModel
class BookScreenModel(private val repository: LibraryRepository) : StateScreenModel<BookUIState>(BookUIState()) {

    init {
        cargarLibros() // Carga los libros al abrir la pantalla
    }

    private fun cargarLibros() {
        screenModelScope.launch {
            val lista = repository.obtenerTodosLosLibros()
            mutableState.value = state.value.copy(books = lista)
        }
    }

    // Actualizadores de texto
    fun onCodigoChanged(newValue: String) { mutableState.value = state.value.copy(codigoInput = newValue, errorMessage = null) }
    fun onTituloChanged(newValue: String) { mutableState.value = state.value.copy(tituloInput = newValue, errorMessage = null) }
    fun onAutorChanged(newValue: String) { mutableState.value = state.value.copy(autorInput = newValue, errorMessage = null) }
    fun onStockChanged(newValue: String) { mutableState.value = state.value.copy(stockInput = newValue, errorMessage = null) }

    fun agregarLibro() {
        val codigo = state.value.codigoInput
        val titulo = state.value.tituloInput
        val autor = state.value.autorInput
        val stock = state.value.stockInput.toLongOrNull()

        if (codigo.isBlank() || titulo.isBlank() || autor.isBlank() || stock == null) {
            mutableState.value = state.value.copy(errorMessage = "Llena todos los campos correctamente.")
            return
        }

        screenModelScope.launch {
            try {
                repository.agregarLibro(codigo, titulo, autor, stock)
                // Limpiamos el formulario y recargamos la lista
                mutableState.value = state.value.copy(
                    codigoInput = "", tituloInput = "", autorInput = "", stockInput = "", errorMessage = null
                )
                cargarLibros()
            } catch (e: Exception) {
                // Captura error si el código de barras ya existe (UNIQUE en SQL)
                mutableState.value = state.value.copy(errorMessage = "Error: El código de barras ya existe.")
            }
        }
    }

    // Funciones para la Confirmación de Eliminación
    fun mostrarDialogoEliminar(book: Book) {
        mutableState.value = state.value.copy(bookToDelete = book)
    }

    fun cancelarEliminacion() {
        mutableState.value = state.value.copy(bookToDelete = null)
    }

    fun confirmarEliminacion() {
        val book = state.value.bookToDelete
        if (book != null) {
            screenModelScope.launch {
                repository.eliminarLibro(book.id_book)
                mutableState.value = state.value.copy(bookToDelete = null)
                cargarLibros() // Refrescamos la lista
            }
        }
    }
}