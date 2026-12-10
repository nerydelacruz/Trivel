package com.nery.trivel.home.bus3d

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.sin

// =====================================================================
//  LÍNEA DE TIEMPO DEL BUS (6.0 s por bus)
//  Solo matemática: dado un tiempo, dice dónde está el bus y qué efectos
//  están activos. Sigue la sección 5 de diseno/buses/ESPECIFICACION.md.
// =====================================================================

const val DURACION_CICLO = 6.0f   // segundos que dura cada bus

// Recorrido en diagonal (metros).
private val PN = floatArrayOf(-0.5f, 0f, 3.5f)                  // punto donde se detiene
private val DIR = floatArrayOf(-0.26073f, 0f, 0.96541f)         // dirección del recorrido
val YAW_GRADOS = Math.toDegrees(atan2(DIR[0], DIR[2]).toDouble()).toFloat() // ≈ -15.12°
private const val R0 = 7.5f        // metros que faltan al estar en reposo
const val RADIO_RUEDA = 0.625f     // metros (tamaño original del modelo)
const val ESCALA_BUS = 1.15f       // agranda los buses en la tarjeta (1 = tamaño de la especificación)

// Todo lo que cambia cuadro a cuadro.
class EstadoBus {
    var x = 0f; var z = 0f            // posición del nodo raíz
    var distancia = 0f                // metros recorridos (para girar las ruedas)
    var alfa3D = 0f                   // opacidad de la vista 3D
    var inclinacion = 0f              // grados; positivo sube la nariz
    var alturaExtra = 0f              // metros sumados a la Y de la carrocería
    var escalaY = 1f; var escalaXZ = 1f
    var frenos = false                // luces de freno encendidas
    var destello = 0f                 // 0..1, faros
    var estelaAlfa = 0f               // 0..1
    var estelaLargo = 0f              // px a escala 342 de ancho
    var estelaRecogida = 0f           // 0..1
    var alfaTextos = 0f
    var enReposo = false
}

private fun clamp01(v: Float) = v.coerceIn(0f, 1f)
private fun progreso(t: Float, desde: Float, hasta: Float) = clamp01((t - desde) / (hasta - desde))
private fun smoothstep(x: Float) = x * x * (3f - 2f * x)

// Saltito: momentos y valores de la especificación, suavizados con smoothstep.
private val SALTO_T = floatArrayOf(0f, 0.17f, 0.43f, 0.69f, 1f)
private val SALTO_ESCALA_Y = floatArrayOf(1f, 0.86f, 1.10f, 0.96f, 1f)
private val SALTO_ESCALA_XZ = floatArrayOf(1f, 1.06f, 0.96f, 1.02f, 1f)
private val SALTO_ALTURA = floatArrayOf(0f, 0f, 0.20f, 0.01f, 0f)

private fun interpolarSalto(p: Float, valores: FloatArray): Float {
    for (i in 0 until SALTO_T.size - 1) {
        if (p <= SALTO_T[i + 1]) {
            val k = smoothstep((p - SALTO_T[i]) / (SALTO_T[i + 1] - SALTO_T[i]))
            return valores[i] + (valores[i + 1] - valores[i]) * k
        }
    }
    return valores.last()
}

// Intensidad de un destello que sube y baja dentro de una ventana de tiempo.
private fun pulso(t: Float, desde: Float, hasta: Float): Float =
    if (t < desde || t > hasta) 0f else sin(PI.toFloat() * (t - desde) / (hasta - desde))

/**
 * Calcula el estado del bus.
 * @param t        segundos dentro del ciclo (0..6)
 * @param absoluto segundos desde que empezó la tarjeta (para la vibración continua)
 */
fun calcularEstado(t: Float, absoluto: Float, e: EstadoBus) {
    var rem: Float
    var vibracion = 0.004f
    e.inclinacion = 0f
    e.alturaExtra = 0f
    e.escalaY = 1f; e.escalaXZ = 1f
    e.frenos = false
    e.destello = 0f
    e.estelaAlfa = 0f; e.estelaLargo = 0f; e.estelaRecogida = 0f
    e.enReposo = false

    when {
        // ---------- 0 – 1.5 s · Entrada ----------
        t < 1.5f -> {
            val curva = LinearOutSlowInEasing.transform(t / 1.5f)
            rem = R0 + 18f * (1f - curva)
            e.alfa3D = progreso(t, 0f, 0.3f)
            e.inclinacion = -2.5f * sin(PI.toFloat() * progreso(t, 1.1f, 1.6f))
            e.frenos = t >= 1.0f
            val v = 1f - curva
            e.estelaAlfa = minOf(1f, v * 2.5f)
            e.estelaLargo = 40f + 220f * v
            e.alfaTextos = progreso(t, 0.1f, 0.45f)
        }
        // ---------- 1.5 – 4.9 s · Reposo en movimiento ----------
        t < 4.9f -> {
            rem = R0
            e.enReposo = true
            e.alfa3D = 1f
            e.alfaTextos = 1f
            val r = t - 1.5f
            // la frenada termina a 1.6 s
            if (t < 1.6f) {
                e.inclinacion = -2.5f * sin(PI.toFloat() * progreso(t, 1.1f, 1.6f))
                e.frenos = true
            }
            e.destello = maxOf(pulso(r, 0.7f, 0.85f), pulso(r, 0.98f, 1.15f))
            if (r in 1.9f..2.6f) {
                val p = (r - 1.9f) / 0.7f
                e.escalaY = interpolarSalto(p, SALTO_ESCALA_Y)
                e.escalaXZ = interpolarSalto(p, SALTO_ESCALA_XZ)
                e.alturaExtra = interpolarSalto(p, SALTO_ALTURA)
            }
        }
        // ---------- 4.9 – 6.0 s · Salida ----------
        else -> {
            rem = R0 - 12.5f * FastOutLinearInEasing.transform(progreso(t, 5.0f, 5.9f))
            e.inclinacion = 2.5f * sin(PI.toFloat() * progreso(t, 4.9f, 5.2f))
            vibracion = 0.009f
            e.alfa3D = 1f - FastOutSlowInEasing.transform(progreso(t, 5.45f, 5.9f))
            e.estelaAlfa = progreso(t, 4.95f, 5.35f)
            e.estelaLargo = 40f + 300f * FastOutSlowInEasing.transform(progreso(t, 4.95f, 5.45f))
            e.estelaRecogida = FastOutSlowInEasing.transform(progreso(t, 5.45f, 5.95f))
            e.alfaTextos = 1f - progreso(t, 5.55f, 5.9f)
        }
    }

    // Vibración del motor y «respiración» (siempre activas).
    e.alturaExtra += vibracion * sin(55f * absoluto) + 0.006f * sin(2.2f * absoluto)
    e.inclinacion += 0.4f * sin(2.2f * absoluto)

    e.x = PN[0] - DIR[0] * rem
    e.z = PN[2] - DIR[2] * rem
    e.distancia = (R0 + 18f) - rem
}
