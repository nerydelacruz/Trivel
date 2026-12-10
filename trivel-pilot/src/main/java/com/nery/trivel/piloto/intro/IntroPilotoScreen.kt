package com.nery.trivel.piloto.intro

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.font.FontWeight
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

private const val PALABRA_1 = "TRIVEL"
private const val PALABRA_2 = "PILOT"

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
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                PALABRA_1,
                color = Amarillo,
                fontFamily = FuenteApp,
                fontWeight = FontWeight.Medium,
                fontSize = 44.sp,
                letterSpacing = (24 - 12 * aparecer.value).sp, // de muy separadas a juntas
                modifier = Modifier
                    .graphicsLayer { alpha = aparecer.value }
                    .brillo(brillo1.value),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                PALABRA_2,
                color = Amarillo.copy(alpha = 0.85f),
                fontFamily = FuenteApp,
                fontWeight = FontWeight.Light,
                fontSize = 16.sp,
                letterSpacing = (16 - 6 * aparecer.value).sp,
                modifier = Modifier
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
