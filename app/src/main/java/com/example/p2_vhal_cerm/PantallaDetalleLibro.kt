package com.example.p2_vhal_cerm

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter

@Composable
fun PantallaDetalleLibro(
    libroId: Int,
    viewModel: BibliotecaViewModel = viewModel(),
    onEliminar: () -> Unit,
    onEditar: () -> Unit
) {
    val estado by viewModel.estadoDetalle.collectAsState()
    val estadoOperacion by viewModel.estadoOperacion.collectAsState()
    var mostrarDialogo by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.cargarDetalleLibro(libroId)
        viewModel.resetearEstadoOperacion()
    }

    Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        when (estado) {
            is EstadoDetalleLibro.Cargando -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            is EstadoDetalleLibro.Error -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Error: ${(estado as EstadoDetalleLibro.Error).mensaje}")
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { viewModel.cargarDetalleLibro(libroId) }) {
                        Text("Reintentar")
                    }
                }
            }
            is EstadoDetalleLibro.Exito -> {
                val libro = (estado as EstadoDetalleLibro.Exito).libro
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    Image(
                        painter = rememberAsyncImagePainter(libro.imagen),
                        contentDescription = "Portada",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Nombre: ${libro.nombre}", style = MaterialTheme.typography.titleLarge)
                    Text("Autor: ${libro.autor}", style = MaterialTheme.typography.bodyLarge)
                    Text("Editorial: ${libro.editorial}")
                    Text("ISBN: ${libro.isbn}")
                    Text("Calificación: ${libro.calificacion}/10")
                    Text("Sinopsis: ${libro.sinopsis}")
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Géneros:", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        libro.generos.forEach { genero ->
                            AssistChip(
                                onClick = {},
                                label = { Text(genero.nombre) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onEditar,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Editar libro")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { mostrarDialogo = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Eliminar libro")
                    }
                }
            }
        }
    }

    if (mostrarDialogo) {
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text("Confirmar eliminación") },
            text = { Text("¿Estás seguro de eliminar este libro?") },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarDialogo = false
                        viewModel.eliminarLibro(libroId) { exito ->
                            if (exito) onEliminar()
                        }
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                Button(onClick = { mostrarDialogo = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}