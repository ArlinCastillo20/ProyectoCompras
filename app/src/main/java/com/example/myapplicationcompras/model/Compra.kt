package com.example.myapplicationcompras.model

import java.util.Date

data class Compra(
    val id: Long = 0,
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    val fecha: Date,
    val comprado: Boolean
)
