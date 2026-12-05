package com.example.mimusicaviernes // Define el paquete principal de la aplicación

import android.content.Intent // Importa Intent para navegar entre pantallas (Activities)
import android.os.Bundle // Importa Bundle para manejar el estado guardado de la actividad
import android.util.Patterns // Importa Patterns para validar formatos como correos electrónicos
import android.view.View // Importa View para recibir la vista que dispara eventos onClick
import android.widget.EditText // Importa EditText para acceder a los campos de texto editables
import android.widget.Toast // Importa Toast para mostrar mensajes emergentes cortos en pantalla
import androidx.activity.enableEdgeToEdge // Importa enableEdgeToEdge para habilitar el diseño de borde a borde
import androidx.appcompat.app.AppCompatActivity // Importa AppCompatActivity como clase base de la actividad
import androidx.core.view.ViewCompat // Importa ViewCompat para gestionar compatibilidad de vistas y márgenes del sistema
import androidx.core.view.WindowInsetsCompat // Importa WindowInsetsCompat para obtener los márgenes de las barras del sistema
import com.google.firebase.auth.FirebaseAuth // Importa FirebaseAuth para autenticar usuarios con Firebase

class MainActivity : AppCompatActivity() { // Declara la actividad principal de inicio de sesión
    override fun onCreate(savedInstanceState: Bundle?) { // Método del ciclo de vida ejecutado al crear la actividad
        super.onCreate(savedInstanceState) // Llama a la implementación base de onCreate
        enableEdgeToEdge() // Habilita que el contenido se extienda detrás de las barras del sistema
        setContentView(R.layout.activity_main) // Asocia el diseño XML activity_main a esta actividad
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets -> // Configura un listener para ajustar el relleno según las barras del sistema
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()) // Obtiene las dimensiones de la barra de estado y de navegación
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom) // Aplica el relleno equivalente a las barras del sistema
            insets // Devuelve los insets procesados al sistema
        } // Cierra el listener de WindowInsets
    } // Cierra el método onCreate

    fun IngresarOnClick(view: View) // Método ejecutado al pulsar el botón de ingresar
    { // Abre el bloque de IngresarOnClick
        //region Variables
        val edtCorreo = findViewById<EditText>(R.id.edtCorreoLogin) // Obtiene la referencia al campo de texto del correo
        val edtClave = findViewById<EditText>(R.id.edtClaveLogin) // Obtiene la referencia al campo de texto de la contraseña
        val correo = edtCorreo.text.toString() // Extrae el texto ingresado en el campo de correo
        val clave = edtClave.text.toString() // Extrae el texto ingresado en el campo de contraseña
        //endregion
        //region validaciones
        if(correo.isEmpty()) // Verifica si el campo de correo está vacío
        { // Abre el bloque condicional para correo vacío
            edtCorreo.error="Debes ingresar un correo" // Muestra un mensaje de error en el campo de correo
            edtCorreo.requestFocus() // Coloca el foco del cursor en el campo de correo
            return // Detiene la ejecución del método para corregir el error
        } // Cierra el condicional de correo vacío
        if(!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) // Verifica si el correo no cumple el formato estándar de email
        { // Abre el bloque condicional para correo inválido
            edtCorreo.error = "El correo no es válido" // Muestra un error indicando que el correo no tiene formato válido
            edtCorreo.requestFocus() // Coloca el foco en el campo de correo
            return // Detiene la ejecución del método
        } // Cierra el condicional de correo inválido
        if(clave.length<6) // Verifica si la contraseña tiene menos de 6 caracteres
        { // Abre el bloque condicional para clave corta
            edtClave.error = "La clave debe ser de mínimo 6 caracteres" // Muestra un error por longitud insuficiente en la clave
            edtClave.requestFocus() // Coloca el foco en el campo de contraseña
            return // Detiene la ejecución del método
        } // Cierra el condicional de clave corta
        //endregion
        val auth = FirebaseAuth.getInstance() // Obtiene la instancia compartida de FirebaseAuth
        auth.signInWithEmailAndPassword(correo,clave) // Inicia sesión en Firebase usando correo y contraseña
            .addOnCompleteListener(this) {entregado-> // Registra un listener para manejar el resultado del inicio de sesión
                if(entregado.isSuccessful) // Comprueba si la autenticación fue exitosa
                { // Abre el bloque de inicio de sesión exitoso
                    Toast.makeText(this,"Hola, $correo", Toast.LENGTH_LONG).show() // Muestra un saludo de bienvenida con el correo del usuario
                    val intent = Intent(this, ListaActivity::class.java) // Crea un Intent para abrir la pantalla ListaActivity
                    startActivity(intent) // Inicia la actividad ListaActivity
                    finish() // Cierra MainActivity para que no quede en el historial al volver
                }else{ // En caso de que la autenticación haya fallado
                    Toast.makeText(this, "Correo o contraseña incorrectos", Toast.LENGTH_LONG).show() // Muestra un mensaje indicando credenciales inválidas
                } // Cierra el bloque else
            } // Cierra el listener de autenticación
    } // Cierra el método IngresarOnClick

    fun txtRegistroOnclick(view: View) // Método ejecutado al pulsar el texto para ir al registro
    { // Abre el bloque de txtRegistroOnclick
        val intent = Intent(this, RegistroActivity::class.java) // Crea un Intent para abrir RegistroActivity
        startActivity(intent) // Inicia la actividad de registro
    } // Cierra el método txtRegistroOnclick
} // Cierra la clase MainActivity
