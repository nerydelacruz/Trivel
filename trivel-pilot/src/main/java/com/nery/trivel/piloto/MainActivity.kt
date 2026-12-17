package com.nery.trivel.piloto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.nery.trivel.core.login.LoginGoogle
import com.nery.trivel.core.login.ResultadoLogin
import com.nery.trivel.core.login.Sesion
import com.nery.trivel.core.ui.theme.FuenteApp
import com.nery.trivel.piloto.inicio.InicioPilotoScreen
import com.nery.trivel.piloto.intro.IntroPilotoScreen
import com.nery.trivel.piloto.registro.RegistroPiloto
import com.nery.trivel.piloto.elegirbus.ElegirBusScreen
import com.nery.trivel.piloto.mapa.MapaPilotoScreen
import com.nery.trivel.piloto.permisos.PermisosPilotoScreen
import com.nery.trivel.piloto.permisos.permisosPilotoCompletos
import kotlinx.coroutines.launch

/** Pantallas de la app del piloto, en orden. */
private enum class Pantalla { Intro, Inicio, Registro, ElegirBus, Permisos, Mapa }

class MainActivity : ComponentActivity() {
    /** Si falta algún permiso, primero la pantalla de permisos; si no, directo al mapa. */
    private fun despuesDeElegir() = if (permisosPilotoCompletos(this)) Pantalla.Mapa else Pantalla.Permisos

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val sesion = Sesion(this)
        setContent {
            // Intro (TRIVEL / PILOT) → pantalla del bus → registro → ¿qué bus manejas? → mapa
            // "Inicia sesión" (Google) → ¿qué bus manejas? → mapa
            var pantalla by rememberSaveable { mutableStateOf(Pantalla.Intro) }
            var nombreBus by rememberSaveable { mutableStateOf("Dorita") } // bus que eligió el piloto
            var usuario by remember { mutableStateOf(sesion.leer()) }
            var ingresando by remember { mutableStateOf(false) }
            var errorLogin by remember { mutableStateOf<String?>(null) }
            var preguntarSalir by remember { mutableStateOf(false) }
            val alcance = rememberCoroutineScope()

            fun iniciarSesion() {
                if (ingresando) return
                ingresando = true
                errorLogin = null
                alcance.launch {
                    try {
                        when (val r = LoginGoogle.ingresar(this@MainActivity)) {
                            is ResultadoLogin.Listo -> {
                                sesion.guardar(r.usuario)
                                usuario = r.usuario
                                pantalla = Pantalla.ElegirBus
                            }
                            is ResultadoLogin.Error -> errorLogin = r.mensaje
                            ResultadoLogin.Cancelado -> errorLogin = "No se completó el ingreso."
                        }
                    } finally {
                        ingresando = false
                    }
                }
            }

            // ‹ en "¿Qué bus manejas?": con sesión pregunta si cierra sesión; sin sesión vuelve al registro.
            val volverDeElegir = { if (usuario != null) preguntarSalir = true else pantalla = Pantalla.Registro }

            if (preguntarSalir) {
                AlertDialog(
                    onDismissRequest = { preguntarSalir = false },
                    title = { Text("¿Cerrar sesión?", fontFamily = FuenteApp) },
                    text = { Text(usuario?.correo.orEmpty(), fontFamily = FuenteApp) },
                    confirmButton = {
                        TextButton(onClick = {
                            preguntarSalir = false
                            sesion.borrar()
                            usuario = null
                            pantalla = Pantalla.Inicio
                            alcance.launch { LoginGoogle.olvidarCuenta(this@MainActivity) }
                        }) { Text("Cerrar sesión", fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold) }
                    },
                    dismissButton = {
                        TextButton(onClick = { preguntarSalir = false }) { Text("Cancelar", fontFamily = FuenteApp, color = Color.Gray) }
                    },
                )
            }

            Crossfade(targetState = pantalla, animationSpec = tween(600), label = "pantallas") { actual ->
                when (actual) {
                    // Con sesión guardada se salta el inicio y va directo a elegir el bus.
                    Pantalla.Intro -> IntroPilotoScreen(onTerminar = {
                        pantalla = if (usuario != null) Pantalla.ElegirBus else Pantalla.Inicio
                    })
                    Pantalla.Inicio -> InicioPilotoScreen(
                        onComenzar = { pantalla = Pantalla.Registro },
                        onIniciarSesion = { iniciarSesion() },
                        ingresando = ingresando,
                        error = errorLogin,
                    )
                    Pantalla.Registro -> RegistroPiloto(
                        onVolver = { pantalla = Pantalla.Inicio },
                        onTerminar = { pantalla = Pantalla.ElegirBus },
                    )
                    Pantalla.ElegirBus -> {
                        BackHandler { volverDeElegir() }
                        ElegirBusScreen(
                            onVolver = volverDeElegir,
                            onElegir = { bus -> nombreBus = bus.nombre; pantalla = despuesDeElegir() }, // LÓGICA: guardar el bus en el servidor
                            onAgregarBus = { bus -> nombreBus = bus.nombre; pantalla = despuesDeElegir() }, // LÓGICA: mandar el bus nuevo a revisión
                        )
                    }
                    Pantalla.Permisos -> {
                        // Ubicación precisa + batería + notificaciones (sin esto no ven el bus)
                        BackHandler { pantalla = Pantalla.ElegirBus }
                        PermisosPilotoScreen(onListo = { pantalla = Pantalla.Mapa })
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
