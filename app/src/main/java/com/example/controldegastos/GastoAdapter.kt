package com.example.controldegastos

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.NumberFormat
import java.util.Locale

class GastoAdapter(
    private val gastos: List<Gasto>,
    private val onMontoActualizado: () -> Unit = {}
) : RecyclerView.Adapter<GastoAdapter.FilaViewHolder>() {

    private val formatoMoneda = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"))

    class FilaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtDescripcion: TextView = view.findViewById(R.id.txtDescripcionItem)
        val txtCategoria: TextView = view.findViewById(R.id.txtCategoriaItem)
        val txtMonto: TextView = view.findViewById(R.id.txtMontoItem)
        val btnSumar: Button = view.findViewById(R.id.btnSumarMontoItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_gasto, parent, false)
        return FilaViewHolder(view)
    }

    override fun getItemCount(): Int {
        return gastos.size
    }

    override fun onBindViewHolder(holder: FilaViewHolder, position: Int) {
        val gasto = gastos[position]
        val contexto = holder.itemView.context

        holder.txtDescripcion.text = gasto.descripcion
        holder.txtCategoria.text = if (gasto.fecha.isNotBlank()) {
            contexto.getString(
                R.string.item_categoria_fecha_formato,
                gasto.categoria,
                gasto.fecha
            )
        } else {
            gasto.categoria
        }
        holder.txtMonto.text = contexto.getString(
            R.string.item_monto_formato,
            formatoMoneda.format(gasto.monto)
        )

        holder.btnSumar.setOnClickListener {
            val posicionActual = holder.bindingAdapterPosition
            if (posicionActual != RecyclerView.NO_POSITION) {
                val gastoActual = gastos[posicionActual]
                gastoActual.monto = gastoActual.monto + 1000
                holder.txtMonto.text = contexto.getString(
                    R.string.item_monto_formato,
                    formatoMoneda.format(gastoActual.monto)
                )
                onMontoActualizado()

                val uid = FirebaseAuth.getInstance().currentUser!!.uid
                val db = FirebaseFirestore.getInstance()
                db.collection("usuarios").document(uid).collection("gastos")
                    .document(gastoActual.id)
                    .update("monto", gastoActual.monto)
            }
        }

        holder.itemView.setOnClickListener {
            val posicionActual = holder.bindingAdapterPosition
            if (posicionActual != RecyclerView.NO_POSITION) {
                val gastoActual = gastos[posicionActual]
                val intent = Intent(contexto, DetalleActivity::class.java).apply {
                    putExtra("id", gastoActual.id)
                    putExtra("descripcion", gastoActual.descripcion)
                    putExtra("categoria", gastoActual.categoria)
                    putExtra("fecha", gastoActual.fecha)
                    putExtra("nota", gastoActual.nota)
                    putExtra("monto", gastoActual.monto)
                }
                contexto.startActivity(intent)
            }
        }
    }
}
