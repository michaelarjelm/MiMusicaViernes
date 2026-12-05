package com.example.mimusicaviernes // Define el paquete principal de la aplicación

import org.junit.Test // Importa la anotación @Test de JUnit para definir pruebas unitarias

import org.junit.Assert.* // Importa los métodos de aserción de JUnit (como assertEquals)

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest { // Declara la clase de pruebas unitarias locales
    @Test // Marca el siguiente método como un caso de prueba ejecutable
    fun addition_isCorrect() { // Define la prueba que verifica una suma básica
        assertEquals(4, 2 + 2) // Comprueba que el resultado de 2 + 2 sea igual a 4
    } // Cierra el método addition_isCorrect
} // Cierra la clase ExampleUnitTest
