package com.nery.trivel.piloto.inicio

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import com.google.android.filament.Camera
import com.google.android.filament.MaterialInstance
import com.nery.trivel.home.bus3d.ESCALA_BUS
import com.nery.trivel.home.bus3d.EstadoBus
import com.nery.trivel.home.bus3d.NodosBus
import com.nery.trivel.home.bus3d.usarModeloLigero
import io.github.sceneview.FrameRatePolicy
import io.github.sceneview.SceneView
import io.github.sceneview.SurfaceType
import io.github.sceneview.math.Direction
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.math.Size
import io.github.sceneview.node.ModelNode
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelInstance
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberView
import io.github.sceneview.utils.worldToScreen
import com.google.android.filament.View
import com.nery.trivel.home.bus3d.rememberHaloFaro
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.IntOffset
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt

// =====================================================================
//  BIENVENIDA EN 3D: el bus "despierta" y se queda vivo, todo en 3D
//  (sin video, así no hay salto de luces entre el video y el 3D).
//  Estudio vacío (fondo_oscuro.png) + bus_bienvenida.glb.
//  Línea de tiempo: diseno/bienvenida/ESPECIFICACION.md §3 y §5.
//
//   0.0–2.5 s  el bus entra rodando desde atrás, aparece poco a poco y frena
//   0.0–2.6 s  sale de la penumbra (velo oscuro que se aclara)
//   0.35–0.6 s faros parpadean y quedan prendidos
//   0.85 s     lucecitas de la visera se prenden una tras otra
//   0.0–3.4 s  la cámara se acerca
//   2.2 s      avisa para que aparezcan los textos
//   3.4 s →    BUCLE: avanza/retrocede con las ruedas girando,
//              motor vibrando, ola de lucecitas cada 5 s
// =====================================================================

private const val RUTA = "models/Bienvenida"

// Cámara: se acerca de la pose inicial a la final
private const val FOV = 34.0
private val DIRECCION = Position(0.72f, 0.06f, -0.69f)
private val MIRA_INICIO = Position(1.4f, 0.95f, 0.4f)
private val MIRA_FIN = Position(1.6f, 1.1f, 0.4f)
private const val DIST_INICIO = 19.5f
private const val DIST_FIN = 17.2f

// ---- TIEMPOS Y VALORES — ajústalos aquí ----
private const val FIN_ENTRADA = 3.4f      // s: termina el despertar, empieza el bucle
private const val AVISO_TEXTOS = 2.2f     // s: aparecen los textos
private const val VELO_MAX = 0.88f        // qué tan oscuro empieza
private const val ENTRADA_DIST = 9f       // metros: de dónde viene el bus al entrar
private const val ENTRADA_FIN = 2.5f      // s: cuando se detiene
private const val AVANCE = 0.30f          // metros que avanza/retrocede
private const val CICLO_AVANCE = 5f       // segundos de ida y vuelta
private const val MOTOR_ALTURA = 0.006f   // 6 mm arriba/abajo
private const val MOTOR_CICLO = 0.24f     // segundos
private const val OLA_CADA = 5f           // segundos entre olas de lucecitas
private const val FAROS_APAGADOS = 0.2f
private const val FAROS = 2.4f
private const val FOQUITOS_APAGADOS = 0.25f
private const val FOQUITOS = 1.1f
private const val FOQUITOS_OLA = 2.3f
// Brillo (bloom) y luces de color a los lados (§3 paso 5)
private const val BLOOM = 0.28f           // fuerza del resplandor de las luces
private const val ALTURA_FAROS = 1.0f     // m
private const val HALO_TAMANO = 0.75f     // m de radio del halo de cada faro
private val TURQUESA = Color(0xFF18C6D1)
private val NARANJA = Color(0xFFFF7A2F)
private const val LUZ_LADOS = 0.22f       // opacidad máxima de las luces de color

/**
 * @param saltarEntrada true = sin despertar (teléfono con "Quitar animaciones").
 * @param onTextos      se llama una vez, cuando deben aparecer los textos.
 */
@Composable
fun BusBienvenida3D(
    modifier: Modifier = Modifier,
    saltarEntrada: Boolean = false,
    onTextos: () -> Unit = {},
) {
    val context = LocalContext.current
    val fondo = remember {
        context.assets.open("$RUTA/imagenes/fondo_oscuro.png").use { BitmapFactory.decodeStream(it).asImageBitmap() }
    }
    val ruta = remember {
        if (usarModeloLigero(context)) "$RUTA/modelo3d/ligero/bus_bienvenida_ligero.glb"
        else "$RUTA/modelo3d/normal/bus_bienvenida.glb"
    }
    val avisar by rememberUpdatedState(onTextos)

    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)
    // Resplandor alrededor de lo que brilla (faros, lucecitas), como en el video.
    val view = rememberView(engine).also { v ->
        remember(v) {
            runCatching {
                v.bloomOptions = v.bloomOptions.apply {
                    enabled = true
                    strength = BLOOM
                    resolution = 360
                    levels = 6
                    blendMode = View.BloomOptions.BlendMode.ADD
                }
            }
        }
    }
    val halo = rememberHaloFaro()
    // Faros: 0..1 para el halo (lo pone el bucle de cada cuadro)
    var faroAlfa by remember { mutableFloatStateOf(0f) }
    val instancia = rememberModelInstance(modelLoader, ruta)
    var tamano by remember { mutableStateOf(IntSize.Zero) }
    var bus by remember { mutableStateOf<ModelNode?>(null) }
    val luces = remember { LucesBus() }
    val estado = remember { EstadoBus().apply { destello = 1f } }
    var inicio by remember { mutableStateOf(0L) }
    var avisado by remember { mutableStateOf(false) }
    // Tiempo de la animación (s); lo lee el velo oscuro.
    var tiempo by remember { mutableFloatStateOf(if (saltarEntrada) FIN_ENTRADA else 0f) }

    val camara = rememberCameraNode(engine) { colocarCamara(this, if (saltarEntrada) 1f else 0f) }

    Box(modifier.fillMaxSize()) {
        Image(
            bitmap = fondo,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize(),
        )
        // Luces de color a los lados, reflejadas en el estudio (turquesa izq., naranja der.)
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    val a = LUZ_LADOS * suave(tiempo, 2.0f, 2.7f)
                    if (a <= 0f) return@drawBehind
                    val r = size.width * 0.75f
                    val izq = Offset(size.width * 0.05f, size.height * 0.58f)
                    val der = Offset(size.width * 1.0f, size.height * 0.52f)
                    drawCircle(Brush.radialGradient(listOf(TURQUESA.copy(alpha = a), Color.Transparent), izq, r), r, izq)
                    drawCircle(Brush.radialGradient(listOf(NARANJA.copy(alpha = a), Color.Transparent), der, r), r, der)
                }
        )
        SceneView(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { tamano = it }
                .graphicsLayer { alpha = suave(tiempo, 0f, 1.4f) }, // el bus aparece poco a poco
            view = view,
            surfaceType = SurfaceType.TextureSurface,
            engine = engine,
            modelLoader = modelLoader,
            isOpaque = false,
            frameRatePolicy = FrameRatePolicy.Continuous(maxFps = 30),
            autoCenterContent = false,
            cameraNode = camara,
            cameraManipulator = null,
            onGestureListener = null,
            onFrame = { ahora ->
                if (tamano.width > 0 && tamano.height > 0) {
                    camara.setProjection(FOV, tamano.width.toDouble() / tamano.height, 0.1, 200.0, Camera.Fov.VERTICAL)
                }
                val nodo = bus ?: return@SceneView
                val n = luces.nodos ?: NodosBus(nodo).also { luces.preparar(nodo, it) }
                if (inicio == 0L) inicio = ahora
                val t = (ahora - inicio) / 1_000_000_000f + if (saltarEntrada) FIN_ENTRADA else 0f
                tiempo = t

                // Cámara que se acerca (ease-out cúbico)
                if (t <= FIN_ENTRADA + 0.1f) {
                    val p = (t / FIN_ENTRADA).coerceIn(0f, 1f)
                    colocarCamara(camara, 1f - (1f - p) * (1f - p) * (1f - p))
                }

                // Entrada: llega desde atrás rodando y frena suave (ease-out cúbico)
                val pe = (t / ENTRADA_FIN).coerceIn(0f, 1f)
                val entrada = -ENTRADA_DIST * (1f - pe) * (1f - pe) * (1f - pe)
                estado.frenos = t in 1.6f..2.9f // luces de freno al detenerse
                // Bucle: avanza y retrocede con las ruedas girando
                val tb = (t - FIN_ENTRADA).coerceAtLeast(0f)
                val x = entrada + AVANCE * sin(2f * PI.toFloat() * tb / CICLO_AVANCE)
                estado.x = x
                estado.distancia = x * ESCALA_BUS // NodosBus divide entre RADIO·ESCALA_BUS; aquí el bus va sin escalar
                // Motor encendido (desde que prenden los faros)
                val motor = suave(t, 0.6f, 1.0f)
                estado.alturaExtra = motor * MOTOR_ALTURA * sin(2f * PI.toFloat() * t / MOTOR_CICLO)
                estado.inclinacion = motor * 0.4f * sin(2.2f * t)
                n.aplicar(estado)
                luces.animar(t)
                faroAlfa = luces.faroPrendido(t)

                if (!avisado && t >= AVISO_TEXTOS) {
                    avisado = true
                    avisar()
                }
            },
        ) {
            instancia?.let {
                ModelNode(
                    modelInstance = it,
                    autoAnimate = false,
                    rotation = Rotation(y = 90f), // frente hacia +X
                    apply = { bus = this },
                ) {
                    ImageNode(
                        imageFileLocation = "models/texturas/sombra_bus.png",
                        size = Size(3.4f, 0f, 7.4f),
                        normal = Direction(y = 1f),
                        position = Position(0f, 0.01f, 0f),
                    )
                }
            }
        }
        // Halos de los faros (como en la app de pasajeros), siguen al bus cuando se mueve.
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    tiempo // se lee para redibujar cada cuadro (el bus se mueve)
                    val img = halo ?: return@drawBehind
                    if (faroAlfa <= 0f) return@drawBehind
                    for (lado in floatArrayOf(-0.9f, 0.9f)) {
                        // Bus girado 90°: su frente local (+Z) queda en +X del mundo, y su X local en −Z.
                        val c = view.worldToScreen(Position(2.95f + estado.x, ALTURA_FAROS, -lado)) ?: continue
                        val b = view.worldToScreen(Position(2.95f + estado.x, ALTURA_FAROS, -lado - HALO_TAMANO)) ?: continue
                        val centro = Offset(c.x, c.y)
                        val radio = (Offset(b.x, b.y) - centro).getDistance().coerceAtLeast(4f)
                        val d = (radio * 2).toInt()
                        drawImage(
                            img,
                            dstOffset = IntOffset((centro.x - radio).toInt(), (centro.y - radio).toInt()),
                            dstSize = IntSize(d, d),
                            alpha = faroAlfa * suave(tiempo, 0f, 1.4f),
                        )
                    }
                }
        )
        // Velo de penumbra: empieza oscuro y se aclara mientras el bus despierta.
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    val alfa = VELO_MAX * (1f - suave(tiempo, 0.3f, 2.6f))
                    if (alfa > 0f) drawRect(Color.Black.copy(alpha = alfa))
                }
        )
    }
}

/** p: 0 = cámara inicial, 1 = cámara final. */
private fun colocarCamara(camara: io.github.sceneview.node.CameraNode, p: Float) {
    val mira = Position(
        MIRA_INICIO.x + (MIRA_FIN.x - MIRA_INICIO.x) * p,
        MIRA_INICIO.y + (MIRA_FIN.y - MIRA_INICIO.y) * p,
        MIRA_INICIO.z + (MIRA_FIN.z - MIRA_INICIO.z) * p,
    )
    val dist = DIST_INICIO + (DIST_FIN - DIST_INICIO) * p
    val largo = sqrt(DIRECCION.x * DIRECCION.x + DIRECCION.y * DIRECCION.y + DIRECCION.z * DIRECCION.z)
    camara.position = Position(
        mira.x + DIRECCION.x / largo * dist,
        mira.y + DIRECCION.y / largo * dist,
        mira.z + DIRECCION.z / largo * dist,
    )
    camara.lookAt(mira)
}

/** 0 antes de [desde], 1 después de [hasta], curva suave en medio (smoothstep). */
private fun suave(t: Float, desde: Float, hasta: Float): Float {
    val x = ((t - desde) / (hasta - desde)).coerceIn(0f, 1f)
    return x * x * (3f - 2f * x)
}

/** Faros y lucecitas de la visera (materiales Faro y Foquito_00…20 del GLB). */
private class LucesBus {
    var nodos: NodosBus? = null
    private var faros: List<MaterialInstance> = emptyList()
    private var foquitos: List<MaterialInstance> = emptyList()

    fun preparar(bus: ModelNode, n: NodosBus) {
        nodos = n
        val materiales = bus.renderableNodes.flatMap { it.materialInstances }.distinct()
        faros = materiales.filter { it.name == "Faro" }
        foquitos = (0..20).mapNotNull { i -> materiales.firstOrNull { it.name == "Foquito_%02d".format(i) } }
    }

    fun faroPrendido(t: Float): Float =
        if ((t >= 0.35f && t < 0.41f) || (t >= 0.48f && t < 0.53f) || t >= 0.60f) 1f else 0f

    fun animar(t: Float) {
        // Faros: parpadeo 0.35 on · 0.41 off · 0.48 on · 0.53 off · 0.60 fijo
        val prendidos = (t >= 0.35f && t < 0.41f) || (t >= 0.48f && t < 0.53f) || t >= 0.60f
        val faro = if (prendidos) FAROS else FAROS_APAGADOS
        faros.forEach { m -> runCatching { m.setParameter("emissiveStrength", faro / 2.5f) } } // NodosBus pone el factor en 2.5

        // Lucecitas: se prenden en orden desde 0.85 s; luego una ola cada OLA_CADA s
        val tb = t - FIN_ENTRADA
        foquitos.forEachIndexed { i, m ->
            val encendido = suave(t, 0.85f + i * 0.022f, 0.85f + i * 0.022f + 0.12f)
            var brillo = FOQUITOS_APAGADOS + (FOQUITOS - FOQUITOS_APAGADOS) * encendido
            if (tb > 0f) {
                val p = (((tb % OLA_CADA) - i * 0.04f) / 0.35f).coerceIn(0f, 1f)
                brillo += (FOQUITOS_OLA - FOQUITOS) * sin(PI.toFloat() * p)
            }
            runCatching { m.setParameter("emissiveStrength", brillo) }
        }
    }
}
