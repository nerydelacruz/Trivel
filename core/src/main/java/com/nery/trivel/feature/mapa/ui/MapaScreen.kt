package com.nery.trivel.feature.mapa.ui

import androidx.compose.foundation.layout.PaddingValues
import com.composables.icons.lucide.ChevronLeft
import androidx.compose.runtime.saveable.rememberSaveable
import com.nery.trivel.core.ui.theme.ColoresTrivel
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Ellipsis
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Minus
import com.composables.icons.lucide.Navigation
import com.composables.icons.lucide.Plus
import com.composables.icons.lucide.Search
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.Dash
import com.google.android.gms.maps.model.Gap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.nery.trivel.feature.mapa.ui.marcadores.DisposicionMapa
import com.nery.trivel.feature.mapa.ui.marcadores.IconosBuses
import com.nery.trivel.feature.mapa.ui.marcadores.NivelMapa
import com.nery.trivel.feature.mapa.ui.marcadores.PosicionEtiqueta
import com.nery.trivel.feature.mapa.ui.marcadores.calcularDisposicion
import com.nery.trivel.feature.mapa.ui.marcadores.indiceDireccion
import com.nery.trivel.feature.mapa.ui.marcadores.siguienteNivel
import com.nery.trivel.core.gps.rememberMiUbicacion
import kotlinx.coroutines.launch

// =====================================================================
//  PANTALLA DEL MAPA
//  Google Maps normal (con negocios y lugares) y los buses dibujados
//  según el zoom: grupos/puntos (lejos), burbujas (medio) y carritos con
//  nombre (cerca). Los datos salen de DatosPruebaMapa.kt.
// =====================================================================

// Paleta de Trivel (core/ui/theme/ColoresTrivel.kt)
private val C = ColoresTrivel
private val ColorUsuario = C.Amarillo     // punto "estoy aquí" y su círculo
private val TextoBoton = C.Negro

/** true = si todavía no hay pilotos conectados en la región, se muestran los buses de prueba. */
private const val PRUEBA_SI_NO_HAY_PILOTOS = true

/**
 * @param region   región que abrió la card (Antigua, Chimaltenango); null = todos los buses
 * @param onVolver botón ‹ de arriba
 */
@Composable
fun MapaScreen(region: RegionMapa? = null, onVolver: () -> Unit = {}) {
    val context = LocalContext.current
    val densidad = LocalDensity.current.density
    val alcance = rememberCoroutineScope()
    val iconos = remember { IconosBuses(context) }

    // Buses reales: llegan del servidor (pilotos conectados). Si cambia `posicion` o `rumbo`, el mismo marcador se actualiza.
    // Para ver los de prueba: val buses = busesEnMapaPrueba
    val vivos = rememberBusesEnVivo()
    // Buses de la región (en vivo; si no hay pilotos todavía, los de prueba)
    val busesRegion = remember(vivos, region) {
        val claves = region?.lineas?.map { it.clave }?.toSet()
        val enRegion = { lista: List<BusEnMapaPrueba> -> if (claves == null) lista else lista.filter { it.linea.clave in claves } }
        enRegion(vivos).ifEmpty { if (PRUEBA_SI_NO_HAY_PILOTOS) enRegion(busesEnMapaPrueba) else emptyList() }
    }
    // Línea elegida en el panel (null = todas) y modo lista/mosaico
    var filtro by rememberSaveable { mutableStateOf<String?>(null) }
    var enLista by rememberSaveable { mutableStateOf(false) }
    val buses = remember(busesRegion, filtro) { busesRegion.filter { filtro == null || it.linea.clave == filtro } }
    val centroInicial = region?.centro ?: centroMapaPrueba

    // GPS real del pasajero (null mientras no hay permiso o no llega la primera lectura)
    val miUbicacion = rememberMiUbicacion()
    val miPosicion = miUbicacion?.let { LatLng(it.latitude, it.longitude) }
    val puntoUsuario = remember { MarkerState(centroMapaPrueba) }
    LaunchedEffect(miPosicion) { miPosicion?.let { puntoUsuario.position = it } }

    val camara = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(centroInicial, ZOOM_INICIAL)
    }

    // La primera vez que llega el GPS, la cámara va a donde está el pasajero
    var yaCentrado by remember { mutableStateOf(false) }
    LaunchedEffect(miPosicion) {
        // Si el pasajero está lejos de la región (más de 5 km), la cámara se queda en la región.
        if (miPosicion != null && !yaCentrado && (region == null || metrosEntre(miPosicion, region.centro) < 5_000)) {
            yaCentrado = true
            camara.animate(CameraUpdateFactory.newLatLngZoom(miPosicion, ZOOM_INICIAL), 800)
        }
    }
    var tamano by remember { mutableStateOf(IntSize.Zero) }
    var nivel by remember { mutableStateOf(siguienteNivel(NivelMapa.Lejos, ZOOM_INICIAL)) }
    var disposicion by remember { mutableStateOf<DisposicionMapa?>(null) }
    var seleccionado by remember { mutableStateOf<String?>(null) }
    val alfa = remember { Animatable(1f) }
    var mapaListo by remember { mutableStateOf(false) }

    // Nivel según el zoom (con histéresis). Al cambiar, los íconos aparecen con un fundido corto.
    LaunchedEffect(Unit) {
        snapshotFlow { camara.position.zoom }.collect { zoom ->
            val nuevo = siguienteNivel(nivel, zoom)
            if (nuevo != nivel) {
                nivel = nuevo
                alcance.launch { alfa.snapTo(0f); alfa.animateTo(1f, tween(220)) }
            }
        }
    }

    // Grupos y nombres: se recalculan cuando la cámara se detiene o cambia el nivel.
    LaunchedEffect(mapaListo, nivel, camara.isMoving, tamano, buses, seleccionado) {
        if (camara.isMoving) return@LaunchedEffect
        val proyeccion = camara.projection ?: return@LaunchedEffect
        disposicion = calcularDisposicion(
            buses, nivel, proyeccion, tamano.width, tamano.height, densidad,
            miPosicion ?: centroMapaPrueba, seleccionado, iconos,
        )
    }

    Box(Modifier.fillMaxSize().onSizeChanged { tamano = it }) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = camara,
            onMapLoaded = { mapaListo = true },   // ya hay proyección: primer cálculo de grupos y nombres
            // Con panel abajo: el mapa centra y encuadra los buses arriba del panel
            contentPadding = if (region != null) PaddingValues(bottom = 290.dp) else PaddingValues(),
            // Estilo normal de Google Maps: se ven negocios y lugares para orientarse.
            // Se ocultan los controles de Google: usamos los nuestros.
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                myLocationButtonEnabled = false,
                compassEnabled = false,
                mapToolbarEnabled = false,
            ),
        ) {
            // Solo con GPS real: zona cercana (círculo punteado) y punto azul del pasajero.
            if (miPosicion != null) {
                Circle(
                    center = miPosicion,
                    radius = RADIO_CERCANIA_METROS,
                    fillColor = ColorUsuario.copy(alpha = 0.10f),
                    strokeColor = C.AmarilloTexto.copy(alpha = 0.8f),
                    strokeWidth = 3f,
                    strokePattern = listOf(Dash(24f), Gap(16f)),
                )

                MarkerComposable(
                    keys = arrayOf("usuario"),
                    state = puntoUsuario,
                    anchor = Offset(0.5f, 0.5f),
                    zIndex = 50f,
                ) { PuntoUsuario() }
            }

            val bearing = camara.position.bearing
            val d = disposicion

            // ---------- Un marcador por bus (se reutiliza, nunca se recrea) ----------
            for (bus in buses) {
                key(bus.id) {
                    val estado = remember { MarkerState(bus.posicion) }
                    LaunchedEffect(bus.posicion) { estado.position = bus.posicion }

                    val direccion = bus.rumbo?.let { indiceDireccion(it, bearing) }
                    val icono = when (nivel) {
                        NivelMapa.Cerca -> iconos.carrito(bus.linea, direccion ?: 0, d?.etiquetas?.get(bus.id) ?: PosicionEtiqueta.Arriba)
                        NivelMapa.Medio -> iconos.burbuja(bus.linea, direccion)
                        NivelMapa.Lejos -> iconos.punto(bus.linea)
                    }
                    val visible = d == null || (bus.id in d.visibles && bus.id !in d.agrupados)

                    Marker(
                        state = estado,
                        icon = icono.descriptor,
                        anchor = icono.ancla,
                        flat = false,
                        alpha = alfa.value,
                        visible = visible,
                        // El que está más al sur va al frente; el seleccionado, encima de todos.
                        zIndex = if (bus.id == seleccionado) 100f else (-bus.posicion.latitude).toFloat(),
                        title = bus.linea.nombre,
                        contentDescription = bus.linea.nombre,
                        onClick = {
                            seleccionado = bus.id
                            alcance.launch { camara.animate(CameraUpdateFactory.newLatLng(bus.posicion), 400) }
                            // LÓGICA: aquí se abre la card con el bus 3D.
                            true
                        },
                    )
                }
            }

            // ---------- Grupos con número (niveles lejos y medio) ----------
            d?.grupos?.forEach { grupo ->
                key(grupo.clave) {
                    val centro = remember {
                        LatLngBounds.builder().apply { grupo.buses.forEach { include(it.posicion) } }.build().center
                    }
                    val icono = iconos.grupo(grupo.buses.size)
                    Marker(
                        state = remember { MarkerState(centro) },
                        icon = icono.descriptor,
                        anchor = icono.ancla,
                        alpha = alfa.value,
                        zIndex = 60f,
                        contentDescription = "${grupo.buses.size} buses",
                        onClick = {
                            // Acerca la cámara a los buses del grupo (48 dp de margen).
                            val limites = LatLngBounds.builder().apply { grupo.buses.forEach { include(it.posicion) } }.build()
                            alcance.launch { camara.animate(CameraUpdateFactory.newLatLngBounds(limites, (48 * densidad).toInt()), 500) }
                            true
                        },
                    )
                }
            }
        }

        // ---------- Arriba: regresar ----------
        Box(
            Modifier
                .fillMaxWidth()
                .systemBarsPadding()
                .padding(16.dp)
        ) {
            BotonMapa(Lucide.ChevronLeft, "Regresar", Modifier.align(Alignment.TopStart), onClick = onVolver)
        }

        // ---------- Zoom y "mi ubicación" (abajo a la izquierda) ----------
        Column(
            Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp, bottom = 120.dp)
        ) {
            Column(
                Modifier
                    .width(52.dp)
                    .shadow(6.dp, RoundedCornerShape(16.dp))
                    .background(C.Blanco, RoundedCornerShape(16.dp))
                    .border(1.dp, C.Borde, RoundedCornerShape(16.dp)),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                IconoZoom(Lucide.Plus, "Acercar") {
                    alcance.launch { camara.animate(CameraUpdateFactory.zoomIn()) }
                }
                IconoZoom(Lucide.Minus, "Alejar") {
                    alcance.launch { camara.animate(CameraUpdateFactory.zoomOut()) }
                }
            }
            Spacer(Modifier.height(12.dp))
            // Centra el mapa en el pasajero (sin GPS todavía: centro de Antigua).
            BotonMapa(Lucide.Navigation, "Mi ubicación", fondo = C.Amarillo, colorIcono = C.Negro) {
                alcance.launch { camara.animate(CameraUpdateFactory.newLatLngZoom(miPosicion ?: centroInicial, 16.5f)) }
            }
        }

        // ---------- Panel de abajo: elegir línea / lista de buses ----------
        if (region != null) {
            PanelBuses(
                region = region,
                buses = busesRegion,
                filtro = filtro,
                enLista = enLista,
                desde = miPosicion ?: region.centro,
                onFiltro = { clave ->
                    filtro = clave
                    // Encuadra los buses de la línea elegida
                    val elegidos = busesRegion.filter { clave == null || it.linea.clave == clave }
                    if (elegidos.isNotEmpty()) {
                        val limites = LatLngBounds.builder().apply { elegidos.forEach { include(it.posicion) } }.build()
                        alcance.launch {
                            runCatching { camara.animate(CameraUpdateFactory.newLatLngBounds(limites, (80 * densidad).toInt()), 500) }
                        }
                    }
                },
                onCambiarModo = { enLista = it },
                onBusElegido = { bus ->
                    enLista = false
                    seleccionado = bus.id
                    alcance.launch { camara.animate(CameraUpdateFactory.newLatLngZoom(bus.posicion, 17.5f), 500) }
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

// Punto amarillo con borde negro y halo amarillo.
@Composable
private fun PuntoUsuario() {
    Box(
        Modifier
            .size(36.dp)
            .background(ColorUsuario.copy(alpha = 0.30f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(18.dp)
                .background(ColorUsuario, CircleShape)
                .border(3.dp, C.Negro, CircleShape) // borde negro: se distingue sobre el mapa claro
        )
    }
}

// Botón blanco con sombra (buscar, más, mi ubicación).
@Composable
private fun BotonMapa(
    icono: ImageVector,
    descripcion: String,
    modifier: Modifier = Modifier,
    fondo: Color = C.Blanco,
    colorIcono: Color = TextoBoton,
    onClick: () -> Unit,
) {
    Box(
        modifier
            .size(52.dp)
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .background(fondo, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icono, contentDescription = descripcion, tint = colorIcono, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun IconoZoom(icono: ImageVector, descripcion: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(52.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icono, contentDescription = descripcion, tint = TextoBoton, modifier = Modifier.size(22.dp))
    }
}
