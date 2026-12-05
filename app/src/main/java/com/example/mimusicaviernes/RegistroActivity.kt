package com.example.mimusicaviernes // Define el paquete principal de la aplicación

import android.os.Bundle // Importa Bundle para manejar el estado de la actividad
import android.util.Patterns // Importa Patterns para validar el formato del correo electrónico
import android.view.View // Importa View para recibir eventos de clic desde el layout XML
import android.widget.CheckBox // Importa CheckBox para comprobar la aceptación de términos
import android.widget.EditText // Importa EditText para leer los campos de entrada del formulario
import android.widget.RadioButton // Importa RadioButton para leer la opción seleccionada del género musical
import android.widget.RadioGroup // Importa RadioGroup para obtener el botón de radio marcado
import android.widget.Toast // Importa Toast para mostrar mensajes breves en pantalla
import androidx.activity.enableEdgeToEdge // Importa enableEdgeToEdge para mostrar contenido de borde a borde
import androidx.appcompat.app.AppCompatActivity // Importa AppCompatActivity como clase base de la actividad
import androidx.core.view.ViewCompat // Importa ViewCompat para aplicar márgenes compatibles con barras del sistema
import androidx.core.view.WindowInsetsCompat // Importa WindowInsetsCompat para consultar los insets del sistema
import com.google.firebase.auth.FirebaseAuth // Importa FirebaseAuth para registrar cuentas en Firebase
import com.google.firebase.auth.FirebaseAuthUserCollisionException // Importa la excepción para detectar correos ya registrados

class RegistroActivity : AppCompatActivity() { // Declara la actividad de registro de nuevos usuarios
    override fun onCreate(savedInstanceState: Bundle?) { // Método ejecutado al crear la actividad
        super.onCreate(savedInstanceState) // Llama al método onCreate de la superclase
        enableEdgeToEdge() // Habilita el modo visual de borde a borde
        setContentView(R.layout.activity_registro) // Carga el layout activity_registro en pantalla
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets -> // Escucha cambios en los márgenes de las barras del sistema
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()) // Obtiene los márgenes de barras de estado y navegación
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom) // Ajusta el padding de la vista principal
            insets // Retorna los insets consumidos
        } // Cierra el listener de insets
    } // Cierra el método onCreate

    fun txtIrLoginOnClick(view: View) // Método ejecutado al pulsar el texto para volver al login
    { // Abre el bloque de txtIrLoginOnClick
        finish() // Cierra RegistroActivity y regresa a la pantalla anterior
    } // Cierra el método txtIrLoginOnClick

    fun btnCrearCuentaOnClick(view: View) // Método ejecutado al pulsar el botón para crear la cuenta
    { // Abre el bloque de btnCrearCuentaOnClick
        //region Variables
        val edtNombre = findViewById<EditText>(R.id.edtNombreRegistro) // Obtiene la referencia al campo de nombre
        val edtCorreo = findViewById<EditText>(R.id.edtCorreoRegistro) // Obtiene la referencia al campo de correo
        val edtClave = findViewById<EditText>(R.id.edtClaveRegistro) // Obtiene la referencia al campo de contraseña
        val edtRepetirClave = findViewById<EditText>(R.id.edtRepetirClaveRegistro) // Obtiene la referencia al campo de repetir contraseña
        val rgGenero = findViewById<RadioGroup>(R.id.rgGeneroRegistro) // Obtiene la referencia al grupo de botones de género
        val chkTerminos = findViewById<CheckBox>(R.id.chkTerminosRegistro) // Obtiene la referencia a la casilla de términos y condiciones
        val rbElegido = findViewById<RadioButton>(rgGenero.checkedRadioButtonId) // Obtiene el RadioButton seleccionado dentro del RadioGroup

        val nombre = edtNombre.text.toString().trim() // Lee el nombre y elimina espacios al inicio y al final
        val correo = edtCorreo.text.toString().trim() // Lee el correo y elimina espacios sobrantes
        val clave = edtClave.text.toString() // Lee la contraseña ingresada
        val repetirClave = edtRepetirClave.text.toString() // Lee la confirmación de la contraseña
        val genero = rbElegido.text.toString() // Obtiene el texto del género musical elegido
        //endregion

        //region validadores
        if (nombre.isEmpty()) { // Verifica si el nombre está vacío
            edtNombre.error = "Escribe tu nombre" // Muestra un error en el campo de nombre
            edtNombre.requestFocus() // Enfoca el campo de nombre
            return // Detiene el flujo si falta el nombre
        } // Cierra la validación de nombre
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) { // Verifica si el formato del correo es inválido
            edtCorreo.error = "El correo no es válido" // Muestra un error en el campo de correo
            edtCorreo.requestFocus() // Enfoca el campo de correo
            return // Detiene el flujo si el correo no es válido
        } // Cierra la validación de correo
        if (clave.length < 6) { // Verifica si la contraseña tiene menos de 6 caracteres
            edtClave.error = "Mínimo 6 caracteres" // Muestra un error en el campo de contraseña
            edtClave.requestFocus() // Enfoca el campo de contraseña
            return // Detiene el flujo si la contraseña es muy corta
        } // Cierra la validación de longitud de contraseña

        if(clave!=repetirClave) // Verifica si la contraseña y su repetición son distintas
        { // Abre el bloque condicional de contraseñas diferentes
            edtRepetirClave.error="Las contraseñas no coinciden" // Muestra error en el campo de repetir contraseña
            edtRepetirClave.requestFocus() // Enfoca el campo de repetir contraseña
            return // Detiene el flujo si no coinciden
        } // Cierra la validación de coincidencia de contraseñas
        if(!chkTerminos.isChecked) // Verifica si no se marcaron los términos y condiciones
        { // Abre el bloque condicional de términos no aceptados
            Toast.makeText(this, "Debes aceptar los términos y condiciones", Toast.LENGTH_LONG).show() // Solicita aceptar los términos mediante un Toast
            return // Detiene el flujo si no aceptó los términos
        } // Cierra la validación de términos
        //endregion

        val auth = FirebaseAuth.getInstance() // Obtiene la instancia de FirebaseAuth
        auth.createUserWithEmailAndPassword(correo, clave) // Crea un nuevo usuario en Firebase con correo y contraseña
            .addOnCompleteListener(this) { entregado-> // Escucha la finalización de la creación de cuenta
                if(entregado.isSuccessful) // Comprueba si la cuenta se creó correctamente
                { // Abre el bloque de registro exitoso
                    Toast.makeText(this, "Cuenta creada $nombre. Te gusta $genero", Toast.LENGTH_LONG).show() // Muestra confirmación con el nombre y género elegido
                    auth.signOut() // Cierra la sesión automática para que el usuario inicie sesión manualmente
                    finish() // Cierra RegistroActivity y regresa al login
                }else if(entregado.exception is FirebaseAuthUserCollisionException) // Comprueba si el correo ya estaba registrado
                { // Abre el bloque de correo duplicado
                    edtCorreo.error="Este correo ya tiene una cuenta asociada" // Muestra error en el campo de correo
                    edtCorreo.requestFocus() // Enfoca el campo de correo
                }else // En cualquier otro caso de error
                { // Abre el bloque else de error general
                    Toast.makeText(this, "No se puedo crer la cuenta: ${entregado.exception?.message} ", Toast.LENGTH_LONG).show() // Muestra el mensaje de error devuelto por Firebase
                } // Cierra el bloque else
            } // Cierra el listener de creación de cuenta
    } // Cierra el método btnCrearCuentaOnClick
} // Cierra la clase RegistroActivity
