package com.example.bibliotecaprestamolibros

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.bibliotecaprestamolibros.database.DatabaseDriverFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // En Android, el Factory necesita el contexto de la actividad (this)
            App(DatabaseDriverFactory(this))
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    // Para las previews en Android Studio/Intellij puedes pasar un contexto nulo o mockeado,
    // pero para no complicarnos, puedes comentar o borrar la preview temporalmente si da problemas.
}