package com.example.proyectocircuitkiosk.data

import com.example.proyectocircuitkiosk.model.BomItem
import com.example.proyectocircuitkiosk.model.Componente
import com.example.proyectocircuitkiosk.model.Pedido
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ComponenteRepository(private val dao: ComponenteDao) {

    val todosLosComponentes: Flow<List<Componente>> = dao.obtenerTodos()
    val itemsBom: Flow<List<BomItem>> = dao.obtenerBom()
    val todosLosPedidos: Flow<List<Pedido>> = dao.obtenerPedidos()

    suspend fun obtenerPorId(id: Long): Componente? = dao.obtenerPorId(id)
    suspend fun agregar(componente: Componente) = dao.insertar(componente)
    suspend fun actualizar(componente: Componente) = dao.actualizar(componente)
    suspend fun eliminar(componente: Componente) = dao.eliminar(componente)

    suspend fun agregarOIncrementarBom(componente: Componente, cantidadAAgregar: Int) {
        val existente = dao.obtenerBomPorComponenteId(componente.id)
        if (existente != null) {
            dao.actualizarBomItem(existente.copy(cantidad = existente.cantidad + cantidadAAgregar))
        } else {
            dao.agregarAlBom(
                BomItem(
                    componenteId = componente.id,
                    nombre = componente.nombre,
                    precioUnitario = componente.precioUnitario,
                    precioPaquete = componente.precioPaquete,
                    cantidad = cantidadAAgregar
                )
            )
        }
    }

    suspend fun cambiarCantidadBom(item: BomItem, delta: Int) {
        val nuevaCantidad = item.cantidad + delta
        if (nuevaCantidad <= 0) dao.quitarDelBom(item.bomId)
        else dao.actualizarBomItem(item.copy(cantidad = nuevaCantidad))
    }

    suspend fun quitarDelBom(bomId: Long) = dao.quitarDelBom(bomId)

    // El cliente confirma su BOM y genera un Pedido Pendiente
    suspend fun generarPedidoDesdeBom(items: List<BomItem>, total: Double) {
        if (items.isEmpty()) return
        val fechaActual = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val resumen = items.joinToString(", ") { "${it.cantidad}x ${it.nombre}" }
        val detalleStock = items.joinToString(",") { "${it.componenteId}:${it.cantidad}" }

        dao.crearPedido(
            Pedido(
                fecha = fechaActual,
                resumenItems = resumen,
                detalleStock = detalleStock,
                total = total,
                pagado = false
            )
        )
        dao.vaciarBom()
    }

    // El Admin cobra el pedido: lo marca como pagado y descuenta el stock real
    suspend fun liquidarPedidoYDescontarStock(pedido: Pedido) {
        dao.marcarPedidoPagado(pedido.pedidoId)
        pedido.detalleStock.split(",").forEach { par ->
            val partes = par.split(":")
            if (partes.size == 2) {
                val idComp = partes[0].toLongOrNull()
                val cant = partes[1].toIntOrNull()
                if (idComp != null && cant != null) {
                    dao.descontarStock(idComp, cant)
                }
            }
        }
    }
}