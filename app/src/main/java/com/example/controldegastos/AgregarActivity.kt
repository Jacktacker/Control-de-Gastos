package com.example.controldegastos

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar
import java.util.Locale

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

    fun edtFechaOnClick(view: View) {
        val edtFecha = findViewById<EditText>(R.id.edtFechaAgregar)
        val calendario = Calendar.getInstance()
        val anio = calendario.get(Calendar.YEAR)
        val mes = calendario.get(Calendar.MONTH)
        val dia = calendario.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, anioSel, mesSel, diaSel ->
            val fechaFormateada = String.format(
                Locale.getDefault(),
                "%02d/%02d/%04d",
                diaSel,
                mesSel + 1,
                anioSel
            )
            edtFecha.setText(fechaFormateada)
        }, anio, mes, dia).show()
    }

    fun btnGuardarGastoOnClick(view: View) {
        val edtComercio = findViewById<EditText>(R.id.edtComercioAgregar)
        val edtMonto = findViewById<EditText>(R.id.edtMontoAgregar)
        val spnCategoria = findViewById<Spinner>(R.id.spnCategoriaAgregar)
        val edtFecha = findViewById<EditText>(R.id.edtFechaAgregar)
        val edtDescripcion = findViewById<EditText>(R.id.edtDescripcionAgregar)

        val descripcion = edtComercio.text.toString().trim()
        val montoTexto = edtMonto.text.toString().trim()
        val categoria = spnCategoria.selectedItem.toString()
        val fecha = edtFecha.text.toString().trim()
        val nota = edtDescripcion.text.toString().trim()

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

        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val datos = hashMapOf(
            "descripcion" to descripcion,
            "categoria" to categoria,
            "monto" to monto,
            "fecha" to fecha,
            "nota" to nota
        )

        val db = FirebaseFirestore.getInstance()
        db.collection("usuarios").document(uid).collection("gastos")
            .add(datos)
            .addOnCompleteListener(this) { resultado ->
                if (resultado.isSuccessful) {
                    Toast.makeText(this, getString(R.string.toast_gasto_guardado), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(
                        this,
                        getString(R.string.error_guardar_gasto, resultado.exception?.message ?: ""),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }
}
