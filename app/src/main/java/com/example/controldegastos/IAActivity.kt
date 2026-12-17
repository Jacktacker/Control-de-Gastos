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
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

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

        txtRespuesta.text = getString(R.string.ia_leyendo)
        leerGastos("$tipoConsulta - $consulta")
    }

    fun leerGastos(peticion: String) {
        val txtRespuesta = findViewById<TextView>(R.id.txtRespuestaIA)
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val db = FirebaseFirestore.getInstance()

        db.collection("usuarios").document(uid).collection("gastos")
            .get()
            .addOnCompleteListener(this) { resultado ->
                if (resultado.isSuccessful) {
                    var lista = ""
                    for (documento in resultado.result) {
                        val descripcion = documento.getString("descripcion") ?: ""
                        val categoria = documento.getString("categoria") ?: ""
                        val monto = (documento.getLong("monto") ?: 0L).toInt()
                        lista += "- $descripcion ($categoria): $$monto\n"
                    }
                    if (lista.isEmpty()) {
                        txtRespuesta.text = getString(R.string.ia_sin_gastos)
                    } else {
                        pedirConsejo(peticion, lista)
                    }
                } else {
                    txtRespuesta.text = getString(
                        R.string.ia_error,
                        resultado.exception?.message ?: ""
                    )
                }
            }
    }

    fun pedirConsejo(peticion: String, lista: String) {
        val txtRespuesta = findViewById<TextView>(R.id.txtRespuestaIA)
        txtRespuesta.text = getString(R.string.ia_pensando)

        val modelo = Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(getString(R.string.ia_modelo))
        val instruccion = getString(R.string.ia_instruccion, peticion, lista)

        lifecycleScope.launch {
            try {
                val respuesta = modelo.generateContent(instruccion)
                txtRespuesta.text = respuesta.text ?: getString(R.string.ia_error, "")
            } catch (e: Exception) {
                txtRespuesta.text = getString(R.string.ia_error, e.message ?: "")
            }
        }
    }
}
