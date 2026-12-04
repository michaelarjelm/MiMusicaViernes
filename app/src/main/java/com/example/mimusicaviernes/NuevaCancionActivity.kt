package com.example.mimusicaviernes

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class NuevaCancionActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_nueva_cancion)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun btnGuardarOnClick(view: View)
    {
        //region Varibles
        val edtTitulo = findViewById<EditText>(R.id.edtTituloNueva)
        val edtArtista = findViewById<EditText>(R.id.edtArtistaNueva)
        val spnGenero = findViewById<Spinner>(R.id.spnGeneroNueva)

        val titulo = edtTitulo.text.toString().trim()
        val artista = edtArtista.text.toString().trim()
        val genero = spnGenero.selectedItem.toString()
        //endregion

        //region Validaciones
        if(titulo.isEmpty())
        {
            edtTitulo.error="El título está vacio"
            edtTitulo.requestFocus()
            return
        }

        if(artista.isEmpty())
        {
            edtArtista.error="El artista está vacio"
            edtArtista.requestFocus()
            return
        }
        //endregion

    }
    fun btnCancelarOnClick(view: View) {}
}