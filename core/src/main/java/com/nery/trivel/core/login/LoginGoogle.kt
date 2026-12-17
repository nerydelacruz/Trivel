package com.nery.trivel.core.login

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.ClearCredentialException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.nery.trivel.core.BuildConfig

sealed interface ResultadoLogin {
    data class Listo(val usuario: Usuario) : ResultadoLogin
    data object Cancelado : ResultadoLogin
    data class Error(val mensaje: String) : ResultadoLogin
}

// =====================================================================
//  LOGIN CON GOOGLE (Credential Manager) — lo usan las dos apps.
//  En Google Cloud cada app necesita su cliente Android (paquete + SHA-1).
//  Abre la ventana de Google, la persona elige su cuenta y Google
//  devuelve su nombre y correo.
// =====================================================================
object LoginGoogle {
    private const val TAG = "LoginGoogle"

    /** `context` debe ser el de la Activity: Google abre su ventana encima. */
    suspend fun ingresar(context: Context): ResultadoLogin {
        if (BuildConfig.GOOGLE_WEB_CLIENT_ID.isBlank()) {
            Log.e(TAG, "Falta google_web_client_id en local.properties")
            return ResultadoLogin.Error("El ingreso con Google aún no está configurado.")
        }
        val solicitud = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_WEB_CLIENT_ID).build())
            .build()

        return try {
            val credencial = CredentialManager.create(context).getCredential(context, solicitud).credential
            if (credencial !is CustomCredential ||
                credencial.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                Log.e(TAG, "Credencial inesperada: ${credencial.type}")
                return ResultadoLogin.Error("No se pudo ingresar. Intenta de nuevo.")
            }
            val cuenta = GoogleIdTokenCredential.createFrom(credencial.data)
            // LÓGICA: cuenta.idToken es lo que se enviará al backend para que valide la cuenta.
            ResultadoLogin.Listo(Usuario(nombre = cuenta.displayName ?: cuenta.id, correo = cuenta.id))
        } catch (e: GetCredentialCancellationException) {
            // Google también responde "cancelado" si la huella SHA-1 no está registrada: ver Logcat.
            Log.w(TAG, "Cancelado: ${e.message}")
            ResultadoLogin.Cancelado
        } catch (e: NoCredentialException) {
            Log.e(TAG, "Sin cuentas disponibles", e)
            ResultadoLogin.Error("No encontramos una cuenta de Google en este teléfono.")
        } catch (e: GetCredentialException) {
            Log.e(TAG, "Falló el ingreso: ${e.type}", e)
            ResultadoLogin.Error("No se pudo ingresar. Revisa tu internet e intenta de nuevo.")
        } catch (e: GoogleIdTokenParsingException) {
            Log.e(TAG, "Respuesta de Google inválida", e)
            ResultadoLogin.Error("No se pudo ingresar. Intenta de nuevo.")
        }
    }

    /** Al cerrar sesión: avisa al teléfono que olvide la cuenta elegida. */
    suspend fun olvidarCuenta(context: Context) {
        try {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        } catch (e: ClearCredentialException) {
            Log.w(TAG, "No se pudo limpiar la cuenta", e)
        }
    }
}
