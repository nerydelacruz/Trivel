package com.nery.trivel.core.red

import com.nery.trivel.core.BuildConfig

// =====================================================================
//  DIRECCIÓN DEL SERVIDOR (trivel-bakend, Spring Boot)
//  Se elige sola según cómo se compile (ver core/build.gradle.kts):
//
//  ▶ Run (debug)      → ws://10.0.2.2:8080   (emulador → tu Mac)
//  Play Store (release) → servidor_trivel de local.properties (wss://...)
// =====================================================================

object ServidorTrivel {
    private const val BASE = BuildConfig.SERVIDOR_WS

    const val WS_PILOTO = "$BASE/ws/piloto"       // el piloto manda su ubicación
    const val WS_PASAJERO = "$BASE/ws/pasajero"   // los pasajeros reciben los buses
}
