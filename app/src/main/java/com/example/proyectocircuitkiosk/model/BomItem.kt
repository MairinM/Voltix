package com.example.proyectocircuitkiosk.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bom_items")
data class BomItem(
    @PrimaryKey(autoGenerate = true)
    val bomId: Long = 0,
    val componenteId: Long,
    val nombre: String,
    val precioUnitario: Double,
    val precioPaquete: Double = precioUnitario,
    val cantidad: Int = 1
) {
    // Aplica precio de paquete automáticamente a partir de 10 piezas
    val aplicaMayoreo: Boolean
        get() = cantidad >= 10

    val precioEfectivo: Double
        get() = if (aplicaMayoreo) precioPaquete else precioUnitario

    val subtotal: Double
        get() = precioEfectivo * cantidad
}