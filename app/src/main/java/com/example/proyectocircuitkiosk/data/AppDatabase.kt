package com.example.proyectocircuitkiosk.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.proyectocircuitkiosk.model.BomItem
import com.example.proyectocircuitkiosk.model.Componente
import com.example.proyectocircuitkiosk.model.Pedido
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Componente::class, BomItem::class, Pedido::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun componenteDao(): ComponenteDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "circuit_kiosk_db"
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    val dao = database.componenteDao()
                    dao.insertarVarios(
                        listOf(
                            Componente(
                                nombre = "Microcontrolador ESP32 DevKit",
                                categoria = "Placas",
                                especificaciones = "3.3V | Dual-Core 240MHz | Wi-Fi + BLE",
                                precioUnitario = 125.0,
                                precioPaquete = 105.0,
                                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/1/1d/ESP32_Espressif_ESP-WROOM-32_Dev_Board_%282%29.jpg?utm_source=commons.wikimedia.org&utm_campaign=index&utm_content=original"
                            ),
                            Componente(
                                nombre = "Sensor Ultrasónico HC-SR04",
                                categoria = "Sensores",
                                especificaciones = "5V DC | Rango: 2cm - 400cm | Precisión 3mm",
                                precioUnitario = 45.0,
                                precioPaquete = 35.0,
                                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/d/dd/HC_SR04_Ultrasonic_Module.jpg?utm_source=commons.wikimedia.org&utm_campaign=index&utm_content=original"
                            ),
                            Componente(
                                nombre = "Módulo RFID/NFC RC522",
                                categoria = "Sensores",
                                especificaciones = "3.3V | Frecuencia 13.56MHz | Protocolo SPI",
                                precioUnitario = 65.0,
                                precioPaquete = 52.0,
                                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/b/b0/RFID-RC522.jpg?utm_source=commons.wikimedia.org&utm_campaign=index&utm_content=original"
                            ),
                            Componente(
                                nombre = "Multímetro Digital Autorango",
                                categoria = "Herramientas",
                                especificaciones = "CAT III 600V | Continuidad, Voltaje y Corriente",
                                precioUnitario = 350.0,
                                precioPaquete = 310.0,
                                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/5/5c/Mult%C3%ADmetro_Digital_1061.jpg?utm_source=commons.wikimedia.org&utm_campaign=index&utm_content=original"
                            ),
                            Componente(
                                nombre = "Protoboard 830 Puntos",
                                categoria = "Herramientas",
                                especificaciones = "ABS | Calibre 20-29 AWG | Buses de alimentación",
                                precioUnitario = 85.0,
                                precioPaquete = 70.0,
                                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/1/19/Electronics-White-Breadboard.jpg?utm_source=commons.wikimedia.org&utm_campaign=index&utm_content=original"
                            ),
                            Componente(
                                nombre = "Compuerta Lógica AND 74LS08",
                                categoria = "Semiconductores",
                                especificaciones = "5V TTL | 4 Compuertas de 2 entradas | DIP-14",
                                precioUnitario = 15.0,
                                precioPaquete = 10.0,
                                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/9/97/HFO_74LS08_T9.jpg?utm_source=commons.wikimedia.org&utm_campaign=index&utm_content=original"
                            )
                        )
                    )
                }
            }
        }
    }
}