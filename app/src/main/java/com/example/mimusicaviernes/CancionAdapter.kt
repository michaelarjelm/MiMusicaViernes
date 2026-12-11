package com.example.mimusicaviernes // Define el paquete principal de la aplicación
import android.content.Intent // Importa Intent para abrir la pantalla de detalle al tocar una fila
import android.view.LayoutInflater // Importa LayoutInflater para inflar el diseño XML de cada fila
import android.view.View // Importa View como clase base de los elementos visuales de la fila
import android.view.ViewGroup // Importa ViewGroup como contenedor padre de las vistas del RecyclerView
import android.widget.Button // Importa Button para manejar el botón "+1" de cada canción
import android.widget.TextView // Importa TextView para mostrar título, artista y reproducciones
import androidx.recyclerview.widget.RecyclerView // Importa RecyclerView para implementar el adaptador de la lista
import com.google.firebase.auth.FirebaseAuth // Importa FirebaseAuth para obtener el UID del usuario conectado
import com.google.firebase.firestore.FirebaseFirestore // Importa FirebaseFirestore para actualizar la canción en la nube

class CancionAdapter(private val canciones: List<Cancion>): // Declara el adaptador que recibe la lista de canciones a mostrar
RecyclerView.Adapter<CancionAdapter.FilaViewHolder>() // Extiende RecyclerView.Adapter usando FilaViewHolder como ViewHolder
{ // Abre el cuerpo de la clase CancionAdapter
    class FilaViewHolder(view: View): RecyclerView.ViewHolder(view) // Define el ViewHolder que mantiene las referencias de cada fila
    { // Abre el cuerpo de FilaViewHolder
        val txtTitulo: TextView = view.findViewById(R.id.txtTituloFilaItem) // Referencia al TextView del título en el ítem
        val txtArtista: TextView = view.findViewById(R.id.txtArtistaFilaItem) // Referencia al TextView del artista en el ítem
        val txtVeces: TextView = view.findViewById(R.id.txtVecesFilaItem) // Referencia al TextView del contador de reproducciones
        val btnMasUno: Button = view.findViewById(R.id.btnMasUnoFilaItem) // Referencia al botón para incrementar reproducciones
    } // Cierra la clase FilaViewHolder

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilaViewHolder { // Crea e infla una nueva vista de fila cuando el RecyclerView la necesita
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cancion, parent, false) // Infla el layout item_cancion sin adjuntarlo aún al contenedor padre
        return FilaViewHolder(view) // Devuelve un nuevo FilaViewHolder con la vista inflada
    } // Cierra el método onCreateViewHolder

    override fun getItemCount(): Int { // Indica al RecyclerView cuántos elementos tiene la lista
        return canciones.size // Retorna el tamaño total de la lista de canciones
    } // Cierra el método getItemCount

    override fun onBindViewHolder(holder: FilaViewHolder, position: Int) { // Vincula los datos de una canción con las vistas de la fila en la posición dada
       val cancion = canciones[position] // Obtiene el objeto Cancion correspondiente a la posición actual
        holder.txtTitulo.text =cancion.titulo // Muestra el título de la canción en el TextView
        holder.txtArtista.text= cancion.artista // Muestra el artista de la canción en el TextView
        holder.txtVeces.text = "Escuchada ${cancion.veces} veces" // Muestra la cantidad de veces escuchadas

        holder.btnMasUno.setOnClickListener{ // Configura el clic del botón "+1" en la fila
            cancion.veces = cancion.veces+1 // Incrementa en 1 el contador local de reproducciones
            holder.txtVeces.text = "Escuchada ${cancion.veces} veces" // Actualiza el texto mostrado con el nuevo conteo
            val uid = FirebaseAuth.getInstance().currentUser!!.uid // Obtiene el UID del usuario conectado
            val db = FirebaseFirestore.getInstance() // Obtiene la instancia de la base de datos Firestore
            db.collection("usuarios").document(uid).collection("canciones") // Entra a las canciones de ese usuario
                .document(cancion.id) // Elige el documento de esta canción por su ID
                .update("veces", cancion.veces) // Guarda en Firestore el nuevo valor de veces
        } // Cierra el listener del botón "+1"

        holder.itemView.setOnClickListener{ // Configura el clic sobre toda la fila de la canción
            val contexto = holder.itemView.context // Obtiene el contexto de la vista para iniciar la nueva actividad
            val intent = Intent(contexto, DetalleActivity::class.java) // Crea un Intent dirigido a DetalleActivity
            intent.putExtra("cancion", cancion.titulo) // Envía el título de la canción como extra
            intent.putExtra("artista", cancion.artista) // Envía el artista de la canción como extra
            intent.putExtra("genero", cancion.genero) // Envía el género musical como extra
            intent.putExtra("veces", cancion.veces) // Envía el número de reproducciones como extra
            intent.putExtra("id", cancion.id) // Envía el ID del documento para poder eliminarlo en el Detalle
            contexto.startActivity(intent) // Abre DetalleActivity con los datos de la canción
        } // Cierra el listener de clic de la fila
    } // Cierra el método onBindViewHolder
} // Cierra la clase CancionAdapter
