package com.example.mimusicaviernes // Define el paquete principal de la aplicación

import android.os.Bundle // Importa Bundle para manejar el estado de la actividad
import android.view.View // Importa View para recibir eventos de clic desde el XML
import android.widget.EditText // Importa EditText para leer el estado de ánimo ingresado
import android.widget.TextView // Importa TextView para mostrar la respuesta generada
import androidx.activity.enableEdgeToEdge // Importa enableEdgeToEdge para diseño de borde a borde
import androidx.appcompat.app.AppCompatActivity // Importa AppCompatActivity como clase base de la actividad
import androidx.core.view.ViewCompat // Importa ViewCompat para configurar márgenes respecto a barras del sistema
import androidx.core.view.WindowInsetsCompat // Importa WindowInsetsCompat para consultar los insets del sistema
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class IAActivity : AppCompatActivity() { // Declara la actividad de recomendaciones musicales con IA
    override fun onCreate(savedInstanceState: Bundle?) { // Método ejecutado al crear la actividad
        super.onCreate(savedInstanceState) // Llama al método onCreate de la superclase
        enableEdgeToEdge() // Habilita la visualización de borde a borde
        setContentView(R.layout.activity_ia) // Carga el layout activity_ia en la pantalla
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets -> // Configura el ajuste de márgenes para las barras del sistema
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()) // Obtiene los márgenes de estado y navegación
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom) // Aplica el relleno a la vista raíz
            insets // Devuelve los insets al sistema
        } // Cierra el listener de insets
    } // Cierra el método onCreate

    fun btnVolverOnClick(view: View) // Método ejecutado al pulsar el botón volver
    { // Abre el bloque de btnVolverOnClick
        finish() // Cierra IAActivity y regresa a la pantalla anterior
    } // Cierra el método btnVolverOnClick

    fun btnGenerarOnClick(view: View) // Método ejecutado al pulsar el botón para generar playlist
    { // Abre el bloque de btnGenerarOnClick
        val edtAnimo = findViewById<EditText>(R.id.edtAnimoIA) // Obtiene la referencia al campo donde se describe el estado de ánimo
        val txtRespuesta = findViewById<TextView>(R.id.txtRespuestaIA) // Obtiene la referencia al TextView donde se muestra el resultado
        val animo = edtAnimo.text.toString().trim() // Lee el texto del estado de ánimo y elimina espacios sobrantes

        if(animo.isEmpty()) // Verifica si el campo de estado de ánimo está vacío
        { // Abre el bloque condicional para ánimo vacío
            edtAnimo.error = "Coméntanos como te sientes" // Muestra un mensaje de error en el campo de texto
            edtAnimo.requestFocus() // Coloca el foco del cursor en el campo
            return // Detiene la ejecución si no se ingresó texto
        } // Cierra la validación de ánimo vacío

        txtRespuesta.text = getString(R.string.ia_leyendo) // Muestra un mensaje indicando la búsqueda según el estado de ánimo
        leerCanciones(animo)
    }

     fun leerCanciones(animo: String)
     {
         val txtRespuesta = findViewById<TextView>(R.id.txtRespuestaIA)
         val uid = FirebaseAuth.getInstance().currentUser!!.uid
         val db = FirebaseFirestore.getInstance()
         db.collection("usuarios").document(uid).collection("canciones")
             .get()
             .addOnCompleteListener(this) {entregado->
                 if(entregado.isSuccessful)
                 {
                     var lista=""
                     for (documento in entregado.result)
                     {
                         val titulo = documento.getString("titulo")?:""
                         val artista = documento.getString("artista")?:""
                         val genero = documento.getString("genero")?:""
                         lista = lista + "- " + titulo + ", " + artista + " (" + genero + ")\n"

                     }
                     if(lista.isEmpty())
                     {
                         txtRespuesta.text = getString(R.string.ia_sin_canciones)
                     }else
                     {
                         pedirPlaylist(animo,lista)
                     }
                     
                 }else
                 {
                     txtRespuesta.text= getString(R.string.ia_error, entregado.exception?.message)
                 }
             }
     }

    fun pedirPlaylist(animo: String, lista: String) 
    {
        val txtRespuesta=findViewById<TextView>(R.id.txtRespuestaIA)
        txtRespuesta.text = getString(R.string.ia_pensando)
        val modelo = Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(getString(R.string.ia_modelo))
        val instruccion = getString(R.string.ia_instruccion,animo,lista)
        lifecycleScope.launch{
            try {
                val respuesta = modelo.generateContent(instruccion)
                txtRespuesta.text = respuesta.text
            }catch (e: Exception)
            {
                txtRespuesta.text=getString(R.string.ia_error,e.message)
            }

        }
        
    }
// Cierra el método btnGenerarOnClick
} // Cierra la clase IAActivity
