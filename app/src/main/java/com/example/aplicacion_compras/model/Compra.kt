package com.example.aplicacion_compras.model

import java.util.Date

data class Compra(
    val id: Long = 0,
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    val fecha: Date,
    val comprado: Boolean
)
