package com.example.proyectocircuitkiosk.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.proyectocircuitkiosk.data.ComponenteRepository
import com.example.proyectocircuitkiosk.model.BomItem
import com.example.proyectocircuitkiosk.model.Componente
import com.example.proyectocircuitkiosk.model.Pedido
import com.example.proyectocircuitkiosk.network.Esp32Client
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class KioskViewModel(private val repository: ComponenteRepository) : ViewModel() {

    private val _estadoLocal = MutableStateFlow(KioskUiState())

    val uiState: StateFlow<KioskUiState> = combine(
        _estadoLocal,
        repository.itemsBom,
        repository.todosLosPedidos
    ) { estado, bomGuardado, listaPedidos ->
        estado.copy(
            listaBom = bomGuardado,
            pedidos = listaPedidos
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = KioskUiState()
    )

    val componentesFiltrados: StateFlow<List<Componente>> = combine(
        repository.todosLosComponentes,
        _estadoLocal
    ) { listaDb, estado ->
        listaDb.filter { comp ->
            val coincideCategoria = estado.categoriaSeleccionada == "Todos" ||
                    comp.categoria.equals(estado.categoriaSeleccionada, ignoreCase = true)
            val query = estado.textoBusqueda.trim()
            val coincideTexto = query.isEmpty() ||
                    comp.nombre.contains(query, ignoreCase = true) ||
                    comp.especificaciones.contains(query, ignoreCase = true)
            coincideCategoria && coincideTexto
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        // Bucle en segundo plano: vigila sensor ultrasónico de puerta si hay pedidos sin pagar
        viewModelScope.launch {
            while (true) {
                val hayPendientes = uiState.value.pedidosPendientes.isNotEmpty()
                Esp32Client.actualizarVigilanciaPuerta(hayPendientes)

                if (hayPendientes && !_estadoLocal.value.alarmaPuertaActiva) {
                    val estadoEsp = Esp32Client.consultarEstado()
                    if (estadoEsp.alarmaPuerta) {
                        _estadoLocal.update { it.copy(alarmaPuertaActiva = true) }
                    }
                }
                delay(1200)
            }
        }
    }

    fun alternarModoAdmin(activo: Boolean) {
        _estadoLocal.update {
            it.copy(
                esModoAdmin = activo,
                mostrarModalBom = false,
                mostrarModalPedidos = false,
                pedidoEnCobro = null,
                estadoPago = EstadoPago.INACTIVO
            )
        }
    }

    fun actualizarBusqueda(texto: String) {
        _estadoLocal.update { it.copy(textoBusqueda = texto) }
    }

    fun seleccionarCategoria(categoria: String) {
        _estadoLocal.update { it.copy(categoriaSeleccionada = categoria) }
    }

    // Acciones del Cliente (Armar BOM y generar Pedido Pendiente)
    fun agregarAlBom(componente: Componente, cantidad: Int = 1) {
        if (cantidad <= 0) return
        viewModelScope.launch {
            repository.agregarOIncrementarBom(componente, cantidad)
        }
    }

    fun cambiarCantidadBom(item: BomItem, delta: Int) {
        viewModelScope.launch { repository.cambiarCantidadBom(item, delta) }
    }

    fun quitarDelBom(bomId: Long) {
        viewModelScope.launch { repository.quitarDelBom(bomId) }
    }

    fun abrirCerrarModalBom(mostrar: Boolean) {
        _estadoLocal.update { it.copy(mostrarModalBom = mostrar) }
    }

    fun abrirCerrarModalPedidos(mostrar: Boolean) {
        _estadoLocal.update {
            it.copy(
                mostrarModalPedidos = mostrar,
                pedidoEnCobro = if (!mostrar) null else it.pedidoEnCobro,
                estadoPago = if (!mostrar) EstadoPago.INACTIVO else it.estadoPago
            )
        }
    }

    fun confirmarPedidoCliente() {
        val items = uiState.value.listaBom
        val total = uiState.value.totalBom
        if (items.isEmpty()) return

        viewModelScope.launch {
            repository.generarPedidoDesdeBom(items, total)
            _estadoLocal.update { it.copy(mostrarModalBom = false, mostrarModalPedidos = true) }
        }
    }

    //Acciones del Admin (Cobrar pedidos pendientes y descontar stock)
    fun seleccionarPedidoParaCobrar(pedido: Pedido) {
        _estadoLocal.update { it.copy(pedidoEnCobro = pedido, estadoPago = EstadoPago.INACTIVO) }
    }

    fun iniciarEsperaHardware() {
        val pedido = _estadoLocal.value.pedidoEnCobro ?: return
        _estadoLocal.update { it.copy(estadoPago = EstadoPago.ESPERANDO_HARDWARE) }

        viewModelScope.launch {
            Esp32Client.reiniciarTerminal()
            while (_estadoLocal.value.estadoPago == EstadoPago.ESPERANDO_HARDWARE) {
                val res = Esp32Client.consultarEstado()
                if (res.pago == "ACEPTADO") {
                    procesarResultadoPago(EstadoPago.ACEPTADO, pedido)
                    Esp32Client.reiniciarTerminal()
                    break
                } else if (res.pago == "RECHAZADO") {
                    procesarResultadoPago(EstadoPago.RECHAZADO, pedido)
                    Esp32Client.reiniciarTerminal()
                    break
                }
                delay(800)
            }
        }
    }

    fun procesarResultadoPago(resultado: EstadoPago, pedido: Pedido? = _estadoLocal.value.pedidoEnCobro) {
        viewModelScope.launch {
            if ((resultado == EstadoPago.ACEPTADO || resultado == EstadoPago.PAGADO_EFECTIVO) && pedido != null) {
                repository.liquidarPedidoYDescontarStock(pedido)
                _estadoLocal.update {
                    it.copy(
                        estadoPago = resultado,
                        pedidoEnCobro = null,
                        alarmaPuertaActiva = false
                    )
                }
            } else {
                _estadoLocal.update { it.copy(estadoPago = resultado) }
            }
        }
    }

    fun silenciarAlarmaPuerta() {
        _estadoLocal.update { it.copy(alarmaPuertaActiva = false) }
        viewModelScope.launch { Esp32Client.reiniciarTerminal() }
    }

    // --- Formulario Admin (incluye Stock) ---
    fun prepararNuevoComponente() {
        if (_estadoLocal.value.formulario.idEditando != null) {
            _estadoLocal.update { it.copy(formulario = FormularioComponenteState()) }
        }
    }

    fun cargarComponenteParaEditar(id: Long) {
        if (_estadoLocal.value.formulario.idEditando == id) return
        viewModelScope.launch {
            repository.obtenerPorId(id)?.let { comp ->
                _estadoLocal.update {
                    it.copy(
                        formulario = FormularioComponenteState(
                            idEditando = comp.id,
                            nombre = comp.nombre,
                            categoria = comp.categoria,
                            especificaciones = comp.especificaciones,
                            precioUnitario = comp.precioUnitario.toString(),
                            precioPaquete = comp.precioPaquete.toString(),
                            stock = comp.stock.toString(),
                            imageUrl = comp.imageUrl
                        )
                    )
                }
            }
        }
    }

    fun actualizarCampoFormulario(
        nombre: String = _estadoLocal.value.formulario.nombre,
        categoria: String = _estadoLocal.value.formulario.categoria,
        especificaciones: String = _estadoLocal.value.formulario.especificaciones,
        precioUnitario: String = _estadoLocal.value.formulario.precioUnitario,
        precioPaquete: String = _estadoLocal.value.formulario.precioPaquete,
        stock: String = _estadoLocal.value.formulario.stock,
        imageUrl: String = _estadoLocal.value.formulario.imageUrl
    ) {
        _estadoLocal.update {
            it.copy(
                formulario = it.formulario.copy(
                    nombre = nombre,
                    categoria = categoria,
                    especificaciones = especificaciones,
                    precioUnitario = precioUnitario,
                    precioPaquete = precioPaquete,
                    stock = stock,
                    imageUrl = imageUrl
                )
            )
        }
    }

    fun guardarComponente(onGuardadoExitoso: () -> Unit) {
        val form = _estadoLocal.value.formulario
        if (form.nombre.isBlank()) return
        val pUnit = form.precioUnitario.toDoubleOrNull() ?: 0.0
        val pPaq = form.precioPaquete.toDoubleOrNull() ?: pUnit
        val stockNum = form.stock.toIntOrNull() ?: 0
        val urlFinal = form.imageUrl.ifBlank { "https://upload.wikimedia.org/wikipedia/commons/b/b5/ESP32.jpg" }

        val componente = Componente(
            id = form.idEditando ?: 0L,
            nombre = form.nombre.trim(),
            categoria = form.categoria,
            especificaciones = form.especificaciones.ifBlank { "Estándar de laboratorio" },
            precioUnitario = pUnit,
            precioPaquete = pPaq,
            imageUrl = urlFinal,
            stock = stockNum
        )

        viewModelScope.launch {
            if (form.idEditando == null) repository.agregar(componente)
            else repository.actualizar(componente)
            _estadoLocal.update { it.copy(formulario = FormularioComponenteState()) }
            onGuardadoExitoso()
        }
    }

    fun eliminarComponenteActual(onEliminadoExitoso: () -> Unit) {
        val id = _estadoLocal.value.formulario.idEditando ?: return
        viewModelScope.launch {
            repository.obtenerPorId(id)?.let { repository.eliminar(it) }
            _estadoLocal.update { it.copy(formulario = FormularioComponenteState()) }
            onEliminadoExitoso()
        }
    }

    class Factory(private val repository: ComponenteRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(KioskViewModel::class.java)) {
                return KioskViewModel(repository) as T
            }
            throw IllegalArgumentException("Clase ViewModel desconocida")
        }
    }
}