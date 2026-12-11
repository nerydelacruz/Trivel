package com.nery.trivel.piloto.permisos

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.composables.icons.lucide.Bell
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.MapPin
import com.composables.icons.lucide.Pointer
import com.nery.trivel.core.ui.theme.FuenteApp

// =====================================================================
//  PERMISOS DEL PILOTO (entre "¿Qué bus manejas?" y el mapa)
//  Sin esto los pasajeros no ven el bus:
//   1. Ubicación PRECISA (con "aproximada" el bus sale a cientos de metros)
//   2. Notificaciones (Android 13+: la notificación fija "Ruta en curso")
//  El paso pendiente late y muestra "👆 Toca aquí" para guiar al piloto.
//  "Mientras se usa la app" basta: el servicio en primer plano sigue enviando
//  con la pantalla apagada. No se pide "Siempre".
//
//  ┌───────────────────────┐
//  │ Para que los pasajeros│
//  │ vean tu bus           │
//  │ [📍 Ubicación precisa ✓]│
//  │ [🔔 Notificaciones  👆 ]│  ← late el que falta
//  │ [      Continuar      ]│
//  └───────────────────────┘
// =====================================================================

private val Fondo = Color(0xFF0E0F12)
private val ColorCampo = Color(0xFF1D2027)
private val Amarillo = Color(0xFFF2C641)
private val Verde = Color(0xFF3DDC84)
private val Rojo = Color(0xFFFF6B5E)
private val TextoOscuro = Color(0xFF17181B)
private val TextoTenue = Color(0x99FFFFFF)

object TextosPermisos {
    const val titulo = "Para que los pasajeros vean tu bus"
    const val subtitulo = "Toca cada paso. Solo se hace una vez."

    const val ubicacion = "Ubicación precisa"
    const val ubicacionDetalle = "Elige «Mientras se usa la app» y deja encendido «Ubicación precisa»."
    const val ubicacionAproximada = "Está en «aproximada»: tu bus saldría lejos de donde estás. Toca y enciende «Ubicación precisa»."
    const val ubicacionAjustes = "Toca para abrir Ajustes → Permisos → Ubicación y elige «Mientras se usa la app» con «Ubicación precisa»."


    const val notificaciones = "Notificaciones"
    const val notificacionesDetalle = "Para ver el aviso «Ruta en curso» mientras compartes."

    const val listo = "Listo"
    const val boton = "Continuar"
    const val faltaUbicacion = "Falta la ubicación precisa"
    const val despues = "Lo haré después"
    const val tocaAqui = "Toca aquí"
}

// ---------------------------------------------------------------------
//  Estado de los permisos
// ---------------------------------------------------------------------

fun tieneUbicacionPrecisa(context: Context) =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

private fun tieneUbicacionAproximada(context: Context) =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

fun tieneNotificaciones(context: Context) =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

/** true = no hace falta mostrar esta pantalla. */
fun permisosPilotoCompletos(context: Context) =
    tieneUbicacionPrecisa(context) && tieneNotificaciones(context)

private fun abrirAjustesDeLaApp(context: Context) {
    context.startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}

// ---------------------------------------------------------------------
//  Pantalla
// ---------------------------------------------------------------------

@Composable
fun PermisosPilotoScreen(onListo: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? Activity

    var precisa by remember { mutableStateOf(tieneUbicacionPrecisa(context)) }
    var aproximada by remember { mutableStateOf(tieneUbicacionAproximada(context)) }
    var notificaciones by remember { mutableStateOf(tieneNotificaciones(context)) }
    var vecesUbicacion by remember { mutableIntStateOf(0) }
    var vecesNotif by remember { mutableIntStateOf(0) }

    fun revisar() {
        precisa = tieneUbicacionPrecisa(context)
        aproximada = tieneUbicacionAproximada(context)
        notificaciones = tieneNotificaciones(context)
    }

    // Al volver de Ajustes se revisa todo otra vez.
    val ciclo = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(ciclo) {
        val oyente = LifecycleEventObserver { _, evento -> if (evento == Lifecycle.Event.ON_RESUME) revisar() }
        ciclo.addObserver(oyente)
        onDispose { ciclo.removeObserver(oyente) }
    }

    val pedirUbicacion = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        vecesUbicacion++
        revisar()
    }
    val pedirNotif = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        vecesNotif++
        revisar()
    }

    // Android ya no muestra la ventana si la negaron 2 veces: hay que ir a Ajustes.
    val ubicacionBloqueada = !precisa && vecesUbicacion > 0 && activity != null &&
        !activity.shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)

    val detalleUbicacion = when {
        precisa -> TextosPermisos.listo
        ubicacionBloqueada -> TextosPermisos.ubicacionAjustes
        aproximada -> TextosPermisos.ubicacionAproximada
        else -> TextosPermisos.ubicacionDetalle
    }

    ContenidoPermisos(
        precisa = precisa,
        aproximada = aproximada && !precisa,
        detalleUbicacion = detalleUbicacion,
        notificaciones = notificaciones,
        onUbicacion = {
            if (ubicacionBloqueada) abrirAjustesDeLaApp(context)
            else pedirUbicacion.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        },
        onNotificaciones = {
            val bloqueada = vecesNotif > 0 && activity != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !activity.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)
            if (bloqueada || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) abrirAjustesDeLaApp(context)
            else pedirNotif.launch(Manifest.permission.POST_NOTIFICATIONS)
        },
        onContinuar = onListo,
    )
}

@Composable
private fun ContenidoPermisos(
    precisa: Boolean,
    aproximada: Boolean,
    detalleUbicacion: String,
    notificaciones: Boolean,
    onUbicacion: () -> Unit,
    onNotificaciones: () -> Unit,
    onContinuar: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Fondo)
            .systemBarsPadding()
            .padding(horizontal = 28.dp, vertical = 24.dp)
    ) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(24.dp))
            Text(TextosPermisos.titulo, color = Color.White, fontFamily = FuenteApp, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 34.sp)
            Spacer(Modifier.height(8.dp))
            Text(TextosPermisos.subtitulo, color = TextoTenue, fontFamily = FuenteApp, fontSize = 16.sp)
            Spacer(Modifier.height(28.dp))

            // Solo late el primer paso que falta: guía al piloto uno por uno.
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                PasoPermiso(1, Lucide.MapPin, TextosPermisos.ubicacion, detalleUbicacion, precisa, alerta = aproximada,
                    llamarAtencion = !precisa, onClick = onUbicacion)
                PasoPermiso(2, Lucide.Bell, TextosPermisos.notificaciones, if (notificaciones) TextosPermisos.listo else TextosPermisos.notificacionesDetalle, notificaciones,
                    llamarAtencion = precisa && !notificaciones, onClick = onNotificaciones)
            }
        }

        // Continuar: solo con ubicación precisa (sin ella el bus sale en otro lado).
        val todo = precisa && notificaciones
        // Cuando ya está todo, el que late es el botón.
        val latido = if (todo) latido() else 1f
        Box(
            Modifier
                .fillMaxWidth()
                .height(60.dp)
                .graphicsLayer {
                    alpha = if (precisa) 1f else 0.4f
                    scaleX = latido; scaleY = latido
                }
                .clip(RoundedCornerShape(30.dp))
                .background(Amarillo)
                .clickable(enabled = precisa, onClick = onContinuar),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                if (precisa) TextosPermisos.boton else TextosPermisos.faltaUbicacion,
                color = TextoOscuro, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold, fontSize = 18.sp,
            )
        }
        if (precisa && !todo) {
            Text(
                TextosPermisos.despues,
                color = TextoTenue,
                fontFamily = FuenteApp,
                fontSize = 14.sp,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable(onClick = onContinuar)
                    .padding(top = 14.dp, bottom = 4.dp),
            )
        }
    }
}

/** Escala que sube y baja suave (1 → 1.04 → 1), en bucle. */
@Composable
private fun latido(): Float {
    val bucle = rememberInfiniteTransition(label = "latido")
    val v by bucle.animateFloat(
        initialValue = 1f, targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "escala",
    )
    return v
}

@Composable
private fun PasoPermiso(
    numero: Int,
    icono: ImageVector,
    titulo: String,
    detalle: String,
    hecho: Boolean,
    alerta: Boolean = false,
    llamarAtencion: Boolean = false,
    onClick: () -> Unit,
) {
    val fondo by animateColorAsState(
        when {
            hecho -> Verde.copy(alpha = 0.12f)
            alerta -> Rojo.copy(alpha = 0.14f)
            else -> ColorCampo
        },
        label = "paso$numero",
    )
    val colorAtencion = if (alerta) Rojo else Amarillo

    // Animaciones para que se note que hay que tocarlo (solo en el paso pendiente)
    val bucle = rememberInfiniteTransition(label = "atencion$numero")
    val escala by bucle.animateFloat(1f, 1.035f, infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "escala")
    val onda by bucle.animateFloat(0f, 1f, infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart), label = "onda")
    val brilloBorde by bucle.animateFloat(0.35f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "borde")
    val dedo by bucle.animateFloat(0f, 1f, infiniteRepeatable(tween(600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "dedo")

    Row(
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                if (llamarAtencion) { scaleX = escala; scaleY = escala }
            }
            .then(
                if (llamarAtencion) Modifier.border(2.dp, colorAtencion.copy(alpha = brilloBorde), RoundedCornerShape(20.dp))
                else Modifier
            )
            .clip(RoundedCornerShape(20.dp))
            .background(fondo)
            .clickable(enabled = !hecho, onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Círculo: ícono amarillo (pendiente) o ✓ verde (hecho). El pendiente lanza ondas.
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(46.dp)) {
            if (llamarAtencion) {
                Box(
                    Modifier
                        .size(46.dp)
                        .graphicsLayer {
                            val s = 1f + 0.7f * onda
                            scaleX = s; scaleY = s
                            alpha = 0.5f * (1f - onda)
                        }
                        .clip(CircleShape)
                        .background(colorAtencion)
                )
            }
            Box(
                Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (hecho) Verde else colorAtencion),
                contentAlignment = Alignment.Center,
            ) {
                Icon(if (hecho) Lucide.Check else icono, contentDescription = null, tint = TextoOscuro, modifier = Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text("$numero. $titulo", color = Color.White, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
            Spacer(Modifier.height(2.dp))
            Text(
                detalle,
                color = when {
                    hecho -> Verde
                    alerta -> Rojo
                    else -> TextoTenue
                },
                fontFamily = FuenteApp,
                fontSize = 14.sp,
                lineHeight = 18.sp,
            )
            // Píldora "👆 Toca aquí" que rebota
            if (llamarAtencion) {
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier
                        .graphicsLayer { translationY = -4.dp.toPx() * dedo }
                        .clip(RoundedCornerShape(50))
                        .background(colorAtencion)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Lucide.Pointer, contentDescription = null, tint = TextoOscuro, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(TextosPermisos.tocaAqui, color = TextoOscuro, fontFamily = FuenteApp, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0E0F12, widthDp = 390, heightDp = 844)
@Composable
private fun VistaPreviaPermisos() {
    ContenidoPermisos(
        precisa = false, aproximada = true, detalleUbicacion = TextosPermisos.ubicacionAproximada,
        notificaciones = false,
        onUbicacion = {}, onNotificaciones = {}, onContinuar = {},
    )
}
