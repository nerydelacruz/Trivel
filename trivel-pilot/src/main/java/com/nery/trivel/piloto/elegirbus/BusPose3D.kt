package com.nery.trivel.piloto.elegirbus

import androidx.compose.foundation.layout.Box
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

    SceneView(
        modifier = modifier.onSizeChanged { tamano = it },
        surfaceType = SurfaceType.TextureSurface, // transparente sobre el color del bus
        engine = engine,
        modelLoader = modelLoader,
        isOpaque = false,
        frameRatePolicy = FrameRatePolicy.OnDemand(), // quieto: solo dibuja cuando cambia algo
        autoCenterContent = false,
        cameraNode = camara,
        cameraManipulator = null,
        onGestureListener = null,
        onFrame = {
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
}
