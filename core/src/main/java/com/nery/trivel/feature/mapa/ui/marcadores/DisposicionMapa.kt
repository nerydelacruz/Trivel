package com.nery.trivel.feature.mapa.ui.marcadores

import android.graphics.PointF
import android.graphics.RectF
import com.google.android.gms.maps.Projection
import com.google.android.gms.maps.model.LatLng
import com.nery.trivel.feature.mapa.ui.BusEnMapaPrueba
import kotlin.math.hypot
import kotlin.math.roundToInt

// =====================================================================
//  QUÉ SE DIBUJA EN EL MAPA Y DÓNDE
//  Solo cálculos de pantalla (no hay datos aquí):
//  nivel según el zoom, imagen según la dirección, grupos y nombres.
//  Sigue diseno/mapa/ESPECIFICACION_MAPA.md, secciones 1, 3, 4 y 5.
// =====================================================================

enum class NivelMapa { Lejos, Medio, Cerca }

/**
 * Nivel según el zoom con histéresis de 0.3: sube al pasar el umbral (13 / 16)
 * y baja solo cuando el zoom cae 0.3 por debajo, para que no parpadee.
 */
fun siguienteNivel(actual: NivelMapa, zoom: Float): NivelMapa {
    val alSubir = when { zoom >= 16f -> NivelMapa.Cerca; zoom >= 13f -> NivelMapa.Medio; else -> NivelMapa.Lejos }
    val alBajar = when { zoom >= 15.7f -> NivelMapa.Cerca; zoom >= 12.7f -> NivelMapa.Medio; else -> NivelMapa.Lejos }
    return when {
        alSubir > actual -> alSubir
        alBajar < actual -> alBajar
        else -> actual
    }
}

/** 0 = arriba de la pantalla, 4 = derecha, 8 = abajo, 12 = izquierda (16 direcciones). */
fun indiceDireccion(rumbo: Float, bearingCamara: Float): Int {
    val relativo = ((rumbo - bearingCamara) % 360f + 360f) % 360f
    return (relativo / 22.5f).roundToInt() % 16
}

/** Varios buses que en pantalla caen juntos. */
class GrupoBuses(val buses: List<BusEnMapaPrueba>) {
    val clave: String = buses.joinToString("|") { it.id }
}

/** Resultado de acomodar todo para la cámara actual. */
class DisposicionMapa(
    val grupos: List<GrupoBuses>,                       // solo grupos de 2 o más
    val agrupados: Set<String>,                         // ids que van dentro de un grupo (su marcador se oculta)
    val etiquetas: Map<String, PosicionEtiqueta>,       // nivel cerca: dónde va cada nombre
    val visibles: Set<String>,                          // ids dentro de lo visible (+20 %)
)

/**
 * Calcula grupos o posiciones de nombres para la cámara actual.
 * @param ancho, alto  tamaño del mapa en píxeles
 * @param densidad     para pasar dp a píxeles
 */
fun calcularDisposicion(
    buses: List<BusEnMapaPrueba>,
    nivel: NivelMapa,
    proyeccion: Projection,
    ancho: Int,
    alto: Int,
    densidad: Float,
    usuario: LatLng,
    seleccionado: String?,
    iconos: IconosBuses,
): DisposicionMapa {
    val puntos = buses.associate { it.id to proyeccion.toScreenLocation(it.posicion).let { p -> PointF(p.x.toFloat(), p.y.toFloat()) } }

    // Solo lo que se ve, con 20 % de margen.
    val mx = ancho * 0.2f
    val my = alto * 0.2f
    val visibles = buses.filter { b ->
        val p = puntos.getValue(b.id)
        p.x in -mx..(ancho + mx) && p.y in -my..(alto + my)
    }

    if (nivel == NivelMapa.Cerca) {
        return DisposicionMapa(emptyList(), emptySet(), acomodarEtiquetas(visibles, puntos, ancho, alto, usuario, seleccionado, iconos), visibles.map { it.id }.toSet())
    }

    // Agrupar de forma voraz en pantalla: radio 70 dp (lejos) o 40 dp (medio).
    val radio = (if (nivel == NivelMapa.Lejos) 70f else 40f) * densidad
    val centros = mutableListOf<PointF>()
    val miembros = mutableListOf<MutableList<BusEnMapaPrueba>>()
    for (b in visibles) {
        val p = puntos.getValue(b.id)
        val i = centros.indexOfFirst { c -> hypot(c.x - p.x, c.y - p.y) < radio }
        if (i >= 0) miembros[i].add(b) else { centros.add(p); miembros.add(mutableListOf(b)) }
    }
    val grupos = miembros.filter { it.size >= 2 }.map { GrupoBuses(it) }
    return DisposicionMapa(grupos, grupos.flatMap { g -> g.buses.map { it.id } }.toSet(), emptyMap(), visibles.map { it.id }.toSet())
}

/**
 * Nombres que nunca se ocultan: cada uno prueba arriba, abajo, arriba +26 dp y abajo +26 dp,
 * y usa la primera posición que no choca ni se sale. Si todas chocan, queda arriba.
 * Se acomodan primero el seleccionado y luego los más cercanos al usuario.
 */
private fun acomodarEtiquetas(
    buses: List<BusEnMapaPrueba>,
    puntos: Map<String, PointF>,
    ancho: Int,
    alto: Int,
    usuario: LatLng,
    seleccionado: String?,
    iconos: IconosBuses,
): Map<String, PosicionEtiqueta> {
    val orden = buses.sortedWith(
        compareBy<BusEnMapaPrueba> { it.id != seleccionado }
            .thenBy { distancia2(it.posicion, usuario) }
    )
    val ocupados = mutableListOf<RectF>()
    val resultado = HashMap<String, PosicionEtiqueta>()
    for (b in orden) {
        val p = puntos.getValue(b.id)
        val elegida = PosicionEtiqueta.entries.firstOrNull { pos ->
            val r = iconos.rectEtiqueta(b.linea.nombre, pos).apply { offset(p.x, p.y) }
            r.left >= 0 && r.top >= 0 && r.right <= ancho && r.bottom <= alto &&
                ocupados.none { RectF.intersects(it, r) }
        } ?: PosicionEtiqueta.Arriba
        ocupados.add(iconos.rectEtiqueta(b.linea.nombre, elegida).apply { offset(p.x, p.y) })
        resultado[b.id] = elegida
    }
    return resultado
}

// Distancia aproximada (solo para ordenar).
private fun distancia2(a: LatLng, b: LatLng): Double {
    val dLat = a.latitude - b.latitude
    val dLng = a.longitude - b.longitude
    return dLat * dLat + dLng * dLng
}
