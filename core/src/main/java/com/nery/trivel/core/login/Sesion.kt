package com.nery.trivel.core.login

import android.content.Context
import androidx.core.content.edit

/** La persona que ingresó con Google. */
data class Usuario(val nombre: String, val correo: String)

// =====================================================================
//  SESIÓN (pasajero y piloto, cada app guarda la suya): recuerda en el teléfono quién ingresó, para no pedir el
//  login cada vez que se abre la app.
//  LÓGICA: cuando el backend valide el login, aquí se guarda su token.
// =====================================================================
class Sesion(context: Context) {
    private val datos = context.applicationContext.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    fun leer(): Usuario? {
        val correo = datos.getString("correo", null) ?: return null
        return Usuario(nombre = datos.getString("nombre", null) ?: correo, correo = correo)
    }

    fun guardar(usuario: Usuario) = datos.edit {
        putString("nombre", usuario.nombre)
        putString("correo", usuario.correo)
    }

    fun borrar() = datos.edit { clear() }
}
