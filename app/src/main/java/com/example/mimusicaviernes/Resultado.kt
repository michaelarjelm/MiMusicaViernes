package com.example.mimusicaviernes // Define el paquete principal de la aplicación

data class Resultado( // Declara una clase de datos para una canción encontrada en iTunes
    val trackId: Long, // Identificador de la canción en iTunes, se usa como ID del documento en Firestore
    val titulo: String, // Título de la canción
    val artista: String, // Nombre del artista o banda
    val genero: String // Género musical de la canción
) // Cierra la definición de la clase de datos Resultado
