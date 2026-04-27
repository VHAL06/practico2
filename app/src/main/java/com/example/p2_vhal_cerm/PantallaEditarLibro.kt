package com.example.p2_vhal_cerm

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun PantallaEditarLibro(
    libroId: Int,
    viewModel: BibliotecaViewModel,
    onActualizado: () -> Unit
) {
    val detalleState by viewModel.estadoDetalle.collectAsState()
    val generosState by viewModel.estadoGeneros.collectAsState()
    val estadoOperacion by viewModel.estadoOperacion.collectAsState()
    val isLoading = estadoOperacion is EstadoOperacion.Cargando

    var nombre by remember { mutableStateOf("") }
    var autor by remember { mutableStateOf("") }
    var editorial by remember { mutableStateOf("") }
    var imagen by remember { mutableStateOf("") }
    var sinopsis by remember { mutableStateOf("") }
    var isbn by remember { mutableStateOf("") }
    var calificacion by remember { mutableStateOf("") }
    var seleccionados by remember { mutableStateOf(setOf<Int>()) }

    var errorNombre by remember { mutableStateOf(false) }
    var errorAutor by remember { mutableStateOf(false) }
    var errorEditorial by remember { mutableStateOf(false) }
    var errorImagen by remember { mutableStateOf(false) }
    var errorIsbn by remember { mutableStateOf(false) }
    var errorCalificacion by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.cargarDetalleLibro(libroId)
        viewModel.cargarGeneros()
        viewModel.resetearEstadoOperacion()
    }

    LaunchedEffect(detalleState) {
        if (detalleState is EstadoDetalleLibro.Exito) {
            val l = (detalleState as EstadoDetalleLibro.Exito).libro
            nombre = l.nombre
            autor = l.autor
            editorial = l.editorial
            imagen = l.imagen
            sinopsis = l.sinopsis
            isbn = l.isbn
            calificacion = l.calificacion.toString()
            seleccionados = l.generos.map { it.id }.toSet()
        }
    }

    fun validar(): Boolean {
        errorNombre = nombre.isBlank()
        errorAutor = autor.isBlank()
        errorEditorial = editorial.isBlank()
        errorImagen = !(imagen.startsWith("http://") || imagen.startsWith("https://"))
        errorIsbn = !isbn.matches(Regex("^[0-9]{10}|[0-9]{13}$"))
        errorCalificacion = calificacion.toIntOrNull() !in 1..10
        return !(errorNombre || errorAutor || errorEditorial || errorImagen || errorIsbn || errorCalificacion)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        TituloPantalla("Editar Libro")

        if (detalleState is EstadoDetalleLibro.Cargando) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else if (detalleState is EstadoDetalleLibro.Error) {
            TextoError((detalleState as EstadoDetalleLibro.Error).mensaje)
            Button(onClick = { viewModel.cargarDetalleLibro(libroId) }) {
                Text("Reintentar")
            }
        } else if (detalleState is EstadoDetalleLibro.Exito) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                isError = errorNombre,
                modifier = Modifier.input()
            )
            if (errorNombre) TextoError("Campo obligatorio")

            OutlinedTextField(
                value = autor,
                onValueChange = { autor = it },
                label = { Text("Autor") },
                isError = errorAutor,
                modifier = Modifier.input()
            )
            if (errorAutor) TextoError("Campo obligatorio")

            OutlinedTextField(
                value = editorial,
                onValueChange = { editorial = it },
                label = { Text("Editorial") },
                isError = errorEditorial,
                modifier = Modifier.input()
            )
            if (errorEditorial) TextoError("Campo obligatorio")

            OutlinedTextField(
                value = imagen,
                onValueChange = { imagen = it },
                label = { Text("URL de la imagen") },
                isError = errorImagen,
                modifier = Modifier.input()
            )
            if (errorImagen) TextoError("URL debe empezar con http:// o https://")

            OutlinedTextField(
                value = sinopsis,
                onValueChange = { sinopsis = it },
                label = { Text("Sinopsis") },
                modifier = Modifier.input()
            )

            OutlinedTextField(
                value = isbn,
                onValueChange = { isbn = it },
                label = { Text("ISBN") },
                isError = errorIsbn,
                modifier = Modifier.input()
            )
            if (errorIsbn) TextoError("ISBN debe tener 10 o 13 dígitos")

            OutlinedTextField(
                value = calificacion,
                onValueChange = { calificacion = it },
                label = { Text("Calificación (1-10)") },
                isError = errorCalificacion,
                modifier = Modifier.input()
            )
            if (errorCalificacion) TextoError("Ingrese un número entre 1 y 10")

            SubTitulo("Géneros")

            when (generosState) {
                is EstadoGeneros.Cargando -> CircularProgressIndicator()
                is EstadoGeneros.Error -> TextoError((generosState as EstadoGeneros.Error).mensaje)
                is EstadoGeneros.Exito -> {
                    (generosState as EstadoGeneros.Exito).generos.forEach { genero ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = seleccionados.contains(genero.id),
                                onCheckedChange = { checked ->
                                    seleccionados = if (checked) seleccionados + genero.id
                                    else seleccionados - genero.id
                                }
                            )
                            Text(genero.nombre)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (estadoOperacion is EstadoOperacion.Error) {
                TextoError((estadoOperacion as EstadoOperacion.Error).mensaje)
            }

            Button(
                onClick = {
                    if (validar()) {
                        val generosCompletos = if (generosState is EstadoGeneros.Exito) {
                            (generosState as EstadoGeneros.Exito).generos.filter { seleccionados.contains(it.id) }
                        } else emptyList()

                        val libro = Libro(
                            id = libroId,
                            nombre = nombre,
                            autor = autor,
                            editorial = editorial,
                            imagen = imagen,
                            sinopsis = sinopsis,
                            isbn = isbn,
                            calificacion = calificacion.toInt(),
                            generos = generosCompletos
                        )
                        viewModel.actualizarLibro(libroId, libro) { success ->
                            if (success) onActualizado()
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.boton()
            ) {
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp))
                else Text("Actualizar Libro")
            }
        }
    }
}