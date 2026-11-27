package com.example.proyectocircuitkiosk.viewmodel

import com.example.proyectocircuitkiosk.model.BomItem
import com.example.proyectocircuitkiosk.model.Pedido

enum class EstadoPago {
    INACTIVO,
    ESPERANDO_HARDWARE,
    ACEPTADO,
    RECHAZADO,
    PAGADO_EFECTIVO
}

data class FormularioComponenteState(
    val idEditando: Long? = null,
    val nombre: String = "",
    val categoria: String = "Sensores",
    val especificaciones: String = "",
    val precioUnitario: String = "",
    val precioPaquete: String = "",
    val stock: String = "20",
    val imageUrl: String = ""
)

data class KioskUiState(
    val esModoAdmin: Boolean = false,
    val textoBusqueda: String = "",
    val categoriaSeleccionada: String = "Todos",
    val listaBom: List<BomItem> = emptyList(),
    val pedidos: List<Pedido> = emptyList(),
    val pedidoEnCobro: Pedido? = null, // Pedido que el Admin está cobrando en caja
    val mostrarModalBom: Boolean = false,
    val mostrarModalPedidos: Boolean = false,
    val alarmaPuertaActiva: Boolean = false,
    val estadoPago: EstadoPago = EstadoPago.INACTIVO,
    val formulario: FormularioComponenteState = FormularioComponenteState()
) {
    val totalBom: Double get() = listaBom.sumOf { it.subtotal }
    val totalPiezasBom: Int get() = listaBom.sumOf { it.cantidad }
    val pedidosPendientes: List<Pedido> get() = pedidos.filter { !it.pagado }
    val pedidosPagados: List<Pedido> get() = pedidos.filter { it.pagado }
}