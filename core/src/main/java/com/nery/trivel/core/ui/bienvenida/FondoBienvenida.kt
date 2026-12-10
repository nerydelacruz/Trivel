package com.nery.trivel.core.ui.bienvenida

import android.graphics.BitmapFactory
import android.provider.Settings
import androidx.annotation.OptIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

// =====================================================================
//  FONDO DE BIENVENIDA: el bus amarillo que "despierta".
//  Capas (de abajo hacia arriba):
//   1. Color de fondo           → por si algo tarda en cargar
//   2. Imagen final (.png)      → queda fija cuando el video termina
//   3. Video (.mp4, una vez)    → desaparece al terminar
//  Recursos en: core/src/main/assets/models/Bienvenida/
// =====================================================================

enum class TonoBienvenida(val carpeta: String, val fondo: Color) {
    Claro("claro", Color(0xFFFFF3CC)),
    Oscuro("oscuro", Color(0xFF1E2128)),
}

private const val RUTA = "models/Bienvenida"

@OptIn(UnstableApi::class)
@Composable
fun FondoBienvenida(
    tono: TonoBienvenida,
    modifier: Modifier = Modifier,
    onTerminado: () -> Unit = {}, // avisa cuando el bus terminó de "despertar"
) {
    val context = LocalContext.current
    val enPreview = LocalInspectionMode.current

    // Si el teléfono tiene "Quitar animaciones", no se pone el video.
    val sinAnimaciones = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    var videoTerminado by remember { mutableStateOf(enPreview || sinAnimaciones) }
    val avisar by rememberUpdatedState(onTerminado)
    LaunchedEffect(videoTerminado) { if (videoTerminado) avisar() }

    val imagenFinal = remember(tono) {
        context.assets.open("$RUTA/imagenes/final_${tono.carpeta}.png").use {
            BitmapFactory.decodeStream(it).asImageBitmap()
        }
    }

    Box(modifier.fillMaxSize().background(tono.fondo)) {
        Image(
            bitmap = imagenFinal,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize(),
        )

        if (!videoTerminado) {
            val reproductor = remember {
                ExoPlayer.Builder(context).build().apply {
                    setMediaItem(MediaItem.fromUri("asset:///$RUTA/video/bienvenida_${tono.carpeta}.mp4"))
                    volume = 0f
                    repeatMode = Player.REPEAT_MODE_OFF
                    prepare()
                    playWhenReady = true
                }
            }
            DisposableEffect(reproductor) {
                val oyente = object : Player.Listener {
                    override fun onPlaybackStateChanged(estado: Int) {
                        if (estado == Player.STATE_ENDED) videoTerminado = true
                    }
                }
                reproductor.addListener(oyente)
                onDispose {
                    reproductor.removeListener(oyente)
                    reproductor.release()
                }
            }
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = reproductor
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
