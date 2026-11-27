package com.example.proyectocircuitkiosk.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pedidos")
data class Pedido(
    @PrimaryKey(autoGenerate = true)
    val pedidoId: Long = 0,
    val fecha: String,
    val resumenItems: String, // Ej: "2x ESP32 DevKit, 1x Sensor HC-SR04"
    val detalleStock: String, // Formato interno "id:cantidad,id:cantidad" para descontar inventario
    val total: Double,
    val pagado: Boolean = false
)