package com.example.mimusicaviernes // Define el paquete principal de la aplicación

import android.view.LayoutInflater // Importa LayoutInflater para inflar el diseño XML de cada fila
import android.view.View // Importa View como clase base de los elementos visuales de la fila
import android.view.ViewGroup // Importa ViewGroup como contenedor padre de las vistas del RecyclerView
import android.widget.Button // Importa Button para el botón "+" que guarda la canción
import android.widget.TextView // Importa TextView para mostrar título y artista
import android.widget.Toast // Importa Toast para confirmar o informar errores al guardar
import androidx.recyclerview.widget.RecyclerView // Importa RecyclerView para implementar el adaptador de la lista
import com.google.firebase.auth.FirebaseAuth // Importa FirebaseAuth para obtener el UID del usuario conectado
import com.google.firebase.firestore.FirebaseFirestore // Importa FirebaseFirestore para guardar la canción en la nube
import com.google.firebase.firestore.SetOptions // Importa SetOptions para no borrar las veces de una canción ya guardada

class ResultadoAdapter(private val resultados: List<Resultado>) : // Declara el adaptador que recibe los resultados de iTunes
    RecyclerView.Adapter<ResultadoAdapter.FilaViewHolder>() // Extiende RecyclerView.Adapter usando FilaViewHolder como ViewHolder
{ // Abre el cuerpo de la clase ResultadoAdapter
    class FilaViewHolder(view: View) : RecyclerView.ViewHolder(view) // Define el ViewHolder que mantiene las referencias de cada fila
    { // Abre el cuerpo de FilaViewHolder
        val txtTitulo: TextView = view.findViewById(R.id.txtTituloResultadoItem) // Referencia al TextView del título
        val txtArtista: TextView = view.findViewById(R.id.txtArtistaResultadoItem) // Referencia al TextView de artista y género
        val btnGuardar: Button = view.findViewById(R.id.btnGuardarResultadoItem) // Referencia al botón que guarda la canción
    } // Cierra la clase FilaViewHolder

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilaViewHolder { // Crea e infla una nueva vista de fila
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_resultado, parent, false) // Infla el layout item_resultado
        return FilaViewHolder(view) // Devuelve un nuevo FilaViewHolder con la vista inflada
    } // Cierra el método onCreateViewHolder

    override fun getItemCount(): Int { // Indica al RecyclerView cuántos resultados hay
        return resultados.size // Retorna el tamaño de la lista de resultados
    } // Cierra el método getItemCount

    override fun onBindViewHolder(holder: FilaViewHolder, position: Int) { // Vincula un resultado con las vistas de su fila
        val resultado = resultados[position] // Obtiene el resultado correspondiente a la posición actual
        holder.txtTitulo.text = resultado.titulo // Muestra el título de la canción
        holder.txtArtista.text = "${resultado.artista} · ${resultado.genero}" // Muestra artista y género separados por un punto

        holder.btnGuardar.setOnClickListener { // Configura el clic del botón "+" de la fila
            val contexto = holder.itemView.context // Obtiene el contexto para mostrar los Toast
            val uid = FirebaseAuth.getInstance().currentUser!!.uid // Obtiene el UID del usuario conectado
            val datos = hashMapOf( // Arma los campos que se guardan en Firestore, sin el campo veces
                "titulo" to resultado.titulo, // Campo titulo
                "artista" to resultado.artista, // Campo artista
                "genero" to resultado.genero // Campo genero
            ) // Cierra el mapa de datos
            val db = FirebaseFirestore.getInstance() // Obtiene la instancia de la base de datos Firestore
            db.collection("usuarios").document(uid).collection("canciones") // Entra a las canciones de ese usuario
                .document(resultado.trackId.toString()) // Usa el trackId como ID: la misma canción no se duplica
                .set(datos, SetOptions.merge()) // Guarda o actualiza sin borrar las veces que ya tenía
                .addOnCompleteListener { entregado -> // Espera la respuesta de Firestore
                    if (entregado.isSuccessful) // Verifica si el guardado resultó
                    { // Abre el bloque de guardado exitoso
                        Toast.makeText(contexto, "Guardada: ${resultado.titulo}", Toast.LENGTH_SHORT).show() // Confirma la canción guardada
                    } else // En caso de que el guardado falle
                    { // Abre el bloque de error
                        Toast.makeText(contexto, "No se pudo guardar: ${entregado.exception?.message}", Toast.LENGTH_LONG).show() // Muestra el error
                    } // Cierra el bloque de error
                } // Cierra el listener de Firestore
        } // Cierra el listener del botón "+"
    } // Cierra el método onBindViewHolder
} // Cierra la clase ResultadoAdapter
