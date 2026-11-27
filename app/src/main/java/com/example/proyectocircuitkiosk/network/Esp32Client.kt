package com.example.proyectocircuitkiosk.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object Esp32Client {
    // Reemplaza por tu IP fija de la ESP32
    private const val BASE_URL = "http://192.168.1.124"

    data class EstadoEsp32(val pago: String, val alarmaPuerta: Boolean)

    suspend fun consultarEstado(): EstadoEsp32 = withContext(Dispatchers.IO) {
        try {
            val conn = URL("$BASE_URL/estado").openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 1200
            conn.readTimeout = 1200
            if (conn.responseCode == 200) {
                val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                conn.disconnect()
                EstadoEsp32(json.getString("pago"), json.getBoolean("alarma"))
            } else {
                conn.disconnect()
                EstadoEsp32("OFFLINE", false)
            }
        } catch (_: Exception) {
            EstadoEsp32("OFFLINE", false)
        }
    }

    suspend fun actualizarVigilanciaPuerta(hayPendientes: Boolean) = withContext(Dispatchers.IO) {
        try {
            val flag = if (hayPendientes) "1" else "0"
            val conn = URL("$BASE_URL/vigilancia?activo=$flag").openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 1200
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) { }
    }

    suspend fun reiniciarTerminal() = withContext(Dispatchers.IO) {
        try {
            val conn = URL("$BASE_URL/reset").openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 1200
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) { }
    }
}