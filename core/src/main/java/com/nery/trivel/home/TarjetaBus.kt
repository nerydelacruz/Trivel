package com.nery.trivel.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.em
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.ArrowUpRight
import com.composables.icons.lucide.ChevronsRight
import com.composables.icons.lucide.Clock
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Map
import com.composables.icons.lucide.MapPin
import com.composables.icons.lucide.Route
import com.nery.trivel.core.ui.theme.FuenteApp
import com.nery.trivel.home.bus3d.ALTO_DISENO
import com.nery.trivel.home.bus3d.ANCHO_DISENO
import com.nery.trivel.home.bus3d.DURACION_CICLO
import com.nery.trivel.home.bus3d.Escena3D
import com.nery.trivel.home.bus3d.EstadoBus
import com.nery.trivel.home.bus3d.FondoTarjeta
import com.nery.trivel.home.bus3d.NodosBus
import com.nery.trivel.home.bus3d.ajustarProyeccion
import com.nery.trivel.home.bus3d.calcularEstado
import com.nery.trivel.home.bus3d.dibujarEstelas
import com.nery.trivel.home.bus3d.dibujarHalos
import com.nery.trivel.home.bus3d.rememberCamaraTarjeta
import com.nery.trivel.home.bus3d.rememberHaloFaro
import com.google.android.filament.Engine
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberView

// =====================================================================
//  TARJETA DE RUTA CON BUS 3D
//  Capas (de atrás hacia adelante): fondo → vista 3D → estelas/halos → interfaz.
//  Cada bus dura 6 s: entra, se queda en movimiento, sale y entra el siguiente.
//  Los textos y colores salen de DatosPrueba.kt.
// =====================================================================

@Composable
fun TarjetaBus(
    buses: List<BusPrueba>,
    modifier: Modifier = Modifier,
    engine: Engine = rememberEngine(),   // pásale el mismo motor a todas las cards
    onVerRuta: () -> Unit = {},          // botón ↗: abre el mapa con los buses de la región
) {
    var indice by remember { mutableIntStateOf(0) }
    val actual = buses[indice]
    val siguiente = buses[(indice + 1) % buses.size]

    val view = rememberView(engine)
    val camara = rememberCamaraTarjeta(engine)
    val halo = rememberHaloFaro()

    // Estado que cambia cada cuadro. No es estado de Compose: se lee en las
    // fases de dibujo, y `cuadro` avisa que hay que volver a dibujar.
    val estado = remember { EstadoBus() }
    val nodos = remember { arrayOfNulls<NodosBus>(1) }
    val reloj = remember { FloatArray(2) }              // [tiempo del ciclo, tiempo total]
    val cuadro = remember { mutableLongStateOf(0L) }
    var tamano by remember { mutableStateOf(IntSize.Zero) }
    var enReposo by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(true) }

    // Reloj de la animación. Se detiene si la tarjeta no está en pantalla.
    LaunchedEffect(visible, buses.size) {
        if (!visible) return@LaunchedEffect
        var anterior = -1L
        var espera = 0f
        while (true) {
            withFrameNanos { ahora ->
                val dt = if (anterior < 0) 0f else ((ahora - anterior) / 1e9f).coerceAtMost(0.1f)
                anterior = ahora
                // Mientras el modelo carga, el reloj del ciclo espera (máx. 3 s) para que
                // el bus siempre haga su entrada completa.
                if (nodos[0] != null || espera > 3f) reloj[0] += dt else espera += dt
                reloj[1] += dt
                if (reloj[0] >= DURACION_CICLO) {
                    reloj[0] -= DURACION_CICLO
                    nodos[0] = null
                    espera = 0f
                    indice = (indice + 1) % buses.size   // Dorita → Esmeralda → Azul Antigua → Norma → …
                }
                calcularEstado(reloj[0], reloj[1], estado)
                nodos[0]?.aplicar(estado)
                camara.ajustarProyeccion(tamano.width, tamano.height)
                if (enReposo != estado.enReposo) enReposo = estado.enReposo
                cuadro.longValue = ahora
            }
        }
    }

    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(ANCHO_DISENO / ALTO_DISENO)
            .clip(RoundedCornerShape(32.dp))
            .onSizeChanged { tamano = it }
            .onGloballyPositioned { visible = it.boundsInWindow().height > 0f }
    ) {
        // 1. Fondo con fundido de color.
        FondoTarjeta(actual.colores, Modifier.fillMaxSize())

        // 2. Vista 3D transparente.
        Escena3D(
            actual = actual,
            siguiente = siguiente,
            view = view,
            camara = camara,
            enReposo = enReposo || !visible,
            engine = engine,
            onNodosListos = { nodos[0] = it; it.aplicar(estado) },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    cuadro.longValue
                    alpha = estado.alfa3D
                },
        )

        // 3. Estelas y halos de los faros.
        Canvas(Modifier.fillMaxSize()) {
            cuadro.longValue
            if (nodos[0] == null) return@Canvas   // el modelo aún no cargó
            dibujarHalos(view, estado, actual.alturaFaros, halo)
            dibujarEstelas(view, estado, actual.colores.estela)
        }

        // 4. Interfaz.
        InterfazTarjeta(
            bus = actual,
            onVerRuta = onVerRuta,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    cuadro.longValue
                    alpha = estado.alfaTextos
                },
        )
    }
}

@Composable
private fun InterfazTarjeta(bus: BusPrueba, onVerRuta: () -> Unit, modifier: Modifier = Modifier) {
    val texto = bus.colores.texto          // blanco, u oscuro en buses claros
    val fondoChip = bus.colores.chipsFondo
    Box(modifier.padding(20.dp)) {
        Column(Modifier.align(Alignment.TopStart)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipTranslucido(bus.frecuencia, texto, fondoChip)
                    ChipTranslucido(bus.sentido, texto, fondoChip)
                }
                // Botón ↗: abre el mapa con los buses de esta región
                Box(
                    Modifier.size(52.dp).background(Color.White, CircleShape).clip(CircleShape).clickable(onClick = onVerRuta),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Lucide.ArrowUpRight, contentDescription = "Ver ruta", tint = bus.colores.botonTexto, modifier = Modifier.size(22.dp))
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Lucide.MapPin, contentDescription = null, tint = texto, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(bus.nombre, color = texto, fontSize = 15.sp, fontFamily = FuenteApp)
            }
            Spacer(Modifier.height(4.dp))
            // Se achica solo (34 → 22 sp) para que origen y destino quepan en 2 líneas.
            BasicText(
                "${bus.origen} →\n${bus.destino}",
                maxLines = 2,
                autoSize = TextAutoSize.StepBased(minFontSize = 22.sp, maxFontSize = 34.sp, stepSize = 1.sp),
                style = TextStyle(
                    color = texto,
                    lineHeight = 1.12.em,
                    fontFamily = FuenteApp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }

        // Fila inferior: píldora con íconos, reloj, duración y distancia.
        Row(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                Modifier
                    .weight(1f)
                    .height(56.dp)
                    .background(fondoChip, CircleShape)
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconoTarjeta(Lucide.Map, texto)
                IconoTarjeta(Lucide.ChevronsRight, texto)
                IconoTarjeta(Lucide.Route, texto)
            }
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier.size(56.dp).background(fondoChip, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                IconoTarjeta(Lucide.Clock, texto)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(bus.duracion, color = texto.copy(alpha = 0.85f), fontSize = 13.sp, fontFamily = FuenteApp)
                Text(bus.distancia, color = texto, fontSize = 20.sp, fontFamily = FuenteApp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// Chip «Cada 15 min» / «Solo ida»: alto 40, radio 20.
@Composable
private fun ChipTranslucido(texto: String, color: Color, fondo: Color) {
    Box(
        Modifier
            .height(40.dp)
            .background(fondo, RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(texto, color = color, fontSize = 14.sp, fontFamily = FuenteApp)
    }
}

@Composable
private fun IconoTarjeta(icono: ImageVector, color: Color) {
    Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
}
