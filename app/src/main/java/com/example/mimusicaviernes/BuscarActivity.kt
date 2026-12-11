package com.example.mimusicaviernes // Define el paquete principal de la aplicación

import android.content.Intent // Importa Intent para abrir otras actividades
import android.os.Bundle // Importa Bundle para gestionar el estado de la actividad
import android.view.View // Importa View para manejar eventos de clic desde XML
import android.widget.EditText // Importa EditText para leer el texto de búsqueda
import android.widget.Spinner // Importa Spinner para obtener el criterio de búsqueda seleccionado
import android.widget.TextView // Importa TextView para mostrar cuántos resultados llegaron
import android.widget.Toast // Importa Toast para mostrar mensajes cortos en pantalla
import androidx.activity.enableEdgeToEdge // Importa enableEdgeToEdge para diseño de borde a borde
import androidx.appcompat.app.AppCompatActivity // Importa AppCompatActivity como clase base de la actividad
import androidx.core.view.ViewCompat // Importa ViewCompat para configurar márgenes de barras del sistema
import androidx.core.view.WindowInsetsCompat // Importa WindowInsetsCompat para consultar los insets del sistema
import androidx.recyclerview.widget.LinearLayoutManager // Importa LinearLayoutManager para mostrar los resultados en vertical
import androidx.recyclerview.widget.RecyclerView // Importa RecyclerView para listar los resultados de iTunes
import org.json.JSONObject // Importa JSONObject para leer la respuesta de iTunes
import java.net.URL // Importa URL para descargar la respuesta de iTunes
import java.net.URLEncoder // Importa URLEncoder para escribir el término de búsqueda dentro de la dirección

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

        val rvResultados = findViewById<RecyclerView>(R.id.rvResultadosBuscar) // Obtiene el RecyclerView de resultados
        rvResultados.layoutManager = LinearLayoutManager(this) // Asigna un LinearLayoutManager vertical al RecyclerView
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

        val atributo = if (tipo == "Por artista") "artistTerm" else "songTerm" // Elige si iTunes busca por artista o por canción
        val termino = URLEncoder.encode(busqueda, "UTF-8") // Codifica el texto para que los espacios y tildes viajen bien
        val direccion = getString(R.string.itunes_busqueda, termino, atributo) // Arma la dirección con los huecos de strings.xml

        Thread { // Abre un hilo aparte: internet no se usa en el hilo de la pantalla
            try { // Intenta la consulta, que puede fallar sin conexión
                val texto = URL(direccion).readText() // Descarga la respuesta de iTunes como texto
                val resultados = leerResultados(texto) // Convierte el texto JSON en una lista de Resultado
                runOnUiThread { // Vuelve al hilo de la pantalla para tocar las vistas
                    mostrarResultados(resultados) // Muestra los resultados en el RecyclerView
                } // Cierra runOnUiThread
            } catch (e: Exception) { // Si algo falla en la consulta
                runOnUiThread { // Vuelve al hilo de la pantalla para mostrar el error
                    Toast.makeText(this, "No se pudo buscar: ${e.message}", Toast.LENGTH_LONG).show() // Informa el error al usuario
                } // Cierra runOnUiThread
            } // Cierra el bloque catch
        }.start() // Inicia el hilo
    } // Cierra el método btnBuscarOnClick

    fun btnNuevaOnClick(view: View) // Método ejecutado al pulsar el botón para agregar una canción manualmente
    { // Abre el bloque de btnNuevaOnClick
        val intent = Intent(this, NuevaCancionActivity::class.java) // Crea un Intent para abrir NuevaCancionActivity
        startActivity(intent) // Inicia NuevaCancionActivity
        finish() // Cierra BuscarActivity para regresar directamente a la lista al guardar
    } // Cierra el método btnNuevaOnClick

    fun leerResultados(texto: String): List<Resultado> // Convierte la respuesta JSON de iTunes en una lista de Resultado
    { // Abre el bloque de leerResultados
        val resultados = mutableListOf<Resultado>() // Crea una lista vacía para los resultados
        val json = JSONObject(texto) // Lee el texto como objeto JSON
        val lista = json.getJSONArray("results") // Obtiene el arreglo results con las canciones

        for (i in 0 until lista.length()) // Recorre cada canción del arreglo
        { // Abre el ciclo for
            val item = lista.getJSONObject(i) // Obtiene la canción en la posición i
            val resultado = Resultado( // Construye un Resultado con los datos de la canción
                item.getLong("trackId"), // ID de la canción en iTunes
                item.getString("trackName"), // Título de la canción
                item.getString("artistName"), // Nombre del artista
                item.optString("primaryGenreName", "") // Género, o vacío si no viene
            ) // Cierra la construcción del Resultado
            resultados.add(resultado) // Agrega el resultado a la lista
        } // Cierra el ciclo for
        return resultados // Devuelve la lista de resultados
    } // Cierra el método leerResultados

    fun mostrarResultados(resultados: List<Resultado>) // Muestra los resultados en pantalla
    { // Abre el bloque de mostrarResultados
        val txtResultados = findViewById<TextView>(R.id.txtResultadosBuscar) // Obtiene el TextView del título de resultados
        val rvResultados = findViewById<RecyclerView>(R.id.rvResultadosBuscar) // Obtiene el RecyclerView de resultados

        txtResultados.text = "Resultados (${resultados.size})" // Muestra cuántos resultados llegaron
        rvResultados.adapter = ResultadoAdapter(resultados) // Asigna el adaptador con los resultados

        if (resultados.isEmpty()) // Verifica si iTunes no encontró nada
        { // Abre el bloque sin resultados
            Toast.makeText(this, "No hay canciones con ese nombre", Toast.LENGTH_SHORT).show() // Avisa que no hubo resultados
        } // Cierra el bloque sin resultados
    } // Cierra el método mostrarResultados
} // Cierra la clase BuscarActivity
