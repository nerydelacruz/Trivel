package com.nery.trivel.piloto.elegirbus.lugares

import android.content.Context
import android.content.pm.PackageManager
import com.google.android.gms.tasks.Task
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.AutocompleteSessionToken
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.PlacesClient
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// =====================================================================
//  BUSCADOR DE LUGARES (Google Places, solo Guatemala)
//  Usa la misma llave de Google Maps (local.properties → google_maps).
//  En la consola de Google Cloud debe estar activada "Places API (New)".
//  Cada búsqueda cuesta (Google cobra por sesión de autocompletado).
// =====================================================================

/** Un lugar sugerido. [nombre] = "Antigua Guatemala", [detalle] = "Sacatepéquez, Guatemala". */
data class Lugar(val id: String, val nombre: String, val detalle: String)

class BuscadorLugares(context: Context) {

    private val cliente: PlacesClient
    // Una "sesión" agrupa las letras que se escriben hasta elegir un lugar (Google cobra por sesión).
    private var sesion = AutocompleteSessionToken.newInstance()

    init {
        if (!Places.isInitialized()) {
            Places.initializeWithNewPlacesApiEnabled(context.applicationContext, llave(context))
        }
        cliente = Places.createClient(context)
    }

    suspend fun buscar(texto: String): List<Lugar> {
        if (texto.isBlank()) return emptyList()
        val pedido = FindAutocompletePredictionsRequest.builder()
            .setQuery(texto)
            .setCountries("GT")            // solo Guatemala
            .setSessionToken(sesion)
            .build()
        val respuesta = cliente.findAutocompletePredictions(pedido).esperar()
        return respuesta.autocompletePredictions.map {
            Lugar(
                id = it.placeId,
                nombre = it.getPrimaryText(null).toString(),
                detalle = it.getSecondaryText(null).toString(),
            )
        }
    }

    /** Llamar al elegir un lugar: empieza una sesión nueva para la próxima búsqueda. */
    fun terminarSesion() {
        sesion = AutocompleteSessionToken.newInstance()
    }

    private fun llave(context: Context): String {
        val info = context.packageManager.getApplicationInfo(context.packageName, PackageManager.GET_META_DATA)
        return info.metaData?.getString("com.google.android.geo.API_KEY").orEmpty()
    }
}

private suspend fun <T> Task<T>.esperar(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { cont.resume(it) }
    addOnFailureListener { cont.resumeWithException(it) }
}
