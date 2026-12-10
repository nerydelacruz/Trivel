package com.nery.trivel.piloto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.nery.trivel.piloto.inicio.InicioPilotoScreen
import com.nery.trivel.piloto.intro.IntroPilotoScreen
import com.nery.trivel.piloto.registro.RegistroPiloto
import com.nery.trivel.piloto.elegirbus.ElegirBusScreen
import com.nery.trivel.piloto.mapa.MapaPilotoScreen

/** Pantallas de la app del piloto, en orden. */
private enum class Pantalla { Intro, Inicio, Registro, ElegirBus, Mapa }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Intro (TRIVEL / PILOT) → pantalla del bus → registro → ¿qué bus manejas? → mapa
            var pantalla by rememberSaveable { mutableStateOf(Pantalla.Intro) }
            var nombreBus by rememberSaveable { mutableStateOf("Dorita") } // bus que eligió el piloto

            Crossfade(targetState = pantalla, animationSpec = tween(600), label = "pantallas") { actual ->
                when (actual) {
                    Pantalla.Intro -> IntroPilotoScreen(onTerminar = { pantalla = Pantalla.Inicio })
                    Pantalla.Inicio -> InicioPilotoScreen(
                        onComenzar = { pantalla = Pantalla.Registro },
                        onIniciarSesion = { /* LÓGICA: ir a iniciar sesión */ },
                    )
                    Pantalla.Registro -> RegistroPiloto(
                        onVolver = { pantalla = Pantalla.Inicio },
                        onTerminar = { pantalla = Pantalla.ElegirBus },
                    )
                    Pantalla.ElegirBus -> {
                        BackHandler { pantalla = Pantalla.Registro }
                        ElegirBusScreen(
                            onVolver = { pantalla = Pantalla.Registro },
                            onElegir = { bus -> nombreBus = bus.nombre; pantalla = Pantalla.Mapa }, // LÓGICA: guardar el bus en el servidor
                            onAgregarBus = { bus -> nombreBus = bus.nombre; pantalla = Pantalla.Mapa }, // LÓGICA: mandar el bus nuevo a revisión
                        )
                    }
                    Pantalla.Mapa -> {
                        BackHandler { pantalla = Pantalla.ElegirBus }
                        MapaPilotoScreen(nombreBus = nombreBus, onVolver = { pantalla = Pantalla.ElegirBus }) // mapa del piloto: tabs Buses / Personas
                    }
                }
            }
        }
    }
}
