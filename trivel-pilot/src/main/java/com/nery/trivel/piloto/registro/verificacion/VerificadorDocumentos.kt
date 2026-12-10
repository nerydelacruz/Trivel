package com.nery.trivel.piloto.registro.verificacion

import android.content.Context
import android.net.Uri
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import java.text.Normalizer
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.abs

// =====================================================================
//  VERIFICADOR (ML Kit, en el teléfono, sin internet)
//  Revisa que cada foto "parezca" lo que debe ser. NO comprueba que el
//  documento sea auténtico: eso lo hace la revisión manual o un proveedor.
//
//  DPI frente     → texto "GUATEMALA" + "DOCUMENTO PERSONAL…", CUI válido, un rostro
//  DPI atrás      → líneas MRZ (IDGTM…<<<) o el mismo CUI del frente
//  Licencia frente→ texto "LICENCIA" + un rostro; su CUI debe ser el del DPI
//  Licencia atrás → que tenga texto y no sea el DPI (revisión básica)
//  Selfie         → un solo rostro, cerca, de frente, ojos abiertos
// =====================================================================

/** Resultado de revisar una foto. [cui] se llena si se encontró uno. */
data class Revision(val ok: Boolean, val mensaje: String? = null, val cui: String? = null)

class VerificadorDocumentos(private val context: Context) {

    private val lectorTexto = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    private val detectorDocumento = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setMinFaceSize(0.05f) // la foto del DPI es pequeña
            .build()
    )

    private val detectorSelfie = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL) // ojos abiertos
            .build()
    )

    /** [cuiDpi]: el CUI ya leído del DPI (para comparar con la licencia). */
    suspend fun revisar(foto: Foto, uri: Uri, cuiDpi: String?): Revision = try {
        val imagen = InputImage.fromFilePath(context, uri)
        when (foto) {
            Foto.DpiFrente -> dpiFrente(imagen)
            Foto.DpiAtras -> dpiAtras(imagen, cuiDpi)
            Foto.LicenciaFrente -> licenciaFrente(imagen, cuiDpi)
            Foto.LicenciaAtras -> licenciaAtras(imagen)
            Foto.Selfie -> selfie(imagen)
            Foto.DocumentoBus -> Revision(ok = true) // revisión manual
        }
    } catch (e: Exception) {
        Revision(false, Mensajes.NO_SE_PUDO)
    }

    // ---------------- DPI ----------------

    private suspend fun dpiFrente(imagen: InputImage): Revision {
        val texto = leerTexto(imagen)
        if (texto.contiene("LICENCIA")) return Revision(false, Mensajes.ES_LICENCIA)
        val pareceDpi = texto.contiene("GUATEMALA") &&
            (texto.contiene("DOCUMENTO PERSONAL") || texto.contiene("IDENTIFICACION") || texto.contiene("RENAP"))
        if (!pareceDpi) return Revision(false, Mensajes.NO_ES_DPI)
        val cui = ValidadorCui.buscar(texto) ?: return Revision(false, Mensajes.SIN_CUI)
        if (contarRostros(imagen) == 0) return Revision(false, Mensajes.DOC_SIN_ROSTRO)
        return Revision(true, cui = cui)
    }

    private suspend fun dpiAtras(imagen: InputImage, cuiDpi: String?): Revision {
        val texto = leerTexto(imagen)
        val sinEspacios = texto.replace(" ", "")
        val tieneMrz = sinEspacios.contains("IDGTM") ||
            (sinEspacios.count { it == '<' || it == '«' } >= 5 && sinEspacios.contains("GTM"))
        val mismoCui = cuiDpi != null && sinEspacios.contains(cuiDpi)
        if (texto.contiene("LICENCIA")) return Revision(false, Mensajes.ES_LICENCIA)
        if (!tieneMrz && !mismoCui) return Revision(false, Mensajes.NO_ES_DPI_ATRAS)
        return Revision(true)
    }

    // ---------------- LICENCIA ----------------

    private suspend fun licenciaFrente(imagen: InputImage, cuiDpi: String?): Revision {
        val texto = leerTexto(imagen)
        if (!texto.contiene("LICENCIA")) return Revision(false, Mensajes.NO_ES_LICENCIA)
        if (contarRostros(imagen) == 0) return Revision(false, Mensajes.DOC_SIN_ROSTRO)
        val cui = ValidadorCui.buscar(texto)
        // Si se leyó el número y no es el del DPI, no es su licencia.
        if (cui != null && cuiDpi != null && cui != cuiDpi) return Revision(false, Mensajes.CUI_DISTINTO)
        return Revision(true, cui = cui)
    }

    private suspend fun licenciaAtras(imagen: InputImage): Revision {
        val texto = leerTexto(imagen)
        val sinEspacios = texto.replace(" ", "")
        if (sinEspacios.contains("IDGTM")) return Revision(false, Mensajes.ES_DPI)
        if (texto.count { it.isLetterOrDigit() } < 15) return Revision(false, Mensajes.NO_SE_LEE)
        return Revision(true)
    }

    // ---------------- SELFIE ----------------

    private suspend fun selfie(imagen: InputImage): Revision {
        val rostros: List<Face> = detectorSelfie.process(imagen).esperar()
        if (rostros.isEmpty()) return Revision(false, Mensajes.SIN_ROSTRO)
        if (rostros.size > 1) return Revision(false, Mensajes.VARIOS_ROSTROS)
        val r = rostros.first()
        val ancho = minOf(imagen.width, imagen.height).toFloat()
        if (r.boundingBox.width() / ancho < 0.25f) return Revision(false, Mensajes.ACERCATE)
        if (abs(r.headEulerAngleY) > 20f || abs(r.headEulerAngleZ) > 20f) return Revision(false, Mensajes.DE_FRENTE)
        val izq = r.leftEyeOpenProbability
        val der = r.rightEyeOpenProbability
        if (izq != null && der != null && (izq < 0.4f || der < 0.4f)) return Revision(false, Mensajes.OJOS)
        return Revision(true)
    }

    // ---------------- AYUDAS ----------------

    /** Texto en MAYÚSCULAS y sin tildes, para comparar fácil. */
    private suspend fun leerTexto(imagen: InputImage): String =
        lectorTexto.process(imagen).esperar().text.normalizar()

    private suspend fun contarRostros(imagen: InputImage): Int =
        detectorDocumento.process(imagen).esperar().size

    private fun String.normalizar() =
        Normalizer.normalize(this, Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "").uppercase()

    private fun String.contiene(palabra: String) = contains(palabra)

    fun cerrar() {
        lectorTexto.close()
        detectorDocumento.close()
        detectorSelfie.close()
    }
}

/** Convierte una tarea de Google (Task) en una función que se puede esperar. */
private suspend fun <T> Task<T>.esperar(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { cont.resume(it) }
    addOnFailureListener { cont.resumeWithException(it) }
}

/** Mensajes que ve el piloto cuando una foto no pasa. */
object Mensajes {
    const val NO_SE_PUDO = "No pudimos revisar la foto. Intenta de nuevo."
    const val NO_ES_DPI = "Esto no parece el frente de un DPI."
    const val NO_ES_DPI_ATRAS = "No parece la parte de atrás del DPI. Que se vean las líneas con <<<."
    const val SIN_CUI = "No se lee el número de DPI. Busca buena luz y sin reflejos."
    const val DOC_SIN_ROSTRO = "No se ve la foto del documento."
    const val ES_LICENCIA = "Esa es tu licencia. Aquí va tu DPI."
    const val ES_DPI = "Ese es tu DPI. Aquí va tu licencia."
    const val NO_ES_LICENCIA = "Esto no parece una licencia de conducir."
    const val CUI_DISTINTO = "El número de la licencia no coincide con tu DPI."
    const val NO_SE_LEE = "No se lee bien. Busca buena luz y sin reflejos."
    const val SIN_ROSTRO = "No vemos tu rostro."
    const val VARIOS_ROSTROS = "Solo debe aparecer tu rostro."
    const val ACERCATE = "Acércate un poco más."
    const val DE_FRENTE = "Mira de frente a la cámara."
    const val OJOS = "Mantén los ojos abiertos."
}
