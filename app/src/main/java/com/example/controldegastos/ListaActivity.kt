package com.example.controldegastos

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import java.text.NumberFormat
import java.util.Locale

class ListaActivity : AppCompatActivity() {

    private lateinit var txtResumenMonto: TextView
    private lateinit var gastos: List<Gasto>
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

        cargarGastos()
    }

    fun cargarGastos() {
        gastos = listOf(
            Gasto("", getString(R.string.gasto_1_titulo), "Alimentación", 45990, "18 nov"),
            Gasto("", getString(R.string.gasto_2_titulo), "Transporte", 10000, "17 nov"),
            Gasto("", getString(R.string.gasto_3_titulo), "Servicios", 29990, "15 nov"),
            Gasto("", getString(R.string.gasto_4_titulo), "Alimentación", 8510, "14 nov"),
            Gasto("", getString(R.string.gasto_5_titulo), "Salud", 34000, "12 nov")
        )

        val rvGastos = findViewById<RecyclerView>(R.id.rvGastos)
        rvGastos.adapter = GastoAdapter(gastos) {
            actualizarResumenMensual()
        }
        actualizarResumenMensual()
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
