package com.nery.trivel.piloto.elegirbus.lugares

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.MapPin
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.X
import com.nery.trivel.core.ui.theme.FuenteApp
import kotlinx.coroutines.delay

// =====================================================================
//  BUSCAR UN LUGAR (como el buscador de Google Maps)
//  ┌─────────────────────────┐
//  │ [✕]  ¿De dónde sale?    │
//  │ [🔍 antigua           ] │
//  │ 📍 Antigua Guatemala    │
//  │    Sacatepéquez         │
//  │ 📍 Antigua Guatemala…   │
//  └─────────────────────────┘
// =====================================================================

private val Fondo = Color(0xFF0E0F12)
private val ColorCampo = Color(0xFF2A2E37)
private val Amarillo = Color(0xFFF2C641)
private val TextoTenue = Color(0x99FFFFFF)
private val Rojo = Color(0xFFFF6B6B)

private const val ESPERA_ESCRIBIR = 350L // ms sin escribir antes de buscar (ahorra búsquedas)

/** Lugares para las vistas previas (en el teléfono se usa Google). */
private val lugaresDePrueba = listOf(
    Lugar("1", "Antigua Guatemala", "Sacatepéquez, Guatemala"),
    Lugar("2", "Ciudad de Guatemala", "Guatemala"),
    Lugar("3", "Chimaltenango", "Guatemala"),
    Lugar("4", "San Miguel Dueñas", "Sacatepéquez, Guatemala"),
)

@Composable
fun BuscarLugarScreen(
    titulo: String,
    valorInicial: String,
    onElegir: (Lugar) -> Unit,
    onCerrar: () -> Unit,
) {
    BackHandler(onBack = onCerrar)
    val context = LocalContext.current
    val enPreview = LocalInspectionMode.current
    val buscador = remember { if (enPreview) null else runCatching { BuscadorLugares(context) }.getOrNull() }

    var texto by remember { mutableStateOf(valorInicial) }
    var resultados by remember { mutableStateOf(if (enPreview) lugaresDePrueba else emptyList()) }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }

    // Busca cuando el piloto deja de escribir un momento.
    LaunchedEffect(texto) {
        if (enPreview) return@LaunchedEffect
        error = false
        if (texto.length < 2) { resultados = emptyList(); return@LaunchedEffect }
        delay(ESPERA_ESCRIBIR)
        cargando = true
        val r = runCatching { buscador?.buscar(texto) ?: error("sin buscador") }
        cargando = false
        r.onSuccess { resultados = it }.onFailure { error = true; resultados = emptyList() }
    }

    val foco = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { foco.requestFocus() } }

    Column(
        Modifier
            .fillMaxSize()
            .background(Fondo)
            .systemBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(ColorCampo).clickable(onClick = onCerrar),
                contentAlignment = Alignment.Center,
            ) { Icon(Lucide.X, contentDescription = "Cerrar", tint = Color.White, modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.width(16.dp))
            Text(titulo, color = Color.White, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold, fontSize = 20.sp)
        }
        Spacer(Modifier.height(20.dp))

        // Campo de búsqueda
        Row(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(ColorCampo)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Lucide.Search, contentDescription = null, tint = TextoTenue, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f)) {
                if (texto.isEmpty()) Text(TextosLugar.ejemplo, color = Color.White.copy(alpha = 0.35f), fontFamily = FuenteApp, fontSize = 15.sp)
                BasicTextField(
                    value = texto,
                    onValueChange = { texto = it },
                    singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontFamily = FuenteApp, fontSize = 16.sp),
                    cursorBrush = SolidColor(Amarillo),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search, capitalization = KeyboardCapitalization.Words),
                    modifier = Modifier.fillMaxWidth().focusRequester(foco),
                )
            }
            when {
                cargando -> CircularProgressIndicator(color = Amarillo, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                texto.isNotEmpty() -> Icon(
                    Lucide.X, contentDescription = "Borrar", tint = TextoTenue,
                    modifier = Modifier.size(18.dp).clickable { texto = "" },
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        if (error) {
            Text(TextosLugar.error, color = Rojo, fontFamily = FuenteApp, fontSize = 14.sp, modifier = Modifier.padding(vertical = 8.dp))
        } else if (!cargando && texto.length >= 2 && resultados.isEmpty() && !enPreview) {
            Text(TextosLugar.sinResultados, color = TextoTenue, fontFamily = FuenteApp, fontSize = 14.sp, modifier = Modifier.padding(vertical = 8.dp))
        }

        // Sugerencias
        LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
            items(resultados, key = { it.id }) { lugar ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            buscador?.terminarSesion()
                            onElegir(lugar)
                        }
                        .padding(vertical = 12.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(ColorCampo),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Lucide.MapPin, contentDescription = null, tint = Amarillo, modifier = Modifier.size(18.dp)) }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(lugar.nombre, color = Color.White, fontFamily = FuenteApp, fontWeight = FontWeight.Medium, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (lugar.detalle.isNotBlank()) {
                            Text(lugar.detalle, color = TextoTenue, fontFamily = FuenteApp, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

object TextosLugar {
    const val ejemplo = "Ej. Antigua Guatemala"
    const val sinResultados = "No encontramos ese lugar en Guatemala."
    const val error = "No se pudo buscar. Revisa tu internet."
}

@Preview(showSystemUi = true)
@Composable
private fun VistaPreviaBuscarLugar() = BuscarLugarScreen("¿De dónde sale?", "Antigua", onElegir = {}, onCerrar = {})
