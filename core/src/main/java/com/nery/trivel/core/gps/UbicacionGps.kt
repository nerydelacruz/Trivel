// GPS compartido: lo usan la app de pasajeros (punto azul) y la del piloto (envío al servidor).
package com.nery.trivel.core.gps

import android.Manifest
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager
import android.location.Location;
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose

import kotlinx.coroutines.flow.Flow;
import kotlinx.coroutines.flow.callbackFlow


class UbicacionGps(context:Context) {
    private val cliente = LocationServices.getFusedLocationProviderClient(context);

    @SuppressLint("MissingPermission")
    fun actualizaciones(cadaMs: Long = 3000): Flow<Location> = callbackFlow {
        val pedido = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, cadaMs)
            .setMinUpdateIntervalMillis(1000)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(resultado: LocationResult) {
                resultado.lastLocation?.let { trySend(it) }
            }
        }

        cliente.requestLocationUpdates(pedido, callback, Looper.getMainLooper())

        awaitClose { cliente.removeLocationUpdates(callback) }
    }
}   // ← aquí termina la clase

// Fuera de la clase: pide el permiso y devuelve la última ubicación (null mientras no llega).
@Composable
fun rememberMiUbicacion(): Location? {
    val context = LocalContext.current

    // ¿Ya tenemos permiso?
    var permitido by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    // Diálogo "¿Permitir ubicación?"
    val pedirPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { respuestas -> permitido = respuestas.values.any { it } }

    LaunchedEffect(Unit) {
        if (!permitido) pedirPermiso.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            )
        )
    }

    // Escucha el GPS solo con permiso; cada posición nueva redibuja la pantalla
    val ubicacion by produceState<Location?>(initialValue = null, permitido) {
        if (permitido) UbicacionGps(context).actualizaciones().collect { value = it }
    }
    return ubicacion
}
