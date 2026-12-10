package com.nery.trivel.home.bus3d

import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.google.android.filament.View
import io.github.sceneview.math.Position
import io.github.sceneview.utils.worldToScreen
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

// =====================================================================
//  ESTELAS (sección 6) Y HALOS DE LOS FAROS
//  Se dibujan en 2D encima de la vista 3D, proyectando puntos del bus a
//  la pantalla con la misma cámara.
// =====================================================================

// (x, y, curva, retraso) en coordenadas locales del bus.
private val ORIGENES_ESTELA = arrayOf(
    floatArrayOf(1.5f, 0.35f, +1f, 0f), floatArrayOf(1.55f, 1.25f, -1f, 0.15f),
    floatArrayOf(1.5f, 2.2f, +1f, 0.05f), floatArrayOf(1.3f, 3.05f, -1f, 0.2f),
    floatArrayOf(0.5f, 3.45f, +1f, 0.1f), floatArrayOf(-0.5f, 3.45f, -1f, 0.25f),
    floatArrayOf(-1.3f, 3.05f, +1f, 0.05f), floatArrayOf(-1.5f, 2.2f, -1f, 0.18f),
    floatArrayOf(-1.55f, 1.25f, +1f, 0.08f), floatArrayOf(-1.5f, 0.35f, -1f, 0.22f),
)

@Composable
fun rememberHaloFaro(): ImageBitmap? {
    val context = LocalContext.current
    return remember {
        runCatching {
            context.assets.open("models/texturas/halo_faro.png").use { BitmapFactory.decodeStream(it) }.asImageBitmap()
        }.getOrNull()
    }
}

/** Convierte un punto local del bus a coordenadas de pantalla (píxeles de la vista 3D). */
private fun View.proyectar(e: EstadoBus, lx: Float, ly: Float, lz: Float): Offset? {
    val yaw = Math.toRadians(YAW_GRADOS.toDouble())
    val c = cos(yaw).toFloat()
    val s = sin(yaw).toFloat()
    val k = ESCALA_BUS
    val wx = (lx * c + lz * s) * k + e.x
    val wz = (-lx * s + lz * c) * k + e.z
    return worldToScreen(Position(wx, ly * k, wz))?.let { Offset(it.x, it.y) }
}

private fun clamp01(v: Float) = v.coerceIn(0f, 1f)

fun DrawScope.dibujarEstelas(view: View, e: EstadoBus, colorImpar: Color) {
    if (e.estelaAlfa <= 0f || e.alfa3D <= 0f) return
    val escala = size.width / ANCHO_DISENO
    val fuga = view.proyectar(e, 0f, 1.6f, -60f) ?: return

    ORIGENES_ESTELA.forEachIndexed { i, (x, y, curva, retraso) ->
        val origen = view.proyectar(e, x * 0.95f, y, -3.6f) ?: return@forEachIndexed
        val dx = fuga.x - origen.x
        val dy = fuga.y - origen.y
        val distancia = hypot(dx, dy)
        if (distancia < 1f) return@forEachIndexed
        val ux = dx / distancia
        val uy = dy / distancia

        val largo = minOf(e.estelaLargo * escala, distancia)
        val p = clamp01(e.estelaRecogida * 1.3f - retraso)
        val inicio = Offset(origen.x + ux * largo * p, origen.y + uy * largo * p)
        val fin = Offset(origen.x + ux * largo, origen.y + uy * largo)
        if ((fin - inicio).getDistance() < 1f) return@forEachIndexed

        // Curva cuadrática con desvío lateral.
        val desvio = curva * largo * 0.12f
        val medio = Offset((inicio.x + fin.x) / 2f - uy * desvio, (inicio.y + fin.y) / 2f + ux * desvio)
        val camino = Path().apply {
            moveTo(inicio.x, inicio.y)
            quadraticTo(medio.x, medio.y, fin.x, fin.y)
        }
        val color = if (i % 2 == 0) Color.White else colorImpar
        val alfa = 0.9f * e.estelaAlfa * (1f - 0.6f * p) * e.alfa3D
        drawPath(
            camino,
            brush = Brush.linearGradient(listOf(color, color.copy(alpha = 0f)), inicio, fin),
            alpha = alfa,
            style = Stroke(width = (if (i % 2 == 0) 3.2f else 2f) * escala, cap = StrokeCap.Round),
        )
    }
}

fun DrawScope.dibujarHalos(view: View, e: EstadoBus, alturaFaros: Float, halo: ImageBitmap?) {
    if (halo == null || e.destello <= 0f) return
    for (lado in floatArrayOf(-0.9f, 0.9f)) {
        val centro = view.proyectar(e, lado, alturaFaros, 2.95f) ?: continue
        val borde = view.proyectar(e, lado + 0.65f, alturaFaros, 2.95f) ?: continue
        val radio = (borde - centro).getDistance().coerceAtLeast(4f)
        val lado2 = (radio * 2).toInt()
        drawImage(
            halo,
            dstOffset = IntOffset((centro.x - radio).toInt(), (centro.y - radio).toInt()),
            dstSize = IntSize(lado2, lado2),
            alpha = clamp01(e.destello * e.alfa3D),
        )
    }
}
