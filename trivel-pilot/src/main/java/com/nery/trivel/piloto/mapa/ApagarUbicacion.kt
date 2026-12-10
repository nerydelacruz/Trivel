package com.nery.trivel.piloto.mapa

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.ChevronLeft
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.MapPinOff
import com.composables.icons.lucide.Power
import com.nery.trivel.core.ui.theme.FuenteApp

// =====================================================================
//  BOTONES DE ARRIBA + VENTANA "APAGAR GEOLOCALIZACIÓN"
//
//   (‹)                       (⏻)      ← botones circulares sobre el mapa
//
//        ┌──────────────────────┐
//        │        ( 📍 )        │      ← círculo amarillo
//        │ ¿Apagar la ubicación?│
//        │   ◯ mapa con ruta    │
//        │ [ Apagar geolocaliz. ]│     ← único botón
//        └──────────────────────┘
//  Tocar fuera de la tarjeta (o atrás) la cierra sin apagar.
// =====================================================================

private val Amarillo = Color(0xFFF2C641)
private val Negro = Color(0xFF0E0F12)
private val Tarjeta = Color(0xF21E2128)        // panel casi opaco
private val FondoBoton = Color(0x8C2A2E37)     // gris translúcido (como la referencia)
private val TextoTenue = Color(0x99FFFFFF)

/** Botón redondo translúcido sobre el mapa (‹ regresar, ⏻ apagar). */
@Composable
fun BotonCircularMapa(
    icono: ImageVector,
    descripcion: String,
    modifier: Modifier = Modifier,
    encendido: Boolean? = null,   // solo el de apagar: punto amarillo = compartiendo ubicación
    onClick: () -> Unit,
) {
    Box(modifier.size(56.dp)) {
        Box(
            Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(FondoBoton)
                .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icono, contentDescription = descripcion,
                tint = if (encendido == false) TextoTenue else Color.White,
                modifier = Modifier.size(24.dp),
            )
        }
        if (encendido == true) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 6.dp)
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(Amarillo)
                    .border(2.dp, Negro, CircleShape)
            )
        }
    }
}

/** Fila de arriba: regresar (izquierda) y apagar/encender ubicación (derecha). */
@Composable
fun BarraSuperiorMapa(
    compartiendo: Boolean,
    onVolver: () -> Unit,
    onApagar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxWidth()) {
        BotonCircularMapa(Lucide.ChevronLeft, TextosMapaPiloto.regresar, onClick = onVolver)
        BotonCircularMapa(
            Lucide.Power,
            if (compartiendo) TextosMapaPiloto.apagarUbicacion else TextosMapaPiloto.encenderUbicacion,
            modifier = Modifier.align(Alignment.TopEnd),
            encendido = compartiendo,
            onClick = onApagar,
        )
    }
}

/** Ventana para apagar la geolocalización (fondo oscurecido + tarjeta centrada). */
@Composable
fun DialogoApagarUbicacion(
    visible: Boolean,
    onApagar: () -> Unit,
    onCerrar: () -> Unit,
) {
    val sinEfecto = remember { MutableInteractionSource() }

    // Fondo oscurecido: tocarlo cierra la ventana
    AnimatedVisibility(visible, enter = fadeIn(tween(200)), exit = fadeOut(tween(200))) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
                .clickable(interactionSource = sinEfecto, indication = null, onClick = onCerrar)
        )
    }

    // Tarjeta
    AnimatedVisibility(
        visible,
        enter = fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 0.92f),
        exit = fadeOut(tween(160)) + scaleOut(tween(160), targetScale = 0.95f),
        modifier = Modifier.fillMaxSize(),
    ) {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(36.dp))
                    .background(Tarjeta)
                    .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(36.dp))
                    .clickable(interactionSource = sinEfecto, indication = null) { } // no cierra al tocar la tarjeta
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Círculo amarillo con ícono
                Box(
                    Modifier.size(72.dp).clip(CircleShape).background(Amarillo),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Lucide.MapPinOff, contentDescription = null, tint = Negro, modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.height(20.dp))

                Text(
                    TextosMapaPiloto.tituloApagar,
                    color = Color.White, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold,
                    fontSize = 21.sp, lineHeight = 27.sp, textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    TextosMapaPiloto.detalleApagar,
                    color = TextoTenue, fontFamily = FuenteApp, fontSize = 14.sp,
                    lineHeight = 20.sp, textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(22.dp))

                MapaRutaCircular(Modifier.size(168.dp))
                Spacer(Modifier.height(26.dp))

                // Único botón
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Amarillo)
                        .clickable(onClick = onApagar),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        TextosMapaPiloto.botonApagar,
                        color = Negro, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold, fontSize = 16.sp,
                    )
                }
            }
        }
    }
}

/** Ilustración: mapa oscuro redondo con calles y una ruta amarilla con paradas. */
@Composable
private fun MapaRutaCircular(modifier: Modifier = Modifier) {
    Canvas(
        modifier
            .clip(CircleShape)
            .background(Color(0xFF16181D))
            .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
    ) {
        val w = size.width
        val h = size.height
        val calle = Color(0xFF2E323B)
        val calleFina = Color(0xFF23262D)

        // Calles (cuadrícula algo torcida, siempre igual)
        val verticales = listOf(0.12f, 0.27f, 0.41f, 0.58f, 0.73f, 0.88f)
        val horizontales = listOf(0.15f, 0.31f, 0.47f, 0.62f, 0.79f, 0.92f)
        verticales.forEachIndexed { i, x ->
            drawLine(if (i % 2 == 0) calle else calleFina, Offset(w * x, 0f), Offset(w * (x + 0.06f), h), strokeWidth = if (i % 2 == 0) 3f else 2f)
        }
        horizontales.forEachIndexed { i, y ->
            drawLine(if (i % 2 == 1) calle else calleFina, Offset(0f, h * y), Offset(w, h * (y - 0.05f)), strokeWidth = if (i % 2 == 1) 3f else 2f)
        }

        // Ruta amarilla
        val puntos = listOf(
            Offset(0.10f, 0.72f), Offset(0.30f, 0.66f), Offset(0.38f, 0.45f), Offset(0.52f, 0.55f),
            Offset(0.62f, 0.34f), Offset(0.74f, 0.52f), Offset(0.94f, 0.40f),
        ).map { Offset(it.x * w, it.y * h) }
        val ruta = Path().apply {
            moveTo(puntos.first().x, puntos.first().y)
            puntos.drop(1).forEach { lineTo(it.x, it.y) }
        }
        drawPath(ruta, Amarillo.copy(alpha = 0.22f), style = Stroke(width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(ruta, Amarillo, style = Stroke(width = 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))

        // Paradas con brillo
        listOf(puntos[1], puntos[3], puntos[5]).forEach { p ->
            drawCircle(Amarillo.copy(alpha = 0.25f), radius = 13f, center = p)
            drawCircle(Amarillo, radius = 6f, center = p)
        }

        // Etiquetas azules de tiempo (como la referencia)
        val azul = Color(0xFF3D7BFF)
        listOf(Offset(0.56f, 0.18f), Offset(0.20f, 0.80f), Offset(0.70f, 0.66f)).forEach { f ->
            drawRoundRect(azul, topLeft = Offset(f.x * w, f.y * h), size = Size(w * 0.12f, h * 0.06f), cornerRadius = CornerRadius(6f))
        }

        // Inicio de la ruta: flecha blanca
        val inicio = puntos.first()
        drawCircle(Color.White, radius = 7f, center = inicio)
        drawCircle(Negro, radius = 3f, center = inicio)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0E0F12, widthDp = 390, heightDp = 844, name = "Apagar ubicación")
@Composable
private fun PreviewDialogoApagar() {
    Box(Modifier.fillMaxSize().background(Color(0xFF16181D))) {
        BarraSuperiorMapa(compartiendo = true, onVolver = {}, onApagar = {}, modifier = Modifier.padding(16.dp))
        DialogoApagarUbicacion(visible = true, onApagar = {}, onCerrar = {})
    }
}
