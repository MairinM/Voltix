package com.example.proyectocircuitkiosk.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "componentes")
data class Componente(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombre: String,
    val categoria: String,
    val especificaciones: String,
    val precioUnitario: Double,
    val precioPaquete: Double,
    val imageUrl: String,
    val stock: Int = 20
)