package com.nery.trivel.piloto.registro.camara

import android.Manifest
import android.graphics.PointF
import android.os.SystemClock
import androidx.camera.core.ImageAnalysis
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.google.mlkit.vision.face.FaceContour
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.composables.icons.lucide.CameraOff
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.X
import com.nery.trivel.core.ui.theme.FuenteApp
import java.io.File

// =====================================================================
//  CÁMARA PROPIA (CameraX)
//  La imagen de la cámara solo se ve dentro del marco:
//   - Tarjeta → rectángulo del tamaño de un DPI / licencia (1.58 : 1)
//   - Hoja    → rectángulo vertical tamaño carta (documento del bus)
//   - Rostro  → círculo (selfie, cámara frontal)
//  La foto guardada sale recortada al marco (ViewPort), así ML Kit
//  solo ve el documento o la cara.
//  En modo Rostro, ML Kit analiza en vivo: dibuja el contorno de la cara,
//  guía al piloto (GuiaRostro) y toma la foto sola.
// =====================================================================

enum class MarcoCamara { Tarjeta, Hoja, Rostro }

private val Amarillo = Color(0xFFF2C641)
private val Fondo = Color(0xFF0E0F12)
private val ColorCampo = Color(0xFF2A2E37)
private val TextoTenue = Color(0x99FFFFFF)
private val Rojo = Color(0xFFFF6B6B)

private const val PROPORCION_TARJETA = 1.58f // ancho / alto de un DPI
private const val PROPORCION_HOJA = 0.77f    // ancho / alto de una hoja carta

@Composable
fun CamaraFoto(
    titulo: String,
    instruccion: String,
    marco: MarcoCamara,
    onFoto: (Uri) -> Unit,
    onCerrar: () -> Unit,
) {
    val context = LocalContext.current
    val dueno = LocalLifecycleOwner.current
    BackHandler(onBack = onCerrar)

    // Permiso de cámara
    var permiso by remember { mutableStateOf(tienePermiso(context)) }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { permiso = it }
    LaunchedEffect(Unit) { if (!permiso) pedirPermiso.launch(Manifest.permission.CAMERA) }

    val esRostro = marco == MarcoCamara.Rostro
    var tomando by remember { mutableStateOf(false) }

    // Detector en vivo (solo selfie): contorno + ojos abiertos.
    val detector = remember {
        FaceDetection.getClient(
            FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setContourMode(FaceDetectorOptions.CONTOUR_MODE_ALL)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                .build()
        )
    }
    val guia = remember { GuiaRostro() }
    var estadoGuia by remember { mutableStateOf(EstadoGuia()) }
    var contorno by remember { mutableStateOf<List<PointF>>(emptyList()) }
    var tamanoMarco by remember { mutableStateOf(IntSize.Zero) }

    val camara = remember {
        LifecycleCameraController(context).apply {
            cameraSelector = if (esRostro) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
            setEnabledUseCases(
                if (esRostro) CameraController.IMAGE_CAPTURE or CameraController.IMAGE_ANALYSIS
                else CameraController.IMAGE_CAPTURE
            )
            imageCaptureMode = ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY
            if (esRostro) {
                val principal = ContextCompat.getMainExecutor(context)
                setImageAnalysisAnalyzer(
                    principal,
                    MlKitAnalyzer(listOf(detector), ImageAnalysis.COORDINATE_SYSTEM_VIEW_REFERENCED, principal) { resultado ->
                        val rostros = resultado.getValue(detector).orEmpty()
                        contorno = rostros.firstOrNull()?.getContour(FaceContour.FACE)?.points.orEmpty()
                        val t = tamanoMarco
                        if (t != IntSize.Zero && !tomando) {
                            estadoGuia = guia.actualizar(rostros, t.width.toFloat(), t.height.toFloat(), SystemClock.elapsedRealtime())
                        }
                    },
                )
            }
        }
    }

    val disparar = {
        if (!tomando) {
            tomando = true
            tomarFoto(context, camara, if (esRostro) "selfie" else "documento",
                onListo = onFoto,
                onError = {
                    tomando = false
                    guia.reiniciar()
                    Toast.makeText(context, "No se pudo tomar la foto. Intenta de nuevo.", Toast.LENGTH_SHORT).show()
                },
            )
        }
    }

    // La guía dice "ya": se toma la foto sola.
    LaunchedEffect(estadoGuia.disparar) { if (estadoGuia.disparar) disparar() }

    // Suelta la cámara al cerrar esta pantalla.
    DisposableEffect(Unit) {
        onDispose {
            camara.unbind()
            detector.close()
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Fondo)
            .systemBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Arriba: cerrar + título
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(ColorCampo).clickable(onClick = onCerrar),
                contentAlignment = Alignment.Center,
            ) { Icon(Lucide.X, contentDescription = "Cerrar", tint = Color.White, modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.width(16.dp))
            Text(titulo, color = Color.White, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold, fontSize = 20.sp)
        }

        Spacer(Modifier.weight(1f))

        // El marco: solo aquí se ve la cámara.
        val forma = if (marco == MarcoCamara.Rostro) CircleShape else RoundedCornerShape(20.dp)
        Box(
            when (marco) {
                MarcoCamara.Tarjeta -> Modifier.fillMaxWidth().aspectRatio(PROPORCION_TARJETA)
                MarcoCamara.Hoja -> Modifier.fillMaxWidth(0.82f).aspectRatio(PROPORCION_HOJA)
                MarcoCamara.Rostro -> Modifier.fillMaxWidth(0.8f).aspectRatio(1f)
            }
                .clip(forma)
                .background(ColorCampo)
                .onSizeChanged { tamanoMarco = it },
            contentAlignment = Alignment.Center,
        ) {
            if (permiso) {
                AndroidView(
                    factory = { ctx ->
                        PreviewView(ctx).apply {
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                            // TextureView: deja que Compose recorte la imagen al marco.
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            controller = camara
                            camara.bindToLifecycle(dueno)
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                )
                if (esRostro) ContornoRostro(contorno, estadoGuia.bien, Modifier.fillMaxSize())
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Lucide.CameraOff, contentDescription = null, tint = TextoTenue, modifier = Modifier.size(32.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Permite usar la cámara",
                        color = Amarillo, fontFamily = FuenteApp, fontSize = 14.sp,
                        modifier = Modifier.clickable { pedirPermiso.launch(Manifest.permission.CAMERA) },
                    )
                }
            }
            // Guías encima de la imagen
            if (!esRostro) EsquinasMarco(Modifier.fillMaxSize())
            else {
                val colorAro by animateColorAsState(if (estadoGuia.bien) Amarillo else Color.White.copy(alpha = 0.3f), label = "aro")
                Box(Modifier.fillMaxSize().border(3.dp, colorAro, CircleShape))
            }
        }

        Spacer(Modifier.height(20.dp))
        if (esRostro) {
            PasosRostro(estadoGuia.fase)
            Spacer(Modifier.height(14.dp))
            Text(
                estadoGuia.mensaje,
                color = if (estadoGuia.bien) Color.White else Rojo,
                fontFamily = FuenteApp, fontWeight = FontWeight.Medium, fontSize = 17.sp, textAlign = TextAlign.Center,
            )
        } else {
            Text(instruccion, color = TextoTenue, fontFamily = FuenteApp, fontSize = 15.sp, textAlign = TextAlign.Center)
        }

        Spacer(Modifier.weight(1f))

        // Botón de disparo (en la selfie la foto se toma sola; el botón es respaldo al final)
        val botonActivo = permiso && !tomando &&
            (!esRostro || (estadoGuia.fase == FaseRostro.Regresar && estadoGuia.bien))
        Box(
            Modifier
                .size(78.dp)
                .border(3.dp, Color.White, CircleShape)
                .padding(7.dp)
                .clip(CircleShape)
                .background(if (botonActivo) Amarillo else Amarillo.copy(alpha = 0.35f))
                .clickable(enabled = botonActivo) { disparar() },
            contentAlignment = Alignment.Center,
        ) {
            if (tomando) CircularProgressIndicator(color = Fondo, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(12.dp))
    }
}

/** Cuatro esquinas amarillas, como guía para alinear la tarjeta. */
@Composable
private fun EsquinasMarco(modifier: Modifier) {
    Canvas(modifier.padding(12.dp)) {
        val largo = 28.dp.toPx()
        val grosor = 4.dp.toPx()
        val w = size.width
        val h = size.height
        fun l(a: Offset, b: Offset) = drawLine(Amarillo, a, b, grosor, StrokeCap.Round)
        l(Offset(0f, 0f), Offset(largo, 0f)); l(Offset(0f, 0f), Offset(0f, largo))
        l(Offset(w, 0f), Offset(w - largo, 0f)); l(Offset(w, 0f), Offset(w, largo))
        l(Offset(0f, h), Offset(largo, h)); l(Offset(0f, h), Offset(0f, h - largo))
        l(Offset(w, h), Offset(w - largo, h)); l(Offset(w, h), Offset(w, h - largo))
    }
}

private fun tienePermiso(context: Context) =
    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

/** Contorno punteado de la cara (puntos de ML Kit, ya en coordenadas de la vista). */
@Composable
private fun ContornoRostro(puntos: List<PointF>, bien: Boolean, modifier: Modifier) {
    val color by animateColorAsState(if (bien) Amarillo else Rojo, label = "contorno")
    Canvas(modifier) {
        if (puntos.size < 3) return@Canvas
        val camino = Path().apply {
            moveTo(puntos[0].x, puntos[0].y)
            puntos.drop(1).forEach { lineTo(it.x, it.y) }
            close()
        }
        drawPath(
            camino,
            color = color,
            style = Stroke(
                width = 3.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 8.dp.toPx())),
            ),
        )
    }
}

/** Tres puntitos: acomodar · girar · mirar de frente. */
@Composable
private fun PasosRostro(fase: FaseRostro) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        FaseRostro.entries.forEachIndexed { i, f ->
            val hecho = f.ordinal < fase.ordinal
            val actual = f == fase
            val color by animateColorAsState(
                when {
                    hecho -> Amarillo
                    actual -> Color.White
                    else -> Color.White.copy(alpha = 0.2f)
                }, label = "fase",
            )
            Box(Modifier.size(if (actual) 10.dp else 8.dp).clip(CircleShape).background(color))
            if (i < FaseRostro.entries.lastIndex) Spacer(Modifier.width(10.dp))
        }
    }
}

private fun tomarFoto(
    context: Context,
    camara: LifecycleCameraController,
    nombre: String,
    onListo: (Uri) -> Unit,
    onError: () -> Unit,
) {
    val carpeta = File(context.cacheDir, "fotos").apply { mkdirs() }
    val archivo = File(carpeta, "${nombre}_${System.currentTimeMillis()}.jpg")
    camara.takePicture(
        ImageCapture.OutputFileOptions.Builder(archivo).build(),
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(resultado: ImageCapture.OutputFileResults) = onListo(Uri.fromFile(archivo))
            override fun onError(e: ImageCaptureException) = onError()
        },
    )
}
