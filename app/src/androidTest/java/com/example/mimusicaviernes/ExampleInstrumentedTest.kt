package com.example.mimusicaviernes // Define el paquete principal de la aplicación

import androidx.test.platform.app.InstrumentationRegistry // Importa InstrumentationRegistry para acceder al contexto de prueba instrumentada
import androidx.test.ext.junit.runners.AndroidJUnit4 // Importa el runner AndroidJUnit4 para ejecutar pruebas en dispositivo o emulador

import org.junit.Test // Importa la anotación @Test para marcar métodos de prueba
import org.junit.runner.RunWith // Importa @RunWith para especificar el ejecutor de pruebas

import org.junit.Assert.* // Importa las aserciones de JUnit

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class) // Configura la clase para ejecutarse con el runner AndroidJUnit4
class ExampleInstrumentedTest { // Declara la clase de prueba instrumentada de Android
    @Test // Marca el siguiente método como un caso de prueba
    fun useAppContext() { // Define la prueba que valida el contexto de la aplicación bajo prueba
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext // Obtiene el contexto de la aplicación instalada en el entorno de prueba
        assertEquals("com.example.mimusicaviernes", appContext.packageName) // Verifica que el nombre del paquete coincida con el de la aplicación
    } // Cierra el método useAppContext
} // Cierra la clase ExampleInstrumentedTest
