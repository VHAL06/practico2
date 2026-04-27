package com.example.p2_vhal_cerm

data class Libro(
    val id: Int,
    val nombre: String,
    val autor: String,
    val editorial: String,
    val imagen: String,
    val sinopsis: String,
    val isbn: String,
    val calificacion: Int,
    val generos: List<Genero> = emptyList()
)