package com.nery.trivel.piloto.registro

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nery.trivel.piloto.registro.camara.CamaraFoto
import com.nery.trivel.piloto.registro.camara.MarcoCamara
import com.nery.trivel.piloto.registro.verificacion.Foto

// =====================================================================
//  REGISTRO CON CÁMARA: une la pantalla (RegistroPilotoScreen) con
//  las cámaras y el ViewModel que revisa las fotos con ML Kit.
//   - DPI y licencia → cámara propia con marco de tarjeta (CamaraFoto)
//   - Selfie         → cámara propia con marco redondo (frontal)
//   - Documento bus  → cámara propia con marco de hoja (vertical)
// =====================================================================

@Composable
fun RegistroPiloto(
    onVolver: () -> Unit,
    onTerminar: () -> Unit,
    vm: RegistroPilotoViewModel = viewModel(),
) {
    var camara by rememberSaveable { mutableStateOf<Foto?>(null) } // foto que se está tomando con CamaraFoto

    Box(Modifier.fillMaxSize()) {
        RegistroPilotoScreen(
            onVolver = onVolver,
            onTerminar = onTerminar,
            fotos = vm.fotos,
            onTomarFoto = { foto -> camara = foto },
            puedeContinuar = { paso -> vm.pasoCompleto(paso.fotos) },
            onOmitir = onTerminar, // TEMPORAL: "Omitir" salta a ¿Qué bus manejas? (quitar antes de publicar)
        )

        // La cámara aparece encima del registro.
        var ultima by remember { mutableStateOf(Foto.DpiFrente) } // para la animación de salida
        camara?.let { ultima = it }
        AnimatedVisibility(
            visible = camara != null,
            enter = fadeIn(tween(250)) + scaleIn(tween(250), initialScale = 0.96f),
            exit = fadeOut(tween(200)),
        ) {
            val (titulo, instruccion) = textosCamara(ultima)
            CamaraFoto(
                titulo = titulo,
                instruccion = instruccion,
                marco = when (ultima) {
                    Foto.Selfie -> MarcoCamara.Rostro
                    Foto.DocumentoBus -> MarcoCamara.Hoja
                    else -> MarcoCamara.Tarjeta
                },
                onFoto = { uri ->
                    vm.alTomarFoto(ultima, uri)
                    camara = null
                },
                onCerrar = { camara = null },
            )
        }
    }
}
