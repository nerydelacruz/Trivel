package com.nery.trivel.piloto.registro

import android.net.Uri
import androidx.compose.ui.graphics.vector.ImageVector
import com.composables.icons.lucide.Briefcase
import com.composables.icons.lucide.Bus
import com.composables.icons.lucide.Contact
import com.composables.icons.lucide.Landmark
import com.composables.icons.lucide.Signature
import com.composables.icons.lucide.CreditCard
import com.composables.icons.lucide.IdCard
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.ScanFace
import com.nery.trivel.piloto.registro.verificacion.EstadoFoto
import com.nery.trivel.piloto.registro.verificacion.Foto

// =====================================================================
//  DATOS DE PRUEBA — registro (identificación) del piloto.
//  Cambia aquí los pasos, textos y listas. No hay lógica real todavía.
// =====================================================================

/** Un paso de la barra izquierda. */
data class PasoRegistro(
    val icono: ImageVector,
    val nombre: String,      // texto vertical en la barra
    val titulo: String,      // título grande del panel
    val subtitulo: String,   // explicación corta
    val fotos: List<Foto>,   // fotos que pide este paso
)

val pasosRegistro = listOf(
    PasoRegistro(Lucide.IdCard, "DPI", "Tu DPI", "Toma una foto del frente y otra de atrás.", listOf(Foto.DpiFrente, Foto.DpiAtras)),
    PasoRegistro(Lucide.CreditCard, "Licencia", "Tu licencia", "Frente y atrás de tu licencia vigente.", listOf(Foto.LicenciaFrente, Foto.LicenciaAtras)),
    PasoRegistro(Lucide.ScanFace, "Selfie", "Una foto tuya", "Para confirmar que eres tú.", listOf(Foto.Selfie)),
    PasoRegistro(Lucide.Bus, "Tu bus", "Tu bus", "Toma foto de UN papel que diga que manejas ese bus.", listOf(Foto.DocumentoBus)),
)

object TextosRegistro {
    const val continuar = "Continuar"
    const val omitir = "Omitir"           // TEMPORAL: quitar cuando la verificación sea obligatoria
    const val terminar = "Enviar"
    const val avisoDpi = "Tus fotos solo se usan para verificarte. Los pasajeros nunca ven tus datos."
    const val tomarSelfie = "Tomar selfie"
    const val repetirSelfie = "Repetir selfie"
    const val revisando = "Revisando…"
    const val tocaParaRepetir = "Toca para repetir"
    const val documentoManual = "Lo revisaremos nosotros."
    const val consejosSelfie = "Buena luz · Sin lentes oscuros · Sin gorra"
    const val listoTitulo = "¡Todo listo!"
    const val listoSubtitulo = "Estamos revisando tus datos. Te avisaremos por SMS cuando tu cuenta esté activa."
    const val listoBoton = "Entendido"

    // Fotos
    const val frente = "Frente"
    const val atras = "Atrás"
    const val tocaParaTomar = "Toca para tomar"
    const val fotoLista = "Lista"
    const val documentosValidos = "Sirve cualquiera de estos:"
    const val documentoConsejo = "Que se vea tu nombre y la placa del bus."
    const val tomarFotoDocumento = "Tomar foto del documento"
}

/**
 * Estado de las fotos en las VISTAS PREVIAS (en la app real lo pone el ViewModel).
 * Cambia los valores para ver cómo se ve cada estado.
 */
val fotosDePrueba: Map<Foto, EstadoFoto> = Foto.entries.associateWith { EstadoFoto.Falta } + mapOf(
    Foto.DpiFrente to EstadoFoto.Lista(Uri.EMPTY),
    Foto.DpiAtras to EstadoFoto.Error(Uri.EMPTY, "No parece la parte de atrás del DPI."),
    Foto.LicenciaFrente to EstadoFoto.Revisando(Uri.EMPTY),
)

/** Título e instrucción de la cámara para cada foto. */
fun textosCamara(foto: Foto): Pair<String, String> = when (foto) {
    Foto.DpiFrente -> "Frente de tu DPI" to "Coloca el frente de tu DPI dentro del marco."
    Foto.DpiAtras -> "Atrás de tu DPI" to "Coloca la parte de atrás de tu DPI dentro del marco."
    Foto.LicenciaFrente -> "Frente de tu licencia" to "Coloca el frente de tu licencia dentro del marco."
    Foto.LicenciaAtras -> "Atrás de tu licencia" to "Coloca la parte de atrás de tu licencia dentro del marco."
    Foto.Selfie -> "Tu selfie" to "Pon tu rostro dentro del círculo. Buena luz, sin lentes oscuros."
    Foto.DocumentoBus -> "Documento del bus" to "Coloca el papel dentro del marco. Que se vea tu nombre y la placa."
}

/** Un papel que sirve para el paso "Tu bus". */
data class DocumentoBus(val icono: ImageVector, val nombre: String, val detalle: String)

/** Papeles que sirven para probar que manejas el bus (texto sencillo). */
val documentosBus = listOf(
    DocumentoBus(Lucide.Bus, "Tarjeta de circulación", "El papel del bus, donde se ve la placa."),
    DocumentoBus(Lucide.Signature, "Carta del dueño", "Con tu nombre, tu DPI, la placa y la firma del dueño."),
    DocumentoBus(Lucide.Briefcase, "Contrato de trabajo", "Dice que trabajas para el dueño o la empresa."),
    DocumentoBus(Lucide.Landmark, "Registro de la DGT", "El dueño te inscribió como su piloto."),
    DocumentoBus(Lucide.Contact, "Carné de la empresa", "Con tu foto, nombre, ruta y placa."),
)
