package com.nery.trivel.home.bus3d

import android.app.ActivityManager
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.google.android.filament.Camera
import com.google.android.filament.MaterialInstance
import com.google.android.filament.View
import dev.romainguy.kotlin.math.Float3
import dev.romainguy.kotlin.math.Quaternion
import dev.romainguy.kotlin.math.normalize
import io.github.sceneview.FrameRatePolicy
import io.github.sceneview.SceneView
import io.github.sceneview.SurfaceType
import io.github.sceneview.math.Direction
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.math.Scale
import io.github.sceneview.math.Size
import io.github.sceneview.node.CameraNode
import io.github.sceneview.model.ModelInstance
import io.github.sceneview.node.ModelNode
import io.github.sceneview.node.Node
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMainLightNode
import io.github.sceneview.rememberModelInstance
import io.github.sceneview.rememberModelLoader
import com.nery.trivel.home.BusPrueba

// =====================================================================
//  ESCENA 3D DE LA TARJETA
//  Una vista 3D transparente (SceneView / Filament) con el bus actual y su
//  sombra. La cámara y la luz siguen la sección 4 de la especificación.
// =====================================================================

private val CAMARA_POSICION = Position(5f, 2.1f, 12.5f)
private val CAMARA_MIRA = Position(0.706f, 1.4f, -3.540f)
private const val CAMARA_FOV = 34.0
// Desplazamiento de la proyección para que el bus quede abajo a la derecha.
// (equivale a setViewOffset(-0.12·W, -0.19·H) del prototipo three.js)
private const val CAMARA_SHIFT_X = 0.12
private const val CAMARA_SHIFT_Y = -0.19

/**
 * Referencias a las piezas del modelo que se animan cuadro a cuadro.
 * Se buscan por nombre (jerarquía de la sección 2 de la especificación).
 */
class NodosBus(private val raiz: ModelNode) {
    private val carroceria = raiz.buscar("Carroceria")
    private val carroceriaPos = carroceria?.position ?: Position()
    private val carroceriaRot = carroceria?.quaternion ?: Quaternion()
    private val carroceriaEsc = carroceria?.scale ?: Scale(1f)

    private val ruedas = listOf("Rueda_DI", "Rueda_DD", "Rueda_TI", "Rueda_TD")
        .mapNotNull { raiz.buscar(it) }
        .map { it to it.quaternion }

    private val frenos = listOf("Luz_freno_izq", "Luz_freno_der").mapNotNull { raiz.buscar(it) }

    private val faros: List<MaterialInstance> = raiz.renderableNodes
        .flatMap { it.materialInstances }
        .filter { it.name == "Faro" }
        .distinct()

    private var frenosEncendidos: Boolean? = null
    private var ultimoDestello = -1f

    fun aplicar(e: EstadoBus) {
        raiz.position = Position(e.x, 0f, e.z)

        carroceria?.let { c ->
            c.position = carroceriaPos + Float3(0f, e.alturaExtra, 0f)
            c.quaternion = carroceriaRot * giro(EJE_Z, e.inclinacion)
            c.scale = Scale(carroceriaEsc.x * e.escalaXZ, carroceriaEsc.y * e.escalaY, carroceriaEsc.z * e.escalaXZ)
        }

        // Rodar: ángulo = -(distancia / radio), en el eje Z local de cada rueda.
        val anguloRueda = Math.toDegrees(-(e.distancia / (RADIO_RUEDA * ESCALA_BUS)).toDouble()).toFloat()
        for ((rueda, base) in ruedas) {
            rueda.quaternion = base * giro(EJE_Z, anguloRueda)
        }

        if (frenosEncendidos != e.frenos) {
            frenosEncendidos = e.frenos
            val escala = if (e.frenos) Scale(1f) else Scale(0.001f)
            frenos.forEach { it.scale = escala }
        }

        if (e.destello != ultimoDestello) {
            ultimoDestello = e.destello
            val f = 2.5f * e.destello
            faros.forEach { m -> runCatching { m.setParameter("emissiveFactor", f, f * 0.95f, f * 0.8f) } }
        }
    }

    private companion object {
        val EJE_Z = Float3(0f, 0f, 1f)

        fun giro(eje: Float3, grados: Float) = Quaternion.fromAxisAngle(eje, grados)
    }
}

private fun ModelNode.buscar(nombre: String): Node? =
    (emptyNodes.firstOrNull { it.name == nombre } ?: renderableNodes.firstOrNull { it.name == nombre })
        // SceneView no lee la posición/giro/escala que trae el .glb para las piezas internas:
        // arrancan en 0 y, al cambiar el giro, la pieza saltaría al centro (p. ej. las ruedas
        // traseras quedaban adelante). Reasignar la transformación copia los valores reales.
        ?.also { it.transform = it.transform }

/** Usa la versión ligera de los modelos en celulares con menos de 4 GB de RAM. */
fun usarModeloLigero(context: Context): Boolean {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val info = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
    return am.isLowRamDevice || info.totalMem < 4L * 1024 * 1024 * 1024
}

/**
 * La vista 3D. Muestra [actual] y deja precargado [siguiente].
 * @param view        la View de Filament (se comparte para proyectar puntos a la pantalla)
 * @param enReposo    limita a 30 fps mientras el bus está en reposo
 * @param onNodosListos se llama cuando el modelo del bus actual ya está en la escena
 */
@Composable
fun Escena3D(
    actual: BusPrueba,
    siguiente: BusPrueba,
    view: View,
    camara: CameraNode,
    enReposo: Boolean,
    onNodosListos: (NodosBus) -> Unit,
    modifier: Modifier = Modifier,
    engine: com.google.android.filament.Engine = rememberEngine(),
) {
    val context = LocalContext.current
    val ligero = remember { usarModeloLigero(context) }
    val ruta: (BusPrueba) -> String = { if (ligero) it.modeloLigero else it.modelo }

    val modelLoader = rememberModelLoader(engine)
    val luz = rememberMainLightNode(engine) {
        lightDirection = normalize(Direction(6f, -14f, -4f))
    }

    // Solo el bus visible y el siguiente quedan cargados (los demás se liberan).
    // El siguiente se empieza a cargar hasta que el actual ya está listo: así al abrir
    // la app el primer bus aparece antes (no compiten dos cargas a la vez).
    val rutas = listOf(ruta(actual), ruta(siguiente)).distinct()
    val instancias = mutableMapOf<String, ModelInstance?>()
    for (r in rutas) {
        key(r) {
            val cargar = r == rutas[0] || instancias[rutas[0]] != null
            instancias[r] = if (cargar) rememberModelInstance(modelLoader, r) else null
        }
    }

    SceneView(
        modifier = modifier,
        surfaceType = SurfaceType.TextureSurface,   // permite transparencia sobre el fondo
        engine = engine,
        modelLoader = modelLoader,
        view = view,
        isOpaque = false,
        frameRatePolicy = FrameRatePolicy.Continuous(maxFps = if (enReposo) 30 else null),
        autoCenterContent = false,
        cameraNode = camara,
        cameraManipulator = null,
        onGestureListener = null,
        mainLightNode = luz,
    ) {
        val instancia = instancias[ruta(actual)]
        if (instancia != null) {
            key(ruta(actual)) {
                ModelNode(
                    modelInstance = instancia,
                    autoAnimate = false,
                    // El giro va aquí: ModelNode lo vuelve a aplicar después de `apply`.
                    // El frente (+Z) apunta en la dirección del recorrido.
                    rotation = Rotation(y = YAW_GRADOS),
                    scale = Scale(ESCALA_BUS),
                    apply = { onNodosListos(NodosBus(this)) },
                ) {
                    // Sombra suave bajo el bus (textura en lugar de sombras en tiempo real).
                    ImageNode(
                        imageFileLocation = "models/texturas/sombra_bus.png",
                        size = Size(3.4f, 0f, 7.4f),
                        normal = Direction(y = 1f),
                        position = Position(0f, 0.01f, 0f),
                    )
                }
            }
        }
    }
}

/** Cámara con FOV vertical de 34° y el desplazamiento del encuadre. */
@Composable
fun rememberCamaraTarjeta(engine: com.google.android.filament.Engine): CameraNode =
    rememberCameraNode(engine) {
        position = CAMARA_POSICION
        lookAt(CAMARA_MIRA)
    }

/** Se llama cada cuadro: mantiene la proyección aunque cambie el tamaño de la vista. */
fun CameraNode.ajustarProyeccion(ancho: Int, alto: Int) {
    if (ancho <= 0 || alto <= 0) return
    setProjection(CAMARA_FOV, ancho.toDouble() / alto, 0.1, 200.0, Camera.Fov.VERTICAL)
    setShift(CAMARA_SHIFT_X, CAMARA_SHIFT_Y)
}
