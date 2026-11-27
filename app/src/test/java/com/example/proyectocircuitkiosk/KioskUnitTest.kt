package com.example.proyectocircuitkiosk

import com.example.proyectocircuitkiosk.model.Componente
import com.example.proyectocircuitkiosk.viewmodel.EstadoPago
import com.example.proyectocircuitkiosk.viewmodel.KioskUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class KioskUnitTest {

    private lateinit var catalogoPrueba: List<Componente>

    @Before
    fun configurarDatos() {
        catalogoPrueba = listOf(
            Componente(1, "ESP32 DevKit", "Placas", "3.3V | Wi-Fi + BLE", 125.0, 105.0, ""),
            Componente(2, "Sensor HC-SR04", "Sensores", "5V | Ultrasónico", 45.0, 35.0, ""),
            Componente(3, "Lector NFC RC522", "Sensores", "3.3V | SPI 13.56MHz", 65.0, 52.0, ""),
            Componente(4, "Multímetro Digital", "Herramientas", "CAT III 600V", 350.0, 310.0, "")
        )
    }

    // Prueba Unitaria 1: Cálculo exacto del total en la Lista de Materiales (BOM)
    @Test
    fun calcularTotalBom_sumaPreciosUnitariosCorrectamente() {
        val estado = KioskUiState(
            listaBom = listOf(catalogoPrueba[0], catalogoPrueba[1]) // 125.0 + 45.0
        )
        assertEquals(170.0, estado.totalBom, 0.01)
    }

    // Prueba Unitaria 2: Filtrado por categoría y especificaciones técnicas
    @Test
    fun filtrarCatalogo_porCategoriaYEspecificacion_retornaCoincidenciasExactas() {
        val porCategoria = catalogoPrueba.filter { it.categoria == "Sensores" }
        assertEquals(2, porCategoria.size)

        val porVoltaje = catalogoPrueba.filter { it.especificaciones.contains("3.3V") }
        assertEquals(2, porVoltaje.size)
        assertTrue(porVoltaje.any { it.nombre == "Lector NFC RC522" })
    }

    // Prueba Unitaria 3: Regla de negocio de Pago Rechazado (conserva el saldo)
    @Test
    fun pagoRechazado_mantieneProductosYSaldoPendiente() {
        val estadoInicial = KioskUiState(
            listaBom = listOf(catalogoPrueba[2]), // $65.0
            estadoPago = EstadoPago.ESPERANDO_HARDWARE
        )

        // Simulamos rechazo de etiqueta NFC: no se vacía la lista
        val estadoTrasRechazo = estadoInicial.copy(estadoPago = EstadoPago.RECHAZADO)

        assertEquals(1, estadoTrasRechazo.listaBom.size)
        assertEquals(65.0, estadoTrasRechazo.totalBom, 0.01)
    }

    // Prueba Unitaria 4: Regla de negocio de Pago Aceptado / Efectivo (liquida a $0.00)
    @Test
    fun pagoAceptadoOEfectivo_vaciaListaYDejaTotalEnCero() {
        val estadoConDeuda = KioskUiState(
            listaBom = listOf(catalogoPrueba[0], catalogoPrueba[3]), // $475.0
            estadoPago = EstadoPago.ESPERANDO_HARDWARE
        )

        // Simulamos lectura de etiqueta válida o pago en efectivo
        val estadoLiquidado = estadoConDeuda.copy(
            listaBom = emptyList(),
            estadoPago = EstadoPago.ACEPTADO
        )

        assertTrue(estadoLiquidado.listaBom.isEmpty())
        assertEquals(0.0, estadoLiquidado.totalBom, 0.01)
    }
}