package com.nery.trivel.piloto.registro.camara

import com.google.mlkit.vision.face.Face
import kotlin.math.abs

// =====================================================================
//  GUÍA DEL ROSTRO (selfie)
//  Recibe lo que ve ML Kit en cada cuadro y decide qué decirle al piloto.
//
//  Fases:  Acomodar  →  Girar  →  Regresar  →  (foto sola)
//   1. Acomodar: rostro centrado, cerca, de frente, ojos abiertos.
//   2. Girar:    gira la cabeza a cualquier lado (prueba de vida sencilla).
//   3. Regresar: vuelve a mirar de frente y quieto → se toma la foto.
//  Si el rostro se pierde un rato, vuelve a empezar.
// =====================================================================

enum class FaseRostro { Acomodar, Girar, Regresar }

data class EstadoGuia(
    val fase: FaseRostro = FaseRostro.Acomodar,
    val mensaje: String = TextosGuia.PON_ROSTRO,
    val bien: Boolean = false,     // contorno amarillo (true) o rojo (false)
    val disparar: Boolean = false, // true → tomar la foto ya
)

object TextosGuia {
    const val PON_ROSTRO = "Pon tu rostro dentro del círculo."
    const val SOLO_UNO = "Solo debe aparecer tu rostro."
    const val ACERCATE = "Acércate un poco."
    const val ALEJATE = "Aléjate un poco."
    const val CENTRA = "Centra tu rostro."
    const val DE_FRENTE = "Mira de frente."
    const val OJOS = "Abre los ojos."
    const val GIRA = "Gira la cabeza a un lado, despacio."
    const val REGRESA = "Ahora mira de frente otra vez."
    const val QUIETO = "¡Perfecto! No te muevas…"
}

class GuiaRostro {
    // ---- Ajustes (en proporción al tamaño del círculo) ----
    private val anchoMin = 0.42f        // el rostro debe ocupar al menos esto del ancho
    private val anchoMax = 0.95f
    private val centroMax = 0.15f       // qué tan lejos del centro se permite
    private val frenteMax = 10f         // grados: "de frente"
    private val giroMin = 25f           // grados: "giró la cabeza"
    private val quietoMs = 900L         // tiempo quieto antes de la foto
    private val perdidoMs = 1500L       // sin rostro este tiempo → reiniciar

    private var fase = FaseRostro.Acomodar
    private var desdeBien = 0L
    private var ultimaVez = 0L
    private var disparado = false

    fun reiniciar() {
        fase = FaseRostro.Acomodar; desdeBien = 0L; disparado = false
    }

    /** [rostros] en coordenadas de la vista; [ancho]/[alto] = tamaño del círculo en px. */
    fun actualizar(rostros: List<Face>, ancho: Float, alto: Float, ahora: Long): EstadoGuia {
        if (disparado) return EstadoGuia(fase, TextosGuia.QUIETO, bien = true)

        if (rostros.isEmpty()) {
            if (ahora - ultimaVez > perdidoMs) fase = FaseRostro.Acomodar
            desdeBien = 0L
            return EstadoGuia(fase, TextosGuia.PON_ROSTRO)
        }
        ultimaVez = ahora
        if (rostros.size > 1) { desdeBien = 0L; return EstadoGuia(fase, TextosGuia.SOLO_UNO) }

        val r = rostros.first()
        val caja = r.boundingBox
        val proporcion = caja.width() / ancho
        val dx = abs(caja.exactCenterX() - ancho / 2) / ancho
        val dy = abs(caja.exactCenterY() - alto / 2) / alto
        val giroY = abs(r.headEulerAngleY)
        val ojosCerrados = (r.leftEyeOpenProbability ?: 1f) < 0.4f && (r.rightEyeOpenProbability ?: 1f) < 0.4f

        // Problemas de posición (valen en todas las fases)
        val problema = when {
            proporcion < anchoMin -> TextosGuia.ACERCATE
            proporcion > anchoMax -> TextosGuia.ALEJATE
            dx > centroMax || dy > centroMax -> TextosGuia.CENTRA
            else -> null
        }
        if (problema != null) { desdeBien = 0L; return EstadoGuia(fase, problema) }

        return when (fase) {
            FaseRostro.Acomodar -> {
                when {
                    giroY > frenteMax || abs(r.headEulerAngleZ) > 15f -> { desdeBien = 0L; EstadoGuia(fase, TextosGuia.DE_FRENTE) }
                    ojosCerrados -> { desdeBien = 0L; EstadoGuia(fase, TextosGuia.OJOS) }
                    else -> {
                        if (desdeBien == 0L) desdeBien = ahora
                        if (ahora - desdeBien > 400) { fase = FaseRostro.Girar; desdeBien = 0L }
                        EstadoGuia(fase, if (fase == FaseRostro.Girar) TextosGuia.GIRA else TextosGuia.DE_FRENTE, bien = true)
                    }
                }
            }
            FaseRostro.Girar -> {
                if (giroY > giroMin) fase = FaseRostro.Regresar
                EstadoGuia(fase, if (fase == FaseRostro.Regresar) TextosGuia.REGRESA else TextosGuia.GIRA, bien = true)
            }
            FaseRostro.Regresar -> {
                if (giroY > frenteMax || ojosCerrados) {
                    desdeBien = 0L
                    EstadoGuia(fase, if (ojosCerrados) TextosGuia.OJOS else TextosGuia.REGRESA, bien = !ojosCerrados)
                } else {
                    if (desdeBien == 0L) desdeBien = ahora
                    val listo = ahora - desdeBien > quietoMs
                    if (listo) disparado = true
                    EstadoGuia(fase, TextosGuia.QUIETO, bien = true, disparar = listo)
                }
            }
        }
    }
}
