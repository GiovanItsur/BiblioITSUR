package com.example.bibliotecaprestamolibros

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform