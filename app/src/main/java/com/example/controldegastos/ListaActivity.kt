package com.example.controldegastos

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ListaActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lista)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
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
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

    fun abrirDetalleOnClick(view: View) {
        val intent = Intent(this, DetalleActivity::class.java)
        when (view.id) {
            R.id.filaGasto1 -> {
                intent.putExtra("descripcion", getString(R.string.gasto_1_titulo))
                intent.putExtra("categoria", "Alimentación")
                intent.putExtra("fecha", "18 nov")
                intent.putExtra("monto", 45990)
            }
            R.id.filaGasto2 -> {
                intent.putExtra("descripcion", getString(R.string.gasto_2_titulo))
                intent.putExtra("categoria", "Transporte")
                intent.putExtra("fecha", "17 nov")
                intent.putExtra("monto", 10000)
            }
            R.id.filaGasto3 -> {
                intent.putExtra("descripcion", getString(R.string.gasto_3_titulo))
                intent.putExtra("categoria", "Servicios")
                intent.putExtra("fecha", "15 nov")
                intent.putExtra("monto", 29990)
            }
            R.id.filaGasto4 -> {
                intent.putExtra("descripcion", getString(R.string.gasto_4_titulo))
                intent.putExtra("categoria", "Alimentación")
                intent.putExtra("fecha", "14 nov")
                intent.putExtra("monto", 8510)
            }
            R.id.filaGasto5 -> {
                intent.putExtra("descripcion", getString(R.string.gasto_5_titulo))
                intent.putExtra("categoria", "Salud")
                intent.putExtra("fecha", "12 nov")
                intent.putExtra("monto", 34000)
            }
        }
        startActivity(intent)
    }
}
