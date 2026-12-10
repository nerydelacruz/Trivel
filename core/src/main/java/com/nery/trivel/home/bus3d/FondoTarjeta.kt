package com.nery.trivel.home.bus3d

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.nery.trivel.home.ColoresBus

// Medidas del diseño original (diseno/buses/fondos/card_*.svg).
const val ANCHO_DISENO = 342f
const val ALTO_DISENO = 420f

/**
 * Fondo de la tarjeta: las mismas formas de los SVG, dibujadas en código para que
 * los colores pasen de un bus al otro con un fundido de 500 ms.
 */
@Composable
fun FondoTarjeta(colores: ColoresBus, modifier: Modifier = Modifier) {
    val fundido = tween<Color>(500)
    val principal by animateColorAsState(colores.principal, fundido, label = "principal")
    val claro by animateColorAsState(colores.claro, fundido, label = "claro")
    val oscuro by animateColorAsState(colores.oscuro, fundido, label = "oscuro")
    val acento by animateColorAsState(colores.acento, fundido, label = "acento")

    Canvas(modifier) {
        val s = size.width / ANCHO_DISENO
        withTransform({ scale(s, s, pivot = Offset.Zero) }) {
            dibujarFondo(principal, claro, oscuro, acento)
        }
    }
}

private fun DrawScope.rectRedondo(color: Color, x: Float, y: Float, w: Float, h: Float, r: Float, alfa: Float = 1f) =
    drawRoundRect(color, Offset(x, y), Size(w, h), CornerRadius(r, r), alpha = alfa)

private fun DrawScope.dibujarFondo(principal: Color, claro: Color, oscuro: Color, acento: Color) {
    drawRect(principal, size = Size(ANCHO_DISENO, ALTO_DISENO))

    // forma de ventana (píldora)
    rotate(-18f, pivot = Offset(314f, 5f)) { rectRedondo(claro, 214f, -120f, 200f, 250f, 96f) }

    // rueda
    drawCircle(oscuro, 96f, Offset(26f, 404f))
    drawCircle(claro, 38f, Offset(26f, 404f))

    // franja diagonal y filete
    rotate(-12f, pivot = Offset(171f, 259f)) { rectRedondo(oscuro, -80f, 236f, 500f, 46f, 23f) }
    rotate(-12f, pivot = Offset(171f, 296f)) { rectRedondo(acento, -80f, 292f, 500f, 9f, 4.5f, alfa = 0.55f) }

    // panel donde se para el bus
    rectRedondo(claro, 16f, 214f, 310f, 128f, 28f, alfa = 0.5f)

    // luces de cabina
    for (cx in floatArrayOf(258f, 276f, 294f)) drawCircle(acento, 5f, Offset(cx, 200f))

    // chevrones de la defensa
    val chevrones = Path().apply {
        moveTo(34f, 228f); relativeLineTo(12f, 12f); relativeLineTo(-12f, 12f)
        moveTo(50f, 228f); relativeLineTo(12f, 12f); relativeLineTo(-12f, 12f)
    }
    drawPath(chevrones, claro, style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}
