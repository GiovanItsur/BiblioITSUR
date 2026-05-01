package com.example.bibliotecaprestamolibros.data

import com.example.bibliotecaprestamolibros.database.LibraryDatabase
import com.example.bibliotecaprestamolibros.database.User // Importante: Asegúrate de que use User y no Student

class LibraryRepository(private val database: LibraryDatabase) {

    private val queries = database.libraryQueries

    /**
     * Requisito: Seguridad básica - Login
     * Busca un usuario por matrícula y contraseña.
     */
    fun login(matricula: String, password: String): User? {
        return queries.loginUser(matricula, password).executeAsOneOrNull()
    }

    /**
     * Requisito: Operación especial con Transacción
     * Registra un préstamo y descuenta stock automáticamente.
     */
    fun registrarPrestamo(idUser: Long, idBook: Long, fechaActual: String): Boolean {
        var exito = false

        database.transaction {
            val libro = queries.getBookById(idBook).executeAsOneOrNull()

            // Verificamos stock disponible
            if (libro == null || libro.stock <= 0) {
                rollback()
            }

            // Descontamos del inventario
            queries.decrementBookStock(idBook)

            // Insertamos el préstamo (Cambiado de id_student a id_user)
            queries.insertLoan(
                id_user = idUser,
                id_book = idBook,
                fecha_prestamo = fechaActual,
                estado = "ACTIVO"
            )

            exito = true
        }

        return exito
    }

    // --- CRUD de Catálogo: Usuarios ---

    fun agregarUsuario(matricula: String, nombre: String, password: String, rol: String) {
        queries.insertUser(matricula, nombre, password, rol)
    }

    fun obtenerTodosLosUsuarios() = queries.getAllUsers().executeAsList()

    // --- CRUD de Catálogo: Libros ---

    fun agregarLibro(codigo: String, titulo: String, autor: String, stock: Long) {
        queries.insertBook(codigo, titulo, autor, stock)
    }

    fun obtenerTodosLosLibros() = queries.getAllBooks().executeAsList()

    fun eliminarLibro(id: Long) {
        queries.deleteBook(id)
    }

    // Consulta con JOIN para ver préstamos activos
    fun obtenerPrestamosActivos() = queries.getActiveLoansWithDetails().executeAsList()
}