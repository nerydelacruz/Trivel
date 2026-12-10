package com.nery.trivel.piloto.inicio

import android.location.Location
import com.nery.trivel.core.red.ServidorTrivel
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject

// =====================================================================
//  ENVÍO DE UBICACIÓN (app del piloto)
//  Manda cada ubicación a trivel-bakend por ws://.../ws/piloto.
//  Al cerrar la conexión, el servidor quita el bus del mapa de los pasajeros.
// =====================================================================

class EnvioUbicacion(private val url: String = ServidorTrivel.WS_PILOTO) {

    private val cliente = OkHttpClient()
    @Volatile private var ws: WebSocket? = null

    private fun conectar(): WebSocket =
        cliente.newWebSocket(Request.Builder().url(url).build(), object : WebSocketListener() {
            // Si se cae (sin servidor / sin señal), el próximo envío vuelve a conectar
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (ws === webSocket) ws = null
            }
            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (ws === webSocket) ws = null
            }
        }).also { ws = it }

    /** busId: identifica este bus · linea: clave ("dorita") · rumbo: último rumbo válido */
    fun enviar(busId: String, linea: String, l: Location, rumbo: Float) {
        val json = JSONObject()
            .put("busId", busId)
            .put("linea", linea)
            .put("lat", l.latitude)
            .put("lng", l.longitude)
            .put("rumbo", rumbo.toDouble())
            .put("velocidad", l.speed.toDouble())
            .put("hora", l.time)
        (ws ?: conectar()).send(json.toString())
    }

    /** Terminar ruta: el bus desaparece del mapa de los pasajeros. */
    fun cerrar() {
        ws?.close(1000, "fin de ruta")
        ws = null
    }
}
