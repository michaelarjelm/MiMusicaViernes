package com.example.mimusicaviernes // Define el paquete principal de la aplicación

data class Cancion( // Declara una clase de datos para representar una canción
    val id: String, // Identificador único del documento de la canción en Firestore
    val titulo: String, // Título de la canción
    val artista: String, // Nombre del artista o banda
    val genero: String, // Género musical de la canción
    var veces: Int // Contador mutable de veces que se ha escuchado la canción
) // Cierra la definición de la clase de datos Cancion
