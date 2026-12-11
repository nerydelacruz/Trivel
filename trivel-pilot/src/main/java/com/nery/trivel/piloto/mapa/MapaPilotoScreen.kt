package com.nery.trivel.piloto.mapa

import com.composables.icons.lucide.ChevronUp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Bus
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.Marker
import com.nery.trivel.feature.mapa.ui.ZOOM_INICIAL
import com.nery.trivel.feature.mapa.ui.marcadores.DisposicionMapa
import com.nery.trivel.feature.mapa.ui.marcadores.IconosBuses
import com.nery.trivel.feature.mapa.ui.marcadores.NivelMapa
import com.nery.trivel.feature.mapa.ui.marcadores.PosicionEtiqueta
import com.nery.trivel.feature.mapa.ui.marcadores.calcularDisposicion
import com.nery.trivel.feature.mapa.ui.marcadores.indiceDireccion
import com.nery.trivel.feature.mapa.ui.marcadores.siguienteNivel
import kotlinx.coroutines.launch
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Navigation
import com.composables.icons.lucide.User
import com.composables.icons.lucide.Users
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.nery.trivel.core.ui.theme.FuenteApp
import com.nery.trivel.core.gps.rememberMiUbicacion
import com.nery.trivel.piloto.servicio.ServicioUbicacion
import android.Manifest
import android.app.Activity
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.nery.trivel.feature.mapa.ui.lineaPorNombre
import androidx.compose.runtime.DisposableEffect
import androidx.activity.compose.BackHandler

// =====================================================================
//  MAPA DEL PILOTO (negro y amarillo)
//  ┌──────────────────────────┐
//  │   mapa oscuro            │
//  │   ━━━ ruta amarilla ━━━  │
//  │        (◎) mi bus        │
//  │ ┌──────────────────────┐ │
//  │ │ (🚌 Buses) ( 👥 Personas) │
//  │ │ ◯ Buses cerca        │ │
//  │ │   4 buses en tu ruta │ │
//  │ │ [     Ver buses     ]│ │
//  │ └──────────────────────┘ │
//  └──────────────────────────┘
//  Datos de prueba en DatosPruebaMapaPiloto.kt.
// =====================================================================

private val Amarillo = Color(0xFFF2C641)
private val Negro = Color(0xFF0E0F12)
private val Panel = Color(0xFF1E2128)
private val Gris = Color(0xFF2A2E37)
private val TextoTenue = Color(0x99FFFFFF)

@Composable
fun MapaPilotoScreen(
    nombreBus: String = "Dorita",           // bus que eligió el piloto (define el carrito que ven los pasajeros)
    tabInicial: TabMapa = TabMapa.Buses,
    onVerLista: (TabMapa) -> Unit = {}, // LÓGICA: abrir la lista de buses o de personas
    onVolver: () -> Unit = {},          // botón ‹ : volver a elegir bus
) {
    var tab by rememberSaveable { mutableStateOf(tabInicial) }
    var compartiendo by rememberSaveable { mutableStateOf(true) }   // ¿se envía la ubicación?
    var mostrarApagar by remember { mutableStateOf(false) }

    // Atrás con la ventana abierta: solo la cierra
    BackHandler(enabled = mostrarApagar) { mostrarApagar = false }

    Box(Modifier.fillMaxSize().background(Negro)) {
        if (!LocalInspectionMode.current) {
            MapaOscuro(tab, nombreBus, compartiendo)
        }

        // (‹) regresar · (⏻) apagar / encender geolocalización
        BarraSuperiorMapa(
            compartiendo = compartiendo,
            onVolver = onVolver,
            onApagar = { if (compartiendo) mostrarApagar = true else compartiendo = true },
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        )

        TarjetaMapa(
            tab = tab,
            onTab = { tab = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp),
        )

        DialogoApagarUbicacion(
            visible = mostrarApagar,
            onApagar = { compartiendo = false; mostrarApagar = false },
            onCerrar = { mostrarApagar = false },
        )
    }
}

// ---------------------------------------------------------------------
//  Mapa
// ---------------------------------------------------------------------

@Composable
private fun MapaOscuro(tab: TabMapa, nombreBus: String, compartiendo: Boolean) {
    val context = LocalContext.current
    val densidad = LocalDensity.current.density
    val alcance = rememberCoroutineScope()
    val iconos = remember { IconosBuses(context) } // mismos carritos 3D del mapa de pasajeros
    val miUbicacion = rememberMiUbicacion()
    val miPosicion = miUbicacion?.let {
        LatLng(it.latitude, it.longitude)
    } ?: miPosicionPrueba
    val marcador = remember { MarkerState(miPosicion) }
    LaunchedEffect(miPosicion) {
        marcador.position = miPosicion
    }
    val camara = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(miPosicionPrueba, ZOOM_INICIAL)
    }

    // Rumbo: hacia dónde va el bus (si se detiene, guarda el último)
    var rumbo by remember { mutableStateOf(0f) }
    LaunchedEffect(miUbicacion) {
        miUbicacion?.takeIf { it.hasBearing() && it.speed > 1f }?.let { rumbo = it.bearing }
    }

    // La primera vez que llega el GPS, la cámara va hacia el bus
    var yaCentrado by remember { mutableStateOf(false) }
    LaunchedEffect(miUbicacion) {
        if (miUbicacion != null && !yaCentrado) {
            yaCentrado = true
            camara.animate(CameraUpdateFactory.newLatLng(miPosicion), 800)
        }
    }

    // Enviar la ubicación al servidor en SEGUNDO PLANO (sigue con la pantalla bloqueada).
    // Arranca cuando ya hay permiso de ubicación (llegó la primera lectura).
    val linea = remember(nombreBus) { lineaPorNombre(nombreBus)?.clave ?: nombreBus.lowercase() }
    val hayGps = miUbicacion != null
    LaunchedEffect(hayGps, linea, compartiendo) {
        when {
            !compartiendo -> ServicioUbicacion.detener(context)     // ⏻ apagado: el bus desaparece
            hayGps -> ServicioUbicacion.iniciar(context, linea)
        }
    }
    // Android 13+: permiso para mostrar la notificación "Ruta en curso"
    val pedirNotificaciones = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pedirNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    // Al salir del mapa (volver a elegir bus o cerrar la app), termina la ruta y el bus desaparece.
    // Girar el celular NO cuenta: Android recrea la pantalla pero la ruta sigue.
    DisposableEffect(Unit) {
        onDispose {
            val girando = (context as? Activity)?.isChangingConfigurations == true
            if (!girando) ServicioUbicacion.detener(context)
        }
    }
    val estilo = remember { MapStyleOptions(ESTILO_MAPA_OSCURO) }

    // Igual que el mapa de core: según el zoom se ven puntos, burbujas o carritos 3D con nombre.
    var tamano by remember { mutableStateOf(IntSize.Zero) }
    var nivel by remember { mutableStateOf(siguienteNivel(NivelMapa.Lejos, ZOOM_INICIAL)) }
    var disposicion by remember { mutableStateOf<DisposicionMapa?>(null) }
    var seleccionado by remember { mutableStateOf<String?>(null) }
    var mapaListo by remember { mutableStateOf(false) }
    val buses = busesMapaPiloto

    LaunchedEffect(Unit) {
        snapshotFlow { camara.position.zoom }.collect { zoom -> nivel = siguienteNivel(nivel, zoom) }
    }
    LaunchedEffect(mapaListo, nivel, camara.isMoving, tamano, seleccionado) {
        if (camara.isMoving) return@LaunchedEffect
        val proyeccion = camara.projection ?: return@LaunchedEffect
        disposicion = calcularDisposicion(
            buses, nivel, proyeccion, tamano.width, tamano.height, densidad,
            miPosicion, seleccionado, iconos,
        )
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize().onSizeChanged { tamano = it },
        cameraPositionState = camara,
        onMapLoaded = { mapaListo = true },
        properties = MapProperties(mapStyleOptions = estilo),
        uiSettings = MapUiSettings(
            zoomControlsEnabled = false,
            myLocationButtonEnabled = false,
            compassEnabled = false,
            mapToolbarEnabled = false,
        ),
    ) {
        when (tab) {
            TabMapa.Buses -> {
                val bearing = camara.position.bearing
                val d = disposicion
                // Un marcador por bus (se reutiliza, nunca se recrea)
                for (bus in buses) {
                    key(bus.id) {
                        val direccion = bus.rumbo?.let { indiceDireccion(it, bearing) }
                        val icono = when (nivel) {
                            NivelMapa.Cerca -> iconos.carrito(bus.linea, direccion ?: 0, d?.etiquetas?.get(bus.id) ?: PosicionEtiqueta.Arriba)
                            NivelMapa.Medio -> iconos.burbuja(bus.linea, direccion)
                            NivelMapa.Lejos -> iconos.punto(bus.linea)
                        }
                        Marker(
                            state = remember { MarkerState(bus.posicion) },
                            icon = icono.descriptor,
                            anchor = icono.ancla,
                            visible = d == null || (bus.id in d.visibles && bus.id !in d.agrupados),
                            zIndex = if (bus.id == seleccionado) 90f else (-bus.posicion.latitude).toFloat(),
                            title = bus.linea.nombre,
                            onClick = {
                                seleccionado = bus.id
                                alcance.launch { camara.animate(CameraUpdateFactory.newLatLng(bus.posicion), 400) }
                                true
                            },
                        )
                    }
                }
                // Grupos con número (lejos y medio)
                d?.grupos?.forEach { grupo ->
                    key(grupo.clave) {
                        val limites = remember { LatLngBounds.builder().apply { grupo.buses.forEach { include(it.posicion) } }.build() }
                        val icono = iconos.grupo(grupo.buses.size)
                        Marker(
                            state = remember { MarkerState(limites.center) },
                            icon = icono.descriptor,
                            anchor = icono.ancla,
                            zIndex = 60f,
                            onClick = {
                                alcance.launch { camara.animate(CameraUpdateFactory.newLatLngBounds(limites, (48 * densidad).toInt()), 500) }
                                true
                            },
                        )
                    }
                }
            }
            TabMapa.Personas -> personasPrueba.forEach { p ->
                MarkerComposable(
                    keys = arrayOf(p.id, "personas"),
                    state = remember(p.id) { MarkerState(p.posicion) },
                    anchor = Offset(0.5f, 0.5f),
                    title = p.lugar,
                ) { MarcadorPersonas(p.cantidad) }
            }
        }

        // Mi bus (encima de todo)
        MarkerComposable(
            keys = arrayOf("yo"),
            state = marcador,
            anchor = Offset(0.5f, 0.5f),
            zIndex = 100f,
            flat = true,              // gira junto con el mapa
            rotation = rumbo - 45f,   // el ícono ya apunta 45° (noreste), por eso se resta
        ) { MiBus() }
    }
}

/** Mi bus: círculo amarillo con halos, como la referencia. */
@Composable
private fun MiBus() {
    Box(
        Modifier.size(92.dp).clip(CircleShape).background(Amarillo.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(64.dp).clip(CircleShape).background(Amarillo.copy(alpha = 0.35f)),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Amarillo)
                    .border(3.dp, Negro, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Lucide.Navigation, contentDescription = "Mi bus", tint = Negro, modifier = Modifier.size(20.dp))
            }
        }
    }
}

/** Personas esperando: círculo amarillo con el número. */
@Composable
private fun MarcadorPersonas(cantidad: Int) {
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(Amarillo)
            .border(2.dp, Negro, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Lucide.User, contentDescription = null, tint = Negro, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text("$cantidad", color = Negro, fontFamily = FuenteApp, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

// ---------------------------------------------------------------------
//  Tarjeta de abajo con tabs
// ---------------------------------------------------------------------

/**
 * Tarjeta de abajo. Por defecto MINIMIZADA (solo los dos tabs).
 * Se maximiza (aparece la lista) con: la rayita/flecha de arriba, deslizando hacia arriba,
 * o tocando un tab. Se minimiza con la flecha o deslizando hacia abajo.
 */
@Composable
private fun TarjetaMapa(
    tab: TabMapa,
    onTab: (TabMapa) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expandida by rememberSaveable { mutableStateOf(false) }
    val giroFlecha by animateFloatAsState(if (expandida) 180f else 0f, tween(250), label = "flecha")
    // Deslizar en la parte de arriba (rayita + tabs): arriba = maximizar, abajo = minimizar
    var arrastre by remember { mutableStateOf(0f) }
    val deslizar = Modifier.draggable(
        orientation = Orientation.Vertical,
        state = rememberDraggableState { d -> arrastre += d },
        onDragStarted = { arrastre = 0f },
        onDragStopped = {
            if (arrastre < -40f) expandida = true
            if (arrastre > 40f) expandida = false
        },
    )

    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Panel)
            .border(1.5.dp, Amarillo, RoundedCornerShape(28.dp)) // borde amarillo de la tarjeta
            .animateContentSize(tween(300))
            .padding(start = 20.dp, end = 20.dp, bottom = 20.dp)
    ) {
        // Rayita + flecha para maximizar / minimizar
        Box(
            deslizar
                .fillMaxWidth()
                .clickable { expandida = !expandida }
                .padding(top = 8.dp, bottom = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .size(width = 40.dp, height = 5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.25f))
                )
                Icon(
                    Lucide.ChevronUp,
                    contentDescription = if (expandida) TextosMapaPiloto.minimizar else TextosMapaPiloto.maximizar,
                    tint = Amarillo,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer { rotationZ = giroFlecha },
                )
            }
        }

        // Tabs (tocar uno también maximiza)
        Row(deslizar, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TabPastilla(Lucide.Bus, TextosMapaPiloto.tabBuses, tab == TabMapa.Buses) {
                onTab(TabMapa.Buses); expandida = true
            }
            TabPastilla(Lucide.Users, TextosMapaPiloto.tabPersonas, tab == TabMapa.Personas, avatares = pasajerosConectadosPrueba) {
                onTab(TabMapa.Personas); expandida = true
            }
        }

        // Contenido según el tab (solo maximizada)
        if (expandida) {
            Spacer(Modifier.height(18.dp))
            AnimatedContent(
                targetState = tab,
                transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(150)) },
                label = "tab",
            ) { t ->
                // Las dos listas van aquí mismo, dentro de la tarjeta (sin abrir otra pantalla)
                when (t) {
                    TabMapa.Personas -> ListaPersonasEnTarjeta(pasajerosConectadosPrueba)
                    TabMapa.Buses -> ListaBusesEnTarjeta(busesMapaPiloto)
                }
            }
        }
    }
}

/** Pastilla del tab: amarilla si está elegida (ícono en círculo negro), gris si no. */
@Composable
private fun TabPastilla(
    icono: ImageVector,
    texto: String,
    elegido: Boolean,
    avatares: List<PasajeroConectado> = emptyList(), // si hay, van en lugar del ícono (caras + "+N")
    onClick: () -> Unit,
) {
    val fondo by animateColorAsState(if (elegido) Amarillo else Gris, tween(250), label = "fondoTab")
    val colorTexto by animateColorAsState(if (elegido) Negro else Color.White, tween(250), label = "textoTab")
    Row(
        Modifier
            .height(44.dp)
            .clip(RoundedCornerShape(50))
            .background(fondo)
            // Borde amarillo para que se note que es un botón (más fuerte si no está elegido)
            .border(1.5.dp, if (elegido) Color.White.copy(alpha = 0.35f) else Amarillo.copy(alpha = 0.7f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(start = 5.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (avatares.isNotEmpty()) {
            AvataresApilados(avatares, colorBorde = fondo, tamano = 34.dp, textoMas = 12.sp)
        } else {
            Box(
                Modifier.size(34.dp).clip(CircleShape).background(if (elegido) Negro else Color.Transparent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icono, contentDescription = null, tint = if (elegido) Amarillo else Color.White, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.width(6.dp))
        Text(texto, color = colorTexto, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}

// ---------------------------------------------------------------------
//  Previews (sin mapa: Google Maps no se dibuja en la vista previa)
// ---------------------------------------------------------------------

@Preview(showBackground = true, widthDp = 390, heightDp = 844, name = "Mapa · Buses")
@Composable
private fun PreviewMapaBuses() = MapaPilotoScreen(tabInicial = TabMapa.Buses)

@Preview(showBackground = true, widthDp = 390, heightDp = 844, name = "Mapa · Personas")
@Composable
private fun PreviewMapaPersonas() = MapaPilotoScreen(tabInicial = TabMapa.Personas)
