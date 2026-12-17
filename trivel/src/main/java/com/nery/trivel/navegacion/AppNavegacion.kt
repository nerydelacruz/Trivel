package com.nery.trivel.navegacion

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.nery.trivel.feature.mapa.ui.MapaScreen
import com.nery.trivel.feature.mapa.ui.regionPorClave
import com.nery.trivel.home.HomeScreen
import com.nery.trivel.core.login.LoginGoogle
import com.nery.trivel.core.login.Sesion
import com.nery.trivel.login.LoginScreen
import kotlinx.coroutines.launch

// =====================================================================
//  NAVEGACIÓN (simple, por ahora)
//  Decide qué pantalla se ve. Cuando haya más pantallas se puede pasar
//  a Navigation Compose; por ahora basta con una variable.
// =====================================================================

enum class Pantalla { Inicio, Mapa }

@Composable
fun AppNavegacion() {
    val context = LocalContext.current
    val alcance = rememberCoroutineScope()
    val sesion = remember { Sesion(context) }
    var usuario by remember { mutableStateOf(sesion.leer()) }
    var pantalla by rememberSaveable { mutableStateOf(Pantalla.Inicio) }
    var region by rememberSaveable { mutableStateOf<String?>(null) } // "antigua", "chimaltenango"

    // Sin sesión no se entra a la app: solo se ve el login.
    val actual = usuario
    if (actual == null) {
        LoginScreen(onIngresar = { nuevo -> sesion.guardar(nuevo); usuario = nuevo })
        return
    }

    when (pantalla) {
        Pantalla.Inicio -> HomeScreen(
            nombre = actual.nombre,
            correo = actual.correo,
            onVerMapa = { r -> region = r; pantalla = Pantalla.Mapa },
            onCerrarSesion = {
                sesion.borrar()
                usuario = null
                alcance.launch { LoginGoogle.olvidarCuenta(context) }
            },
        )
        Pantalla.Mapa -> {
            // El botón "atrás" del celular (o el ‹ del mapa) regresa al inicio.
            BackHandler { pantalla = Pantalla.Inicio }
            MapaScreen(region = regionPorClave(region), onVolver = { pantalla = Pantalla.Inicio })
        }
    }
}
