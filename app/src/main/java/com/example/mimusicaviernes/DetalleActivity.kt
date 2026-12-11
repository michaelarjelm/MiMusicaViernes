package com.example.mimusicaviernes // Define el paquete principal de la aplicación

import android.os.Bundle // Importa Bundle para manejar el estado guardado de la actividad
import android.view.View // Importa View para recibir eventos de clic del diseño XML
import android.widget.TextView // Importa TextView para mostrar los datos de la canción en pantalla
import android.widget.Toast // Importa Toast para mostrar mensajes emergentes cortos
import androidx.activity.enableEdgeToEdge // Importa enableEdgeToEdge para habilitar el modo de borde a borde
import androidx.appcompat.app.AppCompatActivity // Importa AppCompatActivity como clase base de la actividad
import androidx.core.view.ViewCompat // Importa ViewCompat para gestionar los márgenes de las barras del sistema
import androidx.core.view.WindowInsetsCompat // Importa WindowInsetsCompat para leer los insets del sistema
import com.google.firebase.auth.FirebaseAuth // Importa FirebaseAuth para obtener el UID del usuario conectado
import com.google.firebase.firestore.FirebaseFirestore // Importa FirebaseFirestore para eliminar la canción en la nube

class DetalleActivity : AppCompatActivity() { // Declara la actividad que muestra el detalle de una canción
    override fun onCreate(savedInstanceState: Bundle?) { // Método ejecutado al crear la actividad
        super.onCreate(savedInstanceState) // Llama al método onCreate de la clase padre
        enableEdgeToEdge() // Habilita la visualización de borde a borde
        setContentView(R.layout.activity_detalle) // Carga el diseño XML activity_detalle
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets -> // Ajusta el relleno de la vista principal según las barras del sistema
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()) // Obtiene las dimensiones de las barras del sistema
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom) // Aplica el relleno a la vista raíz
            insets // Retorna los insets al sistema
        } // Cierra el listener de insets

        val cancion = intent.getStringExtra("cancion") // Recupera el título de la canción enviado en el Intent
        val artista = intent.getStringExtra("artista") // Recupera el nombre del artista enviado en el Intent
        val genero = intent.getStringExtra("genero") // Recupera el género musical enviado en el Intent
        val veces = intent.getIntExtra("veces", 0) // Recupera la cantidad de reproducciones o 0 por defecto

        val txtCancion = findViewById<TextView>(R.id.txtCancionDetalle) // Obtiene el TextView para mostrar el título
        val txtArtista= findViewById<TextView>(R.id.txtArtistaDetalle) // Obtiene el TextView para mostrar el artista
        val txtGenero = findViewById<TextView>(R.id.txtGeneroDetalle) // Obtiene el TextView para mostrar el género
        val txtVeces = findViewById<TextView>(R.id.txtVecesDetalle) // Obtiene el TextView para mostrar las veces escuchadas

        txtCancion.text =cancion // Asigna el título recibido al TextView correspondiente
        txtArtista.text = artista // Asigna el artista recibido al TextView correspondiente
        txtGenero.text = genero // Asigna el género recibido al TextView correspondiente
        txtVeces.text = "Escuchada $veces veces" // Muestra el texto formateado con el número de reproducciones
    } // Cierra el método onCreate

    fun btnEliminarOnClick(view: View) // Método ejecutado al pulsar el botón de eliminar canción
    { // Abre el bloque de btnEliminarOnClick
        val id = intent.getStringExtra("id")!! // Recupera el ID del documento enviado desde la lista
        val uid = FirebaseAuth.getInstance().currentUser!!.uid // Obtiene el UID del usuario conectado
        val db = FirebaseFirestore.getInstance() // Obtiene la instancia de la base de datos Firestore
        db.collection("usuarios").document(uid).collection("canciones") // Entra a las canciones de ese usuario
            .document(id) // Elige el documento de esta canción por su ID
            .delete() // Pide a Firestore eliminar el documento
            .addOnCompleteListener(this) { entregado -> // Espera la respuesta de Firestore
                if (entregado.isSuccessful) // Verifica si la eliminación resultó
                { // Abre el bloque de eliminación exitosa
                    Toast.makeText(this, "Canción eliminada con éxito", Toast.LENGTH_LONG).show() // Confirma la eliminación al usuario
                    finish() // Cierra DetalleActivity y vuelve a la lista, que se recarga en onResume
                } else // En caso de que la eliminación falle
                { // Abre el bloque de error
                    Toast.makeText(this, "No se pudo eliminar: ${entregado.exception?.message}", Toast.LENGTH_LONG).show() // Muestra el error y se queda en el Detalle
                } // Cierra el bloque de error
            } // Cierra el listener de Firestore
    } // Cierra el método btnEliminarOnClick

    fun btnVolverOnClick(view: View) // Método ejecutado al pulsar el botón volver
    { // Abre el bloque de btnVolverOnClick
        finish() // Cierra DetalleActivity y regresa a la lista
    } // Cierra el método btnVolverOnClick
} // Cierra la clase DetalleActivity
