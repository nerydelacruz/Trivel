package com.nery.trivel.piloto.elegirbus

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntOffset
import com.google.android.filament.MaterialInstance
import com.google.android.filament.View
import com.nery.trivel.home.bus3d.rememberHaloFaro
import io.github.sceneview.node.ModelNode
import com.nery.trivel.home.bus3d.EstadoBus
import com.nery.trivel.home.bus3d.NodosBus
import io.github.sceneview.rememberView
import io.github.sceneview.utils.worldToScreen
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Bus
import com.composables.icons.lucide.Lucide
import com.google.android.filament.Camera
import com.google.android.filament.Engine
import com.nery.trivel.home.BusPrueba
import io.github.sceneview.FrameRatePolicy
import io.github.sceneview.SceneView
import io.github.sceneview.SurfaceType
import io.github.sceneview.math.Direction
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.math.Size
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberModelInstance
import io.github.sceneview.rememberModelLoader

// =====================================================================
//  BUS CON LA POSE DE LA BIENVENIDA (pantalla completa, fondo transparente)
//  Misma cámara que el final del video (diseno/bienvenida/ESPECIFICACION.md §5):
//   - bus girado 90° (frente hacia +X) → 3/4 de frente, cortado por la derecha
//   - campo de visión vertical 34°, mira a (1.6, 1.1, 0.4) desde 17.2 m
//  Todos los modelos miden lo mismo (3 m de ancho, ~6.6 m de largo),
//  así que la pose sirve para cualquier bus.
// =====================================================================

private const val FOV = 34.0
private const val DISTANCIA = 17.2f
private val MIRA = Position(1.6f, 1.1f, 0.4f)
private val DIRECCION = Position(0.72f, 0.06f, -0.69f) // de dónde ve la cámara (se normaliza)

/** Sube (+) o baja (−) el bus en la pantalla, en metros, sin cambiar la pose. */
private const val SUBIR_BUS = 0.1f

// ---- LUCES — ajústalas aquí ----
private const val BLOOM = 0.25f           // resplandor alrededor de lo que brilla
private const val FAROS = 3.0f            // brillo de los faros
private const val MICAS = 1.4f            // lucecitas de la visera (ámbar y rojas), brillo base
private const val MICAS_LATIDO = 1.2f     // cuánto suben al latir
private const val HALO_TAMANO = 0.75f     // m de radio del halo de cada faro
private const val MOTOR_ALTURA = 0.006f   // vibración del motor (m)

@Composable
fun BusPose3D(
    bus: BusPrueba,
    engine: Engine,
    modifier: Modifier = Modifier,
) {
    if (LocalInspectionMode.current) {
        Box(modifier, contentAlignment = Alignment.Center) {
            Icon(Lucide.Bus, contentDescription = null, tint = Color.Black.copy(alpha = 0.25f), modifier = Modifier.size(96.dp))
        }
        return
    }

    var tamano by remember { mutableStateOf(IntSize.Zero) }
    val modelLoader = rememberModelLoader(engine)
    // Resplandor (bloom) para que faros y lucecitas se vean encendidos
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
    var nodo by remember(bus.modeloLigero) { mutableStateOf<ModelNode?>(null) }
    val luces = remember(bus.modeloLigero) { LucesPose() }
    var tiempo by remember { mutableFloatStateOf(0f) }
    var inicio by remember { mutableStateOf(0L) }
    val instancia = rememberModelInstance(modelLoader, bus.modeloLigero)

    val camara = rememberCameraNode(engine) {
        val largo = kotlin.math.sqrt(DIRECCION.x * DIRECCION.x + DIRECCION.y * DIRECCION.y + DIRECCION.z * DIRECCION.z)
        // Se mueven juntos cámara y punto de mira: el bus sube/baja en la pantalla sin cambiar la pose.
        val mira = Position(MIRA.x, MIRA.y - SUBIR_BUS, MIRA.z)
        position = Position(
            mira.x + DIRECCION.x / largo * DISTANCIA,
            mira.y + DIRECCION.y / largo * DISTANCIA,
            mira.z + DIRECCION.z / largo * DISTANCIA,
        )
        lookAt(mira)
    }

    Box(modifier) {
    SceneView(
        modifier = Modifier.fillMaxSize().onSizeChanged { tamano = it },
        view = view,
        surfaceType = SurfaceType.TextureSurface, // transparente sobre el color del bus
        engine = engine,
        modelLoader = modelLoader,
        isOpaque = false,
        frameRatePolicy = FrameRatePolicy.Continuous(maxFps = 30), // luces que laten + motor
        autoCenterContent = false,
        cameraNode = camara,
        cameraManipulator = null,
        onGestureListener = null,
        onFrame = { ahora ->
            if (inicio == 0L) inicio = ahora
            val t = (ahora - inicio) / 1_000_000_000f
            tiempo = t
            nodo?.let { n -> luces.animar(n, t) }
            // Lente de 34° vertical, como la bienvenida (SceneView pone otra por defecto).
            if (tamano.width > 0 && tamano.height > 0) {
                camara.setProjection(FOV, tamano.width.toDouble() / tamano.height, 0.1, 200.0, Camera.Fov.VERTICAL)
            }
        },
    ) {
        instancia?.let {
            ModelNode(
                modelInstance = it,
                autoAnimate = false,
                rotation = Rotation(y = 90f), // frente hacia +X
                apply = { nodo = this },
            ) {
                // Sombra suave bajo el bus
                ImageNode(
                    imageFileLocation = "models/texturas/sombra_bus.png",
                    size = Size(3.4f, 0f, 7.4f),
                    normal = Direction(y = 1f),
                    position = Position(0f, 0.01f, 0f),
                )
            }
        }
    }
    // Halos de los faros encima del 3D
    Box(
        Modifier
            .fillMaxSize()
            .drawBehind {
                tiempo // redibuja cada cuadro
                val img = halo ?: return@drawBehind
                val y = bus.alturaFaros + luces.altura
                for (lado in floatArrayOf(-0.9f, 0.9f)) {
                    // Bus girado 90°: su frente local (+Z) queda en +X del mundo, y su X local en −Z.
                    val c = view.worldToScreen(Position(2.95f, y, -lado)) ?: continue
                    val b = view.worldToScreen(Position(2.95f, y, -lado - HALO_TAMANO)) ?: continue
                    val centro = Offset(c.x, c.y)
                    val radio = (Offset(b.x, b.y) - centro).getDistance().coerceAtLeast(4f)
                    val d = (radio * 2).toInt()
                    drawImage(
                        img,
                        dstOffset = IntOffset((centro.x - radio).toInt(), (centro.y - radio).toInt()),
                        dstSize = IntSize(d, d),
                        alpha = 0.9f,
                    )
                }
            }
    )
    }
}

/** Faros encendidos, lucecitas de la visera que laten y motor vibrando. */
private class LucesPose {
    private var nodos: NodosBus? = null
    private var faros: List<MaterialInstance> = emptyList()
    private var micas: List<MaterialInstance> = emptyList()
    private val estado = EstadoBus().apply { destello = 1f } // NodosBus deja el color del faro en 2.5
    val altura get() = estado.alturaExtra

    fun animar(bus: ModelNode, t: Float) {
        val n = nodos ?: NodosBus(bus).also { nuevo ->
            nodos = nuevo
            val mats = bus.renderableNodes.flatMap { it.materialInstances }.distinct()
            faros = mats.filter { it.name == "Faro" }
            micas = mats.filter { it.name == "Mica_ambar" || it.name == "Mica_roja" }
        }
        // Motor encendido: la carrocería sube y baja unos milímetros
        estado.alturaExtra = MOTOR_ALTURA * sin(2f * PI.toFloat() * t / 0.24f)
        estado.inclinacion = 0.3f * sin(2.2f * t)
        n.aplicar(estado)
        // Faros fijos y brillantes (2.5 × FAROS / 2.5)
        faros.forEach { m -> runCatching { m.setParameter("emissiveStrength", FAROS / 2.5f) } }
        // Lucecitas: latido suave (1.6 s)
        val latido = (1f - cos(2f * PI.toFloat() * t / 1.6f)) / 2f
        val brillo = MICAS + MICAS_LATIDO * latido
        micas.forEach { m -> runCatching { m.setParameter("emissiveStrength", brillo) } }
    }
}
