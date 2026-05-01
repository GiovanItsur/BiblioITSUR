package com.example.bibliotecaprestamolibros.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.model.rememberScreenModel
import com.example.bibliotecaprestamolibros.data.LibraryRepository

class BookScreen(private val repository: LibraryRepository) : Screen {

    @Composable
    override fun Content() {
        val screenModel = rememberScreenModel { BookScreenModel(repository) }
        val state by screenModel.state.collectAsState()

        // DIÁLOGO DE CONFIRMACIÓN (Requisito obligatorio)
        if (state.bookToDelete != null) {
            AlertDialog(
                onDismissRequest = { screenModel.cancelarEliminacion() },
                title = { Text("Confirmar Eliminación") },
                text = { Text("¿Estás seguro de que deseas eliminar el libro '${state.bookToDelete!!.titulo}'? Esta acción no se puede deshacer.") },
                confirmButton = {
                    Button(
                        onClick = { screenModel.confirmarEliminacion() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) { Text("Eliminar") }
                },
                dismissButton = {
                    TextButton(onClick = { screenModel.cancelarEliminacion() }) { Text("Cancelar") }
                }
            )
        }

        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text("Gestión de Libros", fontSize = 24.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(16.dp))

            // FORMULARIO DE REGISTRO
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = state.codigoInput, onValueChange = { screenModel.onCodigoChanged(it) }, label = { Text("Código/ISBN") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = state.tituloInput, onValueChange = { screenModel.onTituloChanged(it) }, label = { Text("Título") }, modifier = Modifier.weight(2f), singleLine = true)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = state.autorInput, onValueChange = { screenModel.onAutorChanged(it) }, label = { Text("Autor") }, modifier = Modifier.weight(2f), singleLine = true)
                OutlinedTextField(value = state.stockInput, onValueChange = { screenModel.onStockChanged(it) }, label = { Text("Stock") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                Button(onClick = { screenModel.agregarLibro() }, modifier = Modifier.weight(1f)) { Text("Agregar") }
            }

            if (state.errorMessage != null) {
                Text(text = state.errorMessage!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            // LISTADO DE LIBROS (LazyColumn)
            Text("Inventario Actual", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.books) { libro ->
                    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(text = libro.titulo, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(text = "Autor: ${libro.autor} | Código: ${libro.codigo_barras}")
                                Text(text = "Stock: ${libro.stock}", color = if (libro.stock > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                            }
                            Button(
                                onClick = { screenModel.mostrarDialogoEliminar(libro) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) { Text("Borrar") }
                        }
                    }
                }
            }
        }
    }
}