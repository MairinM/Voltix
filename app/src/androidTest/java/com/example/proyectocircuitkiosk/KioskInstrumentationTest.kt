package com.example.proyectocircuitkiosk

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.proyectocircuitkiosk.data.AppDatabase
import com.example.proyectocircuitkiosk.data.ComponenteDao
import com.example.proyectocircuitkiosk.model.Componente
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class KioskInstrumentationTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: ComponenteDao

    @Before
    fun crearBaseDeDatosEnMemoria() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.componenteDao()
    }

    @After
    fun cerrarBaseDeDatos() {
        db.close()
    }

    // Prueba de Instrumentación 1: Persistencia e inserción en Room
    @Test
    fun insertarYRecuperarComponente_enBaseDeDatosRoom() = runBlocking {
        val sensor = Componente(
            id = 10,
            nombre = "Sensor Temperatura DHT22",
            categoria = "Sensores",
            especificaciones = "3.3V-5V | Digital",
            precioUnitario = 95.0,
            precioPaquete = 80.0,
            imageUrl = ""
        )

        dao.insertar(sensor)
        val recuperado = dao.obtenerPorId(10)

        assertNotNull(recuperado)
        assertEquals("Sensor Temperatura DHT22", recuperado?.nombre)
        assertEquals("Sensores", recuperado?.categoria)
    }

    // Prueba de Instrumentación 2: Actualización de registros en Room
    @Test
    fun actualizarPrecioComponente_modificaRegistroExistente() = runBlocking {
        val placa = Componente(
            id = 20,
            nombre = "Arduino Nano",
            categoria = "Placas",
            especificaciones = "5V | ATmega328P",
            precioUnitario = 110.0,
            precioPaquete = 90.0,
            imageUrl = ""
        )
        dao.insertar(placa)

        val placaActualizada = placa.copy(precioUnitario = 99.0)
        dao.actualizar(placaActualizada)

        val lista = dao.obtenerTodos().first()
        assertEquals(1, lista.size)
        assertEquals(99.0, lista.first().precioUnitario, 0.01)
    }

    // Prueba de Instrumentación 3: Eliminación de registros en Room
    @Test
    fun eliminarComponente_remueveRegistroDeRoom() = runBlocking {
        val herramienta = Componente(
            id = 30,
            nombre = "Pinzas de Corte",
            categoria = "Herramientas",
            especificaciones = "Acero al carbono",
            precioUnitario = 75.0,
            precioPaquete = 60.0,
            imageUrl = ""
        )
        dao.insertar(herramienta)
        dao.eliminar(herramienta)

        val lista = dao.obtenerTodos().first()
        assertTrue(lista.isEmpty())
    }
}