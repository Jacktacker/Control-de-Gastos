package com.example.controldegastos

data class Gasto(
    val descripcion: String,
    val categoria: String,
    var monto: Int,
    val fecha: String = ""
)
