package com.example.controldegastos

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.NumberFormat
import java.util.Locale

class ListaActivity : AppCompatActivity() {

    private lateinit var txtResumenMonto: TextView
    private var gastos: List<Gasto> = emptyList()
    private val formatoMoneda = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lista)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        txtResumenMonto = findViewById(R.id.txtResumenMonto)
        val rvGastos = findViewById<RecyclerView>(R.id.rvGastos)
        rvGastos.layoutManager = LinearLayoutManager(this)
    }

    override fun onResume() {
        super.onResume()
        cargarGastos()
    }

    fun cargarGastos() {
        val usuario = FirebaseAuth.getInstance().currentUser ?: return
        val uid = usuario.uid
        val db = FirebaseFirestore.getInstance()

        db.collection("usuarios").document(uid).collection("gastos")
            .orderBy("descripcion")
            .get()
            .addOnCompleteListener(this) { resultado ->
                if (resultado.isSuccessful) {
                    val listaGastos = mutableListOf<Gasto>()
                    for (documento in resultado.result) {
                        val gasto = Gasto(
                            documento.id,
                            documento.getString("descripcion") ?: "",
                            documento.getString("categoria") ?: "",
                            (documento.getLong("monto") ?: 0L).toInt(),
                            documento.getString("fecha") ?: "",
                            documento.getString("nota") ?: ""
                        )
                        listaGastos.add(gasto)
                    }
                    gastos = listaGastos
                    val rvGastos = findViewById<RecyclerView>(R.id.rvGastos)
                    rvGastos.adapter = GastoAdapter(gastos) {
                        actualizarResumenMensual()
                    }
                    actualizarResumenMensual()
                } else {
                    Toast.makeText(
                        this,
                        getString(R.string.error_leer_gastos, resultado.exception?.message ?: ""),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun actualizarResumenMensual() {
        val total = gastos.sumOf { it.monto }
        txtResumenMonto.text = getString(R.string.resumen_monto_formato, formatoMoneda.format(total))
    }

    fun btnIAOnClick(view: View) {
        val intent = Intent(this, IAActivity::class.java)
        startActivity(intent)
    }

    fun btnAgregarOnClick(view: View) {
        val intent = Intent(this, AgregarActivity::class.java)
        startActivity(intent)
    }

    fun btnSalirOnClick(view: View) {
        FirebaseAuth.getInstance().signOut()
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
