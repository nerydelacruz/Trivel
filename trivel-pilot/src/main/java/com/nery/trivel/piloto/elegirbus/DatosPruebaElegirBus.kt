package com.nery.trivel.piloto.elegirbus

import androidx.compose.ui.graphics.Color
import com.nery.trivel.home.BusPrueba
import com.nery.trivel.home.ColoresBus
import com.nery.trivel.home.busesChimaltenango
import com.nery.trivel.home.busesDePrueba

// =====================================================================
//  DATOS DE PRUEBA — pantalla "¿Qué bus manejas?" del piloto.
//  Usa los buses que ya tienen modelo 3D (los mismos de la app de pasajeros,
//  en core/home/DatosPrueba.kt). Cambia esta lista por la real.
// =====================================================================

val busesConModelo: List<BusPrueba> = busesDePrueba + busesChimaltenango

/**
 * Cuando el bus que escribió el piloto no está en la lista, se muestra
 * el bus amarillo de Trivel (el de la bienvenida) con el nombre que escribió.
 */
fun busNoEncontrado(nombre: String) = BusPrueba(
    nombre = nombre,
    modelo = "models/Bienvenida/modelo3d/normal/bus_bienvenida.glb",
    modeloLigero = "models/Bienvenida/modelo3d/ligero/bus_bienvenida_ligero.glb",
    alturaFaros = 1.0f,
    colores = ColoresBus(
        principal = Color(0xFFF2C641), claro = Color(0xFFF3CB52), oscuro = Color(0xFFBD9A33),
        acento = Color(0xFFEE8A2C), estela = Color(0xFFF6D77A), botonTexto = Color(0xFFBD9A33),
        texto = Color(0xFF1B1D22), chipsFondo = Color.Black.copy(alpha = 0.1f),
    ),
    frecuencia = "", sentido = "",
    origen = "", destino = "", // el piloto los busca
    duracion = "", distancia = "",
)

object TextosElegirBus {
    // Paso 1: la pregunta
    const val pregunta1 = "¿Cómo se llama"
    const val pregunta2 = "el bus que manejas?"
    const val preguntaAyuda = "Escribe el nombre que tiene pintado tu bus."
    const val buscar = "Escribe el nombre del bus"
    const val botonBuscar = "Buscar"

    // Paso 2: el bus (encontrado o el amarillo)
    const val tuBusEs = "Tu bus es"
    const val sinRegistrar = "Todavía no está en Trivel. Lo vamos a agregar."
    const val saleDe = "Sale de:"
    const val vaA = "Va a:"
    const val buscarLugar = "Buscar lugar"
    const val preguntaSale = "¿De dónde sale?"
    const val preguntaVa = "¿A dónde va?"
    const val boton = "Este es mi bus"
    const val botonAgregar = "Agregar bus"   // cuando el bus no está en Trivel
    const val noEsMiBus = "No es mi bus"
}
