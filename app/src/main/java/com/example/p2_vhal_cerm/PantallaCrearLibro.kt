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
fun PantallaCrearLibro(
    viewModel: BibliotecaViewModel,
    onGuardado: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var autor by remember { mutableStateOf("") }
    var editorial by remember { mutableStateOf("") }
    var imagen by remember { mutableStateOf("") }
    var sinopsis by remember { mutableStateOf("") }
    var isbn by remember { mutableStateOf("") }
    var calificacion by remember { mutableStateOf("") }

    var errorNombre by remember { mutableStateOf(false) }
    var errorAutor by remember { mutableStateOf(false) }
    var errorEditorial by remember { mutableStateOf(false) }
    var errorImagen by remember { mutableStateOf(false) }
    var errorIsbn by remember { mutableStateOf(false) }
    var errorCalificacion by remember { mutableStateOf(false) }

    val generosState by viewModel.estadoGeneros.collectAsState()
    val generos = if (generosState is EstadoGeneros.Exito) (generosState as EstadoGeneros.Exito).generos else emptyList()
    var seleccionados by remember { mutableStateOf(setOf<Int>()) }

    val estadoOperacion by viewModel.estadoOperacion.collectAsState()
    val isLoading = estadoOperacion is EstadoOperacion.Cargando

    LaunchedEffect(Unit) {
        viewModel.cargarGeneros()
        viewModel.resetearEstadoOperacion()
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
        TituloPantalla("Crear Nuevo Libro")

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
                    val libro = Libro(
                        id = 0,
                        nombre = nombre,
                        autor = autor,
                        editorial = editorial,
                        imagen = imagen,
                        sinopsis = sinopsis,
                        isbn = isbn,
                        calificacion = calificacion.toInt(),
                        generos = generos.filter { seleccionados.contains(it.id) }
                    )
                    viewModel.crearLibro(libro) { success ->
                        if (success) onGuardado()
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier.boton()
        ) {
            if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp))
            else Text("Guardar Libro")
        }
    }
}