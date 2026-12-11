package com.nery.trivel.piloto.intro

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nery.trivel.core.ui.theme.FuenteApp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// =====================================================================
//  INTRO (estilo presentación de Tesla)
//  Fondo oscuro, "TRIVEL" y debajo "PILOT" en amarillo.
//  1. Aparece con letras separadas y se juntan.
//  2. Un brillo cruza "TRIVEL", luego "PILOT".
//  3. Llama a onTerminar() → pasa a la pantalla de inicio.
// =====================================================================

private const val PALABRA_1A = "Tri"
private const val PALABRA_1B = "vel"
private const val PALABRA_2 = "PILOTO"

private val Fondo = Color(0xFF0E0F12)
private val Amarillo = Color(0xFFF2C641)
private val Suave = CubicBezierEasing(0.22f, 1f, 0.36f, 1f) // sale rápido y frena suave

@Composable
fun IntroPilotoScreen(
    onTerminar: () -> Unit,
    animar: Boolean = true, // false = se ve el resultado final (para el Preview)
) {
    val aparecer = remember { Animatable(if (animar) 0f else 1f) }
    val brillo1 = remember { Animatable(if (animar) 0f else 1f) }
    val brillo2 = remember { Animatable(if (animar) 0f else 1f) }

    LaunchedEffect(Unit) {
        if (!animar) return@LaunchedEffect
        delay(200)
        aparecer.animateTo(1f, tween(1100, easing = Suave))
        launch { brillo1.animateTo(1f, tween(800, easing = LinearEasing)) }
        delay(550)
        brillo2.animateTo(1f, tween(700, easing = LinearEasing))
        delay(500)
        onTerminar()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Fondo),
        contentAlignment = Alignment.Center,
    ) {
        // Mismo logo que la pantalla de inicio: "Tri" amarillo + "vel" blanco · PILOTO
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = Amarillo)) { append(PALABRA_1A) }
                    withStyle(SpanStyle(color = Color.White)) { append(PALABRA_1B) }
                },
                fontFamily = FuenteApp,
                fontWeight = FontWeight.SemiBold,
                fontSize = 56.sp,
                letterSpacing = (12 - 12 * aparecer.value).sp, // de separadas a juntas
                modifier = Modifier
                    .graphicsLayer { alpha = aparecer.value }
                    .brillo(brillo1.value),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                PALABRA_2,
                color = Amarillo,
                fontFamily = FuenteApp,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                letterSpacing = (9 - 6 * aparecer.value).sp,
                modifier = Modifier
                    .padding(bottom = 14.dp)
                    .graphicsLayer { alpha = aparecer.value }
                    .brillo(brillo2.value),
            )
        }
    }
}

/**
 * Brillo que cruza el texto de izquierda a derecha.
 * progreso: 0 = antes de la palabra, 1 = ya pasó.
 * Solo pinta sobre las letras (BlendMode.SrcAtop).
 */
private fun Modifier.brillo(progreso: Float) = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        if (progreso <= 0f || progreso >= 1f) return@drawWithContent
        val banda = size.width * 0.35f
        val x = -banda + progreso * (size.width + banda * 2)
        drawRect(
            brush = Brush.linearGradient(
                0f to Color.Transparent,
                0.5f to Color.White.copy(alpha = 0.9f),
                1f to Color.Transparent,
                start = Offset(x - banda, 0f),
                end = Offset(x + banda, size.height * 0.4f), // un poco inclinado
            ),
            blendMode = BlendMode.SrcAtop,
        )
    }

@Preview(showSystemUi = true)
@Composable
private fun VistaPreviaIntro() {
    IntroPilotoScreen(onTerminar = {}, animar = false)
}
