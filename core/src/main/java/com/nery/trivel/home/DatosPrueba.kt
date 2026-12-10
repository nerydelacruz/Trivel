package com.nery.trivel.home

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.composables.icons.lucide.Bus
import com.composables.icons.lucide.Heart
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.MapPin

// =====================================================================
//  DATOS DE PRUEBA
//  Todo lo que ves en la pantalla de inicio sale de este archivo.
//  Cuando tengas datos reales, cambia (o reemplaza) estas listas y
//  las pantallas se actualizan solas. Aquí NO hay lógica de datos.
// =====================================================================

// Colores de cada bus (copiados de diseno/buses/fondos/colores.json).
data class ColoresBus(
    val principal: Color,   // fondo de la tarjeta
    val claro: Color,       // formas claras del fondo
    val oscuro: Color,      // formas oscuras del fondo
    val acento: Color,      // filete y luces del fondo
    val estela: Color,      // color de las estelas impares
    val botonTexto: Color,  // color de la flecha del botón blanco
    val texto: Color = Color.White,                     // textos e íconos de la card
    val chipsFondo: Color = Color.White.copy(alpha = 0.2f), // fondo de chips y píldoras
)

// Un bus de la tarjeta 3D.
data class BusPrueba(
    val nombre: String,         // Dorita, Esmeralda...
    val modelo: String,         // archivo .glb dentro de assets/
    val modeloLigero: String,   // versión para celulares de gama baja
    val alturaFaros: Float,     // altura de los faros en metros (Norma los tiene más arriba)
    val colores: ColoresBus,
    val frecuencia: String,     // chip de arriba
    val sentido: String,        // chip de arriba
    val origen: String,         // título, primera línea
    val destino: String,        // título, segunda línea
    val duracion: String,       // "1 h 10 min"
    val distancia: String,      // "45 km"
)

// Un chip de categoría (la fila deslizable debajo del buscador).
data class CategoriaPrueba(
    val nombre: String,
    val icono: ImageVector,
)

private const val CARPETA = "models/modelos"

val busesDePrueba = listOf(
    BusPrueba(
        nombre = "Dorita",
        modelo = "$CARPETA/normal/dorita.glb",
        modeloLigero = "$CARPETA/ligero/dorita_ligero.glb",
        alturaFaros = 1.0f,
        colores = ColoresBus(
            principal = Color(0xFF1E6274), claro = Color(0xFF327081), oscuro = Color(0xFF174C5A),
            acento = Color(0xFFD6B783), estela = Color(0xFF62919E), botonTexto = Color(0xFF174C5A),
        ),
        frecuencia = "Cada 15 min", sentido = "Ida y vuelta",
        origen = "Antigua Guatemala", destino = "Ciudad Guatemala",
        duracion = "1 h 10 min", distancia = "45 km",
    ),
    BusPrueba(
        nombre = "Orellana",
        modelo = "$CARPETA/normal/azul_antigua.glb",
        modeloLigero = "$CARPETA/ligero/azul_antigua_ligero.glb",
        alturaFaros = 1.0f,
        colores = ColoresBus(
            principal = Color(0xFF1A2F6B), claro = Color(0xFF2F4278), oscuro = Color(0xFF142553),
            acento = Color(0xFFE5E2AE), estela = Color(0xFF5F6D97), botonTexto = Color(0xFF142553),
        ),
        frecuencia = "Cada 10 min", sentido = "Ida y vuelta",
        origen = "Antigua Guatemala", destino = "Ciudad Guatemala",
        duracion = "1 h 10 min", distancia = "45 km",
    ),
    BusPrueba(
        nombre = "Norma",
        modelo = "$CARPETA/normal/norma.glb",
        modeloLigero = "$CARPETA/ligero/norma_ligero.glb",
        alturaFaros = 1.1f,
        colores = ColoresBus(
            principal = Color(0xFFC8221E), claro = Color(0xFFCD3632), oscuro = Color(0xFF9C1B17),
            acento = Color(0xFFF4EEDF), estela = Color(0xFFD86462), botonTexto = Color(0xFF9C1B17),
        ),
        frecuencia = "Cada 12 min", sentido = "Ida y vuelta",
        origen = "Antigua Guatemala", destino = "Ciudad Guatemala",
        duracion = "1 h 10 min", distancia = "45 km",
    ),
    BusPrueba(
        nombre = "Esmeralda",
        modelo = "$CARPETA/normal/esmeralda.glb",
        modeloLigero = "$CARPETA/ligero/esmeralda_ligero.glb",
        alturaFaros = 1.0f,
        colores = ColoresBus(
            principal = Color(0xFF24484A), claro = Color(0xFF38585A), oscuro = Color(0xFF1C383A),
            acento = Color(0xFFF4EEDF), estela = Color(0xFF667F80), botonTexto = Color(0xFF1C383A),
        ),
        frecuencia = "Cada 20 min", sentido = "Ida y vuelta",
        origen = "Antigua Guatemala", destino = "Ciudad Guatemala",
        duracion = "1 h 10 min", distancia = "45 km",
    ),
)

// Segunda card: buses de la ruta Chimaltenango → Ciudad Guatemala.
// Colores de diseno/buses-nuevos/fondos/colores.json.
val busesChimaltenango = listOf(
    BusPrueba(
        nombre = "Figueroa",
        modelo = "$CARPETA/normal/figueroa.glb",
        modeloLigero = "$CARPETA/ligero/figueroa_ligero.glb",
        alturaFaros = 1.0f,
        colores = ColoresBus(
            principal = Color(0xFFD21F1B), claro = Color(0xFFD63330), oscuro = Color(0xFFA41815),
            acento = Color(0xFFF5C21B), estela = Color(0xFFE0625F), botonTexto = Color(0xFFA41815),
        ),
        frecuencia = "Cada 15 min", sentido = "Ida y vuelta",
        origen = "Chimaltenango", destino = "Ciudad Guatemala",
        duracion = "1 h 15 min", distancia = "54 km",
    ),
    BusPrueba(
        nombre = "La Esperanza",
        modelo = "$CARPETA/normal/la_esperanza.glb",
        modeloLigero = "$CARPETA/ligero/la_esperanza_ligero.glb",
        alturaFaros = 1.0f,
        colores = ColoresBus(
            principal = Color(0xFF00535A), claro = Color(0xFF176269), oscuro = Color(0xFF004146),
            acento = Color(0xFFFF6A00), estela = Color(0xFF4C878C), botonTexto = Color(0xFF004146),
        ),
        frecuencia = "Cada 10 min", sentido = "Ida y vuelta",
        origen = "Chimaltenango", destino = "Ciudad Guatemala",
        duracion = "1 h 15 min", distancia = "54 km",
    ),
    BusPrueba(
        nombre = "Veloz Patzunera",
        modelo = "$CARPETA/normal/veloz_patzunera.glb",
        modeloLigero = "$CARPETA/ligero/veloz_patzunera_ligero.glb",
        alturaFaros = 1.0f,
        colores = ColoresBus(
            principal = Color(0xFFF2C641), claro = Color(0xFFF3CB52), oscuro = Color(0xFFBD9A33),
            acento = Color(0xFFCC1A35), estela = Color(0xFFF6D77A), botonTexto = Color(0xFFBD9A33),
            texto = Color(0xFF1B1D22), chipsFondo = Color.Black.copy(alpha = 0.1f), // bus claro: textos oscuros
        ),
        frecuencia = "Cada 20 min", sentido = "Ida y vuelta",
        origen = "Chimaltenango", destino = "Ciudad Guatemala",
        duracion = "1 h 15 min", distancia = "54 km",
    ),
    BusPrueba(
        nombre = "San Antonio",
        modelo = "$CARPETA/normal/san_antonio.glb",
        modeloLigero = "$CARPETA/ligero/san_antonio_ligero.glb",
        alturaFaros = 1.0f,
        colores = ColoresBus(
            principal = Color(0xFFEE8A2C), claro = Color(0xFFF0953F), oscuro = Color(0xFFBA6C22),
            acento = Color(0xFF1C1E22), estela = Color(0xFFF3AD6B), botonTexto = Color(0xFFBA6C22),
        ),
        frecuencia = "Cada 10 min", sentido = "Ida y vuelta",
        origen = "Chimaltenango", destino = "Ciudad Guatemala",
        duracion = "1 h 15 min", distancia = "54 km",
    ),

)

val categoriasDePrueba = listOf(
    CategoriaPrueba("Camionetas", Lucide.Bus),
    CategoriaPrueba("Paradas", Lucide.MapPin),
    CategoriaPrueba("Favoritos", Lucide.Heart),
)
