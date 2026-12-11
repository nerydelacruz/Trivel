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

/** Pasajero conectado cerca de la ruta (lista "Ver personas"). */
data class PasajeroConectado(
    val id: String,
    val nombre: String,
    val minutos: Int,          // hace cuánto se conectó
    val vaA: String,
    val posicion: LatLng,
) {
    /** Metros desde el bus del piloto (de prueba: desde miPosicionPrueba). */
    val metros: Int get() = metrosEntre(posicion, miPosicionPrueba).toInt()
}

val pasajerosConectadosPrueba = listOf(
    PasajeroConectado("u1", "Ana López", 2, "Ciudad Guatemala", LatLng(14.5574, -90.7336)),
    PasajeroConectado("u2", "Carlos Pérez", 5, "Chimaltenango", LatLng(14.5548, -90.7345)),
    PasajeroConectado("u3", "María Xicará", 1, "Ciudad Guatemala", LatLng(14.5590, -90.7318)),
    PasajeroConectado("u4", "José Ajú", 12, "Jocotenango", LatLng(14.5605, -90.7345)),
    PasajeroConectado("u5", "Lucía Morales", 8, "Ciudad Guatemala", LatLng(14.5525, -90.7362)),
    PasajeroConectado("u6", "Pedro Cux", 20, "Chimaltenango", LatLng(14.5622, -90.7300)),
    PasajeroConectado("u7", "Rosa Batz", 3, "Ciudad Guatemala", LatLng(14.5560, -90.7375)),
    PasajeroConectado("u8", "Diego Chávez", 15, "San Lucas", LatLng(14.5665, -90.7268)),
    PasajeroConectado("u9", "Sofía Ramírez", 6, "Ciudad Guatemala", LatLng(14.5490, -90.7390)),
    PasajeroConectado("u10", "Juan Tzoc", 32, "Jocotenango", LatLng(14.5640, -90.7290)),
    PasajeroConectado("u11", "Elena Sicán", 45, "Chimaltenango", LatLng(14.5512, -90.7302)),
)

object TextosBuses {
    const val titulo = "Buses cerca"
    fun subtitulo(n: Int) = "$n en tu ruta"
    const val enTuRuta = "En tu ruta"
    /** Tiempo aproximado a 20 km/h (≈ 333 m por minuto). */
    fun llegaEn(metros: Int): String {
        val min = (metros / 333f).let { kotlin.math.ceil(it).toInt() }.coerceAtLeast(1)
        return "A $min min"
    }
}

object TextosPersonas {
    const val titulo = "Personas conectadas"
    fun subtitulo(n: Int) = "$n cerca de tu ruta"
    const val cerrar = "Cerrar"
    const val volverMapa = "Volver al mapa"
    const val masCerca = "Más cerca"
    fun vanA(lugar: String) = "Va a $lugar"
    fun conectado(min: Int) = when {
        min < 1 -> "Recién conectado"
        min < 60 -> "Hace $min min"
        else -> "Hace ${min / 60} h"
    }
    fun numeroDistancia(m: Int) = if (m < 1000) "${m / 10 * 10}" else "%.1f".format(m / 1000f)
    fun unidadDistancia(m: Int) = if (m < 1000) " m" else " km"
}

object TextosMapaPiloto {
    const val tabBuses = "Buses"
    const val tabPersonas = "Personas"
    const val maximizar = "Mostrar lista"
    const val minimizar = "Ocultar lista"
    const val tituloBuses = "Buses cerca"
    fun detalleBuses(n: Int, cercano: String) = "$n buses en tu ruta · el más cercano a $cercano"
    const val tituloPersonas = "Personas esperando"
    fun detallePersonas(personas: Int, paradas: Int) = "$personas personas en $paradas lugares de tu ruta"
    fun conectadas(n: Int) = "$n conectadas"
    const val cercaDeTuRuta = "cerca de tu ruta"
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
