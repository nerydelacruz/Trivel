package com.nery.trivel.home

import io.github.sceneview.rememberEngine
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.composables.icons.lucide.ArrowLeftRight
import com.composables.icons.lucide.Bell
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Map
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.User
import com.nery.trivel.core.ui.theme.FuenteApp

private val RojoActivo = Color(0xFFFF5354)

@Composable
fun HomeScreen(onVerMapa: () -> Unit = {}) {

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFE6E6E6))
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // ---------- Encabezado ----------
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            //Icono perfil
            Box(Modifier.size(52.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
                Icon(imageVector = Lucide.User, contentDescription = null)
            }
            //Espacio
            Spacer(Modifier.width(12.dp))

            //Nombres  (DATO DE PRUEBA: reemplaza por el usuario real)
            Column(Modifier.weight(1f)) {
                Text("Bienvenido", fontSize = 12.sp, color = Color.Gray, fontFamily = FuenteApp, fontWeight = FontWeight.Normal)
                Text("Nery de la Cruz", fontSize = 18.sp, fontFamily = FuenteApp, fontWeight = FontWeight.Medium)
            }

            //Icono Notificacion
            Box(Modifier.size(52.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
                Icon(imageVector = Lucide.Bell, contentDescription = "Notifications")
            }
        }
        Spacer(Modifier.height(24.dp))

        // ---------- Título ----------
        Text("Encuentra", fontSize = 34.sp, fontFamily = FuenteApp, fontWeight = FontWeight.Light)
        Text("Tu Bus a tu Destino", fontSize = 34.sp, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(20.dp))

        // ---------- Buscador ----------
        Buscador()
        Spacer(Modifier.height(16.dp))

        // ---------- Chips de categoría ----------
        ChipsCategorias()
        Spacer(Modifier.height(16.dp))

        // ---------- Botón Ver mapa (provisional: abre la pantalla del mapa) ----------
        BotonVerMapa(onClick = onVerMapa)
        Spacer(Modifier.height(16.dp))

        // ---------- Tarjeta animada (datos de prueba: ver DatosPrueba.kt) ----------
        // Un solo motor 3D para todas las cards (arranca más rápido y usa menos memoria).
        val motor3D = rememberEngine()
        TarjetaBus(buses = busesDePrueba, engine = motor3D)
        Spacer(Modifier.height(16.dp))
        TarjetaBus(buses = busesChimaltenango, engine = motor3D)   // ruta Chimaltenango → Ciudad Guatemala
    }
}

@Composable
private fun Buscador() {
    // LÓGICA: `busqueda` guarda lo que el usuario escribe. Aquí conectas tu búsqueda.
    var busqueda by remember { mutableStateOf("") }

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier
                .weight(1f)
                .height(52.dp)
                .background(Color.White, CircleShape)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Lucide.Search, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            BasicTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                singleLine = true,
                textStyle = TextStyle(fontFamily = FuenteApp, fontSize = 16.sp, color = Color.Black),
                cursorBrush = SolidColor(Color.Black),
                modifier = Modifier.weight(1f),
                decorationBox = { campo ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (busqueda.isEmpty()) {
                            Text("Buscar ruta o parada...", color = Color.Gray, fontFamily = FuenteApp, fontSize = 16.sp)
                        }
                        campo()
                    }
                },
            )
        }

        Spacer(Modifier.width(12.dp))

        // Botón de filtro (LÓGICA: aquí va lo que haga al tocarlo)
        Box(
            Modifier.size(52.dp).background(Color.White, CircleShape).clickable { },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Lucide.ArrowLeftRight, contentDescription = "Filtrar", modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun BotonVerMapa(onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(Color(0xFF1D1F24), CircleShape)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Lucide.Map, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text("Ver mapa", color = Color.White, fontFamily = FuenteApp, fontWeight = FontWeight.Medium, fontSize = 16.sp)
    }
}

@Composable
private fun ChipsCategorias() {
    // Solo estado visual: cuál chip está resaltado. (LÓGICA: aquí filtras al tocar.)
    var seleccionada by remember { mutableIntStateOf(0) }

    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(categoriasDePrueba.size) { i ->
            val categoria = categoriasDePrueba[i]
            val activa = i == seleccionada

            Row(
                Modifier
                    .height(52.dp)
                    .background(if (activa) RojoActivo else Color.White, CircleShape)
                    .clickable { seleccionada = i }
                    .padding(start = 6.dp, end = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(40.dp)
                        .background(if (activa) Color.White.copy(alpha = 0.25f) else Color(0xFFE6E6E6), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        categoria.icono,
                        contentDescription = null,
                        tint = if (activa) Color.White else Color.Black,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    categoria.nombre,
                    color = if (activa) Color.White else Color.Black,
                    fontFamily = FuenteApp,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}
