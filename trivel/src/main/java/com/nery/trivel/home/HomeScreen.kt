package com.nery.trivel.home

import io.github.sceneview.rememberEngine
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.nery.trivel.core.ui.theme.ColoresTrivel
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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

// Colores: paleta única de Trivel (core/ui/theme/ColoresTrivel.kt). Las cards de buses usan los suyos.
private val C = ColoresTrivel

//  ┌──────────────────────────────┐
//  │▓▓▓▓▓▓▓▓ AMARILLO ▓▓▓▓▓▓▓▓▓▓▓▓│  ← (●) Bienvenido / Nery      (🔔)
//  │▓ Encuentra                  ▓│
//  │▓ Tu Bus a tu Destino        ▓│
//  │▓ [🔍 Buscar ruta…    ] [⇄]  ▓│  ← buscador blanco, filtro negro
//  │╰────────────────────────────╯│
//  │ [ card bus ] [ card bus ]    │  ← ↗ abre el mapa de su región
//  └──────────────────────────────┘

@Composable
fun HomeScreen(
    nombre: String = "Nombre Apellido", // los valores por defecto solo se ven en el Preview
    correo: String = "correo@ejemplo.com",
    onVerMapa: (region: String) -> Unit = {},
    onCerrarSesion: () -> Unit = {},
) {
    var verCuenta by remember { mutableStateOf(false) }
    if (verCuenta) {
        AlertDialog(
            onDismissRequest = { verCuenta = false },
            containerColor = C.Blanco,
            title = { Text(nombre, fontFamily = FuenteApp, color = C.Negro) },
            text = { Text(correo, fontFamily = FuenteApp, color = C.TextoTenue) },
            confirmButton = {
                TextButton(onClick = { verCuenta = false; onCerrarSesion() }) {
                    Text("Cerrar sesión", fontFamily = FuenteApp, color = C.Negro, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { verCuenta = false }) {
                    Text("Cancelar", fontFamily = FuenteApp, color = C.TextoTenue)
                }
            },
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(C.Fondo)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        // ---------- Bloque amarillo de arriba ----------
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                .background(C.Amarillo)
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp)
        ) {
            // Encabezado
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                // Perfil: círculo negro con ícono amarillo. Al tocarlo se ve la cuenta y "Cerrar sesión".
                Box(Modifier.size(52.dp).clip(CircleShape).background(C.Negro).clickable { verCuenta = true }, contentAlignment = Alignment.Center) {
                    Icon(imageVector = Lucide.User, contentDescription = "Mi cuenta", tint = C.Amarillo)
                }
                Spacer(Modifier.width(12.dp))

                // Nombre de la cuenta de Google
                Column(Modifier.weight(1f)) {
                    Text("Bienvenido", fontSize = 12.sp, color = C.TextoTenueOscuro, fontFamily = FuenteApp, fontWeight = FontWeight.Normal)
                    Text(nombre, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 18.sp, color = C.Negro, fontFamily = FuenteApp, fontWeight = FontWeight.SemiBold)
                }

                // Notificaciones: círculo blanco
                Box(Modifier.size(52.dp).background(C.Blanco, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(imageVector = Lucide.Bell, contentDescription = "Notifications", tint = C.Negro)
                }
            }
            Spacer(Modifier.height(24.dp))

            // Título
            Text("Encuentra", fontSize = 34.sp, color = C.Negro, fontFamily = FuenteApp, fontWeight = FontWeight.Light)
            Text("Tu Bus a tu Destino", fontSize = 34.sp, color = C.Negro, fontFamily = FuenteApp, fontWeight = FontWeight.Bold, lineHeight = 38.sp)
            Spacer(Modifier.height(20.dp))

            // Buscador
            Buscador()
        }

        Column(Modifier.padding(20.dp)) {
            // ---------- Tarjeta animada (datos de prueba: ver DatosPrueba.kt) ----------
            // Un solo motor 3D para todas las cards (arranca más rápido y usa menos memoria).
            val motor3D = rememberEngine()
            // Botón ↗ de cada card: abre el mapa con los buses de su región
            TarjetaBus(buses = busesDePrueba, engine = motor3D, onVerRuta = { onVerMapa("antigua") })
            Spacer(Modifier.height(16.dp))
            TarjetaBus(buses = busesChimaltenango, engine = motor3D, onVerRuta = { onVerMapa("chimaltenango") })   // ruta Chimaltenango → Ciudad Guatemala
        }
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
                .height(56.dp)
                .background(C.Blanco, CircleShape)
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Lucide.Search, contentDescription = null, tint = C.Negro, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                singleLine = true,
                textStyle = TextStyle(fontFamily = FuenteApp, fontSize = 16.sp, color = C.Negro),
                cursorBrush = SolidColor(C.Negro),
                modifier = Modifier.weight(1f),
                decorationBox = { campo ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (busqueda.isEmpty()) {
                            Text("Buscar ruta o parada...", color = C.TextoTenue, fontFamily = FuenteApp, fontSize = 16.sp)
                        }
                        campo()
                    }
                },
            )
        }

        Spacer(Modifier.width(12.dp))

        // Botón de filtro: negro con ícono amarillo (LÓGICA: aquí va lo que haga al tocarlo)
        Box(
            Modifier.size(56.dp).background(C.Negro, CircleShape).clickable { },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Lucide.ArrowLeftRight, contentDescription = "Filtrar", tint = C.Amarillo, modifier = Modifier.size(20.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}
