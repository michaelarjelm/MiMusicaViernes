package com.example.mimusicaviernes // Define el paquete principal de la aplicación

import android.content.Intent // Importa Intent para navegar a otras actividades
import android.os.Bundle // Importa Bundle para gestionar el estado de la actividad
import android.view.View // Importa View para manejar eventos de clic desde el layout
import android.widget.Toast // Importa Toast para mostrar mensajes emergentes al usuario
import androidx.activity.enableEdgeToEdge // Importa enableEdgeToEdge para diseño de pantalla completa con barras transparentes
import androidx.appcompat.app.AppCompatActivity // Importa AppCompatActivity como clase base de la actividad
import androidx.core.view.ViewCompat // Importa ViewCompat para configurar márgenes del sistema
import androidx.core.view.WindowInsetsCompat // Importa WindowInsetsCompat para obtener las dimensiones de las barras del sistema
import androidx.recyclerview.widget.LinearLayoutManager // Importa LinearLayoutManager para mostrar la lista en formato vertical
import androidx.recyclerview.widget.RecyclerView // Importa RecyclerView para listar las canciones del usuario
import com.google.firebase.auth.FirebaseAuth // Importa FirebaseAuth para obtener el usuario autenticado
import com.google.firebase.firestore.FirebaseFirestore // Importa FirebaseFirestore para consultar la base de datos en la nube

class ListaActivity : AppCompatActivity() { // Declara la actividad que muestra la lista de canciones del usuario
    override fun onCreate(savedInstanceState: Bundle?) { // Método ejecutado al crear la actividad
        super.onCreate(savedInstanceState) // Llama al método onCreate de la clase padre
        enableEdgeToEdge() // Habilita la visualización de borde a borde
        setContentView(R.layout.activity_lista) // Establece el layout activity_lista como interfaz de la actividad
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets -> // Configura el ajuste de márgenes para las barras del sistema
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()) // Obtiene los espacios ocupados por las barras del sistema
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom) // Aplica padding a la vista raíz
            insets // Devuelve los insets al sistema
        } // Cierra el listener de insets

        val rvCanciones = findViewById<RecyclerView>(R.id.rvCancionesLista) // Obtiene la referencia al RecyclerView de canciones
        rvCanciones.layoutManager= LinearLayoutManager(this) // Asigna un LinearLayoutManager vertical al RecyclerView
    } // Cierra el método onCreate

    override fun onResume() { // Método del ciclo de vida llamado cada vez que la actividad vuelve a primer plano
        super.onResume() // Llama a la implementación base de onResume
        cargarCanciones() // Recarga la lista de canciones desde Firestore para reflejar cambios recientes
    } // Cierra el método onResume

    private fun cargarCanciones() { // Método privado que consulta y carga las canciones del usuario desde Firestore
        val uid= FirebaseAuth.getInstance().currentUser!!.uid // Obtiene el UID del usuario actualmente autenticado
        val db= FirebaseFirestore.getInstance() // Obtiene la instancia de la base de datos Firestore
        db.collection("usuarios").document(uid) // Accede al documento del usuario actual dentro de la colección "usuarios"
            .collection("canciones") // Accede a la subcolección "canciones" de ese usuario
            .orderBy("titulo") // Ordena los documentos alfabéticamente por el campo "titulo"
            .get() // Ejecuta la consulta asíncrona para obtener los documentos
            .addOnCompleteListener (this) { entregado-> // Registra un listener para procesar el resultado de la consulta
                if(entregado.isSuccessful) // Verifica si la lectura en Firestore fue exitosa
                { // Abre el bloque de consulta exitosa
                    val canciones = mutableListOf<Cancion>() // Crea una lista mutable vacía para almacenar las canciones
                    for (respuesta in entregado.result) // Recorre cada documento devuelto en el resultado
                    { // Abre el ciclo for sobre los documentos
                        val cancion = Cancion( // Construye un objeto Cancion con los datos del documento
                            respuesta.id, // Asigna el ID del documento de Firestore
                            respuesta.getString("titulo")?:"", // Obtiene el título o cadena vacía si es nulo
                            respuesta.getString("artista")?:"", // Obtiene el artista o cadena vacía si es nulo
                            respuesta.getString("genero")?:"", // Obtiene el género o cadena vacía si es nulo
                            (respuesta.getLong("veces")?:0L).toInt() // Obtiene las reproducciones como entero o 0 por defecto
                        ) // Cierra la construcción del objeto Cancion
                        canciones.add(cancion) // Agrega la canción construida a la lista mutable
                    } // Cierra el ciclo for
                    val rvCanciones= findViewById<RecyclerView>(R.id.rvCancionesLista) // Obtiene la referencia al RecyclerView
                    rvCanciones.adapter= CancionAdapter(canciones) // Asigna el adaptador con la lista de canciones al RecyclerView
                }else // En caso de que la consulta a Firestore falle
                { // Abre el bloque else de error
                    Toast.makeText(this, "No se pudo leer: ${entregado.exception?.message}", Toast.LENGTH_LONG).show() // Muestra el error al usuario mediante un Toast
                } // Cierra el bloque else
            } // Cierra el listener de Firestore
    } // Cierra el método cargarCanciones

    fun btnAgregarOnclick(view: View) // Método ejecutado al pulsar el botón para agregar o buscar canción
    { // Abre el bloque de btnAgregarOnclick
        val intent = Intent(this, BuscarActivity::class.java) // Crea un Intent para abrir BuscarActivity
        startActivity(intent) // Inicia BuscarActivity
    } // Cierra el método btnAgregarOnclick

    fun btnIAOnClick(view: View) // Método ejecutado al pulsar el botón de recomendaciones con IA
    { // Abre el bloque de btnIAOnClick
        val intent = Intent(this, IAActivity::class.java) // Crea un Intent para abrir IAActivity
        startActivity(intent) // Inicia IAActivity
    } // Cierra el método btnIAOnClick

    fun btnSalirOnClick(view: View) // Método ejecutado al pulsar el botón de salir
    { // Abre el bloque de btnSalirOnClick
        finish() // Cierra ListaActivity
    } // Cierra el método btnSalirOnClick
} // Cierra la clase ListaActivity
