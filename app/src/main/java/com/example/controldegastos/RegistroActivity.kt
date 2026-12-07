package com.example.controldegastos

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException

class RegistroActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun txtIrAlLoginOnClick(view: View) {
        finish()
    }

    fun btnCrearCuentaOnClick(view: View) {
        val edtNombre = findViewById<EditText>(R.id.edtNombreRegistro)
        val edtCorreo = findViewById<EditText>(R.id.edtCorreoRegistro)
        val edtClave = findViewById<EditText>(R.id.edtClaveRegistro)
        val edtRepetirClave = findViewById<EditText>(R.id.edtRepetirClaveRegistro)
        val rgObjetivo = findViewById<RadioGroup>(R.id.rgObjetivo)
        val chkTerminos = findViewById<CheckBox>(R.id.chkTerminosRegistro)
        val rbElegido = findViewById<RadioButton>(rgObjetivo.checkedRadioButtonId)

        val nombre = edtNombre.text.toString().trim()
        val correo = edtCorreo.text.toString().trim()
        val clave = edtClave.text.toString()
        val repetirClave = edtRepetirClave.text.toString()
        val objetivo = rbElegido.text.toString()

        if (nombre.isEmpty()) {
            edtNombre.error = getString(R.string.error_nombre_vacio)
            edtNombre.requestFocus()
            return
        }
        if (correo.isEmpty()) {
            edtCorreo.error = getString(R.string.error_correo_vacio)
            edtCorreo.requestFocus()
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            edtCorreo.error = getString(R.string.error_correo_invalido)
            edtCorreo.requestFocus()
            return
        }
        if (clave.length < 6) {
            edtClave.error = getString(R.string.error_clave_corta)
            edtClave.requestFocus()
            return
        }
        if (clave != repetirClave) {
            edtRepetirClave.error = getString(R.string.error_claves_distintas)
            edtRepetirClave.requestFocus()
            return
        }
        if (!chkTerminos.isChecked) {
            Toast.makeText(
                this,
                getString(R.string.error_terminos_sin_marcar),
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val auth = FirebaseAuth.getInstance()
        auth.createUserWithEmailAndPassword(correo, clave)
            .addOnCompleteListener(this) { resultado ->
                if (resultado.isSuccessful) {
                    Toast.makeText(
                        this,
                        getString(R.string.toast_cuenta_creada, nombre, objetivo),
                        Toast.LENGTH_LONG
                    ).show()
                    auth.signOut()
                    finish()
                } else if (resultado.exception is FirebaseAuthUserCollisionException) {
                    edtCorreo.error = getString(R.string.error_correo_duplicado)
                    edtCorreo.requestFocus()
                } else {
                    Toast.makeText(
                        this,
                        getString(R.string.error_crear_cuenta, resultado.exception?.message ?: ""),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }
}
