package com.nery.trivel.feature.mapa.ui

import androidx.compose.ui.graphics.Color
import com.google.android.gms.maps.model.LatLng

// =====================================================================
//  DATOS DE PRUEBA DEL MAPA
//  Líneas, buses y ubicación del usuario inventados.
//  Cuando tengas los datos reales (GPS de choferes por WebSocket, GPS del
//  celular, assets/mapa/lineas.json), reemplaza estas listas.
//  Aquí NO hay lógica de datos.
// =====================================================================

// Una línea de buses. `clave` es el nombre de su carpeta en assets/mapa/imagenes/.
data class LineaMapaPrueba(
    val clave: String,
    val nombre: String,
    val color: Color,       // punto de la etiqueta
    val carpeta: String = clave,   // de dónde salen las imágenes (assets/mapa/imagenes/<carpeta>/)
)

// Copiadas a mano de assets/mapa/lineas.json.
// Ruta Chimaltenango → Ciudad Guatemala.
val lineaVelozPatzunera = LineaMapaPrueba("veloz_patzunera", "Veloz Patzunera", Color(0xFFF2C641))
val lineaFigueroa = LineaMapaPrueba("figueroa", "Figueroa", Color(0xFFD21F1B))
val lineaLaEsperanza = LineaMapaPrueba("la_esperanza", "La Esperanza", Color(0xFF00535A))
val lineaSanAntonio = LineaMapaPrueba("san_antonio", "San Antonio", Color(0xFFEE8A2C))

// Líneas de Antigua Guatemala.
val lineaDorita = LineaMapaPrueba("dorita", "Dorita", Color(0xFF1E6274))
val lineaEsmeralda = LineaMapaPrueba("esmeralda", "Esmeralda", Color(0xFF23403F))
val lineaOrellana = LineaMapaPrueba("azul_antigua", "Orellana", Color(0xFF1D4384))   // carpeta: azul_antigua
val lineaNorma = LineaMapaPrueba("norma", "Norma", Color(0xFF16702E))               // verde, para no confundirla con Figueroa

// Una región con sus líneas (cada card del inicio abre el mapa de su región).
data class RegionMapa(
    val clave: String,
    val nombre: String,
    val lineas: List<LineaMapaPrueba>,
    val centro: LatLng,
)

val regionAntigua = RegionMapa(
    "antigua", "Antigua",
    listOf(lineaDorita, lineaEsmeralda, lineaOrellana, lineaNorma),
    LatLng(14.5573, -90.7337),
)
val regionChimaltenango = RegionMapa(
    "chimaltenango", "Chimaltenango",
    listOf(lineaFigueroa, lineaVelozPatzunera, lineaLaEsperanza, lineaSanAntonio),
    LatLng(14.6600, -90.8180),
)
val regionesMapa = listOf(regionAntigua, regionChimaltenango)
fun regionPorClave(clave: String?) = regionesMapa.firstOrNull { it.clave == clave }

// Un bus en el mapa.
data class BusEnMapaPrueba(
    val id: String,          // identificador único (el marcador se reutiliza por este id)
    val linea: LineaMapaPrueba,
    val posicion: LatLng,
    val rumbo: Float?,       // grados desde el norte, en sentido horario (90 = este). null = sin rumbo
)

// Centro de Antigua (Parque Central): donde arranca la cámara.
val centroMapaPrueba = LatLng(14.5573, -90.7337)
const val ZOOM_INICIAL = 16.2f   // ≥ 16: arranca en el nivel "cerca" (carritos con nombre)

// Ubicación del usuario (punto azul) y radio del círculo punteado, en metros.
val ubicacionUsuarioPrueba = LatLng(14.5566, -90.7330)
const val RADIO_CERCANIA_METROS = 450.0

val busesEnMapaPrueba = listOf(
    // ---- Antigua Guatemala ----
    BusEnMapaPrueba("dor-1", lineaDorita, LatLng(14.5581, -90.7352), 90f),
    BusEnMapaPrueba("dor-2", lineaDorita, LatLng(14.5520, -90.7395), 30f),
    BusEnMapaPrueba("esm-1", lineaEsmeralda, LatLng(14.5583, -90.7345), 270f),   // pegado a dor-1: nombres se acomodan
    BusEnMapaPrueba("esm-2", lineaEsmeralda, LatLng(14.5632, -90.7300), 200f),
    BusEnMapaPrueba("ore-1", lineaOrellana, LatLng(14.5548, -90.7376), 135f),    // cerca del mercado / terminal
    BusEnMapaPrueba("ore-2", lineaOrellana, LatLng(14.5605, -90.7400), null),    // detenido, sin rumbo
    BusEnMapaPrueba("nor-1", lineaNorma, LatLng(14.5595, -90.7318), 0f),
    BusEnMapaPrueba("nor-2", lineaNorma, LatLng(14.5490, -90.7330), 180f),
    // ---- Chimaltenango ----
    BusEnMapaPrueba("fig-1", lineaFigueroa, LatLng(14.6622, -90.8210), 90f),
    BusEnMapaPrueba("fig-2", lineaFigueroa, LatLng(14.6575, -90.8140), 75f),
    BusEnMapaPrueba("vel-1", lineaVelozPatzunera, LatLng(14.6624, -90.8204), 270f),   // pegado a fig-1: nombres se acomodan
    BusEnMapaPrueba("vel-2", lineaVelozPatzunera, LatLng(14.6650, -90.8260), 120f),
    BusEnMapaPrueba("esp-1", lineaLaEsperanza, LatLng(14.6598, -90.8178), 0f),
    BusEnMapaPrueba("esp-2", lineaLaEsperanza, LatLng(14.6540, -90.8090), 60f),
    BusEnMapaPrueba("san-1", lineaSanAntonio, LatLng(14.6632, -90.8170), 180f),
    BusEnMapaPrueba("san-2", lineaSanAntonio, LatLng(14.6585, -90.8235), null),      // detenido, sin rumbo
)
