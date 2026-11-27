package com.example.proyectocircuitkiosk.data

import androidx.room.*
import com.example.proyectocircuitkiosk.model.BomItem
import com.example.proyectocircuitkiosk.model.Componente
import com.example.proyectocircuitkiosk.model.Pedido
import kotlinx.coroutines.flow.Flow

@Dao
interface ComponenteDao {
    // --- Catálogo e Inventario ---
    @Query("SELECT * FROM componentes ORDER BY id DESC")
    fun obtenerTodos(): Flow<List<Componente>>

    @Query("SELECT * FROM componentes WHERE id = :id")
    suspend fun obtenerPorId(id: Long): Componente?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(componente: Componente)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarVarios(componentes: List<Componente>)

    @Update
    suspend fun actualizar(componente: Componente)

    @Delete
    suspend fun eliminar(componente: Componente)

    @Query("UPDATE componentes SET stock = MAX(0, stock - :cantidad) WHERE id = :id")
    suspend fun descontarStock(id: Long, cantidad: Int)

    // --- Carrito / Lista BOM temporal del Cliente ---
    @Query("SELECT * FROM bom_items ORDER BY bomId ASC")
    fun obtenerBom(): Flow<List<BomItem>>

    @Query("SELECT * FROM bom_items WHERE componenteId = :componenteId LIMIT 1")
    suspend fun obtenerBomPorComponenteId(componenteId: Long): BomItem?

    @Insert
    suspend fun agregarAlBom(item: BomItem)

    @Update
    suspend fun actualizarBomItem(item: BomItem)

    @Query("DELETE FROM bom_items WHERE bomId = :bomId")
    suspend fun quitarDelBom(bomId: Long)

    @Query("DELETE FROM bom_items")
    suspend fun vaciarBom()

    // --- Pedidos (Pendientes y Pagados) ---
    @Query("SELECT * FROM pedidos ORDER BY pedidoId DESC")
    fun obtenerPedidos(): Flow<List<Pedido>>

    @Insert
    suspend fun crearPedido(pedido: Pedido)

    @Query("UPDATE pedidos SET pagado = 1 WHERE pedidoId = :pedidoId")
    suspend fun marcarPedidoPagado(pedidoId: Long)
}