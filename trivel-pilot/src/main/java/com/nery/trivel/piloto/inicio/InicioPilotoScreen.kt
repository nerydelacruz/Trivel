package com.nery.trivel.piloto.inicio

import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import android.provider.Settings
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.runtime.remember
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.ChevronsRight
import com.composables.icons.lucide.Lucide
import com.nery.trivel.core.ui.theme.FuenteApp

// =====================================================================
//  INICIO DEL PILOTO
//  ┌───────────────────────┐
//  │ Trivel  PILOTO        │  ← logo + lema
//  │ Tu ruta, a la vista.  │
//  │                       │
//  │   (bus amarillo)      │  ← BusBienvenida3D (despierta + bucle)
//  │                       │
//  │ [   Comenzar  »»   ]  │
//  │ ¿Ya tienes cuenta? …  │
//  └───────────────────────┘
// =====================================================================

// Colores del tono oscuro (diseno/bienvenida/colores.json). Amarillo = color principal de Trivel.
private val Fondo = Color(0xFF1E2128)
private val Amarillo = Color(0xFFF2C641)
private val TextoBoton = Color(0xFF17181B)
private val TextoTenue = Color(0x99FFFFFF)
private val DegradadoTexto = Color(0xFF08090C)

// ---- TIEMPOS (ms) — ajústalos aquí ----
private const val FADE_TEXTOS = 900          // cuánto tarda en aparecer cada bloque
private const val RETRASO_ENTRE_BLOQUES = 250 // logo → botón

@Composable
fun InicioPilotoScreen(
    onComenzar: () -> Unit,
    onIniciarSesion: () -> Unit,   // abre la ventana de Google
    ingresando: Boolean = false,    // mientras Google responde
    error: String? = null,          // si el ingreso falló
) {
    // Los textos esperan a que el bus termine de "despertar".
    var mostrarTextos by rememberSaveable { mutableStateOf(false) }
    // Si el teléfono tiene "Quitar animaciones", se muestra directo el final.
    val context = LocalContext.current
    val sinAnimaciones = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    // Se decide una sola vez: al volver a esta pantalla (textos ya vistos) no se repite el despertar.
    val saltar = remember { sinAnimaciones || mostrarTextos }
    val alfaLogo by animateFloatAsState(if (mostrarTextos) 1f else 0f, tween(FADE_TEXTOS), label = "logo")
    val alfaBoton by animateFloatAsState(if (mostrarTextos) 1f else 0f, tween(FADE_TEXTOS, RETRASO_ENTRE_BLOQUES), label = "boton")

    Box(
        Modifier
            .fillMaxSize()
            .background(Fondo)
    ) {
        // FONDO: el bus 3D despierta y se queda vivo en bucle (todo en 3D, sin cambio brusco).
        if (LocalInspectionMode.current) {
            LaunchedEffect(Unit) { mostrarTextos = true }
        } else {
            BusBienvenida3D(saltarEntrada = saltar, onTextos = { mostrarTextos = true })
        }

        // Degradado (arriba y abajo) para que se lean los textos. Valores de ESPECIFICACION.md.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.00f to DegradadoTexto.copy(alpha = 0.75f),
                        0.24f to Color.Transparent,
                        0.52f to Color.Transparent,
                        0.66f to DegradadoTexto.copy(alpha = 0.78f),
                        1.00f to DegradadoTexto.copy(alpha = 0.95f),
                    )
                )
        )

        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 28.dp)
        ) {
            Spacer(Modifier.height(56.dp))
            Column(Modifier.graphicsLayer { alpha = alfaLogo }) {
                Logo()
                Spacer(Modifier.height(14.dp))
                Text(TextosInicio.lema1, color = Color.White.copy(alpha = 0.78f), fontFamily = FuenteApp, fontSize = 16.sp)
                Text(TextosInicio.lema2, color = Color.White.copy(alpha = 0.78f), fontFamily = FuenteApp, fontSize = 16.sp)
            }

            Spacer(Modifier.weight(1f)) // aquí se ve el espacio de la imagen

            Column(Modifier.graphicsLayer { alpha = alfaBoton }) {
                if (error != null) {
                    Text(
                        error,
                        color = Color.White,
                        fontFamily = FuenteApp,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                    )
                }
                BotonComenzar(onComenzar)
                Spacer(Modifier.height(20.dp))
                EnlaceCuenta(onIniciarSesion, ingresando)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun Logo() {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(color = Amarillo)) { append(TextosInicio.marcaResaltada) }
                withStyle(SpanStyle(color = Color.White)) { append(TextosInicio.marcaResto) }
            },
            fontFamily = FuenteApp,
            fontWeight = FontWeight.SemiBold,
            fontSize = 56.sp,
        )
        Spacer(Modifier.width(10.dp))
        Text(
            TextosInicio.etiqueta,
            color = Amarillo,
            fontFamily = FuenteApp,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            letterSpacing = 3.sp,
            modifier = Modifier.padding(bottom = 14.dp),
        )
    }
}

@Composable
private fun BotonComenzar(onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(50))
            .background(Amarillo)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(TextosInicio.boton, color = TextoBoton, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold, fontSize = 19.sp)
        Spacer(Modifier.width(18.dp))
        Icon(Lucide.ChevronsRight, contentDescription = null, tint = TextoBoton.copy(alpha = 0.6f), modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun EnlaceCuenta(onClick: () -> Unit, ingresando: Boolean) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        if (ingresando) {
            Text(TextosInicio.ingresando, color = TextoTenue, fontFamily = FuenteApp, fontSize = 15.sp)
            return@Row
        }
        Text(TextosInicio.preguntaCuenta, color = TextoTenue, fontFamily = FuenteApp, fontSize = 15.sp)
        Text(
            TextosInicio.enlaceCuenta,
            color = Amarillo,
            fontFamily = FuenteApp,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            modifier = Modifier.clickable(onClick = onClick),
        )
    }
}

@Preview(showSystemUi = true, backgroundColor = 0xFF0B0D0E, showBackground = true)
@Composable
private fun VistaPreviaInicioPiloto() {
    InicioPilotoScreen(onComenzar = {}, onIniciarSesion = {})
}

@Preview(showSystemUi = true, backgroundColor = 0xFF0B0D0E, showBackground = true)
@Composable
private fun VistaPreviaInicioPilotoError() {
    InicioPilotoScreen(onComenzar = {}, onIniciarSesion = {}, error = "No se completó el ingreso.")
}
