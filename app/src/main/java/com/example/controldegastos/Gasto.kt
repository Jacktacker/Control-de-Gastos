package com.example.controldegastos

data class Gasto(
    val id: String,
    val descripcion: String,
    val categoria: String,
    var monto: Int,
    val fecha: String = "",
    val nota: String = ""
)
