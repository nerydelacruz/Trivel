package com.nery.trivel.core.ui.theme

import androidx.compose.ui.graphics.Color

// =====================================================================
//  PALETA DE TRIVEL — amarillo + blanco + negro
//  Un solo lugar para los colores de las pantallas. Para cambiar un tono
//  en toda la app, se cambia aquí.
//  (Las cards de los buses NO usan esto: cada bus trae sus ColoresBus.)
//
//  Reglas de contraste:
//   - Sobre AMARILLO: texto e íconos NEGROS (nunca blancos).
//   - Sobre NEGRO: texto blanco, acentos amarillos.
//   - Sobre BLANCO: texto negro; el amarillo solo como fondo de botón/chip,
//     y si va como texto, usar AmarilloTexto (más oscuro, se lee mejor).
// =====================================================================

object ColoresTrivel {
    // Amarillos
    val Amarillo = Color(0xFFF2C641)        // color principal (botones, resaltes)
    val AmarilloClaro = Color(0xFFFFF4D1)   // fondos suaves (chips, avisos)
    val AmarilloTexto = Color(0xFF9A7400)   // amarillo para texto sobre blanco

    // Negros / grises oscuros
    val Negro = Color(0xFF17181B)           // texto principal, botones oscuros
    val NegroSuave = Color(0xFF2A2E37)      // superficies oscuras secundarias

    // Blancos / grises claros
    val Blanco = Color.White
    val Fondo = Color(0xFFF6F5F1)           // fondo de pantalla (blanco cálido)
    val Borde = Color(0xFFE6E2D6)           // bordes finos sobre blanco
    val TextoTenue = Color(0xFF6B6E75)      // textos secundarios sobre blanco
    val TextoTenueOscuro = Color(0x991B1D22) // textos secundarios sobre amarillo
}
