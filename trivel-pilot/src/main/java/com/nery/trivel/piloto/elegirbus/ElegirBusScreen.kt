package com.nery.trivel.piloto.elegirbus

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.runtime.mutableStateMapOf
import com.nery.trivel.home.ColoresBus
import com.nery.trivel.piloto.elegirbus.lugares.BuscarLugarScreen
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.ChevronLeft
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Plus
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.X
import com.google.android.filament.Engine
import com.nery.trivel.core.ui.theme.FuenteApp
import com.nery.trivel.home.BusPrueba
import io.github.sceneview.rememberEngine
import java.text.Normalizer

// =====================================================================
//  ¿QUÉ BUS MANEJAS? (piloto)
//  1. Pregunta (fondo negro): "¿Cómo se llama el bus que manejas?" + [Buscar]
//  2. Tu bus: pantalla del color del bus con su modelo 3D grande.
//     Si no está en la lista → la misma pantalla con el bus amarillo de Trivel.
//     Si hay varios parecidos → se desliza de lado entre ellos.
//  ┌──────────────────────┐
//  │ Tu bus es            │
//  │ Orellana             │
//  │        ╭──────────── │  ← bus 3D grande (se sale a la derecha)
//  │        │  BUS 3D     │
//  │        ╰──────────── │
//  │[Sale de 🔍][Va a 🔍] │  ← buscan lugares de Guatemala (Google Places)
//  │ Antigua     Ciudad G.│
//  │ [<] [Este es mi bus] │  ← si no está: [+ Agregar bus]
//  │      No es mi bus    │
//  └──────────────────────┘
//  Solo diseño con datos de prueba. Ganchos "LÓGICA:" para conectar.
// =====================================================================

private val Fondo = Color(0xFF0E0F12)
private val ColorCampo = Color(0xFF2A2E37)
private val Amarillo = Color(0xFFF2C641)
private val TextoOscuro = Color(0xFF17181B)
private val TextoTenue = Color(0x99FFFFFF)
private val MARGEN = 28.dp

@Composable
fun ElegirBusScreen(
    onVolver: () -> Unit,
    onElegir: (BusPrueba) -> Unit,
    onAgregarBus: (BusPrueba) -> Unit = {}, // bus que no está en Trivel (nombre + sale de + va a)
    buses: List<BusPrueba> = busesConModelo,
    buscadoInicial: String? = null, // para las vistas previas
) {
    var busqueda by rememberSaveable { mutableStateOf(buscadoInicial.orEmpty()) }
    var buscado by rememberSaveable { mutableStateOf(buscadoInicial) } // null = todavía preguntando

    // Los buses que coinciden; si ninguno, el bus amarillo con el nombre escrito.
    val encontrados = remember(buscado, buses) {
        val q = buscado?.normalizar().orEmpty()
        if (q.isBlank()) emptyList() else buses.filter { it.nombre.normalizar().contains(q) }
    }
    val mostrar = encontrados.ifEmpty { listOf(busNoEncontrado(buscado.orEmpty().trim())) }

    // Lugares elegidos por bus: nombre del bus → (sale de, va a).
    // Siempre empiezan vacíos ("Buscar lugar"), se encuentre el bus o no.
    val lugares = remember { mutableStateMapOf<String, Pair<String, String>>() }
    val lugaresDe = { b: BusPrueba -> lugares[b.nombre] ?: ("" to "") }
    var buscandoLugar by remember { mutableStateOf<Pair<BusPrueba, CampoLugar>?>(null) }

    val buscarOtro = { buscado = null }
    BackHandler(enabled = buscado != null && buscandoLugar == null) { buscarOtro() }

    Box(Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = buscado == null,
            transitionSpec = { fadeIn(tween(350)) togetherWith fadeOut(tween(250)) },
            label = "paso",
            modifier = Modifier.fillMaxSize().background(Fondo),
        ) { preguntando ->
            if (preguntando) {
                PreguntaBus(
                    busqueda = busqueda,
                    onBusqueda = { busqueda = it },
                    onBuscar = { if (busqueda.isNotBlank()) buscado = busqueda.trim() },
                    onVolver = onVolver,
                )
            } else {
                ResultadoBus(
                    buses = mostrar,
                    encontrado = encontrados.isNotEmpty(),
                    lugaresDe = lugaresDe,
                    onBuscarLugar = { bus, campo -> buscandoLugar = bus to campo },
                    onBuscarOtro = buscarOtro,
                    onElegir = { b ->
                        val (sale, va) = lugaresDe(b)
                        val elegido = b.copy(origen = sale, destino = va)
                    if (encontrados.isNotEmpty()) onElegir(elegido)  // LÓGICA: guardar el bus del piloto
                    else onAgregarBus(elegido)                       // LÓGICA: mandar el bus nuevo a revisión
                    },
                )
            }
        }

        // Buscador de lugares encima (como Google Maps)
        AnimatedVisibility(
            visible = buscandoLugar != null,
            enter = fadeIn(tween(200)) + slideInVertically(tween(250)) { it / 6 },
            exit = fadeOut(tween(200)),
        ) {
            val ultimo = remember { mutableStateOf(buscandoLugar) }
            buscandoLugar?.let { ultimo.value = it }
            val (bus, campo) = ultimo.value ?: return@AnimatedVisibility
            val (sale, va) = lugaresDe(bus)
            BuscarLugarScreen(
                titulo = if (campo == CampoLugar.Sale) TextosElegirBus.preguntaSale else TextosElegirBus.preguntaVa,
                valorInicial = "",
                onElegir = { lugar ->
                    lugares[bus.nombre] = if (campo == CampoLugar.Sale) lugar.nombre to va else sale to lugar.nombre
                    buscandoLugar = null
                },
                onCerrar = { buscandoLugar = null },
            )
        }
    }
}

private enum class CampoLugar { Sale, Va }

// ---------------------------------------------------------------------
//  PASO 1: ¿Cómo se llama el bus que manejas? (fondo negro)
// ---------------------------------------------------------------------

@Composable
private fun PreguntaBus(
    busqueda: String,
    onBusqueda: (String) -> Unit,
    onBuscar: () -> Unit,
    onVolver: () -> Unit,
) {
    val foco = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { foco.requestFocus() } } // abre el teclado solo

    Column(
        Modifier
            .fillMaxSize()
            .background(Fondo)
            .systemBarsPadding()
            .imePadding()
            .padding(24.dp)
    ) {
        BotonCuadrado(Lucide.ChevronLeft, ColorCampo, Color.White, onVolver)
        Spacer(Modifier.height(36.dp))
        Text(TextosElegirBus.pregunta1, color = Color.White, fontFamily = FuenteApp, fontSize = 24.sp)
        Text(TextosElegirBus.pregunta2, color = Color.White, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold, fontSize = 30.sp, lineHeight = 34.sp)
        Spacer(Modifier.height(10.dp))
        Text(TextosElegirBus.preguntaAyuda, color = TextoTenue, fontFamily = FuenteApp, fontSize = 15.sp)
        Spacer(Modifier.height(28.dp))
        Buscador(busqueda, onBusqueda, onBuscar = onBuscar, modifier = Modifier.focusRequester(foco))
        Spacer(Modifier.weight(1f))
        BotonAmarillo(TextosElegirBus.botonBuscar, habilitado = busqueda.isNotBlank(), icono = Lucide.Search, onClick = onBuscar)
    }
}

// ---------------------------------------------------------------------
//  PASO 2: TU BUS (encontrado o el amarillo de Trivel)
// ---------------------------------------------------------------------

@Composable
private fun ResultadoBus(
    buses: List<BusPrueba>,
    encontrado: Boolean,
    lugaresDe: (BusPrueba) -> Pair<String, String>,
    onBuscarLugar: (BusPrueba, CampoLugar) -> Unit,
    onBuscarOtro: () -> Unit,
    onElegir: (BusPrueba) -> Unit,
) {
    val engine = rememberEngine()
    val paginas = rememberPagerState { buses.size }

    Box(Modifier.fillMaxSize()) {
        HorizontalPager(state = paginas, modifier = Modifier.fillMaxSize()) { i ->
            PaginaBus(
                bus = buses[i],
                encontrado = encontrado,
                activo = paginas.currentPage == i,
                engine = engine,
                lugares = lugaresDe(buses[i]),
                onBuscarLugar = { campo -> onBuscarLugar(buses[i], campo) },
                onBuscarOtro = onBuscarOtro,
                onElegir = { onElegir(buses[i]) },
            )
        }
        // Puntitos si hay varios buses parecidos
        if (buses.size > 1) {
            val color = buses[paginas.currentPage].colores.texto
            Row(
                Modifier
                    .align(Alignment.TopEnd)
                    .systemBarsPadding()
                    .padding(top = 44.dp, end = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(buses.size) { i ->
                    val actual = i == paginas.currentPage
                    Box(
                        Modifier
                            .size(if (actual) 9.dp else 7.dp)
                            .clip(CircleShape)
                            .background(color.copy(alpha = if (actual) 1f else 0.3f))
                    )
                }
            }
        }
    }
}

@Composable
private fun PaginaBus(
    bus: BusPrueba,
    encontrado: Boolean,
    activo: Boolean,
    engine: Engine,
    lugares: Pair<String, String>,
    onBuscarLugar: (CampoLugar) -> Unit,
    onBuscarOtro: () -> Unit,
    onElegir: () -> Unit,
) {
    val c = bus.colores
    val (sale, va) = lugares
    val listo = sale.isNotBlank() && va.isNotBlank()
    Box(
        Modifier
            .fillMaxSize()
            .background(c.principal)
    ) {
        // Bus 3D a pantalla completa, con la misma pose de la bienvenida (los textos van encima).
        BusPose3D(bus, engine, Modifier.fillMaxSize())

        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = MARGEN, vertical = 24.dp)
        ) {
            // Título
            Spacer(Modifier.height(12.dp))
            Text(TextosElegirBus.tuBusEs, color = c.texto, fontFamily = FuenteApp, fontSize = 22.sp)
            Text(
                bus.nombre,
                color = c.texto, fontFamily = FuenteApp, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 36.sp,
                maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
            if (!encontrado) {
                Spacer(Modifier.height(6.dp))
                Text(TextosElegirBus.sinRegistrar, color = c.texto.copy(alpha = 0.7f), fontFamily = FuenteApp, fontSize = 14.sp)
            }

            Spacer(Modifier.weight(1f)) // aquí se ve el bus

            // Sale de / Va a: se tocan para buscar el lugar
            Row(Modifier.fillMaxWidth()) {
                CampoLugarBus(TextosElegirBus.saleDe, sale, c, Modifier.weight(1f)) { onBuscarLugar(CampoLugar.Sale) }
                Spacer(Modifier.width(12.dp))
                CampoLugarBus(TextosElegirBus.vaA, va, c, Modifier.weight(1f)) { onBuscarLugar(CampoLugar.Va) }
            }

            Spacer(Modifier.height(24.dp))

            // Botones: [<] buscar otro · [Este es mi bus]
            Row(verticalAlignment = Alignment.CenterVertically) {
                BotonCuadrado(
                    Lucide.ChevronLeft, c.acento, if (c.acento.esClaro()) TextoOscuro else Color.White,
                    onBuscarOtro, tamano = 60.dp,
                )
                Spacer(Modifier.width(14.dp))
                val alfa by animateFloatAsState(if (listo) 1f else 0.4f, label = "elegir")
                Box(
                    Modifier
                        .weight(1f)
                        .height(60.dp)
                        .graphicsLayer { alpha = alfa }
                        .clip(RoundedCornerShape(18.dp))
                        .background(TextoOscuro)
                        .clickable(enabled = listo, onClick = onElegir),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!encontrado) {
                            Icon(Lucide.Plus, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            if (encontrado) TextosElegirBus.boton else TextosElegirBus.botonAgregar,
                            color = Color.White, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold, fontSize = 17.sp,
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                TextosElegirBus.noEsMiBus,
                color = c.texto,
                fontFamily = FuenteApp,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                textDecoration = TextDecoration.Underline,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onBuscarOtro)
                    .padding(vertical = 6.dp),
            )
        }
    }
}

/** Campo "Sale de" / "Va a": muestra el lugar o "Buscar lugar"; al tocarlo abre el buscador. */
@Composable
private fun CampoLugarBus(etiqueta: String, valor: String, c: ColoresBus, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(c.chipsFondo)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(etiqueta, color = c.texto.copy(alpha = 0.75f), fontFamily = FuenteApp, fontSize = 13.sp)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (valor.isBlank()) {
                Icon(Lucide.Search, contentDescription = null, tint = c.texto.copy(alpha = 0.6f), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(
                valor.ifBlank { TextosElegirBus.buscarLugar },
                color = if (valor.isBlank()) c.texto.copy(alpha = 0.6f) else c.texto,
                fontFamily = FuenteApp,
                fontWeight = if (valor.isBlank()) FontWeight.Medium else FontWeight.Bold,
                fontSize = if (valor.isBlank()) 15.sp else 17.sp,
                lineHeight = 21.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// ---------------------------------------------------------------------
//  PIEZAS
// ---------------------------------------------------------------------

@Composable
private fun Buscador(
    valor: String,
    onCambio: (String) -> Unit,
    onBuscar: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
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
            if (valor.isEmpty()) {
                Text(TextosElegirBus.buscar, color = Color.White.copy(alpha = 0.35f), fontFamily = FuenteApp, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            BasicTextField(
                value = valor,
                onValueChange = onCambio,
                singleLine = true,
                textStyle = TextStyle(color = Color.White, fontFamily = FuenteApp, fontSize = 16.sp),
                cursorBrush = SolidColor(Amarillo),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search, capitalization = KeyboardCapitalization.Words),
                keyboardActions = KeyboardActions(onSearch = { onBuscar() }),
                modifier = modifier.fillMaxWidth(),
            )
        }
        if (valor.isNotEmpty()) {
            Icon(
                Lucide.X, contentDescription = "Borrar", tint = TextoTenue,
                modifier = Modifier.size(18.dp).clickable { onCambio("") },
            )
        }
    }
}

@Composable
private fun BotonCuadrado(
    icono: ImageVector,
    fondo: Color,
    tinte: Color,
    onClick: () -> Unit,
    tamano: Dp = 48.dp,
) {
    Box(
        Modifier
            .size(tamano)
            .clip(RoundedCornerShape(16.dp))
            .background(fondo)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icono, contentDescription = "Atrás", tint = tinte, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun BotonAmarillo(
    texto: String,
    habilitado: Boolean = true,
    icono: ImageVector? = null,
    onClick: () -> Unit,
) {
    val alfa by animateFloatAsState(if (habilitado) 1f else 0.35f, label = "boton")
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .graphicsLayer { alpha = alfa }
            .clip(RoundedCornerShape(50))
            .background(Amarillo)
            .clickable(enabled = habilitado, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icono != null) {
            Icon(icono, contentDescription = null, tint = TextoOscuro, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(texto, color = TextoOscuro, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, maxLines = 1)
    }
}

/** true si el color es claro (para poner el ícono oscuro encima). */
private fun Color.esClaro() = (0.299f * red + 0.587f * green + 0.114f * blue) > 0.6f

/** Para buscar sin importar mayúsculas ni tildes ("esperanza" encuentra "La Esperanza"). */
private fun String.normalizar() =
    Normalizer.normalize(this, Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "").lowercase().trim()

@Preview(showSystemUi = true, name = "1 Pregunta")
@Composable
private fun VistaPreviaPregunta() = ElegirBusScreen(onVolver = {}, onElegir = {})

@Preview(showSystemUi = true, name = "2 Encontrado")
@Composable
private fun VistaPreviaEncontrado() = ElegirBusScreen(onVolver = {}, onElegir = {}, buscadoInicial = "Orellana")

@Preview(showSystemUi = true, name = "3 No está (bus amarillo)")
@Composable
private fun VistaPreviaNoEncontrado() = ElegirBusScreen(onVolver = {}, onElegir = {}, buscadoInicial = "Rápidos del Sur")
