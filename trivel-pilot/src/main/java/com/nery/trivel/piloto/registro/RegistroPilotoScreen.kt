package com.nery.trivel.piloto.registro

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.composables.icons.lucide.RotateCcw
import com.nery.trivel.piloto.registro.verificacion.EstadoFoto
import com.nery.trivel.piloto.registro.verificacion.Foto
import com.nery.trivel.piloto.registro.verificacion.uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import com.composables.icons.lucide.IdCard
import com.composables.icons.lucide.FileText
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.Camera
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.ChevronLeft
import com.composables.icons.lucide.Hourglass
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.ScanFace
import com.composables.icons.lucide.ShieldCheck
import com.nery.trivel.core.ui.theme.FuenteApp

// =====================================================================
//  REGISTRO DEL PILOTO (identificación)
//  ┌────┬──────────────────┐
//  │ ✓  │  [<]             │
//  │ T  │                  │
//  │ P  │  Tu DPI          │  ← panel: lo que hace el piloto
//  │ ┊  │  [ 📷 Frente  ]  │
//  │ ▣  │  [ 📷 Atrás   ]  │
//  │ ┊  │                  │
//  │ □  │  [ Continuar  ]  │
//  └────┴──────────────────┘
//   ↑ barra de pasos (texto vertical, línea punteada)
//  Pantalla sin lógica: recibe el estado de las fotos y avisa los toques.
//  La versión con cámara + ML Kit está en RegistroPiloto.kt.
// =====================================================================

private val ColorBarra = Color(0xFF0E0F12)
private val ColorPanel = Color(0xFF1E2128)
private val ColorCampo = Color(0xFF2A2E37)
private val Amarillo = Color(0xFFF2C641)
private val TextoOscuro = Color(0xFF17181B)
private val TextoTenue = Color(0x99FFFFFF)
private val Rojo = Color(0xFFFF6B6B)

private const val ANIM_PASO = 450 // ms que tarda en cambiar de paso

@Composable
fun RegistroPilotoScreen(
    onVolver: () -> Unit,    // atrás desde el primer paso
    onTerminar: () -> Unit,  // botón final
    fotos: Map<Foto, EstadoFoto> = fotosDePrueba,
    onTomarFoto: (Foto) -> Unit = {},
    puedeContinuar: (PasoRegistro) -> Boolean = { true },
    pasos: List<PasoRegistro> = pasosRegistro,
    pasoInicial: Int = 0,    // para las vistas previas
    onOmitir: (() -> Unit)? = null, // TEMPORAL: saltar la verificación mientras se prueba
) {
    // paso == pasos.size → pantalla "¡Todo listo!"
    var paso by rememberSaveable { mutableStateOf(pasoInicial) }
    val terminado = paso >= pasos.size

    val atras: () -> Unit = {
        if (!terminado) {
            if (paso > 0) paso-- else onVolver()
        }
    }
    BackHandler(enabled = !terminado) { atras() }

    Row(
        Modifier
            .fillMaxSize()
            .background(ColorBarra)
    ) {
        BarraPasos(
            pasos = pasos,
            actual = paso,
            onIrA = { if (it < paso && !terminado) paso = it }, // solo se puede volver a pasos hechos
            modifier = Modifier
                .fillMaxHeight()
                .systemBarsPadding()
                .width(72.dp),
        )

        Column(
            Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(topStart = 36.dp, bottomStart = 36.dp))
                .background(ColorPanel)
                .systemBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            // Botón atrás (se esconde al final) + "Omitir" (temporal)
            Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                if (!terminado) BotonCuadrado(Lucide.ChevronLeft, onClick = atras)
                Spacer(Modifier.weight(1f))
                if (onOmitir != null && !terminado) {
                    Text(
                        TextosRegistro.omitir,
                        color = TextoTenue,
                        fontFamily = FuenteApp,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOmitir)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }

            AnimatedContent(
                targetState = paso,
                transitionSpec = {
                    val dir = if (targetState > initialState) 1 else -1 // adelante = sube
                    (slideInVertically(tween(ANIM_PASO)) { dir * it / 5 } + fadeIn(tween(ANIM_PASO)))
                        .togetherWith(slideOutVertically(tween(ANIM_PASO)) { -dir * it / 5 } + fadeOut(tween(ANIM_PASO / 2)))
                },
                modifier = Modifier.weight(1f),
                label = "paso",
            ) { p ->
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(top = 28.dp)
                ) {
                    if (p >= pasos.size) {
                        PasoListo()
                    } else {
                        Text(pasos[p].titulo, color = Color.White, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold, fontSize = 26.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(pasos[p].subtitulo, color = TextoTenue, fontFamily = FuenteApp, fontSize = 15.sp)
                        Spacer(Modifier.height(28.dp))
                        val estado = { f: Foto -> fotos[f] ?: EstadoFoto.Falta }
                        when (p) {
                            0 -> PasoDpi(estado, onTomarFoto)
                            1 -> PasoLicencia(estado, onTomarFoto)
                            2 -> PasoSelfie(estado(Foto.Selfie)) { onTomarFoto(Foto.Selfie) }
                            3 -> PasoDocumentoBus(estado(Foto.DocumentoBus)) { onTomarFoto(Foto.DocumentoBus) }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            BotonPrincipal(
                texto = when {
                    terminado -> TextosRegistro.listoBoton
                    paso == pasos.lastIndex -> TextosRegistro.terminar
                    else -> TextosRegistro.continuar
                },
                habilitado = terminado || puedeContinuar(pasos[paso]), // todas las fotos del paso listas
                onClick = {
                    // LÓGICA: aquí se enviarían las fotos al servidor al terminar.
                    if (terminado) onTerminar() else paso++
                },
            )
        }
    }
}

// ---------------------------------------------------------------------
//  BARRA DE PASOS (izquierda)
// ---------------------------------------------------------------------

@Composable
private fun BarraPasos(
    pasos: List<PasoRegistro>,
    actual: Int,
    onIrA: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        pasos.forEachIndexed { i, p ->
            ItemPaso(
                paso = p,
                estado = when {
                    i < actual -> EstadoPaso.Hecho
                    i == actual -> EstadoPaso.Actual
                    else -> EstadoPaso.Pendiente
                },
                onClick = { onIrA(i) },
            )
            LineaPunteada(hecha = i < actual, modifier = Modifier.weight(1f))
        }
        // Meta final, como el ✓ de la referencia.
        IconoPaso(Lucide.Check, if (actual >= pasos.size) EstadoPaso.Actual else EstadoPaso.Pendiente)
    }
}

private enum class EstadoPaso { Hecho, Actual, Pendiente }

@Composable
private fun ItemPaso(paso: PasoRegistro, estado: EstadoPaso, onClick: () -> Unit) {
    val colorTexto by animateColorAsState(
        when (estado) {
            EstadoPaso.Actual -> Color.White
            EstadoPaso.Hecho -> Color.White.copy(alpha = 0.6f)
            EstadoPaso.Pendiente -> Color.White.copy(alpha = 0.3f)
        },
        tween(ANIM_PASO), label = "textoPaso",
    )
    Column(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = estado == EstadoPaso.Hecho, onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        IconoPaso(if (estado == EstadoPaso.Hecho) Lucide.Check else paso.icono, estado)
        Spacer(Modifier.height(10.dp))
        Text(
            paso.nombre,
            color = colorTexto,
            fontFamily = FuenteApp,
            fontWeight = if (estado == EstadoPaso.Actual) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = 13.sp,
            maxLines = 1,
            modifier = Modifier.textoVertical(),
        )
    }
}

@Composable
private fun IconoPaso(icono: ImageVector, estado: EstadoPaso) {
    val fondo by animateColorAsState(if (estado == EstadoPaso.Pendiente) Color.Transparent else Amarillo, tween(ANIM_PASO), label = "fondoPaso")
    Box(
        Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(fondo)
            .then(
                if (estado == EstadoPaso.Pendiente)
                    Modifier.border(1.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                else Modifier
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icono,
            contentDescription = null,
            tint = if (estado == EstadoPaso.Pendiente) Color.White.copy(alpha = 0.35f) else TextoOscuro,
            modifier = Modifier.size(17.dp),
        )
    }
}

@Composable
private fun LineaPunteada(hecha: Boolean, modifier: Modifier = Modifier) {
    val color by animateColorAsState(if (hecha) Amarillo else Color.White.copy(alpha = 0.18f), tween(ANIM_PASO), label = "linea")
    Canvas(modifier.width(2.dp).padding(vertical = 8.dp)) {
        drawLine(
            color = color,
            start = Offset(size.width / 2, 0f),
            end = Offset(size.width / 2, size.height),
            strokeWidth = size.width,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f)),
        )
    }
}

/** Gira un texto 90° (se lee de abajo hacia arriba) y le da el espacio correcto. */
private fun Modifier.textoVertical() = this
    .layout { medible, restricciones ->
        val p = medible.measure(Constraints(maxWidth = restricciones.maxHeight))
        layout(p.height, p.width) {
            p.place(-(p.width - p.height) / 2, (p.width - p.height) / 2)
        }
    }
    .rotate(-90f)

// ---------------------------------------------------------------------
//  CONTENIDO DE CADA PASO (derecha)
// ---------------------------------------------------------------------

@Composable
private fun PasoDpi(estado: (Foto) -> EstadoFoto, onTomar: (Foto) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        FotosFrenteAtras(Foto.DpiFrente, Foto.DpiAtras, estado, onTomar)
        Aviso(TextosRegistro.avisoDpi)
    }
}

@Composable
private fun PasoLicencia(estado: (Foto) -> EstadoFoto, onTomar: (Foto) -> Unit) {
    FotosFrenteAtras(Foto.LicenciaFrente, Foto.LicenciaAtras, estado, onTomar)
}

@Composable
private fun PasoSelfie(estado: EstadoFoto, onTomar: () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        val borde by animateColorAsState(colorBorde(estado), label = "selfie")
        Box(
            Modifier
                .size(190.dp)
                .clip(CircleShape)
                .background(ColorCampo)
                .border(2.dp, borde, CircleShape)
                .clickable(onClick = onTomar),
            contentAlignment = Alignment.Center,
        ) {
            val uri = estado.uri
            if (uri != null) Miniatura(uri, Modifier.fillMaxSize(), atenuada = estado !is EstadoFoto.Lista)
            when (estado) {
                EstadoFoto.Falta -> Icon(Lucide.ScanFace, null, tint = Color.White.copy(alpha = 0.35f), modifier = Modifier.size(72.dp))
                is EstadoFoto.Revisando -> CircularProgressIndicator(color = Amarillo, strokeWidth = 3.dp)
                is EstadoFoto.Lista -> Unit
                is EstadoFoto.Error -> Icon(Lucide.ScanFace, null, tint = Rojo, modifier = Modifier.size(56.dp))
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            when (estado) {
                is EstadoFoto.Error -> estado.mensaje
                is EstadoFoto.Revisando -> TextosRegistro.revisando
                else -> TextosRegistro.consejosSelfie
            },
            color = if (estado is EstadoFoto.Error) Rojo else TextoTenue,
            fontFamily = FuenteApp, fontSize = 13.sp, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(22.dp))
        Row(
            Modifier
                .clip(RoundedCornerShape(50))
                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(50))
                .clickable(onClick = onTomar)
                .padding(horizontal = 22.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Lucide.Camera, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                if (estado == EstadoFoto.Falta) TextosRegistro.tomarSelfie else TextosRegistro.repetirSelfie,
                color = Color.White, fontFamily = FuenteApp, fontWeight = FontWeight.Medium, fontSize = 15.sp,
            )
        }
    }
}

@Composable
private fun PasoDocumentoBus(estado: EstadoFoto, onTomar: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TarjetaFoto(
            titulo = TextosRegistro.tomarFotoDocumento,
            icono = Lucide.FileText,
            estado = estado,
            onClick = onTomar,
            modifier = Modifier.fillMaxWidth().height(160.dp),
        )
        if (estado is EstadoFoto.Lista) {
            Text(TextosRegistro.documentoManual, color = Amarillo, fontFamily = FuenteApp, fontSize = 14.sp)
        }
        Aviso(TextosRegistro.documentoConsejo)

        // Lista de papeles que sirven
        Text(
            TextosRegistro.documentosValidos,
            color = Color.White, fontFamily = FuenteApp, fontWeight = FontWeight.Medium, fontSize = 15.sp,
            modifier = Modifier.padding(top = 8.dp),
        )
        documentosBus.forEach { FilaDocumentoBus(it) }
    }
}

@Composable
private fun FilaDocumentoBus(d: DocumentoBus) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(ColorCampo),
            contentAlignment = Alignment.Center,
        ) {
            Icon(d.icono, contentDescription = null, tint = Amarillo, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(d.nombre, color = Color.White, fontFamily = FuenteApp, fontWeight = FontWeight.Medium, fontSize = 15.sp)
            Text(d.detalle, color = TextoTenue, fontFamily = FuenteApp, fontSize = 13.sp)
        }
    }
}

/** Dos tarjetas en la misma sección: frente y atrás. */
@Composable
private fun FotosFrenteAtras(frente: Foto, atras: Foto, estado: (Foto) -> EstadoFoto, onTomar: (Foto) -> Unit) {
    // Una encima de la otra, con forma de tarjeta (DPI y licencia miden ~1.58 : 1).
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TarjetaFoto(TextosRegistro.frente, Lucide.IdCard, estado(frente), { onTomar(frente) }, Modifier.fillMaxWidth().aspectRatio(1.58f))
        TarjetaFoto(TextosRegistro.atras, Lucide.IdCard, estado(atras), { onTomar(atras) }, Modifier.fillMaxWidth().aspectRatio(1.58f))
    }
}

private fun colorBorde(estado: EstadoFoto) = when (estado) {
    is EstadoFoto.Lista -> Amarillo
    is EstadoFoto.Error -> Rojo
    else -> Color.White.copy(alpha = 0.2f)
}

/**
 * Espacio para una foto.
 *  Falta → borde punteado · Revisando → foto tenue + ruedita
 *  Lista → foto + borde amarillo ✓ · Error → foto tenue + borde rojo + mensaje
 */
@Composable
private fun TarjetaFoto(
    titulo: String,
    icono: ImageVector,
    estado: EstadoFoto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val forma = RoundedCornerShape(16.dp)
    val borde by animateColorAsState(colorBorde(estado), label = "borde")
    Box(
        modifier
            .clip(forma)
            .background(ColorCampo)
            .then(
                if (estado == EstadoFoto.Falta) Modifier.drawBehind {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.22f),
                        cornerRadius = CornerRadius(16.dp.toPx()),
                        style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))),
                    )
                }
                else Modifier.border(1.5.dp, borde, forma)
            )
            .clickable(enabled = estado !is EstadoFoto.Revisando, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        val uri = estado.uri
        if (uri != null) Miniatura(uri, Modifier.fillMaxSize(), atenuada = estado !is EstadoFoto.Lista)

        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        when (estado) {
                            is EstadoFoto.Lista -> Amarillo
                            is EstadoFoto.Error -> Rojo
                            else -> Color.Black.copy(alpha = 0.35f)
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                when (estado) {
                    is EstadoFoto.Revisando -> CircularProgressIndicator(color = Amarillo, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    is EstadoFoto.Lista -> Icon(Lucide.Check, null, tint = TextoOscuro, modifier = Modifier.size(18.dp))
                    is EstadoFoto.Error -> Icon(Lucide.RotateCcw, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    EstadoFoto.Falta -> Icon(Lucide.Camera, null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(titulo, color = Color.White, fontFamily = FuenteApp, fontWeight = FontWeight.Medium, fontSize = 14.sp, textAlign = TextAlign.Center)
            Text(
                when (estado) {
                    EstadoFoto.Falta -> TextosRegistro.tocaParaTomar
                    is EstadoFoto.Revisando -> TextosRegistro.revisando
                    is EstadoFoto.Lista -> TextosRegistro.fotoLista
                    is EstadoFoto.Error -> estado.mensaje + "\n" + TextosRegistro.tocaParaRepetir
                },
                color = when (estado) {
                    is EstadoFoto.Lista -> Amarillo
                    is EstadoFoto.Error -> Rojo
                    else -> TextoTenue
                },
                fontFamily = FuenteApp,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Muestra la foto tomada (reducida para no gastar memoria). */
@Composable
private fun Miniatura(uri: Uri, modifier: Modifier = Modifier, atenuada: Boolean = false) {
    val context = LocalContext.current
    val imagen by produceState<ImageBitmap?>(null, uri) {
        value = withContext(Dispatchers.IO) { cargarMiniatura(context, uri) }
    }
    imagen?.let {
        Image(
            bitmap = it,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.graphicsLayer { alpha = if (atenuada) 0.35f else 0.55f },
        )
    }
}

private fun cargarMiniatura(context: Context, uri: Uri): ImageBitmap? = runCatching {
    if (uri == Uri.EMPTY) return null
    if (Build.VERSION.SDK_INT >= 28) {
        // ImageDecoder respeta la rotación de la foto
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
            val lado = maxOf(info.size.width, info.size.height)
            if (lado > 800) decoder.setTargetSampleSize(lado / 800)
        }.asImageBitmap()
    } else {
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = 4 })
        }?.asImageBitmap()
    }
}.getOrNull()

@Composable
private fun PasoListo() {
    Column(Modifier.fillMaxWidth().padding(top = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(96.dp).clip(CircleShape).background(Amarillo.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Lucide.Hourglass, contentDescription = null, tint = Amarillo, modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(28.dp))
        Text(TextosRegistro.listoTitulo, color = Color.White, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold, fontSize = 26.sp)
        Spacer(Modifier.height(10.dp))
        Text(TextosRegistro.listoSubtitulo, color = TextoTenue, fontFamily = FuenteApp, fontSize = 15.sp, textAlign = TextAlign.Center)
    }
}

// ---------------------------------------------------------------------
//  PIEZAS
// ---------------------------------------------------------------------

@Composable
private fun Aviso(texto: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Amarillo.copy(alpha = 0.08f))
            .padding(14.dp),
    ) {
        Icon(Lucide.ShieldCheck, contentDescription = null, tint = Amarillo, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(texto, color = TextoTenue, fontFamily = FuenteApp, fontSize = 13.sp)
    }
}

@Composable
private fun BotonCuadrado(icono: ImageVector, onClick: () -> Unit) {
    Box(
        Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(ColorCampo)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icono, contentDescription = "Atrás", tint = Color.White, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun BotonPrincipal(texto: String, habilitado: Boolean, onClick: () -> Unit) {
    val alfa by animateFloatAsState(if (habilitado) 1f else 0.35f, label = "boton")
    Box(
        Modifier
            .fillMaxWidth()
            .height(60.dp)
            .graphicsLayer { alpha = alfa }
            .clip(RoundedCornerShape(50))
            .background(Amarillo)
            .clickable(enabled = habilitado, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(texto, color = TextoOscuro, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
    }
}

@Preview(showSystemUi = true, name = "1 DPI")
@Composable
private fun VistaPrevia1() = RegistroPilotoScreen(onVolver = {}, onTerminar = {}, pasoInicial = 0)

@Preview(showSystemUi = true, name = "2 Licencia")
@Composable
private fun VistaPrevia2() = RegistroPilotoScreen(onVolver = {}, onTerminar = {}, pasoInicial = 1)

@Preview(showSystemUi = true, name = "3 Selfie")
@Composable
private fun VistaPrevia3() = RegistroPilotoScreen(onVolver = {}, onTerminar = {}, pasoInicial = 2)

@Preview(showSystemUi = true, name = "4 Documento bus")
@Composable
private fun VistaPrevia4() = RegistroPilotoScreen(onVolver = {}, onTerminar = {}, pasoInicial = 3)

@Preview(showSystemUi = true, name = "5 Listo")
@Composable
private fun VistaPrevia5() = RegistroPilotoScreen(onVolver = {}, onTerminar = {}, pasoInicial = 4)
