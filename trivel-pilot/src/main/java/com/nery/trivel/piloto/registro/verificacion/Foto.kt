package com.nery.trivel.piloto.registro.verificacion

import android.net.Uri

/** Las fotos que pide el registro. */
enum class Foto(val esDocumento: Boolean) {
    DpiFrente(true),
    DpiAtras(true),
    LicenciaFrente(true),
    LicenciaAtras(true),
    Selfie(false),       // cámara normal (frontal)
    DocumentoBus(true),  // se revisa a mano, no con ML Kit
}

/** En qué va cada foto. */
sealed interface EstadoFoto {
    data object Falta : EstadoFoto
    data class Revisando(val uri: Uri) : EstadoFoto
    data class Lista(val uri: Uri) : EstadoFoto
    data class Error(val uri: Uri, val mensaje: String) : EstadoFoto
}

val EstadoFoto.uri: Uri?
    get() = when (this) {
        EstadoFoto.Falta -> null
        is EstadoFoto.Revisando -> uri
        is EstadoFoto.Lista -> uri
        is EstadoFoto.Error -> uri
    }
