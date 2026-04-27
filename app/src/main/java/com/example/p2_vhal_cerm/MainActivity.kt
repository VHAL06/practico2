package com.example.p2_vhal_cerm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppNavegacion()
        }
    }
}

@Composable
fun AppNavegacion() {
    var pantalla by remember { mutableStateOf("lista") }
    var libroId by remember { mutableStateOf<Int?>(null) }

    val viewModel: BibliotecaViewModel = viewModel()

    when (pantalla) {
        "lista" -> PantallaConTopBar(
            titulo = "Biblioteca",
            onBack = null
        ) {
            PantallaListaLibros(
                viewModel,
                onLibroClick = {
                    libroId = it
                    pantalla = "detalle"
                },
                onCrearClick = { pantalla = "crear" },
                onGenerosClick = { pantalla = "generos" }
            )
        }

        "detalle" -> PantallaConTopBar(
            titulo = "Detalle del Libro",
            onBack = { pantalla = "lista" }
        ) {
            PantallaDetalleLibro(
                libroId!!,
                viewModel,
                onEliminar = { pantalla = "lista" },
                onEditar = { pantalla = "editar" }
            )
        }

        "crear" -> PantallaConTopBar(
            titulo = "Crear Libro",
            onBack = { pantalla = "lista" }
        ) {
            PantallaCrearLibro(viewModel) {
                pantalla = "lista"
            }
        }

        "editar" -> PantallaConTopBar(
            titulo = "Editar Libro",
            onBack = { pantalla = "lista" }
        ) {
            PantallaEditarLibro(libroId!!, viewModel) {
                pantalla = "lista"
            }
        }

        "generos" -> PantallaConTopBar(
            titulo = "Géneros",
            onBack = { pantalla = "lista" }
        ) {
            PantallaGeneros(viewModel) {
                pantalla = "lista"
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaConTopBar(
    titulo: String,
    onBack: (() -> Unit)?,
    contenido: @Composable () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titulo) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver"
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            contenido()
        }
    }
}

@Composable
fun PantallaListaLibros(
    viewModel: BibliotecaViewModel,
    onLibroClick: (Int) -> Unit,
    onCrearClick: () -> Unit,
    onGenerosClick: () -> Unit
) {
    val estado = viewModel.estado.collectAsState().value

    LaunchedEffect(Unit) {
        viewModel.cargarLibros()
    }

    Scaffold(
        floatingActionButton = {
            Column {
                FloatingActionButton(onClick = onCrearClick) {
                    Text("+")
                }
                Spacer(modifier = Modifier.height(8.dp))
                FloatingActionButton(onClick = onGenerosClick) {
                    Text("G")
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (estado) {
                is EstadoLibros.Cargando -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is EstadoLibros.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Error: ${estado.mensaje}")
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.cargarLibros() }) {
                            Text("Reintentar")
                        }
                    }
                }
                is EstadoLibros.Exito -> {
                    if (estado.libros.isEmpty()) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No hay libros disponibles")
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = onCrearClick) {
                                Text("Crear primer libro")
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(8.dp)
                        ) {
                            items(estado.libros) { libro ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp)
                                        .clickable { onLibroClick(libro.id) }
                                ) {
                                    Row(modifier = Modifier.padding(12.dp)) {
                                        AsyncImage(
                                            model = libro.imagen,
                                            contentDescription = null,
                                            modifier = Modifier.size(70.dp)
                                        )
                                        Column(modifier = Modifier.padding(start = 12.dp)) {
                                            Text(libro.nombre, style = MaterialTheme.typography.titleMedium)
                                            Text(libro.autor)
                                            Row {
                                                libro.generos.forEach {
                                                    AssistChip(
                                                        onClick = {},
                                                        label = { Text(it.nombre) },
                                                        modifier = Modifier.padding(end = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}