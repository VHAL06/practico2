package com.example.p2_vhal_cerm

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaGeneros(
    viewModel: BibliotecaViewModel,
    onVolver: () -> Unit
) {
    val generosState by viewModel.estadoGeneros.collectAsState()
    var nombre by remember { mutableStateOf("") }
    var generoAEliminar by remember { mutableStateOf<Genero?>(null) }

    LaunchedEffect(Unit) {
        viewModel.cargarGeneros()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TituloPantalla("Administrar Géneros")

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nuevo género") },
            modifier = Modifier.input()
        )

        Button(
            onClick = {
                if (nombre.isNotBlank()) {
                    viewModel.crearGenero(nombre) { nombre = "" }
                }
            },
            modifier = Modifier.boton()
        ) {
            Text("Crear Género")
        }

        Spacer(modifier = Modifier.height(16.dp))
        SubTitulo("Géneros existentes")

        when (generosState) {
            is EstadoGeneros.Cargando -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is EstadoGeneros.Error -> {
                TextoError((generosState as EstadoGeneros.Error).mensaje)
                Button(onClick = { viewModel.cargarGeneros() }) {
                    Text("Reintentar")
                }
            }
            is EstadoGeneros.Exito -> {
                val generos = (generosState as EstadoGeneros.Exito).generos
                if (generos.isEmpty()) {
                    Text("No hay géneros creados")
                } else {
                    LazyColumn {
                        items(generos) { genero ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(genero.nombre, modifier = Modifier.weight(1f))
                                Button(onClick = { generoAEliminar = genero }) {
                                    Text("Eliminar")
                                }
                            }
                            Divider()
                        }
                    }
                }
            }
        }
    }

    if (generoAEliminar != null) {
        AlertDialog(
            onDismissRequest = { generoAEliminar = null },
            title = { Text("Confirmar eliminación") },
            text = { Text("¿Eliminar el género '${generoAEliminar!!.nombre}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarGenero(generoAEliminar!!.id) {
                            generoAEliminar = null
                        }
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                Button(onClick = { generoAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}