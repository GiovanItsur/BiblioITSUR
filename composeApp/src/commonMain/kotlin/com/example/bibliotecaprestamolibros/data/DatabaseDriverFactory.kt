package com.example.bibliotecaprestamolibros.database

import app.cash.sqldelight.db.SqlDriver

// El "expect" le dice a Kotlin: "Alguien en Android y alguien en Desktop va a implementar esto"
expect class DatabaseDriverFactory {
    fun createDriver(): SqlDriver
}

// Función auxiliar para crear la base de datos una sola vez
fun createDatabase(driverFactory: DatabaseDriverFactory): LibraryDatabase {
    val driver = driverFactory.createDriver()
    return LibraryDatabase(driver)
}