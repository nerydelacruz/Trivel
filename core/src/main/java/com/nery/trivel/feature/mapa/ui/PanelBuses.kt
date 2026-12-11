package com.nery.trivel.feature.mapa.ui

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Bus
import com.composables.icons.lucide.Clock
import com.composables.icons.lucide.List
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Map
import com.google.android.gms.maps.model.LatLng
import com.nery.trivel.core.ui.theme.ColoresTrivel
import com.nery.trivel.core.ui.theme.FuenteApp
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sqrt

// =====================================================================
//  PANEL DE BUSES DE UNA REGIÓN (abajo del mapa de pasajeros)
//
//  Modo MOSAICO (por defecto)            Modo LISTA
//  ┌──────────────────────────────┐      ┌──────────────────────────────┐
//  │ Buses de Antigua   [☰ Lista] │      │ Buses de Antigua   [🗺 Mapa] │
//  │ 8 en ruta                    │      │ (Todos)(Dorita)(Esmeralda)…  │
//  │ ┌────┐ ┌────┐ ┌────┐ ┌────┐  │      │ [🚌] Dorita        280 m     │
//  │ │Todo│ │ 🚌 │ │ 🚌 │ │ 🚌 │  │      │      🕐 A 1 min      de ti   │
//  │ │ 8  │ │Dor.│ │Esm.│ │Ore.│  │      │ ───────────────────────────  │
//  │ └────┘ └────┘ └────┘ └────┘  │      │ [🚌] Esmeralda     340 m     │
//  │ [   Ver todos en lista     ] │      │ …                            │
//  └──────────────────────────────┘      └──────────────────────────────┘
//  Elegir una línea filtra los buses del mapa (amarillo = elegida).
// =====================================================================

private val C = ColoresTrivel
private val GrisMosaico = Color(0xFFF2F1EC)

/** Ángulo de la foto del bus: 3/4 de frente (de los 16 "carritos" del mapa). */
private const val FOTO_BUS = "carrito_10.webp"

object TextosPanelBuses {
    fun titulo(region: String) = "Buses de $region"
    fun enRuta(n: Int) = if (n == 1) "1 en ruta" else "$n en ruta"
    const val todos = "Todos"
    const val lista = "Lista"
    const val mapa = "Mapa"
    const val verLista = "Ver todos en lista"
    const val deTi = "de ti"
    fun sinBuses(linea: String?) = if (linea == null) "No hay buses en ruta ahora" else "No hay buses de $linea en ruta ahora"
    /** Tiempo aproximado a 20 km/h (≈ 333 m por minuto). */
    fun llegaEn(metros: Int) = "A ${ceil(metros / 333f).toInt().coerceAtLeast(1)} min"
    fun distancia(m: Int) = if (m < 1000) "${m / 10 * 10} m" else "%.1f km".format(m / 1000f)
}

/** Distancia aproximada en metros. */
fun metrosEntre(a: LatLng, b: LatLng): Int {
    val dLat = (a.latitude - b.latitude) * 111_320.0
    val dLng = (a.longitude - b.longitude) * 111_320.0 * cos(Math.toRadians(a.latitude))
    return sqrt(dLat * dLat + dLng * dLng).toInt()
}

@Composable
private fun rememberFotoBus(linea: LineaMapaPrueba): ImageBitmap? {
    val context = LocalContext.current
    return remember(linea.carpeta) {
        runCatching {
            context.assets.open("mapa/imagenes/${linea.carpeta}/carrito/$FOTO_BUS").use { BitmapFactory.decodeStream(it) }.asImageBitmap()
        }.getOrNull()
    }
}

@Composable
private fun FotoBus(linea: LineaMapaPrueba, modifier: Modifier) {
    val foto = rememberFotoBus(linea)
    if (foto != null) Image(foto, contentDescription = null, contentScale = ContentScale.Fit, modifier = modifier)
    else Box(modifier, contentAlignment = Alignment.Center) { Icon(Lucide.Bus, null, tint = C.Negro) }
}

/**
 * @param buses       buses de la región (sin filtrar)
 * @param filtro      clave de la línea elegida; null = todas
 * @param enLista     true = modo lista
 * @param desde       desde dónde se miden las distancias (el pasajero)
 */
@Composable
fun PanelBuses(
    region: RegionMapa,
    buses: List<BusEnMapaPrueba>,
    filtro: String?,
    enLista: Boolean,
    desde: LatLng,
    onFiltro: (String?) -> Unit,
    onCambiarModo: (Boolean) -> Unit,
    onBusElegido: (BusEnMapaPrueba) -> Unit,
    modifier: Modifier = Modifier,
) {
    val visibles = buses.filter { filtro == null || it.linea.clave == filtro }
    Column(
        modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .background(C.Blanco)
            .animateContentSize(tween(300))
            .navigationBarsPadding()
            .padding(bottom = 16.dp)
    ) {
        // Rayita
        Box(
            Modifier
                .padding(top = 10.dp)
                .align(Alignment.CenterHorizontally)
                .size(width = 44.dp, height = 5.dp)
                .clip(RoundedCornerShape(50))
                .background(C.Borde)
        )
        // Encabezado: título + botón Lista/Mapa
        Row(
            Modifier.padding(start = 22.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(TextosPanelBuses.titulo(region.nombre), color = C.Negro, fontFamily = FuenteApp, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(TextosPanelBuses.enRuta(visibles.size), color = C.TextoTenue, fontFamily = FuenteApp, fontSize = 13.sp)
            }
            Row(
                Modifier
                    .height(40.dp)
                    .clip(RoundedCornerShape(50))
                    .background(C.Negro)
                    .clickable { onCambiarModo(!enLista) }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(if (enLista) Lucide.Map else Lucide.List, contentDescription = null, tint = C.Amarillo, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (enLista) TextosPanelBuses.mapa else TextosPanelBuses.lista, color = C.Blanco, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        }

        AnimatedContent(
            targetState = enLista,
            transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(150)) },
            label = "modo",
        ) { lista ->
            if (lista) ModoLista(region, buses, visibles, filtro, desde, onFiltro, onBusElegido)
            else ModoMosaico(region, buses, filtro, onFiltro) { onCambiarModo(true) }
        }
    }
}

// ---------------------------------------------------------------------
//  Mosaico: Todos + una tarjeta por línea (la elegida en amarillo)
// ---------------------------------------------------------------------

@Composable
private fun ModoMosaico(
    region: RegionMapa,
    buses: List<BusEnMapaPrueba>,
    filtro: String?,
    onFiltro: (String?) -> Unit,
    onVerLista: () -> Unit,
) {
    Column {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Mosaico(
                    elegido = filtro == null,
                    nombre = TextosPanelBuses.todos,
                    detalle = TextosPanelBuses.enRuta(buses.size),
                    onClick = { onFiltro(null) },
                ) { Icon(Lucide.Bus, contentDescription = null, tint = C.Negro, modifier = Modifier.size(34.dp)) }
            }
            items(region.lineas, key = { it.clave }) { linea ->
                Mosaico(
                    elegido = filtro == linea.clave,
                    nombre = linea.nombre,
                    detalle = TextosPanelBuses.enRuta(buses.count { it.linea.clave == linea.clave }),
                    onClick = { onFiltro(linea.clave) },
                ) { FotoBus(linea, Modifier.size(72.dp)) }
            }
        }
        Spacer(Modifier.height(16.dp))
        // Botón amarillo grande
        Box(
            Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .height(58.dp)
                .clip(RoundedCornerShape(50))
                .background(C.Amarillo)
                .clickable(onClick = onVerLista),
            contentAlignment = Alignment.Center,
        ) {
            Text(TextosPanelBuses.verLista, color = C.Negro, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
        }
    }
}

@Composable
private fun Mosaico(
    elegido: Boolean,
    nombre: String,
    detalle: String,
    onClick: () -> Unit,
    imagen: @Composable () -> Unit,
) {
    Column(
        Modifier
            .width(116.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(if (elegido) C.Amarillo else GrisMosaico)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.height(72.dp), contentAlignment = Alignment.Center) { imagen() }
        Spacer(Modifier.height(6.dp))
        Text(nombre, color = C.Negro, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold, fontSize = 15.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(detalle, color = if (elegido) C.Negro.copy(alpha = 0.7f) else C.TextoTenue, fontFamily = FuenteApp, fontSize = 12.sp)
    }
}

// ---------------------------------------------------------------------
//  Lista: chips para filtrar + todos los buses (del más cercano al más lejano)
// ---------------------------------------------------------------------

@Composable
private fun ModoLista(
    region: RegionMapa,
    buses: List<BusEnMapaPrueba>,
    visibles: List<BusEnMapaPrueba>,
    filtro: String?,
    desde: LatLng,
    onFiltro: (String?) -> Unit,
    onBusElegido: (BusEnMapaPrueba) -> Unit,
) {
    val ordenados = remember(visibles, desde) { visibles.sortedBy { metrosEntre(it.posicion, desde) } }
    Column {
        // Chips: el elegido negro, los demás con su puntito de color
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { ChipLinea(TextosPanelBuses.todos, null, filtro == null) { onFiltro(null) } }
            items(region.lineas, key = { it.clave }) { l ->
                ChipLinea(l.nombre, l.color, filtro == l.clave) { onFiltro(l.clave) }
            }
        }
        Spacer(Modifier.height(8.dp))
        if (ordenados.isEmpty()) {
            Text(
                TextosPanelBuses.sinBuses(region.lineas.firstOrNull { it.clave == filtro }?.nombre),
                color = C.TextoTenue, fontFamily = FuenteApp, fontSize = 15.sp,
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 28.dp),
            )
        } else {
            LazyColumn(
                Modifier.heightIn(max = 380.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
            ) {
                items(ordenados, key = { it.id }) { bus ->
                    FilaBus(bus, metrosEntre(bus.posicion, desde)) { onBusElegido(bus) }
                    HorizontalDivider(color = C.Borde, thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
private fun ChipLinea(nombre: String, color: Color?, elegido: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .height(38.dp)
            .clip(RoundedCornerShape(50))
            .background(if (elegido) C.Negro else C.Blanco)
            .border(1.dp, if (elegido) C.Negro else C.Borde, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (color != null) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(if (elegido) C.Amarillo else color))
            Spacer(Modifier.width(6.dp))
        }
        Text(nombre, color = if (elegido) C.Blanco else C.Negro, fontFamily = FuenteApp, fontWeight = FontWeight.Medium, fontSize = 14.sp)
    }
}

@Composable
private fun FilaBus(bus: BusEnMapaPrueba, metros: Int, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FotoBus(bus.linea, Modifier.size(68.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(bus.linea.nombre, color = C.Negro, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Lucide.Clock, contentDescription = null, tint = C.AmarilloTexto, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(4.dp))
                Text(TextosPanelBuses.llegaEn(metros), color = C.TextoTenue, fontFamily = FuenteApp, fontSize = 13.sp)
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(TextosPanelBuses.distancia(metros), color = C.Negro, fontFamily = FuenteApp, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(TextosPanelBuses.deTi, color = C.TextoTenue, fontFamily = FuenteApp, fontSize = 12.sp)
        }
    }
}

@Preview(showBackground = true, widthDp = 390, name = "Panel · mosaico")
@Composable
private fun VistaPreviaPanelMosaico() {
    PanelBuses(regionAntigua, busesEnMapaPrueba.filter { it.linea in regionAntigua.lineas }, "dorita", false,
        regionAntigua.centro, {}, {}, {})
}

@Preview(showBackground = true, widthDp = 390, name = "Panel · lista")
@Composable
private fun VistaPreviaPanelLista() {
    PanelBuses(regionAntigua, busesEnMapaPrueba.filter { it.linea in regionAntigua.lineas }, null, true,
        regionAntigua.centro, {}, {}, {})
}
