package com.nery.trivel.piloto.mapa

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.composables.icons.lucide.Bus
import com.nery.trivel.feature.mapa.ui.BusEnMapaPrueba
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Clock
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.MapPin
import com.composables.icons.lucide.Navigation
import com.nery.trivel.core.ui.theme.FuenteApp

// =====================================================================
//  PERSONAS CONECTADAS
//   - AvataresApilados: vista previa en la tarjeta (3 caras + "+8")
//   - HojaPersonas: lista que sube al tocar "Ver personas"
//
//  ┌──────────────────────────────┐
//  │ Personas conectadas      (✕) │
//  │ 11 cerca de tu ruta          │
//  │ ┌──────────────────────────┐ │
//  │ │ (AL) Ana López     120 m │ │  ← la más cercana con borde amarillo
//  │ │      [🕐 hace 2 min] [Va a…]│
//  │ └──────────────────────────┘ │
//  │ ...                          │
//  └──────────────────────────────┘
//  Colores: blanco + amarillo (referencia "Choose a Ride").
// =====================================================================

private val Amarillo = Color(0xFFF2C641)
private val AmarilloSuave = Color(0xFFFFF6D9)     // fondo de chips
private val AmarilloTexto = Color(0xFFB98A00)     // texto de chips
private val FondoHoja = Color(0xFFF7F7F5)
private val Tarjeta = Color.White
private val TextoOscuro = Color(0xFF17181B)
private val TextoGris = Color(0xFF8A8D93)
private val GrisChip = Color(0xFFF1F1EF)
// Tono oscuro (dentro de la tarjeta del mapa) con acentos amarillos
private val FilaOscura = Color(0xFF2A2E37)
private val FilaDestacada = Color(0xFF332F20)      // gris con un toque amarillo
private val ChipOscuro = Color(0xFF1E2128)
private val AvatarFondo = Color(0xFF3A3F4A)
private val TextoTenueClaro = Color(0x99FFFFFF)

// Colores pastel para las iniciales (no hay fotos de los pasajeros)
private val ColoresAvatar = listOf(
    Color(0xFFFFD9A8), Color(0xFFBFE3D0), Color(0xFFF8C4C4), Color(0xFFC9D7F8),
    Color(0xFFE3D1F5), Color(0xFFFFE89C), Color(0xFFBEE6EE),
)

private fun iniciales(nombre: String) =
    nombre.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }

private fun colorDe(nombre: String) = ColoresAvatar[(nombre.hashCode() and 0x7fffffff) % ColoresAvatar.size]

/** Círculo con las iniciales de la persona. */
@Composable
fun AvatarPersona(nombre: String, tamano: Dp, borde: Color? = null) {
    Box(
        Modifier
            .size(tamano)
            .then(if (borde != null) Modifier.border(2.dp, borde, CircleShape) else Modifier)
            .padding(if (borde != null) 2.dp else 0.dp)
            .clip(CircleShape)
            .background(AvatarFondo),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            iniciales(nombre),
            color = Amarillo,
            fontFamily = FuenteApp,
            fontWeight = FontWeight.SemiBold,
            fontSize = (tamano.value * 0.36f).sp,
        )
    }
}

/** Vista previa: hasta 3 caras encimadas + un círculo con "+N". */
@Composable
fun AvataresApilados(
    personas: List<PasajeroConectado>,
    colorBorde: Color,
    tamano: Dp = 48.dp,
    maximo: Int = 3,
    textoMas: TextUnit = 16.sp,
) {
    val visibles = personas.take(maximo)
    val resto = personas.size - visibles.size
    val paso = tamano * 0.68f // cuánto se corre cada cara (se enciman un 32 %)
    val total = visibles.size + if (resto > 0) 1 else 0
    // Box con el ancho justo: así el texto de al lado queda pegado a las caras.
    Box(Modifier.width(tamano + paso * (total - 1).coerceAtLeast(0)).height(tamano)) {
        visibles.forEachIndexed { i, p ->
            Box(Modifier.offset(x = paso * i)) { AvatarPersona(p.nombre, tamano, borde = colorBorde) }
        }
        if (resto > 0) {
            Box(
                Modifier
                    .offset(x = paso * visibles.size)
                    .size(tamano)
                    .border(2.dp, colorBorde, CircleShape)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(TextoOscuro),
                contentAlignment = Alignment.Center,
            ) {
                Text("+$resto", color = Amarillo, fontFamily = FuenteApp, fontWeight = FontWeight.Bold, fontSize = textoMas)
            }
        }
    }
}

/**
 * Lista de personas conectadas DENTRO de la tarjeta del mapa (tab Personas).
 * Ordenadas de la más cercana a la más lejana; la primera con borde amarillo.
 */
@Composable
fun ListaPersonasEnTarjeta(personas: List<PasajeroConectado>, altoMaximo: Dp = 360.dp) {
    val ordenadas = remember(personas) { personas.sortedBy { it.metros } }
    Column {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(TextosPersonas.titulo, color = Color.White, fontFamily = FuenteApp, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.width(8.dp))
            Text(TextosPersonas.subtitulo(personas.size), color = Color.White.copy(alpha = 0.6f), fontFamily = FuenteApp, fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 2.dp))
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(
            modifier = Modifier.heightIn(max = altoMaximo),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 4.dp),
        ) {
            itemsIndexed(ordenadas, key = { _, p -> p.id }) { i, p ->
                FilaPersona(p, destacada = i == 0)
            }
        }
    }
}

@Composable
private fun FilaPersona(p: PasajeroConectado, destacada: Boolean) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(if (destacada) FilaDestacada else FilaOscura)
            .border(1.5.dp, if (destacada) Amarillo else Amarillo.copy(alpha = 0.18f), RoundedCornerShape(22.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AvatarPersona(p.nombre, 54.dp, borde = if (destacada) Amarillo else null)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(p.nombre, color = Color.White, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold, fontSize = 17.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Lucide.MapPin, contentDescription = null, tint = Amarillo, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(4.dp))
                Text(TextosPersonas.vanA(p.vaA), color = TextoTenueClaro, fontFamily = FuenteApp, fontSize = 13.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(8.dp))
            Chip(Lucide.Clock, TextosPersonas.conectado(p.minutos), ChipOscuro, Color.White, colorIcono = Amarillo)
        }
        Spacer(Modifier.width(8.dp))
        // Distancia grande en amarillo a la derecha
        Column(horizontalAlignment = Alignment.End) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(TextosPersonas.numeroDistancia(p.metros), color = Amarillo, fontFamily = FuenteApp, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text(TextosPersonas.unidadDistancia(p.metros), color = TextoTenueClaro, fontFamily = FuenteApp, fontSize = 14.sp,
                    modifier = Modifier.padding(start = 2.dp, bottom = 2.dp))
            }
            Spacer(Modifier.height(10.dp))
            if (destacada) Chip(Lucide.Navigation, TextosPersonas.masCerca, Amarillo, TextoOscuro)
        }
    }
}

@Composable
private fun Chip(icono: ImageVector, texto: String, fondo: Color, color: Color, borde: Color? = null, colorIcono: Color = color) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(fondo)
            .then(if (borde != null) Modifier.border(1.dp, borde, RoundedCornerShape(50)) else Modifier)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icono, contentDescription = null, tint = colorIcono, modifier = Modifier.size(13.dp))
        Spacer(Modifier.width(5.dp))
        Text(texto, color = color, fontFamily = FuenteApp, fontWeight = FontWeight.Medium, fontSize = 12.sp)
    }
}

// ---------------------------------------------------------------------
//  LISTA DE BUSES (tab Buses) — mismo estilo, con la foto de cada bus
// ---------------------------------------------------------------------

/** Ángulo de la foto: 3/4 de frente (de los 16 "carritos" del mapa). */
private const val FOTO_BUS = "carrito_10.webp"

@Composable
private fun FotoBus(carpeta: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val imagen = remember(carpeta) {
        runCatching {
            context.assets.open("mapa/imagenes/$carpeta/carrito/$FOTO_BUS").use { BitmapFactory.decodeStream(it) }.asImageBitmap()
        }.getOrNull()
    }
    if (imagen != null) {
        Image(imagen, contentDescription = null, contentScale = ContentScale.Fit, modifier = modifier)
    } else {
        Box(modifier, contentAlignment = Alignment.Center) {
            Icon(Lucide.Bus, contentDescription = null, tint = Amarillo, modifier = Modifier.size(28.dp))
        }
    }
}

/** Buses cercanos DENTRO de la tarjeta del mapa, del más cercano al más lejano. */
@Composable
fun ListaBusesEnTarjeta(buses: List<BusEnMapaPrueba>, altoMaximo: Dp = 360.dp) {
    val ordenados = remember(buses) { buses.sortedBy { metrosEntre(it.posicion, miPosicionPrueba) } }
    Column {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(TextosBuses.titulo, color = Color.White, fontFamily = FuenteApp, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.width(8.dp))
            Text(TextosBuses.subtitulo(buses.size), color = Color.White.copy(alpha = 0.6f), fontFamily = FuenteApp, fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 2.dp))
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(
            modifier = Modifier.heightIn(max = altoMaximo),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 4.dp),
        ) {
            itemsIndexed(ordenados, key = { _, b -> b.id }) { i, b ->
                FilaBus(b, metrosEntre(b.posicion, miPosicionPrueba).toInt(), destacada = i == 0)
            }
        }
    }
}

@Composable
private fun FilaBus(bus: BusEnMapaPrueba, metros: Int, destacada: Boolean) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(if (destacada) FilaDestacada else FilaOscura)
            .border(1.5.dp, if (destacada) Amarillo else Amarillo.copy(alpha = 0.18f), RoundedCornerShape(22.dp))
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FotoBus(bus.linea.carpeta, Modifier.size(76.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(9.dp).clip(CircleShape).background(bus.linea.color))
                Spacer(Modifier.width(6.dp))
                Text(bus.linea.nombre, color = Color.White, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold, fontSize = 17.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(4.dp))
            Text(TextosBuses.enTuRuta, color = TextoTenueClaro, fontFamily = FuenteApp, fontSize = 13.sp, maxLines = 1)
            Spacer(Modifier.height(8.dp))
            Chip(Lucide.Clock, TextosBuses.llegaEn(metros), ChipOscuro, Color.White, colorIcono = Amarillo)
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(TextosPersonas.numeroDistancia(metros), color = Amarillo, fontFamily = FuenteApp, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text(TextosPersonas.unidadDistancia(metros), color = TextoTenueClaro, fontFamily = FuenteApp, fontSize = 14.sp,
                    modifier = Modifier.padding(start = 2.dp, bottom = 2.dp))
            }
            Spacer(Modifier.height(10.dp))
            if (destacada) Chip(Lucide.Navigation, TextosPersonas.masCerca, Amarillo, TextoOscuro)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1E2128, widthDp = 390, name = "Lista de buses")
@Composable
private fun VistaPreviaListaBuses() {
    Box(Modifier.padding(20.dp)) { ListaBusesEnTarjeta(busesMapaPiloto) }
}

@Preview(showBackground = true, backgroundColor = 0xFF1E2128, widthDp = 390, name = "Lista de personas")
@Composable
private fun VistaPreviaListaPersonas() {
    Box(Modifier.padding(20.dp)) { ListaPersonasEnTarjeta(pasajerosConectadosPrueba) }
}

@Preview(showBackground = true, backgroundColor = 0xFF1E2128, name = "Avatares")
@Composable
private fun VistaPreviaAvatares() {
    Box(Modifier.padding(20.dp)) { AvataresApilados(pasajerosConectadosPrueba, Color(0xFF1E2128)) }
}
