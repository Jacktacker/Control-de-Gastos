package com.example.controldegastos

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AgregarActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_agregar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun btnVolverAgregarOnClick(view: View) {
        finish()
    }

    fun btnGuardarGastoOnClick(view: View) {
        val edtComercio = findViewById<EditText>(R.id.edtComercioAgregar)
        val edtMonto = findViewById<EditText>(R.id.edtMontoAgregar)
        val spnCategoria = findViewById<Spinner>(R.id.spnCategoriaAgregar)

        val descripcion = edtComercio.text.toString().trim()
        val montoTexto = edtMonto.text.toString().trim()
        val categoria = spnCategoria.selectedItem.toString()

        if (descripcion.isEmpty()) {
            edtComercio.error = getString(R.string.error_comercio_vacio)
            edtComercio.requestFocus()
            return
        }
        if (montoTexto.isEmpty()) {
            edtMonto.error = getString(R.string.error_monto_vacio)
            edtMonto.requestFocus()
            return
        }
        val monto = montoTexto.toIntOrNull()
        if (monto == null || monto <= 0) {
            edtMonto.error = getString(R.string.error_monto_invalido)
            edtMonto.requestFocus()
            return
        }

        Toast.makeText(
            this,
            getString(R.string.toast_gasto_registrado, categoria, descripcion, monto.toString()),
            Toast.LENGTH_LONG
        ).show()
    }
}
