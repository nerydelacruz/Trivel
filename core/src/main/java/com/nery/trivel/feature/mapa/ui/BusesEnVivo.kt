package com.nery.trivel.feature.mapa.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.Color
import com.google.android.gms.maps.model.LatLng
import com.nery.trivel.core.red.ServidorTrivel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject

// =====================================================================
//  BUSES EN VIVO (app de pasajeros)
//  Escucha ws://.../ws/pasajero y entrega la lista de buses cada vez que
//  un piloto se mueve, entra o sale.
//
//  Mensajes que manda el servidor:
//    {"busId":"bus-1a2b","linea":"dorita","lat":14.55,"lng":-90.73,"rumbo":90.0}
//    {"busId":"bus-1a2b","fuera":true}     ← el piloto cerró la app
// =====================================================================

/** Todas las líneas que tienen carrito en el mapa. */
val lineasMapa = listOf(
    lineaDorita, lineaEsmeralda, lineaOrellana, lineaNorma,
    lineaFigueroa, lineaVelozPatzunera, lineaLaEsperanza, lineaSanAntonio,
)

/** "dorita" → lineaDorita (la clave viaja por el servidor). */
fun lineaPorClave(clave: String) = lineasMapa.firstOrNull { it.clave == clave }

/**
 * Línea que todavía no tiene carrito propio (el piloto escribió otro nombre):
 * se dibuja con el carrito amarillo de Veloz Patzunera (color Trivel) y el nombre que escribió.
 */
private val lineasGenericas = HashMap<String, LineaMapaPrueba>()
fun lineaGenerica(clave: String): LineaMapaPrueba = lineasGenericas.getOrPut(clave) {
    LineaMapaPrueba(
        clave = clave,
        nombre = clave.replaceFirstChar { it.uppercase() },
        color = Color(0xFFF2C641),
        carpeta = lineaVelozPatzunera.clave,
    )
}

/** "Dorita" → lineaDorita (el piloto elige su bus por nombre). */
fun lineaPorNombre(nombre: String) = lineasMapa.firstOrNull { it.nombre.equals(nombre, ignoreCase = true) }

private const val REINTENTO_MS = 3_000L

fun busesEnVivo(url: String = ServidorTrivel.WS_PASAJERO): Flow<List<BusEnMapaPrueba>> = callbackFlow {
    val cliente = OkHttpClient()
    val buses = mutableMapOf<String, BusEnMapaPrueba>()   // busId → bus
    var ws: WebSocket? = null
    var cerrado = false

    fun conectar() {
        ws = cliente.newWebSocket(Request.Builder().url(url).build(), object : WebSocketListener() {

            override fun onMessage(webSocket: WebSocket, text: String) {
                val j = runCatching { JSONObject(text) }.getOrNull() ?: return
                val id = j.optString("busId").ifEmpty { return }

                if (j.optBoolean("fuera")) {
                    buses.remove(id)                                   // 👋 el piloto se fue
                } else {
                    val clave = j.optString("linea").ifEmpty { "bus" }
                    val linea = lineaPorClave(clave) ?: lineaGenerica(clave)   // sin carrito propio: carrito amarillo
                    buses[id] = BusEnMapaPrueba(
                        id = id,
                        linea = linea,
                        posicion = LatLng(j.getDouble("lat"), j.getDouble("lng")),
                        rumbo = j.optDouble("rumbo", 0.0).toFloat(),
                    )
                }
                trySend(buses.values.toList())
            }

            // Sin servidor o sin internet: vuelve a intentar cada 3 s
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (cerrado) return
                buses.clear()
                trySend(emptyList())
                launch { delay(REINTENTO_MS); if (!cerrado) conectar() }
            }
        })
    }

    conectar()
    awaitClose {
        cerrado = true
        ws?.close(1000, "salió del mapa")
    }
}

/** Para usar en Compose: lista de buses en vivo (vacía mientras no hay pilotos). */
@Composable
fun rememberBusesEnVivo(): List<BusEnMapaPrueba> {
    val buses by produceState(initialValue = emptyList<BusEnMapaPrueba>()) {
        busesEnVivo().collect { value = it }
    }
    return buses
}
