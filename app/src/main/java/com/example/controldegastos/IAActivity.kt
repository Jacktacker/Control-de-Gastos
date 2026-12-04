package com.example.controldegastos

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class IAActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_iaactivity)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun btnVolverIAOnClick(view: View) {
        finish()
    }

    fun btnConsultarIAOnClick(view: View) {
        val spnTipoConsulta = findViewById<Spinner>(R.id.spnTipoConsultaIA)
        val edtConsulta = findViewById<EditText>(R.id.edtConsultaIA)
        val txtRespuesta = findViewById<TextView>(R.id.txtRespuestaIA)

        val tipoConsulta = spnTipoConsulta.selectedItem.toString()
        val consulta = edtConsulta.text.toString().trim()

        if (consulta.isEmpty()) {
            edtConsulta.error = getString(R.string.error_consulta_ia_vacia)
            edtConsulta.requestFocus()
            return
        }

        txtRespuesta.text = getString(R.string.respuesta_ia_generada, tipoConsulta, consulta)
    }
}
