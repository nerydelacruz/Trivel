package com.nery.trivel.navegacion

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.nery.trivel.feature.mapa.ui.MapaScreen
import com.nery.trivel.feature.mapa.ui.regionPorClave
import com.nery.trivel.home.HomeScreen

// =====================================================================
//  NAVEGACIÓN (simple, por ahora)
//  Decide qué pantalla se ve. Cuando haya más pantallas se puede pasar
//  a Navigation Compose; por ahora basta con una variable.
// =====================================================================

enum class Pantalla { Inicio, Mapa }

@Composable
fun AppNavegacion() {
    var pantalla by rememberSaveable { mutableStateOf(Pantalla.Inicio) }
    var region by rememberSaveable { mutableStateOf<String?>(null) } // "antigua", "chimaltenango"

    when (pantalla) {
        Pantalla.Inicio -> HomeScreen(onVerMapa = { r -> region = r; pantalla = Pantalla.Mapa })
        Pantalla.Mapa -> {
            // El botón "atrás" del celular (o el ‹ del mapa) regresa al inicio.
            BackHandler { pantalla = Pantalla.Inicio }
            MapaScreen(region = regionPorClave(region), onVolver = { pantalla = Pantalla.Inicio })
        }
    }
}
