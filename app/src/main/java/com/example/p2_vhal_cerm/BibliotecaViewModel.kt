package com.example.p2_vhal_cerm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class EstadoLibros {
    object Cargando : EstadoLibros()
    data class Exito(val libros: List<Libro>) : EstadoLibros()
    data class Error(val mensaje: String) : EstadoLibros()
}

sealed class EstadoDetalleLibro {
    object Cargando : EstadoDetalleLibro()
    data class Exito(val libro: Libro) : EstadoDetalleLibro()
    data class Error(val mensaje: String) : EstadoDetalleLibro()
}

sealed class EstadoOperacion {
    object Cargando : EstadoOperacion()
    data class Exito(val mensaje: String) : EstadoOperacion()
    data class Error(val mensaje: String) : EstadoOperacion()
    object Inicial : EstadoOperacion()
}

sealed class EstadoGeneros {
    object Cargando : EstadoGeneros()
    data class Exito(val generos: List<Genero>) : EstadoGeneros()
    data class Error(val mensaje: String) : EstadoGeneros()
}

class BibliotecaViewModel : ViewModel() {

    private val _estado = MutableStateFlow<EstadoLibros>(EstadoLibros.Cargando)
    val estado: StateFlow<EstadoLibros> = _estado

    private val _estadoDetalle = MutableStateFlow<EstadoDetalleLibro>(EstadoDetalleLibro.Cargando)
    val estadoDetalle: StateFlow<EstadoDetalleLibro> = _estadoDetalle

    private val _estadoGeneros = MutableStateFlow<EstadoGeneros>(EstadoGeneros.Cargando)
    val estadoGeneros: StateFlow<EstadoGeneros> = _estadoGeneros

    private val _estadoOperacion = MutableStateFlow<EstadoOperacion>(EstadoOperacion.Inicial)
    val estadoOperacion: StateFlow<EstadoOperacion> = _estadoOperacion

    fun cargarLibros() {
        viewModelScope.launch {
            _estado.value = EstadoLibros.Cargando
            try {
                val libros = RetrofitCliente.api.obtenerLibros()
                _estado.value = EstadoLibros.Exito(libros)
            } catch (e: Exception) {
                _estado.value = EstadoLibros.Error("Error al cargar libros: ${e.message}")
            }
        }
    }

    fun cargarDetalleLibro(id: Int) {
        viewModelScope.launch {
            _estadoDetalle.value = EstadoDetalleLibro.Cargando
            try {
                val libro = RetrofitCliente.api.obtenerLibroPorId(id)
                _estadoDetalle.value = EstadoDetalleLibro.Exito(libro)
            } catch (e: Exception) {
                _estadoDetalle.value = EstadoDetalleLibro.Error("Error al cargar detalle: ${e.message}")
            }
        }
    }

    fun cargarGeneros() {
        viewModelScope.launch {
            _estadoGeneros.value = EstadoGeneros.Cargando
            try {
                val generos = RetrofitCliente.api.obtenerGeneros()
                _estadoGeneros.value = EstadoGeneros.Exito(generos)
            } catch (e: Exception) {
                _estadoGeneros.value = EstadoGeneros.Error("Error al cargar géneros: ${e.message}")
            }
        }
    }

    fun crearLibro(libro: Libro, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _estadoOperacion.value = EstadoOperacion.Cargando
            try {
                // 🔥 LOG para ver qué estás enviando
                android.util.Log.d("API_DEBUG", "Enviando libro: ${libro.nombre}")
                android.util.Log.d("API_DEBUG", "Géneros: ${libro.generos}")
                android.util.Log.d("API_DEBUG", "IDs de géneros: ${libro.generos.map { it.id }}")

                RetrofitCliente.api.crearLibro(libro)
            } catch (e: Exception) {
                _estadoOperacion.value = EstadoOperacion.Error("Error al crear: ${e.message}")
                onResult(false)
            }
        }
    }

    fun actualizarLibro(id: Int, libro: Libro, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _estadoOperacion.value = EstadoOperacion.Cargando
            try {
                RetrofitCliente.api.actualizarLibro(id, libro)
                _estadoOperacion.value = EstadoOperacion.Exito("Libro actualizado correctamente")
                cargarLibros()
                onResult(true)
            } catch (e: Exception) {
                _estadoOperacion.value = EstadoOperacion.Error("Error al actualizar: ${e.message}")
                onResult(false)
            }
        }
    }

    fun eliminarLibro(id: Int, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _estadoOperacion.value = EstadoOperacion.Cargando
            try {
                val response = RetrofitCliente.api.eliminarLibro(id)
                if (response.isSuccessful) {
                    _estadoOperacion.value = EstadoOperacion.Exito("Libro eliminado")
                    cargarLibros()
                    onResult(true)
                } else {
                    _estadoOperacion.value = EstadoOperacion.Error("Error al eliminar: ${response.code()}")
                    onResult(false)
                }
            } catch (e: Exception) {
                _estadoOperacion.value = EstadoOperacion.Error("Error al eliminar: ${e.message}")
                onResult(false)
            }
        }
    }

    fun crearGenero(nombre: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                RetrofitCliente.api.crearGenero(Genero(0, nombre))
                cargarGeneros()
                onSuccess()
            } catch (e: Exception) {
                cargarGeneros()
            }
        }
    }

    fun eliminarGenero(id: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                RetrofitCliente.api.eliminarGenero(id)
                cargarGeneros()
                onSuccess()
            } catch (e: Exception) {
                cargarGeneros()
            }
        }
    }

    fun resetearEstadoOperacion() {
        _estadoOperacion.value = EstadoOperacion.Inicial
    }
}