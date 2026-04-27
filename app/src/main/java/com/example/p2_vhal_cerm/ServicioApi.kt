package com.example.p2_vhal_cerm

import retrofit2.Response
import retrofit2.http.*

interface ServicioApi {

    @GET("libros")
    suspend fun obtenerLibros(): List<Libro>

    @GET("libros/{id}")
    suspend fun obtenerLibroPorId(@Path("id") id: Int): Libro

    @POST("libros")
    suspend fun crearLibro(@Body libro: Libro): Libro

    @PUT("libros/{id}")
    suspend fun actualizarLibro(@Path("id") id: Int, @Body libro: Libro): Libro

    @DELETE("libros/{id}")
    suspend fun eliminarLibro(@Path("id") id: Int): Response<Void>

    // 🔥 GENEROS
    @GET("generos")
    suspend fun obtenerGeneros(): List<Genero>

    @POST("generos")
    suspend fun crearGenero(@Body genero: Genero): Genero

    @DELETE("generos/{id}")
    suspend fun eliminarGenero(@Path("id") id: Int): Response<Void>
}