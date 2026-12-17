package com.nery.trivel.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nery.trivel.core.R
import com.nery.trivel.core.login.LoginGoogle
import com.nery.trivel.core.login.ResultadoLogin
import com.nery.trivel.core.login.Usuario
import com.nery.trivel.core.ui.bienvenida.FondoBienvenida
import com.nery.trivel.core.ui.bienvenida.TonoBienvenida
import com.nery.trivel.core.ui.theme.ColoresTrivel
import com.nery.trivel.core.ui.theme.FuenteApp
import kotlinx.coroutines.launch

private val C = ColoresTrivel

//  ┌──────────────────────────┐
//  │ Trivel                   │
//  │ Tu bus a tu destino      │
//  │         🚌               │  ← bus de bienvenida (video)
//  │ [ G Continuar con Google]│
//  └──────────────────────────┘

@Composable
fun LoginScreen(onIngresar: (Usuario) -> Unit) {
    val context = LocalContext.current
    val alcance = rememberCoroutineScope()
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    LoginContenido(
        cargando = cargando,
        error = error,
        onGoogle = {
            cargando = true
            error = null
            alcance.launch {
                try {
                    when (val resultado = LoginGoogle.ingresar(context)) {
                        is ResultadoLogin.Listo -> onIngresar(resultado.usuario)
                        is ResultadoLogin.Error -> error = resultado.mensaje
                        ResultadoLogin.Cancelado -> error = "No se completó el ingreso."
                    }
                } finally {
                    cargando = false
                }
            }
        },
    )
}

@Composable
private fun LoginContenido(cargando: Boolean, error: String?, onGoogle: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        FondoBienvenida(TonoBienvenida.Claro)

        Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(36.dp))
            Text("Trivel", fontSize = 52.sp, color = C.Negro, fontFamily = FuenteApp, fontWeight = FontWeight.Bold)
            Text("Tu bus a tu destino", fontSize = 20.sp, color = C.TextoTenue, fontFamily = FuenteApp)

            Spacer(Modifier.weight(1f))

            if (error != null) {
                Text(
                    error,
                    fontSize = 14.sp,
                    color = C.Negro,
                    fontFamily = FuenteApp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                )
            }
            Button(
                onClick = onGoogle,
                enabled = !cargando,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = C.Blanco,
                    contentColor = C.Negro,
                    disabledContainerColor = C.Blanco,
                    disabledContentColor = C.TextoTenue,
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth().height(58.dp),
            ) {
                if (cargando) {
                    CircularProgressIndicator(Modifier.size(22.dp), color = C.Negro, strokeWidth = 2.dp)
                } else {
                    Image(painterResource(R.drawable.ic_google), contentDescription = null, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    if (cargando) "Ingresando..." else "Continuar con Google",
                    fontSize = 17.sp,
                    fontFamily = FuenteApp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun VistaPreviaLogin() {
    LoginContenido(cargando = false, error = null, onGoogle = {})
}

@Preview(showSystemUi = true)
@Composable
private fun VistaPreviaLoginError() {
    LoginContenido(cargando = false, error = "No se completó el ingreso.", onGoogle = {})
}
