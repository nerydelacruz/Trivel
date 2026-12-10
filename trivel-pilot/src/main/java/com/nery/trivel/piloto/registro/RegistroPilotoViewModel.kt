package com.nery.trivel.piloto.registro

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nery.trivel.piloto.registro.verificacion.EstadoFoto
import com.nery.trivel.piloto.registro.verificacion.Foto
import com.nery.trivel.piloto.registro.verificacion.Mensajes
import com.nery.trivel.piloto.registro.verificacion.VerificadorDocumentos
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// =====================================================================
//  Guarda el estado de las fotos del registro y las manda a revisar.
//  Las fotos se quedan en el teléfono (caché). Aún no se suben a ningún lado.
// =====================================================================

class RegistroPilotoViewModel(app: Application) : AndroidViewModel(app) {

    private val verificador = VerificadorDocumentos(app)
    private val revisiones = mutableMapOf<Foto, Job>()

    /** Estado de cada foto (la pantalla lo lee). */
    val fotos = mutableStateMapOf<Foto, EstadoFoto>().apply {
        Foto.entries.forEach { put(it, EstadoFoto.Falta) }
    }

    // CUIs leídos, para comparar DPI con licencia.
    private var cuiDpi: String? = null
    private var cuiLicencia: String? = null

    /** Se llama cuando la cámara/escáner devuelve una foto. */
    fun alTomarFoto(foto: Foto, uri: Uri) {
        revisiones[foto]?.cancel()
        fotos[foto] = EstadoFoto.Revisando(uri)
        revisiones[foto] = viewModelScope.launch {
            val r = verificador.revisar(foto, uri, cuiDpi)
            if (!r.ok) {
                fotos[foto] = EstadoFoto.Error(uri, r.mensaje ?: Mensajes.NO_SE_PUDO)
                return@launch
            }
            fotos[foto] = EstadoFoto.Lista(uri)
            when (foto) {
                Foto.DpiFrente -> {
                    cuiDpi = r.cui
                    revisarLicenciaOtraVez()
                }
                Foto.LicenciaFrente -> cuiLicencia = r.cui
                else -> Unit
            }
        }
    }

    /** Si el piloto cambia el DPI después de la licencia, se vuelve a comparar el número. */
    private fun revisarLicenciaOtraVez() {
        val lic = cuiLicencia ?: return
        val estado = fotos[Foto.LicenciaFrente]
        if (estado is EstadoFoto.Lista && lic != cuiDpi) {
            fotos[Foto.LicenciaFrente] = EstadoFoto.Error(estado.uri, Mensajes.CUI_DISTINTO)
        }
    }

    /** true si todas las fotos del paso están listas. */
    fun pasoCompleto(fotosDelPaso: List<Foto>) = fotosDelPaso.all { fotos[it] is EstadoFoto.Lista }

    override fun onCleared() {
        verificador.cerrar()
    }
}
