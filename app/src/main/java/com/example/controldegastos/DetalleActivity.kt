package com.example.controldegastos

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.NumberFormat
import java.util.Locale

class DetalleActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalle)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val descripcion = intent.getStringExtra("descripcion") ?: ""
        val categoria = intent.getStringExtra("categoria") ?: ""
        val fecha = intent.getStringExtra("fecha") ?: ""
        val nota = intent.getStringExtra("nota") ?: ""
        val monto = intent.getIntExtra("monto", 0)

        val txtNombreGasto = findViewById<TextView>(R.id.txtNombreGastoDetalle)
        val txtMonto = findViewById<TextView>(R.id.txtMontoDetalle)
        val txtCategoria = findViewById<TextView>(R.id.txtCategoriaDetalle)
        val txtFecha = findViewById<TextView>(R.id.txtFechaDetalle)
        val txtNota = findViewById<TextView>(R.id.txtNotaDetalle)

        txtNombreGasto.text = descripcion
        txtCategoria.text = getString(R.string.detalle_categoria_formato, categoria)
        txtFecha.text = getString(
            R.string.detalle_fecha_formato,
            fecha.ifBlank { getString(R.string.detalle_fecha_sin_especificar) }
        )
        txtNota.text = getString(
            R.string.detalle_nota_formato,
            nota.ifBlank { getString(R.string.detalle_sin_nota) }
        )
        val formato = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"))
        txtMonto.text = getString(R.string.detalle_monto_formato, formato.format(monto))
    }

    fun btnVolverDetalleOnClick(view: View) {
        finish()
    }

    fun btnEditarDetalleOnClick(view: View) {
        val txtNombreGasto = findViewById<TextView>(R.id.txtNombreGastoDetalle)
        Toast.makeText(
            this,
            getString(R.string.toast_editando_gasto, txtNombreGasto.text.toString()),
            Toast.LENGTH_SHORT
        ).show()
    }

    fun btnEliminarDetalleOnClick(view: View) {
        val id = intent.getStringExtra("id") ?: return
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val db = FirebaseFirestore.getInstance()

        db.collection("usuarios").document(uid).collection("gastos")
            .document(id)
            .delete()
            .addOnCompleteListener(this) { resultado ->
                if (resultado.isSuccessful) {
                    Toast.makeText(
                        this,
                        getString(R.string.toast_gasto_eliminado),
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                } else {
                    Toast.makeText(
                        this,
                        getString(R.string.error_eliminar_gasto, resultado.exception?.message ?: ""),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }
}
