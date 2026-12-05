package com.example.mimusicaviernes // Define el paquete principal de la aplicación

import android.content.Intent // Importa Intent para abrir otras actividades
import android.os.Bundle // Importa Bundle para gestionar el estado de la actividad
import android.view.View // Importa View para manejar eventos de clic desde XML
import android.widget.EditText // Importa EditText para leer el texto de búsqueda
import android.widget.Spinner // Importa Spinner para obtener el criterio de búsqueda seleccionado
import android.widget.Toast // Importa Toast para mostrar mensajes cortos en pantalla
import androidx.activity.enableEdgeToEdge // Importa enableEdgeToEdge para diseño de borde a borde
import androidx.appcompat.app.AppCompatActivity // Importa AppCompatActivity como clase base de la actividad
import androidx.core.view.ViewCompat // Importa ViewCompat para configurar márgenes de barras del sistema
import androidx.core.view.WindowInsetsCompat // Importa WindowInsetsCompat para consultar los insets del sistema

class BuscarActivity : AppCompatActivity() { // Declara la actividad para buscar canciones
    override fun onCreate(savedInstanceState: Bundle?) { // Método ejecutado al crear la actividad
        super.onCreate(savedInstanceState) // Llama a la implementación padre de onCreate
        enableEdgeToEdge() // Habilita la visualización de borde a borde
        setContentView(R.layout.activity_buscar) // Asocia el diseño XML activity_buscar a la actividad
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets -> // Configura el ajuste de relleno según las barras del sistema
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()) // Obtiene los márgenes de las barras del sistema
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom) // Aplica el padding a la vista principal
            insets // Devuelve los insets procesados
        } // Cierra el listener de insets
    } // Cierra el método onCreate

    fun btnBuscarOnClick(view: View) { // Método ejecutado al pulsar el botón de buscar
        val edtBusqueda = findViewById<EditText>(R.id.edtBusquedaBuscar) // Obtiene la referencia al campo de texto de búsqueda
        val spnTipo = findViewById<Spinner>(R.id.spnTipoBusqueda) // Obtiene la referencia al selector de tipo de búsqueda
        val busqueda = edtBusqueda.text.toString().trim() // Lee el texto de búsqueda y elimina espacios sobrantes
        val tipo = spnTipo.selectedItem.toString() // Obtiene el texto del elemento seleccionado en el Spinner

        if (busqueda.isEmpty()) { // Verifica si el campo de búsqueda está vacío
            edtBusqueda.error = "Escribe qué quieres buscar" // Muestra un mensaje de error en el campo de búsqueda
            edtBusqueda.requestFocus() // Coloca el foco en el campo de búsqueda
            return // Detiene la ejecución si no hay texto para buscar
        } // Cierra la validación de búsqueda vacía

        Toast.makeText(this, "$tipo: $busqueda", Toast.LENGTH_SHORT).show() // Muestra un Toast con el tipo y término de búsqueda
    } // Cierra el método btnBuscarOnClick

    fun btnNuevaOnClick(view: View) // Método ejecutado al pulsar el botón para agregar una canción manualmente
    { // Abre el bloque de btnNuevaOnClick
        val intent = Intent(this, NuevaCancionActivity::class.java) // Crea un Intent para abrir NuevaCancionActivity
        startActivity(intent) // Inicia NuevaCancionActivity
        finish() // Cierra BuscarActivity para regresar directamente a la lista al guardar
    } // Cierra el método btnNuevaOnClick
} // Cierra la clase BuscarActivity
