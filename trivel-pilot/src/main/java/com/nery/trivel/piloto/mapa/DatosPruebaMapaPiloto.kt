package com.nery.trivel.piloto.mapa

import com.google.android.gms.maps.model.LatLng
import com.nery.trivel.feature.mapa.ui.BusEnMapaPrueba
import com.nery.trivel.feature.mapa.ui.busesEnMapaPrueba
import kotlin.math.cos
import kotlin.math.sqrt

// =====================================================================
//  DATOS DE PRUEBA DEL MAPA DEL PILOTO (Antigua Guatemala)
//  LÓGICA: aquí entran los buses y las personas reales.
// =====================================================================

enum class TabMapa { Buses, Personas }


/** Grupo de personas esperando en un punto, y a dónde quieren ir. */
data class PersonasPrueba(val id: String, val cantidad: Int, val lugar: String, val vanA: String, val posicion: LatLng)

/** Dónde va el bus del piloto ahora. */
val miPosicionPrueba = LatLng(14.5566, -90.7330)

/** Ruta del piloto (línea amarilla). */
val rutaPrueba = listOf(
    LatLng(14.5490, -90.7390),
    LatLng(14.5525, -90.7362),
    LatLng(14.5548, -90.7345),
    miPosicionPrueba,
    LatLng(14.5590, -90.7318),
    LatLng(14.5622, -90.7300),
    LatLng(14.5665, -90.7268),
)

/** Buses del mapa: los mismos de core (con su ícono 3D), solo los de Antigua. */
val busesMapaPiloto: List<BusEnMapaPrueba> = busesEnMapaPrueba.filter { it.posicion.latitude < 14.6 }

/** Distancia aproximada en metros (suficiente para textos de prueba). */
fun metrosEntre(a: LatLng, b: LatLng): Double {
    val dLat = (a.latitude - b.latitude) * 111_320.0
    val dLng = (a.longitude - b.longitude) * 111_320.0 * cos(Math.toRadians(a.latitude))
    return sqrt(dLat * dLat + dLng * dLng)
}

val personasPrueba = listOf(
    PersonasPrueba("p1", 5, "El Calvario", "Ciudad Guatemala", LatLng(14.5525, -90.7362)),
    PersonasPrueba("p2", 3, "Mercado", "Chimaltenango", LatLng(14.5560, -90.7375)),
    PersonasPrueba("p3", 8, "San Felipe", "Ciudad Guatemala", LatLng(14.5622, -90.7300)),
    PersonasPrueba("p4", 2, "La Merced", "Jocotenango", LatLng(14.5605, -90.7345)),
)

object TextosMapaPiloto {
    const val tabBuses = "Buses"
    const val tabPersonas = "Personas"
    const val tituloBuses = "Buses cerca"
    fun detalleBuses(n: Int, cercano: String) = "$n buses en tu ruta · el más cercano a $cercano"
    const val tituloPersonas = "Personas esperando"
    fun detallePersonas(personas: Int, paradas: Int) = "$personas personas en $paradas lugares de tu ruta"
    const val botonBuses = "Ver buses"
    const val botonPersonas = "Ver personas"
    fun vanA(lugar: String) = "Van a $lugar"

    // Botones de arriba y ventana para apagar la ubicación
    const val regresar = "Regresar"
    const val apagarUbicacion = "Apagar geolocalización"
    const val encenderUbicacion = "Encender geolocalización"
    const val tituloApagar = "¿Apagar la geolocalización?"
    const val detalleApagar = "Los pasajeros dejarán de ver tu bus en el mapa hasta que la vuelvas a encender."
    const val botonApagar = "Apagar geolocalización"
}

/** Estilo oscuro del mapa (negro y gris, como la referencia). */
const val ESTILO_MAPA_OSCURO = """
[
  {"elementType":"geometry","stylers":[{"color":"#16181d"}]},
  {"elementType":"labels.icon","stylers":[{"visibility":"off"}]},
  {"elementType":"labels.text.fill","stylers":[{"color":"#6b7078"}]},
  {"elementType":"labels.text.stroke","stylers":[{"color":"#16181d"}]},
  {"featureType":"administrative","elementType":"geometry","stylers":[{"color":"#2a2e37"}]},
  {"featureType":"landscape.man_made","elementType":"geometry","stylers":[{"color":"#1e2128"}]},
  {"featureType":"poi","stylers":[{"visibility":"off"}]},
  {"featureType":"road","elementType":"geometry","stylers":[{"color":"#2a2e37"}]},
  {"featureType":"road","elementType":"labels.text.fill","stylers":[{"color":"#8a8f98"}]},
  {"featureType":"road.arterial","elementType":"geometry","stylers":[{"color":"#33373f"}]},
  {"featureType":"road.highway","elementType":"geometry","stylers":[{"color":"#3d424c"}]},
  {"featureType":"transit","stylers":[{"visibility":"off"}]},
  {"featureType":"water","elementType":"geometry","stylers":[{"color":"#0b0c0f"}]}
]
"""
