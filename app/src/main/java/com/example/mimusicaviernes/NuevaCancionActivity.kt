package com.example.mimusicaviernes // Define el paquete principal de la aplicación

import android.os.Bundle // Importa Bundle para manejar el estado guardado de la actividad
import android.view.View // Importa View para recibir eventos de clic desde el layout XML
import android.widget.EditText // Importa EditText para acceder a los campos de título y artista
import android.widget.Spinner // Importa Spinner para leer el género musical seleccionado
import android.widget.Toast // Importa Toast para mostrar mensajes de confirmación o error
import androidx.activity.enableEdgeToEdge // Importa enableEdgeToEdge para diseño de borde a borde
import androidx.appcompat.app.AppCompatActivity // Importa AppCompatActivity como clase base de la actividad
import androidx.core.view.ViewCompat // Importa ViewCompat para ajustar márgenes de las barras del sistema
import androidx.core.view.WindowInsetsCompat // Importa WindowInsetsCompat para obtener las dimensiones de las barras del sistema
import com.google.firebase.auth.FirebaseAuth // Importa FirebaseAuth para obtener el UID del usuario actual
import com.google.firebase.firestore.FirebaseFirestore // Importa FirebaseFirestore para guardar la canción en la nube

class NuevaCancionActivity : AppCompatActivity() { // Declara la actividad para registrar manualmente una nueva canción
    override fun onCreate(savedInstanceState: Bundle?) { // Método ejecutado al crear la actividad
        super.onCreate(savedInstanceState) // Llama al método onCreate de la clase padre
        enableEdgeToEdge() // Habilita la visualización de borde a borde
        setContentView(R.layout.activity_nueva_cancion) // Asocia el layout activity_nueva_cancion a esta actividad
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets -> // Configura el ajuste de relleno según las barras del sistema
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()) // Obtiene los márgenes de las barras de estado y navegación
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom) // Aplica el padding a la vista raíz
            insets // Devuelve los insets procesados
        } // Cierra el listener de insets
    } // Cierra el método onCreate

    fun btnGuardarOnClick(view: View) // Método ejecutado al pulsar el botón guardar canción
    { // Abre el bloque de btnGuardarOnClick
        //region Varibles
        val edtTitulo = findViewById<EditText>(R.id.edtTituloNueva) // Obtiene la referencia al campo de texto del título
        val edtArtista = findViewById<EditText>(R.id.edtArtistaNueva) // Obtiene la referencia al campo de texto del artista
        val spnGenero = findViewById<Spinner>(R.id.spnGeneroNueva) // Obtiene la referencia al Spinner de géneros musicales

        val titulo = edtTitulo.text.toString().trim() // Lee el título ingresado y elimina espacios al inicio y al final
        val artista = edtArtista.text.toString().trim() // Lee el artista ingresado y elimina espacios sobrantes
        val genero = spnGenero.selectedItem.toString() // Obtiene el género seleccionado en el Spinner
        //endregion

        //region Validaciones
        if(titulo.isEmpty()) // Verifica si el título de la canción está vacío
        { // Abre el bloque condicional para título vacío
            edtTitulo.error="El título está vacio" // Muestra un mensaje de error en el campo título
            edtTitulo.requestFocus() // Enfoca el campo de título
            return // Detiene la ejecución si falta el título
        } // Cierra la validación de título

        if(artista.isEmpty()) // Verifica si el nombre del artista está vacío
        { // Abre el bloque condicional para artista vacío
            edtArtista.error="El artista está vacio" // Muestra un mensaje de error en el campo artista
            edtArtista.requestFocus() // Enfoca el campo de artista
            return // Detiene la ejecución si falta el artista
        } // Cierra la validación de artista
        //endregion
        val uid = FirebaseAuth.getInstance().currentUser!!.uid // Obtiene el UID del usuario autenticado en Firebase
        val cancion = hashMapOf( // Crea un mapa clave-valor con los datos de la nueva canción
            "titulo" to titulo, // Asigna el título al campo "titulo"
            "artista" to artista, // Asigna el artista al campo "artista"
            "genero" to genero, // Asigna el género al campo "genero"
            "veces" to 0 // Inicializa el contador de reproducciones en 0
        ) // Cierra la creación del mapa de la canción
        val db = FirebaseFirestore.getInstance() // Obtiene la instancia de FirebaseFirestore
        db.collection("usuarios").document(uid).collection("canciones") // Apunta a la subcolección "canciones" del usuario actual
            .add(cancion) // Agrega el mapa como un nuevo documento con ID automático en Firestore
            .addOnCompleteListener(this){entregado-> // Registra un listener para saber cuándo termina el guardado
                if(entregado.isSuccessful) // Verifica si el documento se guardó correctamente
                { // Abre el bloque de guardado exitoso
                    Toast.makeText(this, "cancion Guardada",Toast.LENGTH_LONG).show() // Muestra un mensaje confirmando que la canción se guardó
                    finish() // Cierra NuevaCancionActivity para volver a la lista
                }else // En caso de error al guardar en Firestore
                { // Abre el bloque else de error
                    Toast.makeText(this, "Error: ${entregado.exception?.message}",Toast.LENGTH_LONG).show() // Muestra el detalle del error ocurrido
                } // Cierra el bloque else
            } // Cierra el listener de guardado
    } // Cierra el método btnGuardarOnClick
    fun btnCancelarOnClick(view: View) {} // Método reservado para el clic del botón cancelar
} // Cierra la clase NuevaCancionActivity
